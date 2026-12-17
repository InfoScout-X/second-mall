package com.yufan.secondmall.trade.manager;

import com.yufan.secondmall.common.exception.BizException;
import com.yufan.secondmall.trade.bo.OrderAmountBO;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class PaymentSettlement {
    private static final String CHANNEL_MOCKPAY = "MOCKPAY";
    private static final String EVENT_PAY_SUCCESS = "PAY_SUCCESS";
    private static final String ACTION_PAY = "PAY";
    private static final int ORDER_CREATED = 0;
    private static final int ORDER_PAID = 1;
    private static final int PAYMENT_PENDING = 0;
    private static final int PAYMENT_SUCCESS = 1;
    private static final int ITEM_LOCKED = 3;
    private static final int ITEM_SOLD = 4;
    private static final int BIZ_TYPE_ORDER = 2;
    private static final int OPERATOR_SYSTEM = 3;
    private static final String ERR_INVALID_STATE = "T3004";
    private static final String ERR_PAYMENT_MISSING = "P4001";
    private static final String ERR_AMOUNT_MISMATCH = "P4004";

    private static final String SQL_LOCK_ORDER =
            "SELECT order_no, item_id, item_price, shipping_fee, pay_amount, status "
            + "FROM trade_order WHERE order_no = ? AND is_deleted = 0 FOR UPDATE";
    private static final String SQL_LOCK_PAYMENT =
            "SELECT payment_no, order_no, channel, amount, status, third_trade_no "
            + "FROM payment WHERE payment_no = ? AND is_deleted = 0 FOR UPDATE";
    private static final String SQL_LOCK_ITEM =
            "SELECT status, lock_order_no FROM item WHERE id = ? AND is_deleted = 0 FOR UPDATE";
    private static final String SQL_UPDATE_ORDER =
            "UPDATE trade_order SET status = ?, paid_time = CURRENT_TIMESTAMP, version = version + 1 "
            + "WHERE order_no = ? AND status = ? AND is_deleted = 0";
    private static final String SQL_UPDATE_PAYMENT =
            "UPDATE payment SET status = ?, third_trade_no = ?, paid_time = CURRENT_TIMESTAMP "
            + "WHERE payment_no = ? AND order_no = ? AND status = ? AND is_deleted = 0";
    private static final String SQL_UPDATE_ITEM =
            "UPDATE item SET status = ?, sold_time = CURRENT_TIMESTAMP, version = version + 1 "
            + "WHERE id = ? AND status = ? AND lock_order_no = ? AND is_deleted = 0";
    private static final String SQL_INSERT_AUDIT =
            "INSERT INTO audit_log (biz_type, biz_no, action, before_status, after_status, operator_type) "
            + "VALUES (?, ?, ?, ?, ?, ?)";

    private PaymentSettlement() {
    }

    public static boolean settle(Connection c, String orderNo, String paymentNo,
                                 String thirdTradeNo, String amount) throws SQLException {
        if (c == null) {
            throw new IllegalArgumentException("数据库连接不能为空");
        }
        requireText(orderNo, "订单号");
        requireText(paymentNo, "支付单号");
        requireText(thirdTradeNo, "第三方流水号");
        requireText(amount, "支付金额");
        if (!c.getAutoCommit()) {
            throw new IllegalStateException("支付入账必须使用自动提交的独占连接");
        }
        c.setAutoCommit(false);
        try {
            boolean firstSettlement = settleInTransaction(c, orderNo, paymentNo, thirdTradeNo, amount);
            if (firstSettlement) {
                c.commit();
            } else {
                c.rollback();
            }
            c.setAutoCommit(true);
            return firstSettlement;
        } catch (SQLException | RuntimeException failure) {
            rollbackQuietly(c, failure);
            restoreAutoCommit(c, failure);
            throw failure;
        }
    }

    private static boolean settleInTransaction(Connection c, String orderNo, String paymentNo,
                                               String thirdTradeNo, String amount) throws SQLException {
        OrderRow order = lockOrder(c, orderNo);
        if (order == null) {
            throw new BizException(ERR_PAYMENT_MISSING, "订单不存在");
        }
        if (!order.orderNo.equals(orderNo)) {
            throw new BizException(ERR_INVALID_STATE, "订单号不匹配");
        }
        PaymentRow payment = lockPayment(c, paymentNo);
        if (payment == null) {
            throw new BizException(ERR_PAYMENT_MISSING, "支付单不存在");
        }
        if (!payment.paymentNo.equals(paymentNo) || !payment.orderNo.equals(orderNo)) {
            throw new BizException(ERR_INVALID_STATE, "支付单与订单不匹配");
        }
        if (!CHANNEL_MOCKPAY.equals(payment.channel)) {
            throw new BizException(ERR_INVALID_STATE, "支付渠道不支持");
        }
        OrderAmountBO snapshot = new OrderAmountBO(order.itemPrice, order.shippingFee, order.payAmount);
        PaymentAmountVerifier.verify(snapshot, amount);
        if (payment.amount == null || payment.amount.compareTo(snapshot.payAmount()) != 0) {
            throw new BizException(ERR_AMOUNT_MISMATCH, "支付单金额与订单应付金额不一致");
        }
        if (order.status == ORDER_PAID && payment.status == PAYMENT_SUCCESS) {
            if (thirdTradeNo.equals(payment.thirdTradeNo)) {
                return false;
            }
            throw new BizException(ERR_INVALID_STATE, "支付流水冲突");
        }
        if (order.status != ORDER_CREATED || payment.status != PAYMENT_PENDING) {
            throw new BizException(ERR_INVALID_STATE, "订单或支付单状态不允许入账");
        }
        if (payment.thirdTradeNo != null) {
            throw new BizException(ERR_INVALID_STATE, "支付流水冲突");
        }
        int nextOrderStatus = OrderTransitions.next(order.status, EVENT_PAY_SUCCESS, order.status);
        if (updateOrder(c, orderNo, nextOrderStatus) != 1) {
            throw new SQLException("订单状态更新行数异常");
        }
        if (updatePayment(c, paymentNo, orderNo, thirdTradeNo) != 1) {
            throw new SQLException("支付单状态更新行数异常");
        }
        ItemRow item = lockItem(c, order.itemId);
        if (item == null || item.status != ITEM_LOCKED
                || item.lockOrderNo == null || !item.lockOrderNo.equals(orderNo)) {
            throw new BizException(ERR_INVALID_STATE, "商品锁单信息不一致");
        }
        if (updateItem(c, order.itemId, orderNo) != 1) {
            throw new SQLException("商品状态更新行数异常");
        }
        if (insertAudit(c, orderNo) != 1) {
            throw new SQLException("审计日志写入行数异常");
        }
        return true;
    }

    private static OrderRow lockOrder(Connection c, String orderNo) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_LOCK_ORDER)) {
            ps.setString(1, orderNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new OrderRow(
                        rs.getString("order_no"),
                        rs.getLong("item_id"),
                        rs.getBigDecimal("item_price"),
                        rs.getBigDecimal("shipping_fee"),
                        rs.getBigDecimal("pay_amount"),
                        rs.getInt("status"));
            }
        }
    }

    private static PaymentRow lockPayment(Connection c, String paymentNo) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_LOCK_PAYMENT)) {
            ps.setString(1, paymentNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new PaymentRow(
                        rs.getString("payment_no"),
                        rs.getString("order_no"),
                        rs.getString("channel"),
                        rs.getBigDecimal("amount"),
                        rs.getInt("status"),
                        rs.getString("third_trade_no"));
            }
        }
    }

    private static ItemRow lockItem(Connection c, long itemId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_LOCK_ITEM)) {
            ps.setLong(1, itemId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new ItemRow(rs.getInt("status"), rs.getString("lock_order_no"));
            }
        }
    }

    private static int updateOrder(Connection c, String orderNo, int nextStatus) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_UPDATE_ORDER)) {
            ps.setInt(1, nextStatus);
            ps.setString(2, orderNo);
            ps.setInt(3, ORDER_CREATED);
            return ps.executeUpdate();
        }
    }

    private static int updatePayment(Connection c, String paymentNo, String orderNo,
                                     String thirdTradeNo) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_UPDATE_PAYMENT)) {
            ps.setInt(1, PAYMENT_SUCCESS);
            ps.setString(2, thirdTradeNo);
            ps.setString(3, paymentNo);
            ps.setString(4, orderNo);
            ps.setInt(5, PAYMENT_PENDING);
            return ps.executeUpdate();
        }
    }

    private static int updateItem(Connection c, long itemId, String orderNo) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_UPDATE_ITEM)) {
            ps.setInt(1, ITEM_SOLD);
            ps.setLong(2, itemId);
            ps.setInt(3, ITEM_LOCKED);
            ps.setString(4, orderNo);
            return ps.executeUpdate();
        }
    }

    private static int insertAudit(Connection c, String orderNo) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_INSERT_AUDIT)) {
            ps.setInt(1, BIZ_TYPE_ORDER);
            ps.setString(2, orderNo);
            ps.setString(3, ACTION_PAY);
            ps.setInt(4, ORDER_CREATED);
            ps.setInt(5, ORDER_PAID);
            ps.setInt(6, OPERATOR_SYSTEM);
            return ps.executeUpdate();
        }
    }

    private static void requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + "不能为空");
        }
    }

    private static void rollbackQuietly(Connection c, Throwable primary) {
        try {
            c.rollback();
        } catch (SQLException rollbackFailure) {
            primary.addSuppressed(rollbackFailure);
        }
    }

    private static void restoreAutoCommit(Connection c, Throwable primary) {
        try {
            c.setAutoCommit(true);
        } catch (SQLException restoreFailure) {
            primary.addSuppressed(restoreFailure);
        }
    }

    private record OrderRow(String orderNo, long itemId, BigDecimal itemPrice,
                            BigDecimal shippingFee, BigDecimal payAmount, int status) {
    }

    private record PaymentRow(String paymentNo, String orderNo, String channel,
                              BigDecimal amount, int status, String thirdTradeNo) {
    }

    private record ItemRow(int status, String lockOrderNo) {
    }
}
