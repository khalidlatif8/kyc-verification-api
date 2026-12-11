package com.khalidlatif.kyc;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class VerificationApiIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    private static final String KEY = "test-api-key";
    private static final String CHECKSUM = "a".repeat(64);

    @Test
    void fullKycFlowFromCreationToApproval() throws Exception {
        MvcResult created = mvc.perform(post("/api/cases").header("X-API-Key", KEY)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"externalReference":"user-1001","fullName":"Ada Example",
                     "email":"ada@example.com","countryCode":"DE"}"""))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("PENDING"))
            .andReturn();
        JsonNode body = json.readTree(created.getResponse().getContentAsString());
        String id = body.get("id").asText();

        mvc.perform(post("/api/cases/" + id + "/documents").header("X-API-Key", KEY)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"documentType":"PASSPORT","fileName":"passport.pdf",
                     "contentType":"application/pdf","sizeBytes":12345,
                     "checksumSha256":"%s"}""".formatted(CHECKSUM)))
            .andExpect(status().isCreated());

        mvc.perform(post("/api/cases/" + id + "/submit").header("X-API-Key", KEY))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("IN_REVIEW"));

        mvc.perform(post("/api/webhooks/provider").header("X-Webhook-Secret", "test-webhook-secret")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"externalReference":"user-1001","providerReference":"prov-1","status":"APPROVED"}"""))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("APPROVED"));

        mvc.perform(get("/api/cases/" + id + "/audit-log").header("X-API-Key", KEY))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].action").value("CASE_CREATED"))
            .andExpect(jsonPath("$[3].action").value("PROVIDER_WEBHOOK"));
    }

    @Test
    void illegalTransitionAndMissingApiKeyAreRejected() throws Exception {
        MvcResult created = mvc.perform(post("/api/cases").header("X-API-Key", KEY)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"externalReference":"user-2002","fullName":"Ben Example",
                     "email":"ben@example.com","countryCode":"DE"}"""))
            .andExpect(status().isCreated()).andReturn();
        String id = json.readTree(created.getResponse().getContentAsString()).get("id").asText();

        // Cannot submit for review before documents are uploaded.
        mvc.perform(post("/api/cases/" + id + "/submit").header("X-API-Key", KEY))
            .andExpect(status().isConflict());

        mvc.perform(get("/api/cases")).andExpect(status().isForbidden());
        mvc.perform(get("/api/cases").header("X-API-Key", "wrong")).andExpect(status().isForbidden());
    }

    @Test
    void validationAndDuplicateReferenceAreHandled() throws Exception {
        mvc.perform(post("/api/cases").header("X-API-Key", KEY)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"externalReference":"","fullName":"","email":"not-an-email","countryCode":"DEU"}"""))
            .andExpect(status().isBadRequest());

        String payload = """
            {"externalReference":"user-3003","fullName":"Cid Example",
             "email":"cid@example.com","countryCode":"DE"}""";
        mvc.perform(post("/api/cases").header("X-API-Key", KEY)
            .contentType(MediaType.APPLICATION_JSON).content(payload))
            .andExpect(status().isCreated());
        mvc.perform(post("/api/cases").header("X-API-Key", KEY)
            .contentType(MediaType.APPLICATION_JSON).content(payload))
            .andExpect(status().isConflict());
    }
}
