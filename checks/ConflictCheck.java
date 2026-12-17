import com.yufan.secondmall.common.exception.*;
import java.util.function.Supplier;

public class ConflictCheck {
    static void check(Supplier<StateTransitionException> factory,String code,String message) {
        StateTransitionException ex=factory.get();
        BizException business=ex;
        if (ex==factory.get() || !code.equals(business.code()) || !message.equals(ex.getMessage()) || ex.httpStatus()!=409)
            throw new AssertionError(code);
    }
    public static void main(String[] args) {
        check(StateTransitionException::item,"I2002","商品当前状态不支持该操作");
        check(StateTransitionException::rejectedItem,"I2005","商品未通过审核，请修改后重新提交");
        check(StateTransitionException::order,"T3004","订单状态已变化，请刷新后重试");
        System.out.println("conflict passed");
    }
}
