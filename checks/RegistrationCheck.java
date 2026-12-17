import com.yufan.secondmall.user.validation.RegistrationInput;

public class RegistrationCheck {
    static final String MOBILE = "13800000123";
    static void invalid(String input, Runnable action) {
        try { action.run(); throw new AssertionError("expected A0400"); }
        catch (IllegalArgumentException ex) {
            String m = ex.getMessage();
            if (m == null || !m.startsWith("A0400") || !m.matches(".*[一-鿿].*")
                    || (input != null && input.length() >= 5 && m.contains(input))) throw new AssertionError("unsafe message");
        }
    }
    public static void main(String[] args) {
        RegistrationInput.validateCode("000123");
        for (String s : new String[]{null,"","12345","1234567","１２３４５６","000000\n"," 000000","12345x"})
            invalid(s, () -> RegistrationInput.validateCode(s));
        for (String s : new String[]{"A1!23456","z"+"2".repeat(19),"A1"+"😀".repeat(18)})
            RegistrationInput.validatePassword(s);
        for (String s : new String[]{null,"A123456","11111111","abcdefgh","z"+"2".repeat(20),"a"+"３".repeat(8)})
            invalid(s, () -> RegistrationInput.validatePassword(s));
        if (!"用户0123".equals(RegistrationInput.nickname(null,MOBILE))) throw new AssertionError();
        for (String s : new String[]{"用户","😀".repeat(16)," A "})
            if (!s.equals(RegistrationInput.nickname(s,MOBILE))) throw new AssertionError();
        for (String s : new String[]{"","😀","字".repeat(17)})
            invalid(s, () -> RegistrationInput.nickname(s,MOBILE));
        System.out.println("registration passed");
    }
}
