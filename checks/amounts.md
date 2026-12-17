# T3 交易金额验收范围

以 docs/02 第 3 节、03 第 5.1 节、04 第 4 至 6 节及 07 的 AC-003、012、104、204 为准。仅实现纯 Java 17 金额规则，业务根包 com.yufan.secondmall。验收覆盖金额分支，不包含 HTTP、持久化、签名或状态迁移。禁止引入外部依赖、浮点运算或输出用户原值。

## 金额快照的公开契约

- trade.dto.OrderAmountDTO 是 public record，参数为 BigDecimal itemPrice、BigDecimal shippingFee、Integer tradeMode。trade.bo.OrderAmountBO 是 public record，参数为 BigDecimal itemPrice、BigDecimal shippingFee、BigDecimal payAmount。两者均为数据载体。common.exception.BizException 继承 RuntimeException，提供 public BizException(String code, String message) 和 public String code()，message 为中文说明。
- trade.manager.OrderAmountCalculator 提供 public static OrderAmountBO calculate(OrderAmountDTO input)。空参数、空字段、未知交易方式抛 IllegalArgumentException。价格 0.01 至 50000.00，运费 0.00 至 999.00，越界抛 IllegalArgumentException。1 为快递，2 为面交。面交即使传入有效非零运费，计价也必须清零。发布端的格式校验独立处理。
- 先以原始精度相加，再检查应付上下限，超出抛 BizException 且 code() 为 T3006。返回的三个字段均保留两位小数 HALF_UP。计算必须能处理内部高精度值，不能先将两个加数分别舍入再计算应付。

## 支付和退款

- trade.manager.PaymentAmountVerifier 提供 public static void verify(OrderAmountBO snapshot, String amount)。输入为网关金额原文，非空 ASCII 无符号定点数且恰有两位小数。空参数、空应付或非法格式抛 IllegalArgumentException。数值与快照 payAmount 使用 compareTo 比较，不等抛 BizException 且 code() 为 P4004。不能重算订单。
- trade.manager.RefundAmountCalculator 提供 public static BigDecimal calculate(OrderAmountBO snapshot)。空快照或空应付抛 IllegalArgumentException。原样退回 payAmount，禁止从其它字段重新计价、附加运费或调整精度。

各模块按 duty.json 的 allowedPaths 分工，只提交本模块的源码。各自执行对应的检查命令。校验器输出 DUTY_CASE_FAILED 加用例编号，可按编号定位具体断言。
