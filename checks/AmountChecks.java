import com.yufan.secondmall.common.exception.BizException;
import com.yufan.secondmall.trade.bo.OrderAmountBO;
import com.yufan.secondmall.trade.dto.OrderAmountDTO;
import com.yufan.secondmall.trade.manager.OrderAmountCalculator;
import java.math.BigDecimal;

abstract class AmountChecks {
    static int checked, failed;
    static BigDecimal dec(String value) { return new BigDecimal(value); }
    static OrderAmountBO order(String price, String fee, Integer mode) {
        return OrderAmountCalculator.calculate(new OrderAmountDTO(dec(price), dec(fee), mode));
    }
    static void check(String id, Runnable assertion) {
        checked++;
        try { assertion.run(); }
        catch (AssertionError | RuntimeException e) {
            failed++;
            System.err.println("DUTY_CASE_FAILED " + id);
        }
    }
    static void require(boolean condition) { if (!condition) throw new AssertionError(); }
    static void invalid(String id, Runnable operation) {
        check(id, () -> {
            try { operation.run(); }
            catch (IllegalArgumentException ok) { return; }
            throw new AssertionError();
        });
    }
    static void business(String id, String code, Runnable operation) {
        check(id, () -> {
            try { operation.run(); }
            catch (BizException ex) {
                require(code.equals(ex.code()));
                require(ex.getMessage() != null && ex.getMessage().codePoints().anyMatch(c -> Character.UnicodeScript.of(c) == Character.UnicodeScript.HAN));
                return;
            }
            throw new AssertionError();
        });
    }
    static void finish(String name) {
        System.out.println(name + " passed " + (checked - failed) + "/" + checked);
        if (failed > 0 || checked == 0) throw new AssertionError(name);
    }
}
