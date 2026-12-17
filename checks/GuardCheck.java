import com.yufan.secondmall.common.idempotency.IdempotentGuard;
import java.sql.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class GuardCheck {
    static void require(boolean condition, String name) {
        if (!condition) {
            System.err.println("DUTY_CASE_FAILED " + name);
            throw new AssertionError(name);
        }
    }

    static void offline() throws SQLException {
        String key = "单".repeat(63) + "🚲";
        String hit = IdempotentGuard.execute(key, id -> id, id -> {throw new AssertionError("hit action");});
        require(key.equals(hit), "HIT");
        int value = IdempotentGuard.execute(" new ", id -> null, id -> id.equals(" new ") ? 42 : -1);
        require(value == 42, "MISS");
        for (String bad : new String[]{null, "", "  ", key + "a"}) {
            try {
                IdempotentGuard.execute(bad, id -> {throw new AssertionError("read");}, id -> "bad");
                throw new AssertionError("bad key");
            } catch (IllegalArgumentException ok) {}
        }
        try {
            IdempotentGuard.execute("key", null, id -> "bad");
            throw new AssertionError("null lookup");
        } catch (IllegalArgumentException ok) {}
        try {
            IdempotentGuard.execute("key", id -> "hit", null);
            throw new AssertionError("null action");
        } catch (IllegalArgumentException ok) {}
        SQLException duplicate = new SQLException("race", "23000", 1062);
        AtomicInteger reads = new AtomicInteger(), writes = new AtomicInteger();
        String winner = IdempotentGuard.execute("k", id -> reads.incrementAndGet()==1 ? null : "first",
            id -> {writes.incrementAndGet(); throw duplicate;});
        require("first".equals(winner) && reads.get()==2 && writes.get()==1, "REPLAY");
        for (SQLException problem : new SQLException[]{duplicate, new SQLException("fk","23000",1452),
                new SQLException("io","08000",1062), new SQLException("lost")}) {
            reads.set(0);
            try {
                IdempotentGuard.execute("k", id -> {reads.incrementAndGet(); return null;}, id -> {throw problem;});
                throw new AssertionError("swallowed");
            } catch (SQLException e) {
                require(e==problem && reads.get()==(problem==duplicate ? 2 : 1), "PROPAGATE");
            }
        }
        try {
            IdempotentGuard.execute("k", id -> {throw duplicate;}, id -> "bad");
            throw new AssertionError("lookup error");
        } catch (SQLException e) { require(e==duplicate, "LOOKUP"); }
        System.out.println("Request key, hit, miss, replay and SQL errors passed");
    }

    static Connection open() throws SQLException {
        return DriverManager.getConnection("jdbc:mysql://127.0.0.1:3306/second_mall?allowPublicKeyRetrieval=true&useSSL=false",
            "ci", System.getenv("CI_DB_PASSWORD"));
    }

    static String race(CountDownLatch ready, String proposed) throws SQLException {
        try (Connection c = open()) {
            return IdempotentGuard.execute("same", key -> {
                try (PreparedStatement q = c.prepareStatement("SELECT result FROM guard_ci WHERE request_id=?")) {
                    q.setString(1,key);
                    try (ResultSet r=q.executeQuery()) { return r.next()?r.getString(1):null; }
                }
            }, key -> {
                ready.countDown();
                try {require(ready.await(10, TimeUnit.SECONDS), "CONCURRENT");}
                catch (InterruptedException e) {Thread.currentThread().interrupt(); throw new SQLException(e);}
                try (PreparedStatement q=c.prepareStatement("INSERT INTO guard_ci VALUES (?,?)")) {
                    q.setString(1,key);
                    q.setString(2,proposed);
                    q.executeUpdate();
                }
                return proposed;
            });
        }
    }

    public static void main(String[] args) throws Exception {
        offline();
        if (args.length==0) return;
        try (Connection c=open(); Statement s=c.createStatement()) {
            s.execute("CREATE TABLE guard_ci(request_id varchar(64) PRIMARY KEY, result varchar(32) NOT NULL) ENGINE=InnoDB");
            CountDownLatch ready = new CountDownLatch(2);
            ExecutorService pool=Executors.newFixedThreadPool(2);
            try {
                Future<String> a=pool.submit(() -> race(ready,"one"));
                Future<String> b=pool.submit(() -> race(ready,"two"));
                String x=a.get(20,TimeUnit.SECONDS), y=b.get(20,TimeUnit.SECONDS);
                try (ResultSet r=s.executeQuery("SELECT result FROM guard_ci WHERE request_id='same'")) {
                    require(r.next() && r.getString(1).equals(x) && x.equals(y) && !r.next(),"COMMITTED_WINNER");
                }
            } finally {pool.shutdownNow();}
            System.out.println("Two MySQL connections returned one committed winner");
        }
    }
}
