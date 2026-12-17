package com.yufan.secondmall.item.query;

import com.yufan.secondmall.item.validation.ListingInput;

import java.util.List;

/**
 * 商品列表查询的组合查询参数，组合分类、关键词、筛选条件与分页。
 *
 * <p>所有非法参数均抛出以 {@code A0400} 开头并含中文提示的
 * {@link IllegalArgumentException}，且不回显原始输入。本类只做参数校验与归一化，
 * 不涉及分类查询、SQL、数据库或 HTTP。
 */
public final class ItemSearchQuery {

    private final Long categoryId;
    private final String escapedKeyword;
    private final ItemFilters filters;
    private final ListingInput.Page page;

    private ItemSearchQuery(Long categoryId, String escapedKeyword, ItemFilters filters, ListingInput.Page page) {
        this.categoryId = categoryId;
        this.escapedKeyword = escapedKeyword;
        this.filters = filters;
        this.page = page;
    }

    /**
     * 解析商品列表查询参数。
     *
     * @param categoryId     分类编号，可为 {@code null}，否则必须为正数
     * @param keyword        原始关键词，可为 {@code null} 或空串，仅转义一次
     * @param minPrice       最低价文本，可为 {@code null}
     * @param maxPrice       最高价文本，可为 {@code null}
     * @param conditionLevel 成色级别列表，可为 {@code null}
     * @param tradeMode      交易方式，可为 {@code null}、1 或 2
     * @param sort           排序方式，可为 {@code null}
     * @param pageNo         页码，可为 {@code null}
     * @param pageSize       每页条数，可为 {@code null}
     * @return 校验并归一化后的查询参数
     */
    public static ItemSearchQuery parse(Long categoryId, String keyword, String minPrice, String maxPrice,
                                        List<Integer> conditionLevel, Integer tradeMode, String sort,
                                        Integer pageNo, Integer pageSize) {
        if (categoryId != null && categoryId <= 0) {
            throw new IllegalArgumentException("A0400 分类编号必须为正数");
        }
        ItemFilters filters = ItemFilters.parse(minPrice, maxPrice, conditionLevel, tradeMode, sort);
        String escapedKeyword;
        try {
            escapedKeyword = ListingInput.escapeKeyword(keyword);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("A0400 搜索关键词不合法", ex);
        }
        ListingInput.Page page;
        try {
            page = ListingInput.page(pageNo, pageSize);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("A0400 分页参数不合法", ex);
        }
        return new ItemSearchQuery(categoryId, escapedKeyword, filters, page);
    }

    public Long categoryId() {
        return categoryId;
    }

    public String escapedKeyword() {
        return escapedKeyword;
    }

    public ItemFilters filters() {
        return filters;
    }

    public ListingInput.Page page() {
        return page;
    }
}
