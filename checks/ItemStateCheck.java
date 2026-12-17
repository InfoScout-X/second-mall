import com.yufan.secondmall.item.manager.ItemTransitions;

public class ItemStateCheck {
    static void expect(int from, String event, int to) {
        try {
            int got = ItemTransitions.next(from, event);
            if (to != 0 && got == to) return;
        } catch (IllegalArgumentException rejected) {
            if (to == 0) return;
        }
        String id = "ITEM_" + from + "_" + event;
        System.err.println("DUTY_CASE_FAILED " + id);
        throw new AssertionError(id);
    }

    public static void main(String[] args) {
        String[] events = {"AUDIT_PASS","AUDIT_REJECT","RESUBMIT","LOCK","PAY_SUCCESS","RELEASE",
            "OFF_SHELF","RE_LIST","REFUND_DONE","BAN",null,"","lock"," LOCK","BAN ","UNKNOWN"};
        int[][] targets = {
            {2,6,0,0,0,0,0,0,1,5},
            {0,0,0,3,0,2,5,0,2,5},
            {0,0,0,0,4,2,0,0,3,0},
            {0,0,0,0,4,0,0,0,2,0},
            {0,0,0,0,0,0,0,2,5,5},
            {0,0,1,0,0,0,0,0,6,5}
        };
        for (int i = 0; i < events.length; i++) {
            for (int state = 0; state <= 7; state++) {
                int expected = i < 10 && state >= 1 && state <= 6 ? targets[state-1][i] : 0;
                expect(state, events[i], expected);
            }
        }
        System.out.println("128 item state checks passed");
    }
}
