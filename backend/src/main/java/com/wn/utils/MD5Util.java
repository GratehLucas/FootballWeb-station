package com.wn.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class MD5Util {

    private static final String SALT = "football_platform_salt";

    public static String encrypt(String password) {
        return encrypt(password, SALT);
    }

    public static String encrypt(String password, String salt) {
        try {
            String input = password + salt;
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5加密失败", e);
        }
    }

    public static boolean verify(String password, String encryptedPassword) {
        return encrypt(password).equals(encryptedPassword);
    }

    public static boolean verify(String password, String salt, String encryptedPassword) {
        return encrypt(password, salt).equals(encryptedPassword);
    }
}
