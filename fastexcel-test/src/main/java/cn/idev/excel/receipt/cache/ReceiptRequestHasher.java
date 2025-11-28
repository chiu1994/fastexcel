package cn.idev.excel.receipt.cache;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONWriter;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Map;

public final class ReceiptRequestHasher {

    private static final char[] HEX_ARRAY = "0123456789abcdef".toCharArray();

    private ReceiptRequestHasher() {
    }

    public static String hash(Map<String, ?> payload) {
        if (payload == null) {
            throw new IllegalArgumentException("payload must not be null");
        }
        return hash((Object) payload);
    }

    public static String hash(Object payload) {
        if (payload == null) {
            throw new IllegalArgumentException("payload must not be null");
        }
        String canonicalJson = JSON.toJSONString(payload, JSONWriter.Feature.MapSortField);
        return digest(canonicalJson);
    }

    public static String hashFromJson(String rawJson) {
        if (rawJson == null || rawJson.trim().isEmpty()) {
            throw new IllegalArgumentException("rawJson must not be empty");
        }
        Object parsed = JSON.parse(rawJson);
        return hash(parsed);
    }

    private static String digest(String canonicalJson) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encoded = digest.digest(canonicalJson.getBytes(StandardCharsets.UTF_8));
            return toHex(encoded);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm is not available", e);
        }
    }

    private static String toHex(byte[] bytes) {
        char[] chars = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            int value = bytes[i] & 0xFF;
            chars[i * 2] = HEX_ARRAY[value >>> 4];
            chars[i * 2 + 1] = HEX_ARRAY[value & 0x0F];
        }
        return new String(chars);
    }
}
