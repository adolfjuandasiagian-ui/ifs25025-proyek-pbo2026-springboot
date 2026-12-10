package com.cekdulu.adapter.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.cekdulu.domain.exception.AiServiceException;

class OpenAiCompatibleClientTest {
    private static final String ENDPOINT = "https://ai.test/v1/chat/completions";
    private MockRestServiceServer server;
    private OpenAiCompatibleClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        client = new OpenAiCompatibleClient(
                builder.build(), ENDPOINT, "test-key", "test-model", new ObjectMapper());
    }

    @Test
    void mengirimPromptDanMembacaJawaban() {
        server.expect(requestTo(ENDPOINT))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer test-key"))
                .andExpect(content().json("""
                        {"model":"test-model","messages":[{"role":"user","content":"periksa"}],"temperature":0.1}
                        """))
                .andRespond(withSuccess("""
                        {"choices":[{"message":{"content":"hasil aman"}}]}
                        """, MediaType.APPLICATION_JSON));

        assertEquals("hasil aman", client.generate("periksa"));
        server.verify();
    }

    @Test
    void menolakKunciKosongDanResponsTanpaTeks() {
        OpenAiCompatibleClient withoutKey =
                new OpenAiCompatibleClient(
                        RestClient.builder().build(), ENDPOINT, " ", "model", new ObjectMapper());
        assertThrows(AiServiceException.class, () -> withoutKey.generate("prompt"));
        OpenAiCompatibleClient nullKey =
                new OpenAiCompatibleClient(
                        RestClient.builder().build(), ENDPOINT, null, "model", new ObjectMapper());
        assertThrows(AiServiceException.class, () -> nullKey.generate("prompt"));
        server.verify();

        server.expect(requestTo(ENDPOINT))
                .andRespond(withSuccess("""
                        {"choices":[{"message":{"content":7}}]}
                        """, MediaType.APPLICATION_JSON));
        assertThrows(AiServiceException.class, () -> client.generate("prompt"));
        server.verify();
    }

    @Test
    void menerjemahkanKegagalanHttpMenjadiAiServiceException() {
        server.expect(requestTo(ENDPOINT))
                .andRespond(withStatus(HttpStatus.BAD_GATEWAY));

        assertThrows(AiServiceException.class, () -> client.generate("prompt"));
        server.verify();
    }

    @Test
    void menolakResponsTanpaPilihanKontenAtauJsonValid() {
        String[] bodies = {
                "{}",
                "{\"choices\":[]}",
                "{\"choices\":[{\"message\":{\"content\":\" \"}}]}",
                "{",
                "null"
        };
        for (String body : bodies) {
            server.expect(requestTo(ENDPOINT))
                    .andRespond(withSuccess(body, MediaType.APPLICATION_JSON));
        }
        for (int i = 0; i < bodies.length; i++) {
            assertThrows(AiServiceException.class, () -> client.generate("prompt"));
        }
        server.verify();
    }

    @Test
    void membuatClientDenganTimeoutYangDikonfigurasi() {
        OpenAiCompatibleClient withTimeout = new OpenAiCompatibleClient(
                RestClient.builder(), ENDPOINT, " ", "model", 1, new ObjectMapper());

        assertThrows(AiServiceException.class, () -> withTimeout.generate("prompt"));
    }
}
