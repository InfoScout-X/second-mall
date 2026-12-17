import com.yufan.secondmall.item.query.*;
import java.util.*;
import java.math.BigDecimal;

public class ItemFiltersCheck {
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
        var empty = ItemFilters.parse(null, null, null, null, null);
        equal("create_time_desc", empty.sort());
        equal(List.of(), empty.conditionLevel());
        equal(null, empty.tradeMode());
        var list = new ArrayList<>(List.of(1, 4, 1));
        var filters = ItemFilters.parse("0.00", "10.00", list, 1, "price_asc");
        list.clear();
        equal(List.of(1,4,1), filters.conditionLevel());
        equal(new BigDecimal("10.00"), filters.prices().maxPrice());
        equal(1, filters.tradeMode());
        equal("price_desc", ItemFilters.parse(null, null, List.of(2,3), 2, "price_desc").sort());
        try { filters.conditionLevel().add(3); throw new AssertionError("mutable list"); }
        catch (UnsupportedOperationException ok) { count++; }
        bad(() -> ItemFilters.parse("3.00", "1.00", null, null, null));
        bad(() -> new ItemFilters(null, null, null, null));
        for (int n : new int[]{-1,0,5}) bad(() -> new ItemFilters(empty.prices(), List.of(n), 1, null));
        bad(() -> ItemFilters.parse(null, null, Arrays.asList(2,null), 1, null));
        for (int n : new int[]{0,3}) bad(() -> new ItemFilters(empty.prices(), null, n, null));
        for (String s : List.of("", "PRICE_ASC", "price_desc ", "other"))
            bad(() -> new ItemFilters(empty.prices(), null, null, s));
        System.out.println("ItemFiltersCheck passed " + count + " cases");
    }
}
