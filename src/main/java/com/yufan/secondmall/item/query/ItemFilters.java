package com.yufan.secondmall.item.query;

import java.util.ArrayList;
import java.util.List;

/**
 * 商品列表查询的组合筛选条件与排序。
 *
 * <p>所有非法参数均抛出以 {@code A0400} 开头并含中文提示的
 * {@link IllegalArgumentException}，且不回显原始输入。
 */
public record ItemFilters(PriceRange prices, List<Integer> conditionLevel, Integer tradeMode, String sort) {

    private static final String DEFAULT_SORT = "create_time_desc";
    private static final List<String> ALLOWED_SORTS =
            List.of("create_time_desc", "price_asc", "price_desc");

    public ItemFilters {
        if (prices == null) {
            throw new IllegalArgumentException("A0400 价格区间不能为空");
        }
        if (conditionLevel == null) {
            conditionLevel = List.of();
        } else {
            List<Integer> snapshot = new ArrayList<>(conditionLevel.size());
            for (Integer level : conditionLevel) {
                if (level == null) {
                    throw new IllegalArgumentException("A0400 成色级别不能包含空值");
                }
                if (level < 1 || level > 4) {
                    throw new IllegalArgumentException("A0400 成色级别超出允许范围");
                }
                snapshot.add(level);
            }
            conditionLevel = List.copyOf(snapshot);
        }
        if (tradeMode != null && tradeMode != 1 && tradeMode != 2) {
            throw new IllegalArgumentException("A0400 交易方式超出允许范围");
        }
        if (sort == null) {
            sort = DEFAULT_SORT;
        } else if (!ALLOWED_SORTS.contains(sort)) {
            throw new IllegalArgumentException("A0400 排序方式不在允许范围内");
        }
    }

    /**
     * 解析筛选条件，并归一化排序与成色列表。
     *
     * @param minPrice       最低价文本，可为 {@code null}
     * @param maxPrice       最高价文本，可为 {@code null}
     * @param conditionLevel 成色级别列表，可为 {@code null}
     * @param tradeMode      交易方式，可为 {@code null}、1 或 2
     * @param sort           排序方式，可为 {@code null}
     * @return 校验并归一化后的筛选条件
     */
    public static ItemFilters parse(String minPrice, String maxPrice, List<Integer> conditionLevel,
                                    Integer tradeMode, String sort) {
        return new ItemFilters(PriceRange.parse(minPrice, maxPrice), conditionLevel, tradeMode, sort);
    }
}
