package com.zhangrichard.where.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

public final class PasswordHasher {

    private PasswordHasher() {}

    public static String sha256HexUtf8(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(s.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    /** 64 位小写十六进制 SHA-256，常量时间比较 */
    public static boolean hexEqualsConstantTime(String a, String b) {
        if (a == null || b == null || a.length() != 64 || b.length() != 64) {
            return false;
        }
        try {
            byte[] ba = HexFormat.of().parseHex(a);
            byte[] bb = HexFormat.of().parseHex(b);
            return MessageDigest.isEqual(ba, bb);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
