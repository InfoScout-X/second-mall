package com.yufan.secondmall.item.query;

import java.math.BigDecimal;
import java.util.regex.Pattern;

/**
 * 商品列表查询的金额区间，两端均可独立缺省为 {@code null}，无默认边界。
 *
 * <p>所有非法参数均抛出以 {@code A0400} 开头并含中文提示的
 * {@link IllegalArgumentException}，且不回显原始输入。
 */
public record PriceRange(BigDecimal minPrice, BigDecimal maxPrice) {

    private static final BigDecimal ZERO = new BigDecimal("0.00");
    private static final BigDecimal MAX = new BigDecimal("50000.00");
    private static final Pattern AMOUNT_PATTERN = Pattern.compile("[0-9]+\\.[0-9]{2}");

    public PriceRange {
        checkBound(minPrice, "最低价");
        checkBound(maxPrice, "最高价");
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new IllegalArgumentException("A0400 最低价不能高于最高价");
        }
    }

    /**
     * 解析两端金额文本，{@code null} 表示该端缺省。
     *
     * @param minPrice 最低价文本，可为 {@code null}
     * @param maxPrice 最高价文本，可为 {@code null}
     * @return 校验后的金额区间
     */
    public static PriceRange parse(String minPrice, String maxPrice) {
        return new PriceRange(parseAmount(minPrice, "最低价"), parseAmount(maxPrice, "最高价"));
    }

    private static void checkBound(BigDecimal value, String label) {
        if (value == null) {
            return;
        }
        if (value.scale() != 2) {
            throw new IllegalArgumentException("A0400 " + label + "必须保留两位小数");
        }
        if (value.compareTo(ZERO) < 0 || value.compareTo(MAX) > 0) {
            throw new IllegalArgumentException("A0400 " + label + "超出允许范围");
        }
    }

    private static BigDecimal parseAmount(String text, String label) {
        if (text == null) {
            return null;
        }
        if (!AMOUNT_PATTERN.matcher(text).matches()) {
            throw new IllegalArgumentException("A0400 " + label + "格式非法");
        }
        BigDecimal value = new BigDecimal(text);
        if (value.compareTo(ZERO) < 0 || value.compareTo(MAX) > 0) {
            throw new IllegalArgumentException("A0400 " + label + "超出允许范围");
        }
        return value;
    }
}
