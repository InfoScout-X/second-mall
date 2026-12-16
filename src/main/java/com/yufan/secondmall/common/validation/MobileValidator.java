package com.yufan.secondmall.common.validation;

/**
 * 中国大陆手机号校验器。要求 11 位 ASCII 数字，首位 1，次位 3 至 9。
 */
public final class MobileValidator {

    private MobileValidator() {
    }

    /**
     * 校验手机号。null、空白、长度或格式不符均返回 false。
     *
     * @param mobile 待校验手机号
     * @return 合法返回 true，否则返回 false
     */
    public static boolean isValid(String mobile) {
        if (mobile == null || mobile.length() != 11) {
            return false;
        }
        if (mobile.charAt(0) != '1') {
            return false;
        }
        char second = mobile.charAt(1);
        if (second < '3' || second > '9') {
            return false;
        }
        for (int i = 2; i < 11; i++) {
            char c = mobile.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }
}
