package com.yufan.secondmall.common.idempotency;

import java.sql.SQLException;

/**
 * 无状态、数据库优先的通用请求幂等协调器。
 *
 * <p>不持有任何 JVM 缓存、进程锁，也不做写入重试：唯一性由调用方的请求表唯一约束保证，
 * 本类只负责「先查、未命中执行、冲突后回查」的协调顺序。</p>
 */
public final class IdempotentGuard {

    private static final int MAX_KEY_CODE_POINTS = 64;
    private static final String DUPLICATE_ENTRY_SQL_STATE = "23000";
    private static final int DUPLICATE_ENTRY_ERROR_CODE = 1062;

    private IdempotentGuard() {
    }

    /** 请求幂等查询：按请求键查找已提交结果，未命中返回 null。 */
    @FunctionalInterface
    public interface Lookup<T> {
        T find(String requestId) throws SQLException;
    }

    /** 请求幂等动作：仅应在未命中时执行一次，成功返回结果。 */
    @FunctionalInterface
    public interface Action<T> {
        T run(String requestId) throws SQLException;
    }

    /**
     * 以请求键协调一次执行：先查，命中直接返回且不执行 action；未命中执行一次 action。
     *
     * <p>仅当 action 抛出 MySQL 唯一冲突（SQLState 23000，errorCode 1062）的
     * {@link SQLException} 时，回查同键一次：读到已提交的胜者则返回胜者，
     * 仍未命中则原样抛出该冲突异常。其余 SQL 异常与 lookup 异常一律原样传播。</p>
     */
    public static <T> T execute(String requestId, Lookup<T> lookup, Action<T> action) throws SQLException {
        validateKey(requestId);
        if (lookup == null) {
            throw new IllegalArgumentException("lookup must not be null");
        }
        if (action == null) {
            throw new IllegalArgumentException("action must not be null");
        }
        T existing = lookup.find(requestId);
        if (existing != null) {
            return existing;
        }
        try {
            return action.run(requestId);
        } catch (SQLException e) {
            if (DUPLICATE_ENTRY_SQL_STATE.equals(e.getSQLState()) && e.getErrorCode() == DUPLICATE_ENTRY_ERROR_CODE) {
                T winner = lookup.find(requestId);
                if (winner != null) {
                    return winner;
                }
            }
            throw e;
        }
    }

    private static void validateKey(String requestId) {
        if (requestId == null) {
            throw new IllegalArgumentException("requestId must not be null");
        }
        if (requestId.isBlank()) {
            throw new IllegalArgumentException("requestId must not be blank");
        }
        if (requestId.codePointCount(0, requestId.length()) > MAX_KEY_CODE_POINTS) {
            throw new IllegalArgumentException("requestId must not exceed " + MAX_KEY_CODE_POINTS + " code points");
        }
    }
}
