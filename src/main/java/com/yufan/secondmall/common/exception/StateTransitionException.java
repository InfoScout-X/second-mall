package com.yufan.secondmall.common.exception;

public class StateTransitionException extends BizException {
    private static final int HTTP_STATUS_CONFLICT = 409;

    private StateTransitionException(String code, String message) {
        super(code, message);
    }

    public static StateTransitionException item() {
        return new StateTransitionException("I2002", "商品当前状态不支持该操作");
    }

    public static StateTransitionException rejectedItem() {
        return new StateTransitionException("I2005", "商品未通过审核，请修改后重新提交");
    }

    public static StateTransitionException order() {
        return new StateTransitionException("T3004", "订单状态已变化，请刷新后重试");
    }

    public int httpStatus() {
        return HTTP_STATUS_CONFLICT;
    }
}
