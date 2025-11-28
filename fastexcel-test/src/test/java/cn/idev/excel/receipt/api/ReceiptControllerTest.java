package cn.idev.excel.receipt.api;

import cn.idev.excel.receipt.ReceiptTestApplication;
import cn.idev.excel.receipt.core.ReceiptDocumentService;
import cn.idev.excel.receipt.core.ReceiptNotificationClient;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = ReceiptTestApplication.class)
@AutoConfigureMockMvc
public class ReceiptControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @SpyBean
    private ReceiptDocumentService documentService;

    @MockBean
    private ReceiptNotificationClient notificationClient;

    @Test
    void shouldSubmitSingleReceiptAndDownloadArtifact() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/receipts/single")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(singleRequestPayload())))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.requestHash").isNotEmpty())
            .andExpect(jsonPath("$.downloadUrl").value(org.hamcrest.Matchers.containsString("/api/receipts/")))
            .andExpect(jsonPath("$.status").value("COMPLETED"))
            .andReturn();

        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        String hash = node.get("requestHash").asText();
        assertThat(hash).isNotEmpty();

        mockMvc.perform(get("/api/receipts/" + hash + "/artifact"))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Type", org.hamcrest.Matchers.containsString(MediaType.APPLICATION_PDF_VALUE)))
            .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString("attachment")));

        Mockito.verify(notificationClient, times(1)).notifyAsync(any());
    }

    @Test
    void shouldSubmitMultiReceiptAndReturnZipArtifact() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/receipts/multi")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(multiRequestPayload())))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalCount").value(2))
            .andExpect(jsonPath("$.downloadUrl").isNotEmpty())
            .andReturn();

        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        String hash = node.get("requestHash").asText();

        mockMvc.perform(get("/api/receipts/" + hash + "/artifact"))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Type", org.hamcrest.Matchers.containsString("application/zip")));
    }

    @Test
    void shouldReuseCachedResultWhenCountsMatch() throws Exception {
        Mockito.reset(documentService);

        String payload = objectMapper.writeValueAsString(singleRequestPayload());
        mockMvc.perform(post("/api/receipts/single")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
            .andExpect(status().isOk());

        mockMvc.perform(post("/api/receipts/single")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.cacheHit").value(true));

        Mockito.verify(documentService, times(1)).generate(any());
    }

    @Test
    void shouldExposeLatestStatusSnapshot() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/receipts/multi")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(multiRequestPayload())))
            .andExpect(status().isOk())
            .andReturn();

        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        String hash = node.get("requestHash").asText();

        mockMvc.perform(get("/api/receipts/" + hash))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.requestHash").value(hash))
            .andExpect(jsonPath("$.successCount").value(2));
    }

    private Map<String, Object> singleRequestPayload() {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("businessType", "INVOICE");
        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("month", "2024-05");
        filters.put("region", "EAST");
        payload.put("filters", filters);
        return payload;
    }

    private Map<String, Object> multiRequestPayload() {
        Map<String, Object> request = new LinkedHashMap<>();
        List<Map<String, Object>> businessTypes = new ArrayList<>();
        businessTypes.add(singleRequestPayload());

        Map<String, Object> second = new LinkedHashMap<>();
        second.put("businessType", "SETTLEMENT");
        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("month", "2024-05");
        filters.put("channel", "WEB");
        second.put("filters", filters);
        businessTypes.add(second);

        request.put("businessTypes", businessTypes);
        request.put("zipArtifact", true);
        return request;
    }
}
