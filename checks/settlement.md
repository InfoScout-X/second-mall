# T3 支付成功入账与订单流转

按 docs/05-流程与状态机.md 和 sql/V1__schema.sql 开发。Java 17，沿用 trade.manager 包和已有 BizException、OrderAmountBO、PaymentAmountVerifier。两步交付，不修改接口、表或检查。先完成 transition，再由 settlement 引用。每个模块仅一个文件。请运行 sh checks/settlement.sh test 模块名。

## transition

OrderTransitions 提供 public static int next(int state, String event, int before)。只负责 OR-01 至 OR-11 的纯状态迁移，订单编码 0..6。PAY_SUCCESS 0→1、1→1；CANCEL_BUYER、CANCEL_SELLER、TIMEOUT 各自 0→4，已支付 TIMEOUT 保持 1。DELIVER 1→2，CONFIRM 2→3，APPLY_REFUND 1 或 2→5，REFUND_SUCCESS 5→6、6→6。REFUND_REJECT 仅从 5 退回 before（只能是 1 或 2，非法快照用 BizException P4005）。其余事件忽略 before。无效组合、越界、未知或空事件用 BizException T3004。鉴权、时间及网关补偿由调用方负责。

## settlement

PaymentSettlement 提供 public static boolean settle(java.sql.Connection c, String orderNo, String paymentNo, String thirdTradeNo, String amount) throws java.sql.SQLException。仅处理已验签的 MOCKPAY 成功回调。传入独占、初始 autoCommit=true 的连接，已有事务必须在接触 SQL 之前用 IllegalArgumentException、IllegalStateException 或 SQLException 拒绝，不关连接。事务内锁定未删除订单及匹配支付单，核对订单金额快照（使用 PaymentAmountVerifier）和支付单金额。严格匹配单号与第三方流水，非空且非纯空白。成功首次入账返回 true，仅同一已成功支付、同流水、金额正确的重放返回 false，不再写任何记录。其余冲突（含取消、商品不属于本单、错单、流水冲突等）拒绝并抛异常，不能当作重放。状态迁移使用 OrderTransitions.next。使用预编译 SQL。

同一事务内由 CREATED + PENDING 变为 PAID + SUCCESS，写两个 paid_time 和 third_trade_no；仅将该订单锁定的商品 3→4（锁单号一致、未删除），写 sold_time；订单和商品 version 各加一。插入一条 audit_log（biz_type=2、biz_no=订单号、action=PAY、before_status=0、after_status=1、operator_type=3）。检查更新行数，任一步异常全部回滚并抛出，结束恢复 autoCommit。并发重放只能一次成功。退款原路补偿及对外 HTTP 接口另批交付。离线检查编译并核对金额、状态与调用契约，MySQL 实跑由 CI 执行。

按 SQL 占位符顺序绑定参数。商品 id 是 BIGINT，lock_order_no 是订单号字符串，两者不能互换。回滚验收必须触发指定的审计表约束 ci_force_rollback，保留原始 SQLException 或异常链，不能用更早发生的 SQL 错误代替。移除约束后同一笔支付应能入账。
