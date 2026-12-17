import com.yufan.secondmall.trade.manager.OrderTransitions;
import com.yufan.secondmall.common.exception.BizException;
import java.util.Map;

public class TransitionCheck {
    static int count;
    static void verify(int state, String event, int before, Integer expected) {
        String id = "TRANS_" + (state+1) + "_" + event + "_" + (before+1);
        count++;
        try {
            int actual = OrderTransitions.next(state, event, before);
            if (expected != null && expected == actual) return;
        } catch (BizException e) {
            String code = state==5 && "REFUND_REJECT".equals(event) ? "P4005" : "T3004";
            if (expected == null && code.equals(e.code())) return;
        }
        System.err.println("DUTY_CASE_FAILED " + id);
        throw new AssertionError(id);
    }
    public static void main(String[] args) {
        Map<String,String> rows=Map.of("PAY_SUCCESS","11-----","TIMEOUT","41-----",
            "CANCEL_BUYER","4------","CANCEL_SELLER","4------","DELIVER","-2-----",
            "APPLY_REFUND","-55----","CONFIRM","--3----","REFUND_SUCCESS","-----66");
        for(int s=-1;s<=7;s++) {
            for(var entry:rows.entrySet()){
                char to=s<0||s>6?'-':entry.getValue().charAt(s);
                for(int old:new int[]{-1,2}) verify(s,entry.getKey(),old,to=='-'?null:Integer.valueOf(to-'0'));
            }
            for(int old=-1;old<=6;old++)verify(s,"REFUND_REJECT",old,s==5&&(old==1||old==2)?Integer.valueOf(old):null);
            for(String invalid:new String[]{null,"","pay_success","UNKNOWN"})verify(s,invalid,-1,null);
        }
        System.out.println("Transition cases passed: "+count);
    }
}
