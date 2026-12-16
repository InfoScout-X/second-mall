import com.yufan.secondmall.common.validation.*;
import java.util.*;

public class ValidationCheck {
    static int assertions;
    static void check(boolean ok, String name) {
        if (!ok) throw new AssertionError(name);
        assertions++;
    }
    public static void main(String[] args) {
        check(MoneyValidator.validPrice("0.01"), "AC-101");
        check(MoneyValidator.validPrice("50000.00"), "AC-102");
        check(!MoneyValidator.validPrice("50000.01"), "AC-103");
        check(!MoneyValidator.validPrice("0.00"), "zero price");
        check(MoneyValidator.validShippingFee("0.00"), "zero shipping");
        check(MoneyValidator.validShippingFee("999.00"), "AC-104");
        check(!MoneyValidator.validShippingFee("999.01"), "shipping cap");
        for (var amount : new String[]{null,"","1","1.0","200.005","1e3","1e2.00","NaN","-0.01",
                "+1.00","1,00","1.00 "," 1.00","1.00\n","１.００","1x00",".50","999999999999.00"}) {
            check(!MoneyValidator.validPrice(amount), "invalid price " + amount);
            check(!MoneyValidator.validShippingFee(amount), "invalid shipping " + amount);
        }
        for (int i=3;i<=9;i++) check(MobileValidator.isValid("1"+i+"000000000"), "mobile prefix "+i);
        for (String value : new String[]{null,"","12300000000","1380000000","138000000000","1380000000x"," 13800000000"})
            check(!MobileValidator.isValid(value), "invalid mobile");
        check(ContactInfoValidator.isValidTitle("闲置相机"), "AC-106 min");
        check(ContactInfoValidator.isValidTitle("书".repeat(39)+"📚"), "AC-106 max");
        check(ContactInfoValidator.isValidTitle("微信读书阅读器"), "ordinary title");
        for (String value : new String[]{null,"","    ","三本书","书".repeat(41),"出售13800000000相机",
                "旧手机 微信号：seller123","旧手机 微 信 seller123","书架 WeChat:abc123","手表 vx：seller99"})
            check(!ContactInfoValidator.isValidTitle(value), "D-01-3 or title length");
        String host="cdn.example.com", url="https://"+host+"/items/book.png";
        check(ImageUrlValidator.isValid(List.of(url+"?tag=1"),host), "one signed URL");
        check(ImageUrlValidator.isValid(Collections.nCopies(9,url),host), "AC-105 max");
        check(!ImageUrlValidator.isValid(Collections.nCopies(10,url),host), "AC-105 overflow");
        check(!ImageUrlValidator.isValid(List.of(),host), "no images");
        check(!ImageUrlValidator.isValid(null,host), "missing images");
        check(!ImageUrlValidator.isValid(List.of(url),null), "missing configured host");
        check(ImageUrlValidator.isValid(List.of("https://IMG.EXAMPLE.ORG:443/x.png"),"img.example.org"),"configured host");
        for (String bad : new String[]{null,"","a b","/local","https://cdn.example.com","http://cdn.example.com/x",
                "https://cdn.example.com.example.org/x","https://cdn.example.com@other.example/x",
                "https://name@cdn.example.com/x","https://cdn.example.com:8020/x","https://example.org/x?cdn.example.com"})
            check(!ImageUrlValidator.isValid(Arrays.asList(url,bad),host),"invalid image");
        System.out.println("Passed "+assertions+" validator assertions");
    }
}
