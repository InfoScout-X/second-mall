import com.yufan.secondmall.trade.bo.OrderAmountBO;
import static com.yufan.secondmall.trade.manager.RefundAmountCalculator.calculate;

public class RefundCheck extends AmountChecks {
    public static void main(String[] args) {
        check("REFUND_FREIGHT_ONCE", () -> require("212.00".equals(calculate(order("200","12",1)).toPlainString())));
        check("REFUND_MEETUP", () -> require("100.00".equals(calculate(order("100","12",2)).toPlainString())));
        check("REFUND_NO_RECALC", () -> require("1.01".equals(calculate(order("1.004","0.004",1)).toPlainString())));
        check("REFUND_PRESERVE_SCALE", () -> require("12.0".equals(calculate(new OrderAmountBO(dec("12"),dec("0"),dec("12.0"))).toPlainString())));
        invalid("NO_SNAPSHOT", () -> calculate(null));
        invalid("NO_PAY", () -> calculate(new OrderAmountBO(dec("1"),dec("0"),null)));
        finish("refund");
    }
}
