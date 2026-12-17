# T2 商品列表查询参数

对应 docs/03 商品列表 GET /items、docs/02 金额与分页、docs/04 L0。只做 Java 17 标准库的入参校验与归一化，供后续 DTO / HTTP 层使用。包 com.yufan.secondmall.item.query。严格按当前任务完成一个文件，不提前实现下一步。下面的签名固定。非法参数抛 IllegalArgumentException，消息以 A0400 开头并有中文提示，不回显原输入。字段和返回值不可变，直接构造 record 也要遵守约束。

1. PriceRange.java。public record PriceRange(BigDecimal minPrice, BigDecimal maxPrice)，public static PriceRange parse(String minPrice, String maxPrice)。两端均可独立缺省为 null，无默认边界。文本仅 ASCII 无符号定点数，整数部分至少一位，小数恰好两位，拒绝空白、科学计数和多余精度。值的 scale 必须为 2，范围 0.00 至 50000.00（含），minPrice 不得大于 maxPrice。用 BigDecimal.compareTo，不舍入。
2. ItemFilters.java。依赖已合并的 PriceRange。public record ItemFilters(PriceRange prices, List<Integer> conditionLevel, Integer tradeMode, String sort)。prices 不可为 null，conditionLevel 为 null 时用空列表，否则保留 1 至 4 的原顺序和重复项，拒绝 null 元素并做不可变快照。tradeMode 可为 null、1 或 2。sort 为 null 默认 create_time_desc，非空仅允许 create_time_desc、price_asc、price_desc，空串非法。public static ItemFilters parse(String minPrice, String maxPrice, List<Integer> conditionLevel, Integer tradeMode, String sort) 调用 PriceRange.parse 并返回筛选条件。
3. ItemSearchQuery.java。依赖已合并的 ItemFilters 及 com.yufan.secondmall.item.validation.ListingInput。public final class ItemSearchQuery，私有构造，仅提供 public static ItemSearchQuery parse(Long categoryId, String keyword, String minPrice, String maxPrice, List<Integer> conditionLevel, Integer tradeMode, String sort, Integer pageNo, Integer pageSize)。categoryId 可缺省，传入时须为正。复用 ItemFilters.parse、ListingInput.page 和 ListingInput.escapeKeyword，转义仅一次，包装下层参数异常为中文提示。提供四个 public 无参访问器 Long categoryId()、String escapedKeyword()、ItemFilters filters()、ListingInput.Page page()。不做分类查询、SQL、数据库或 HTTP。

按目标文件运行 checks/search.sh，已有上游文件的用例一起复验。无需修改配置、测试或既有实现。
