package com.yufan.secondmall.common.validation;

import java.util.regex.Pattern;

/**
 * 标题联系方式校验器。校验标题码点长度，并拒绝嵌入的手机号及明确的微信联系方式。
 * 为避免误杀“微信读书”等正常用语，仅在微信关键词后紧跟账号样式内容时判定违规。
 */
public final class ContactInfoValidator {

    private ContactInfoValidator() {
    }

    private static final int MIN_LENGTH = 4;
    private static final int MAX_LENGTH = 40;

    /* 手机号：11 位数字，首位 1，次位 3 至 9；允许被常用分隔符分隔。 */
    private static final Pattern MOBILE = Pattern.compile(
            "(?<![0-9])1[3-9](?:[\\s\\-.]?[0-9]){9}(?![0-9])");

    /* 常用分隔符：空白、连字符、下划线、点、中英文冒号等。 */
    private static final String SEP = "[\\s\\-._:：=#~·]*";

    /*
     * 微信联系方式：关键词内部以及关键词与账号之间均忽略大小写、空白与常用分隔符。
     * 覆盖 微信/微 信/微-信/微信号/微信ID/WeChat/We-Chat/we_chat/VX/V-X 等带账号形式，
     * 后跟至少一个 ASCII 字母或数字账号才算违规。
     * “微信读书”等正常词后为中文而非账号字符，故不被误判；无账号的普通标题同样不误杀。
     */
    private static final Pattern WECHAT_CONTACT = Pattern.compile(
            "(?i)(?:微" + SEP + "信(?:" + SEP + "(?:号|i" + SEP + "d))?|we" + SEP + "chat|v" + SEP + "x)"
                    + SEP + "[A-Za-z0-9]+",
            Pattern.UNICODE_CASE);

    /**
     * 校验标题：4 至 40 个 Unicode 码点，非空白，不含手机号，不含明确微信联系方式。
     *
     * @param title 待校验标题
     * @return 合法返回 true，null、空白、超长或含联系方式返回 false
     */
    public static boolean isValidTitle(String title) {
        if (title == null || title.isBlank()) {
            return false;
        }
        int length = title.codePointCount(0, title.length());
        if (length < MIN_LENGTH || length > MAX_LENGTH) {
            return false;
        }
        if (MOBILE.matcher(title).find() || WECHAT_CONTACT.matcher(title).find()) {
            return false;
        }
        return true;
    }
}
