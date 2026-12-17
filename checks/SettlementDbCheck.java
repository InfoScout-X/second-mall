import com.yufan.secondmall.trade.manager.PaymentSettlement;
import java.sql.*;
import java.util.*;
import java.util.concurrent.*;

public class SettlementDbCheck {
    private static final String URL = "jdbc:mysql://127.0.0.1:3306/second_mall?allowPublicKeyRetrieval=true&useSSL=false";
    static Connection open() throws SQLException {
        return DriverManager.getConnection(URL,"ci",System.getenv("CI_DB_PASSWORD"));
    }
    static void require(boolean ok,String id) {
        if (!ok) {
            System.err.println("DUTY_CASE_FAILED " + id);
            throw new AssertionError(id);
        }
    }
    static void exec(Connection c,String sql) throws SQLException {
        try (Statement st=c.createStatement()) { st.execute(sql); }
    }
    static void fixture(Connection c,int k) throws Exception {
        exec(c,"INSERT INTO item(id,item_no,seller_id,category_id,title,price,shipping_fee,trade_mode,condition_level,status,lock_order_no,request_id) VALUES("+k+",'IT"+k+"',100,1,'book',12.30,0.50,1,1,3,'SO"+k+"','item"+k+"')");
        exec(c,"INSERT INTO trade_order(order_no,item_id,item_no,item_title,buyer_id,seller_id,item_price,shipping_fee,pay_amount,trade_mode,request_id,pay_deadline) VALUES('SO"+k+"',"+k+",'IT"+k+"','book',101,100,12.30,0.50,12.80,1,'req"+k+"',DATE_ADD(NOW(),INTERVAL 15 MINUTE))");
        exec(c,"INSERT INTO payment(payment_no,order_no,amount) VALUES('PY"+k+"','SO"+k+"',12.80)");
    }
    static void count(Connection c,String from,int expected,String id)throws Exception {
        try(Statement st=c.createStatement();ResultSet rs=st.executeQuery("SELECT COUNT(*) FROM "+from)){
            require(rs.next() && rs.getInt(1)==expected,id);
        }
    }
    static void state(Connection c,int k,boolean paid) throws Exception {
        String no="'SO"+k+"'";
        count(c,"trade_order WHERE order_no="+no+" AND "+(paid?"status=1 AND version=1 AND paid_time IS NOT NULL":"status=0 AND version=0 AND paid_time IS NULL"),1,"ORDER");
        count(c,"payment WHERE order_no="+no+" AND "+(paid?"status=1 AND third_trade_no='TX"+k+"' AND paid_time IS NOT NULL":"status=0 AND third_trade_no IS NULL AND paid_time IS NULL"),1,"PAYMENT");
        count(c,"item WHERE id="+k+" AND "+(paid?"status=4 AND version=1 AND sold_time IS NOT NULL":"status=3 AND version=0 AND sold_time IS NULL"),1,"ITEM");
        count(c,"audit_log WHERE biz_no="+no,paid?1:0,"AUDIT_ONCE");
        if(paid)count(c,"audit_log WHERE biz_no="+no+" AND action='PAY' AND biz_type=2 AND before_status=0 AND after_status=1 AND operator_type=3",1,"AUDIT_EVENT");
    }
    static boolean apply(Connection c,int k)throws SQLException {
        return PaymentSettlement.settle(c,"SO"+k,"PY"+k,"TX"+k,"12.80");
    }
    static void rejects(Connection c,int k,String payment,String tx,String amount,String id)throws Exception {
        try { PaymentSettlement.settle(c,"SO"+k,payment,tx,amount); }
        catch (SQLException | RuntimeException expected) {
            require(c.getAutoCommit(),id+"_CONNECTION");return;
        }
        require(false,id);
    }
    static void race(int k)throws Exception {
        int threads=10;
        var pool=Executors.newFixedThreadPool(threads);
        var start=new CyclicBarrier(threads);
        List<Future<Boolean>> results=new ArrayList<>();
        try{
            for(int i=0;i<threads;i++)results.add(pool.submit(()->{
                try(Connection c=open()){
                    start.await(20,TimeUnit.SECONDS);
                    boolean won=apply(c,k);
                    require(c.getAutoCommit(),"AUTOCOMMIT");
                    return won;
                }
            }));
            int wins=0;
            for(var result:results)if(result.get(45,TimeUnit.SECONDS))wins++;
            require(wins==1,"ONE_COMMIT");
        } finally {pool.shutdownNow();}
    }
    public static void main(String[] args)throws Exception {
        if(args.length==1 && args[0].equals("offline")){
            Connection outer=(Connection)java.lang.reflect.Proxy.newProxyInstance(
                SettlementDbCheck.class.getClassLoader(),new Class[]{Connection.class},(p,m,a)->{
                    if(m.getName().equals("getAutoCommit"))return false;
                    throw new AssertionError("caller transaction touched: "+m.getName());
                });
            try {apply(outer,1);}
            catch(IllegalArgumentException|IllegalStateException|SQLException expected){return;}
            require(false,"OUTER_TX");
        }
        require(args.length==1 && args[0].equals("mysql") && System.getenv("CI_DB_PASSWORD")!=null,"REQUIRE_CI");
        try(Connection c=open()){
            fixture(c,1);
            fixture(c,2);
            rejects(c,1,"PY1","TX1","12.79","WRONG_AMOUNT");
            rejects(c,1,"PY2","TX1","12.80","OTHER_ORDER");
            // The database collation ignores case. Callback identifiers must still match exactly.
            rejects(c,1,"py1","TX1","12.80","PAYMENT_NUMBER_CASE");
            state(c,1,false);
            exec(c,"ALTER TABLE audit_log ADD CONSTRAINT ci_force_rollback CHECK (action <> 'PAY')");
            try {
                apply(c,1);
                require(false,"MISSING_AUDIT_WRITE");
            } catch (SQLException | RuntimeException failure) {
                // Only our named constraint proves the transaction reached the audit insert.
                Throwable cause=failure;
                while(cause!=null && !(cause instanceof SQLException)) cause=cause.getCause();
                if(!(cause instanceof SQLException sql) || sql.getErrorCode()!=3819 ||
                        !String.valueOf(sql.getMessage()).contains("ci_force_rollback")) throw failure;
                require(c.getAutoCommit(),"FORCED_FAILURE_CONNECTION");
            }
            finally {exec(c,"ALTER TABLE audit_log DROP CHECK ci_force_rollback");}
            state(c,1,false);
            require(apply(c,1),"RETRY_AFTER_ROLLBACK");
            require(!apply(c,1),"REPLAY");
            rejects(c,1,"py1","TX1","12.80","REPLAY_NUMBER_CASE");
            rejects(c,1,"PY1","TX1","12.81","REPLAY_AMOUNT");
            rejects(c,1,"PY1","DIFFERENT","12.80","REPLAY_KEY");
            rejects(c,2,"PY2","TX1","12.80","TX_UNIQUE");
            state(c,1,true);
            state(c,2,false);
            exec(c,"UPDATE item SET lock_order_no='OTHER' WHERE id=2");
            rejects(c,2,"PY2","TX2","12.80","OTHER_LOCK");
            state(c,2,false);
            System.out.println("Rollback, retry, replay and conflict checks passed");
            for(int k=3;k<=12;k++){fixture(c,k);race(k);state(c,k,true);}
            System.out.println("10 races x 10 independent MySQL connections: one commit per order");
        }
    }
}
