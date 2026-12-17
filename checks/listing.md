# T2 第二批 · 商品描述和查询入参

遵循 docs/02 分页及关键词契约、docs/03 发布和查询接口、docs/04 描述长度、docs/07 AC-107 至 AC-109 与 AC-113 的转义部分。本批交付供后续 DTO 和查询层复用的纯 Java 类型，只新增 com.yufan.secondmall.item.validation.ListingInput。只用 JDK 17+ 标准库，公开下列静态方法和嵌套类型。

- String description(String value) 原样返回可选描述，允许 null 和空串，最多 2000 个 Unicode 码点。
- Page page(Integer pageNo, Integer pageSize) 返回嵌套的 public record Page(int pageNo, int pageSize)。分别对 null 使用默认值 1、10。页码至少 1，每页 1 至 50 条，两数乘积不得超过 10000。避免整型溢出，不截断或跳到最后一页。
- String escapeKeyword(String keyword) 对 null 或空串返回 null。其他输入保留空白，按原文计 1 至 50 个 Unicode 码点。为 MySQL LIKE 参数将反斜杠、百分号和下划线各加一个前导反斜杠。其余字符原样保留，不拼 SQL 或包裹通配符。后续查询层仍需绑定参数并使用对应转义符。

以上方法入参违反约束时抛出 IllegalArgumentException，消息以 A0400 开头，深分页提示“缩小范围”。不接入 HTTP 和数据库。执行 duty.json 中 listing 的两个检查，检查脚本独立于上一批校验器。
