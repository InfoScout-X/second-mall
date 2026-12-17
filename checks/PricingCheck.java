import com.yufan.secondmall.trade.dto.OrderAmountDTO;
import com.yufan.secondmall.trade.manager.OrderAmountCalculator;

public class PricingCheck extends AmountChecks {
    static void price(String id, String item, String fee, int mode, String p, String f, String total) {
        check(id, () -> {
            var snapshot = order(item, fee, mode);
            require(p.equals(snapshot.itemPrice().toPlainString()));
            require(f.equals(snapshot.shippingFee().toPlainString()));
            require(total.equals(snapshot.payAmount().toPlainString()));
        });
    }
    public static void main(String[] args) {
        price("AC-003","200.00","12.00",1,"200.00","12.00","212.00");
        price("AC-012","100","12.00",2,"100.00","0.00","100.00");
        price("MEETUP_MAX","50000.00","999",2,"50000.00","0.00","50000.00");
        price("MIN","0.01","0",1,"0.01","0.00","0.01");
        price("MAX","49001.00","999.00",1,"49001.00","999.00","50000.00");
        price("SUM_FIRST","1.004","0.004",1,"1.00","0.00","1.01");
        price("HALF_UP","1.005","0",1,"1.01","0.00","1.01");
        business("AC-104","T3006", () -> order("50000","0.01",1));
        business("BEFORE_ROUND","T3006", () -> order("49999.999","0.002",1));
        invalid("NO_INPUT", () -> OrderAmountCalculator.calculate(null));
        invalid("NO_PRICE", () -> OrderAmountCalculator.calculate(new OrderAmountDTO(null,dec("1"),1)));
        invalid("NO_FEE", () -> OrderAmountCalculator.calculate(new OrderAmountDTO(dec("1"),null,2)));
        invalid("NO_MODE", () -> order("1","0",null));
        invalid("BAD_MODE", () -> order("1","0",3));
        invalid("LOW_ITEM", () -> order("0","1",1));
        invalid("HIGH_ITEM", () -> order("50000.01","0",1));
        invalid("LOW_FEE", () -> order("1","-0.01",1));
        invalid("HIGH_FEE", () -> order("1","999.01",1));
        finish("pricing");
    }
}
