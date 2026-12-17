import com.yufan.secondmall.item.query.*;
import java.util.*;
import java.math.BigDecimal;

public class PriceRangeCheck {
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
        equal(null, PriceRange.parse(null, null).minPrice());
        equal(null, PriceRange.parse("0.00", null).maxPrice());
        equal(new BigDecimal("50000.00"), PriceRange.parse(null, "50000.00").maxPrice());
        equal(new BigDecimal("0.00"), PriceRange.parse("0.00", "0.00").minPrice());
        for (String value : new String[]{"", "0", " 1.00", "1.00 ", "+1.00", "-0.01", "1.0", "1.000",
                "1e2", "NaN", "１２.００", "50000.01", "1.00\n", ".00"}) {
            bad(() -> PriceRange.parse(value, null));
            bad(() -> PriceRange.parse(null, value));
        }
        bad(() -> PriceRange.parse("3.01", "3.00"));
        bad(() -> new PriceRange(new BigDecimal("-1.00"), null));
        bad(() -> new PriceRange(null, new BigDecimal("0.000")));
        bad(() -> new PriceRange(new BigDecimal("3.01"), new BigDecimal("3.00")));
        System.out.println("PriceRangeCheck passed " + count + " cases");
    }
}
