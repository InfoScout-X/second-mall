package com.yufan.secondmall.item.validation;

/**
 * Pure input-validation helpers for item listings.
 *
 * <p>All methods are stateless and depend only on the JDK standard library;
 * they perform no HTTP, SQL, or database access. Every constraint violation is
 * reported as an {@link IllegalArgumentException} whose message starts with
 * {@code A0400}.
 */
public final class ListingInput {

    private static final int MAX_DESCRIPTION_CODE_POINTS = 2000;
    private static final int DEFAULT_PAGE_NO = 1;
    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 50;
    private static final long MAX_PAGE_PRODUCT = 10000L;
    private static final int MAX_KEYWORD_CODE_POINTS = 50;

    private ListingInput() {
    }

    /**
     * Returns the optional description unchanged, or {@code null} when absent.
     *
     * @param value description text, may be {@code null} or empty
     * @return the same text, or {@code null}
     * @throws IllegalArgumentException if the text exceeds 2000 Unicode code points
     */
    public static String description(String value) {
        if (value != null && value.codePointCount(0, value.length()) > MAX_DESCRIPTION_CODE_POINTS) {
            throw new IllegalArgumentException("A0400 description exceeds 2000 code points");
        }
        return value;
    }

    /** Normalized pagination parameters. */
    public record Page(int pageNo, int pageSize) {
    }

    /**
     * Normalizes pagination inputs, applying defaults for {@code null} values.
     *
     * @param pageNo   page number, {@code null} means 1, must be at least 1
     * @param pageSize page size, {@code null} means 10, must be between 1 and 50
     * @return the normalized page
     * @throws IllegalArgumentException if a bound is violated or the product
     *         of page number and page size exceeds 10000
     */
    public static Page page(Integer pageNo, Integer pageSize) {
        int no = pageNo == null ? DEFAULT_PAGE_NO : pageNo;
        int size = pageSize == null ? DEFAULT_PAGE_SIZE : pageSize;
        if (no < 1) {
            throw new IllegalArgumentException("A0400 pageNo must be at least 1");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException("A0400 pageSize must be between 1 and 50");
        }
        if ((long) no * (long) size > MAX_PAGE_PRODUCT) {
            throw new IllegalArgumentException("A0400 page too deep, please narrow the range (缩小范围)");
        }
        return new Page(no, size);
    }

    /**
     * Escapes a search keyword for literal use in a MySQL LIKE parameter.
     *
     * <p>Only backslash, percent, and underscore receive one leading
     * backslash; all other characters, including whitespace, are preserved.
     * No SQL is assembled and no wildcards are added.
     *
     * @param keyword raw keyword, may be {@code null} or empty
     * @return the escaped keyword, or {@code null} for {@code null}/empty input
     * @throws IllegalArgumentException if the original text exceeds 50 Unicode code points
     */
    public static String escapeKeyword(String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            return null;
        }
        if (keyword.codePointCount(0, keyword.length()) > MAX_KEYWORD_CODE_POINTS) {
            throw new IllegalArgumentException("A0400 keyword exceeds 50 code points");
        }
        StringBuilder out = new StringBuilder(keyword.length() + 8);
        keyword.codePoints().forEach(cp -> {
            if (cp == '\\' || cp == '%' || cp == '_') {
                out.append('\\');
            }
            out.appendCodePoint(cp);
        });
        return out.toString();
    }
}
