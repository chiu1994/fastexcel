package cn.idev.excel.test.core.receipt;

import cn.idev.excel.receipt.cache.ReceiptRequestHasher;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReceiptRequestHasherTest {

    @Test
    void hashesAreStableRegardlessOfKeyOrder() {
        Map<String, Object> first = new LinkedHashMap<>();
        first.put("z", 10);
        first.put("a", 1);

        Map<String, Object> second = new LinkedHashMap<>();
        second.put("a", 1);
        second.put("z", 10);

        assertEquals(ReceiptRequestHasher.hash(first), ReceiptRequestHasher.hash(second));
    }

    @Test
    void hashFromJsonNormalizesOrdering() {
        String payloadOne = "{\"filters\":[{\"field\":\"region\",\"value\":\"emea\"}],\"page\":1}";
        String payloadTwo = "{\"page\":1,\"filters\":[{\"value\":\"emea\",\"field\":\"region\"}]}";
        assertEquals(ReceiptRequestHasher.hashFromJson(payloadOne), ReceiptRequestHasher.hashFromJson(payloadTwo));
    }

    @Test
    void differentPayloadsProduceDifferentHashes() {
        Map<String, Object> original = new LinkedHashMap<>();
        original.put("limit", 100);

        Map<String, Object> altered = new LinkedHashMap<>();
        altered.put("limit", 101);

        assertNotEquals(ReceiptRequestHasher.hash(original), ReceiptRequestHasher.hash(altered));
    }

    @Test
    void rejectsNullPayloads() {
        assertThrows(IllegalArgumentException.class, () -> ReceiptRequestHasher.hash((Object) null));
        assertThrows(IllegalArgumentException.class, () -> ReceiptRequestHasher.hashFromJson("   "));
    }
}
