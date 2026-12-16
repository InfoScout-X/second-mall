package com.yufan.secondmall.common.validation;

import java.math.BigDecimal;

/**
 * 金额格式校验器。仅接受 ASCII 数字的非负定点文本，小数部分恰两位，
 * 格式校验通过后用 {@link BigDecimal} 比较，不做任何舍入。
 */
public final class MoneyValidator {

    private MoneyValidator() {
    }

    /**
     * 校验商品金额，范围 0.01 至 50000.00（两端包含）。
     *
     * @param amount 待校验金额文本
     * @return 合法返回 true，null、空白或非法输入返回 false
     */
    public static boolean validPrice(String amount) {
        BigDecimal value = parse(amount);
        return value != null
                && value.compareTo(new BigDecimal("0.01")) >= 0
                && value.compareTo(new BigDecimal("50000.00")) <= 0;
    }

    /**
     * 校验运费，范围 0.00 至 999.00（两端包含）。
     *
     * @param amount 待校验金额文本
     * @return 合法返回 true，null、空白或非法输入返回 false
     */
    public static boolean validShippingFee(String amount) {
        BigDecimal value = parse(amount);
        return value != null
                && value.compareTo(new BigDecimal("0.00")) >= 0
                && value.compareTo(new BigDecimal("999.00")) <= 0;
    }

    /**
     * 解析为恰两位小数的非负定点数：整数部分至少一位，小数部分恰两位。
     * 使用 ASCII 显式字符判断，拒绝全角数字、符号、科学计数法、空白及多余精度。
     */
    private static BigDecimal parse(String amount) {
        if (amount == null || amount.isEmpty()) {
            return null;
        }
        int dot = -1;
        for (int i = 0; i < amount.length(); i++) {
            char c = amount.charAt(i);
            if (c == '.') {
                if (dot >= 0) {
                    return null;
                }
                dot = i;
            } else if (c < '0' || c > '9') {
                return null;
            }
        }
        if (dot < 0 || dot == 0 || dot != amount.length() - 3) {
            return null;
        }
        try {
            return new BigDecimal(amount);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
