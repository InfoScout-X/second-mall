# T2 第一批 · 输入校验规则

从 docs/08 的 T2 提取可独立验收的四个纯 Java 校验器。只在 com.yufan.secondmall.common.validation 包新增下列四个 public 类。方法都是 public static boolean，非法、空或 null 输入返回 false。遵循 docs/02 第 3 节、docs/03 注册和发布接口、docs/04 D-01。使用 JDK 17+ 标准库，供后续 DTO 校验和业务层复用。

- MoneyValidator.validPrice(String amount) 校验 0.01 至 50000.00。MoneyValidator.validShippingFee(String amount) 校验 0.00 至 999.00。两端都包含。仅接受 ASCII 数字的非负定点文本，小数部分恰两位，拒绝空白、符号、科学计数法、NaN 及多余精度。校验格式后用 BigDecimal 比较，不舍入。
- MobileValidator.isValid(String mobile) 校验 11 位大陆手机号，首位 1，次位 3 至 9，其余为 ASCII 数字。
- ContactInfoValidator.isValidTitle(String title) 校验标题长度 4 至 40 个 Unicode 码点，拒绝空白标题、嵌入手机号和明确的微信联系方式。至少覆盖微信、微 信、微信号、微信ID、WeChat、VX 后带账号的形式，忽略大小写、空白与常用分隔符。正常的“微信读书”等词不应被误判。未提供全量微信正则，避免误杀正常标题。
- ImageUrlValidator.isValid(List<String> urls, String platformHost) 校验 1 至 9 张图片。按 URI 解析，要求每项是具有文件路径的 HTTPS 地址，主机与调用者传入的域名完全匹配（忽略大小写），不接受用户信息、非默认端口、相对路径、空元素和格式错误。保留带签名查询参数的合法链接，不联网。测试域名仅为样例。

验收用例见 checks/ValidationCheck.java。此批不实现 DTO、异常响应、接口、存储或订单业务，不修改验收文件。CI 和本地分别编译并执行同一份用例。
