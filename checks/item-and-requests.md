# T3 商品状态决策与请求幂等

以 docs/08-任务拆分.md 的 T3、docs/05-流程与状态机.md 第 2 节、docs/03-接口契约.md 第 5.2 和 5.4 节为依据。以下是两个独立的 Java 17 契约。每个模块只新增 duty.json 允许的一个类，不引入外部库。用 sh checks/t3.sh test 模块名 验收。

## itemstate

com.yufan.secondmall.item.manager.ItemTransitions 提供 public static int next(int state, String event)。这是 ItemStateManager 使用的无副作用决策表。仅处理状态与事件组合，角色、备注、订单号匹配、事务、审计和写入由上层负责，本轮不实现这些操作。

商品编码 1 待审核，2 在售，3 锁定，4 售出，5 下架，6 驳回。严格使用大写事件名，不裁剪空格。
AUDIT_PASS 1→2，AUDIT_REJECT 1→6，RESUBMIT 6→1，LOCK 2→3，PAY_SUCCESS 3→4，RELEASE 3→2，OFF_SHELF 2→5，RE_LIST 5→2，REFUND_DONE 4→2，BAN 从 1、2、5、6 到 5。
依 IT-09，REFUND_DONE 对其他合法状态返回原状态。重复 RELEASE 或 PAY_SUCCESS 到达目标状态时保持不变。依 5.2，重复 LOCK 必须拒绝。除上述列明组合外（含空、未知事件和越界状态）统一抛 IllegalArgumentException。

## idempotency

com.yufan.secondmall.common.idempotency.IdempotentGuard 是无状态、数据库优先的通用请求协调器。提供 public 嵌套函数式接口 Lookup<T>（T find(String requestId) throws SQLException，未命中返回 null）与 Action<T>（T run(String requestId) throws SQLException），以及 public static <T> T execute(String requestId, Lookup<T> lookup, Action<T> action) throws SQLException。
拒绝 null、空白或超过 64 个 Unicode 码点的键及 null 回调，抛 IllegalArgumentException，键原样传递。先查，命中直接返回，未命中执行一次 action 并返回结果。仅当 action 抛出 MySQL 1062 (SQLState 23000) 时再查同键一次，若存在则返回胜者，否则原样抛出该冲突。其余 SQL 异常原样传播。禁止 JVM 缓存、重试写入和进程锁。唯一约束由请求表提供，调用者保证 action 失败时回滚、回查读取已提交结果，不在写入前执行外部副作用。CI 使用两个真实 MySQL 连接竞争同键。
