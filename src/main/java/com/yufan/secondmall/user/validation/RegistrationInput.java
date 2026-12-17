package com.yufan.secondmall.user.validation;

/**
 * Stateless validation helpers for user registration inputs.
 *
 * <p>These methods only check format and never call SMS, HTTP, or persistence
 * services. They never store or echo plain-text verification codes or
 * passwords. Every constraint violation is reported as an
 * {@link IllegalArgumentException} whose message starts with {@code A0400}
 * and carries a Chinese hint without echoing the rejected input.
 */
public final class RegistrationInput {

    private static final int CODE_LENGTH = 6;
    private static final int PASSWORD_MIN_CODE_POINTS = 8;
    private static final int PASSWORD_MAX_CODE_POINTS = 20;
    private static final int NICKNAME_MIN_CODE_POINTS = 2;
    private static final int NICKNAME_MAX_CODE_POINTS = 16;
    private static final String DEFAULT_NICKNAME_PREFIX = "用户";

    private RegistrationInput() {
    }

    /**
     * Validates the six-digit SMS verification code.
     *
     * <p>Only exactly six ASCII digits are accepted; leading zeros are kept and
     * the input is never trimmed or normalized.
     *
     * @param code raw verification code, must not be {@code null}
     * @throws IllegalArgumentException if missing or not exactly six ASCII digits
     */
    public static void validateCode(String code) {
        if (code == null || code.isEmpty()) {
            throw new IllegalArgumentException("A0400 验证码不能为空");
        }
        if (code.length() != CODE_LENGTH) {
            throw new IllegalArgumentException("A0400 验证码必须为 6 位数字");
        }
        for (int i = 0; i < code.length(); i++) {
            char c = code.charAt(i);
            if (c < '0' || c > '9') {
                throw new IllegalArgumentException("A0400 验证码必须为 6 位数字");
            }
        }
    }

    /**
     * Validates the account password.
     *
     * <p>The length is measured in Unicode code points and must be between 8
     * and 20 inclusive. At least one ASCII letter and one ASCII digit are
     * required; extra symbols are allowed and the input is never trimmed.
     *
     * @param password raw password, must not be {@code null}
     * @throws IllegalArgumentException if missing, out of range, or lacking an
     *         ASCII letter or an ASCII digit
     */
    public static void validatePassword(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("A0400 密码不能为空");
        }
        int codePoints = password.codePointCount(0, password.length());
        if (codePoints < PASSWORD_MIN_CODE_POINTS || codePoints > PASSWORD_MAX_CODE_POINTS) {
            throw new IllegalArgumentException("A0400 密码长度需为 8 至 20 位");
        }
        boolean hasLetter = false;
        boolean hasDigit = false;
        for (int i = 0; i < password.length(); ) {
            int cp = password.codePointAt(i);
            if ((cp >= 'a' && cp <= 'z') || (cp >= 'A' && cp <= 'Z')) {
                hasLetter = true;
            } else if (cp >= '0' && cp <= '9') {
                hasDigit = true;
            }
            i += Character.charCount(cp);
        }
        if (!hasLetter || !hasDigit) {
            throw new IllegalArgumentException("A0400 密码必须同时包含字母和数字");
        }
    }

    /**
     * Returns the nickname unchanged after validating it, or builds the default
     * nickname from the verified mobile number when the nickname is absent.
     *
     * <p>A non-{@code null} nickname must be between 2 and 16 Unicode code
     * points. Only a {@code null} nickname falls back to
     * {@code "用户"} followed by the last four digits of {@code mobile}, whose
     * validity is guaranteed by the caller.
     *
     * @param nickname nickname text, may be {@code null}
     * @param mobile   verified 11-digit mobile number used only for the default
     * @return the original nickname, or the default nickname
     * @throws IllegalArgumentException if a non-{@code null} nickname is out of range
     */
    public static String nickname(String nickname, String mobile) {
        if (nickname == null) {
            return DEFAULT_NICKNAME_PREFIX + mobile.substring(mobile.length() - 4);
        }
        int codePoints = nickname.codePointCount(0, nickname.length());
        if (codePoints < NICKNAME_MIN_CODE_POINTS || codePoints > NICKNAME_MAX_CODE_POINTS) {
            throw new IllegalArgumentException("A0400 昵称长度需为 2 至 16 个字符");
        }
        return nickname;
    }
}
