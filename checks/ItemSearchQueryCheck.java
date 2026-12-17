import com.yufan.secondmall.item.query.*;
import java.util.*;
import java.math.BigDecimal;

public class ItemSearchQueryCheck {
    private static int count;
    private static void equal(Object want, Object got) {
        if (!Objects.equals(want, got)) throw new AssertionError("case " + (count + 1));
        count++;
    }
    private static void bad(Runnable call) {
        try { call.run(); }
        catch (IllegalArgumentException ex) {
            String message = ex.getMessage();
            if (message == null || !message.startsWith("A0400")
                    || !message.matches(".*[\\p{IsHan}].*")) throw new AssertionError(ex);
            count++;
            return;
        }
        throw new AssertionError("expected A0400 at " + (count + 1));
    }
    public static void main(String[] args) {
        var q = ItemSearchQuery.parse(null, "", null, null, null, null, null, null, null);
        equal(null, q.categoryId());
        equal(null, q.escapedKeyword());
        equal(1, q.page().pageNo());
        equal(10, q.page().pageSize());
        equal("create_time_desc", q.filters().sort());
        q = ItemSearchQuery.parse(7L, "%_\\", "0.00", "99.00", List.of(4,2), 2, "price_desc", 200, 50);
        equal(7L, q.categoryId());
        equal("\\%\\_\\\\", q.escapedKeyword());
        equal(List.of(4,2), q.filters().conditionLevel());
        equal(2, q.filters().tradeMode());
        equal("price_desc", q.filters().sort());
        equal(new BigDecimal("99.00"), q.filters().prices().maxPrice());
        equal(200, q.page().pageNo());
        equal(50, q.page().pageSize());
        for (long id : new long[]{0,-1}) bad(() -> ItemSearchQuery.parse(id,null,null,null,null,null,null,null,null));
        bad(() -> ItemSearchQuery.parse(null,"书".repeat(51),null,null,null,null,null,null,null));
        bad(() -> ItemSearchQuery.parse(null,null,null,null,null,null,null,1001,10));
        bad(() -> ItemSearchQuery.parse(null,null,null,null,null,null,null,0,10));
        bad(() -> ItemSearchQuery.parse(null,null,"5.00","4.00",null,null,null,null,null));
        bad(() -> ItemSearchQuery.parse(null,null,null,null,List.of(6),null,null,null,null));
        System.out.println("ItemSearchQueryCheck passed " + count + " cases");
    }
}
