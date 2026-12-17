# T2 注册输入与 T3 状态冲突

依据 docs/08-任务拆分.md、docs/03-接口契约.md 第 4.1 节及错误码表。两项独立交付，不依赖开放 PR。均为 Java 17 无外部依赖。每个模块仅新增 duty.json 指定的一个类。禁止修改验收或其他模块。

## registration

在 com.yufan.secondmall.user.validation.RegistrationInput 提供三个 public static 方法。只做格式校验，不访问短信服务，不储存或输出明文密码和验证码。手机号合法性由独立模块负责。

- void validateCode(String code) 仅接受恰好 6 个 ASCII 数字，包括前导零。
- void validatePassword(String password) 长度按 Unicode 码点计 8 至 20，至少一个 ASCII 字母和一个 ASCII 数字。允许额外符号，不裁剪。
- String nickname(String nickname, String mobile) 对非 null 昵称按 Unicode 码点计 2 至 16 并原样返回；仅缺省 null 时返回“用户”拼接已验证的 11 位手机号后四位。调用方保证 mobile 是合法手机号。
- 验证码和密码必填。非法参数统一抛 IllegalArgumentException，消息以 A0400 开头并给出中文提示，不回显输入。无需实现 HTTP 或手机号校验。

## conflict

在 com.yufan.secondmall.common.exception 新增 public StateTransitionException 继承 BizException，提供无参 public static 工厂方法，每次返回新的 StateTransitionException。复用 code() 和 getMessage()，额外提供 public int httpStatus() 返回 409。只实现异常对象和映射，不修改状态机或接入 HTTP。

| 方法 | 业务码 | 消息 |
| --- | --- | --- |
| item() | I2002 | 商品当前状态不支持该操作 |
| rejectedItem() | I2005 | 商品未通过审核，请修改后重新提交 |
| order() | T3004 | 订单状态已变化，请刷新后重试 |
