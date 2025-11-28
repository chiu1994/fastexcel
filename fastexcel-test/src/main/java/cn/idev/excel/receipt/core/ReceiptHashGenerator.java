package cn.idev.excel.receipt.core;

import cn.idev.excel.receipt.core.model.ReceiptSubmissionCommand;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import org.springframework.stereotype.Component;

@Component
public class ReceiptHashGenerator {

    private final ObjectMapper objectMapper;

    public ReceiptHashGenerator(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String hash(ReceiptSubmissionCommand command) {
        try {
            byte[] payload = objectMapper.writeValueAsBytes(command);
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(payload);
            return toHex(hashed);
        } catch (JsonProcessingException | NoSuchAlgorithmException ex) {
            throw new IllegalStateException("Unable to compute receipt hash", ex);
        }
    }

    private String toHex(byte[] bytes) {
        StringBuilder builder = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            String hex = Integer.toHexString(b & 0xFF);
            if (hex.length() == 1) {
                builder.append('0');
            }
            builder.append(hex);
        }
        return builder.toString();
    }
}
