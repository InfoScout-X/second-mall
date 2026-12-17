import com.yufan.secondmall.trade.bo.OrderAmountBO;
import static com.yufan.secondmall.trade.manager.PaymentAmountVerifier.verify;

public class PaymentCheck extends AmountChecks {
    public static void main(String[] args) {
        var normal = order("200","12",1);
        check("AC-005", () -> verify(normal, "212.00"));
        check("MEETUP", () -> verify(order("100","12",2), "100.00"));
        check("SCALE", () -> verify(new OrderAmountBO(dec("200"),dec("12"),dec("212.0")), "212.00"));
        check("SNAPSHOT", () -> verify(order("1.004","0.004",1), "1.01"));
        business("AC-204","P4004", () -> verify(normal,"210.00"));
        business("OVERPAID","P4004", () -> verify(normal,"212.01"));
        invalid("NO_SNAPSHOT", () -> verify(null,"1.00"));
        invalid("NO_PAY", () -> verify(new OrderAmountBO(dec("1"),dec("0"),null),"1.00"));
        invalid("NO_AMOUNT", () -> verify(normal,null));
        String[] bad = {"", " 212.00", "212.00 ", "+212.00", "-212.00", "212", "212.0", "212.000", "2.12E2", "２１２.００", "212.00\n", ".00", "NaN"};
        int i = 0;
        for (String value : bad) invalid("FORMAT_" + ++i, () -> verify(normal,value));
        finish("payment");
    }
}
