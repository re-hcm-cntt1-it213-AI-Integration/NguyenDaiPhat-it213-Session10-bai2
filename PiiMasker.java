package com.rikkeipay.util;

public class PiiMasker {

    /**
     * Masking ten nguoi dung hoac thong tin chu tai khoan nhay cam.
     * Ví dụ: "Nguyen Van A" -> "N*********A"
     */
    public static String maskName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "***";
        }
        name = name.trim();
        if (name.length() <= 2) {
            return name.substring(0, 1) + "*";
        }
        return name.charAt(0) + "*".repeat(name.length() - 2) + name.charAt(name.length() - 1);
    }

    /**
     * Masking so tai khoan ngan hang.
     * Ví dụ: "190345678912" -> "19******912"
     */
    public static String maskAccount(String account) {
        if (account == null || account.trim().isEmpty()) {
            return "******";
        }
        account = account.trim();
        int len = account.length();
        if (len <= 4) {
            return "*".repeat(len);
        }
        return account.substring(0, 2) + "*".repeat(len - 5) + account.substring(len - 3);
    }
}