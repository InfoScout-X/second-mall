import com.yufan.secondmall.item.validation.ListingInput;
import java.util.Objects;

public class ListingCheck {
    private static int count;

    private static void equal(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) throw new AssertionError("case " + (count + 1));
        count++;
    }

    private static void invalid(Runnable action, String hint) {
        try {
            action.run();
        } catch (IllegalArgumentException e) {
            if (e.getMessage() == null || !e.getMessage().startsWith("A0400")
                    || !e.getMessage().contains(hint)) throw new AssertionError(e);
            count++;
            return;
        }
        throw new AssertionError("expected A0400 in case " + (count + 1));
    }

    public static void main(String[] args) {
        String text = "书📚".repeat(1000);
        equal(null, ListingInput.description(null));
        equal("", ListingInput.description(""));
        equal(text, ListingInput.description(text));
        invalid(() -> ListingInput.description(text + "字"), "");

        equal(new ListingInput.Page(1, 10), ListingInput.page(null, null));
        equal(1, ListingInput.page(null, 1).pageNo());
        equal(10, ListingInput.page(1000, null).pageSize());
        equal(new ListingInput.Page(200, 50), ListingInput.page(200, 50));
        equal(new ListingInput.Page(10000, 1), ListingInput.page(10000, 1));
        invalid(() -> ListingInput.page(0, 10), "");
        invalid(() -> ListingInput.page(-1, 1), "");
        invalid(() -> ListingInput.page(1, 0), "");
        invalid(() -> ListingInput.page(1, -1), "");
        invalid(() -> ListingInput.page(1, 51), "");
        invalid(() -> ListingInput.page(1001, 10), "缩小范围");
        invalid(() -> ListingInput.page(Integer.MAX_VALUE, 2), "缩小范围");

        equal(null, ListingInput.escapeKeyword(null));
        equal(null, ListingInput.escapeKeyword(""));
        equal(" 手机' ", ListingInput.escapeKeyword(" 手机' "));
        equal("\\%", ListingInput.escapeKeyword("%"));
        equal("\\_\\\\\\%中文", ListingInput.escapeKeyword("_\\%中文"));
        equal("\\%".repeat(50), ListingInput.escapeKeyword("%".repeat(50)));
        equal("📚".repeat(50), ListingInput.escapeKeyword("📚".repeat(50)));
        invalid(() -> ListingInput.escapeKeyword("📚".repeat(51)), "");
        System.out.println("ListingCheck passed " + count + " cases");
    }
}
