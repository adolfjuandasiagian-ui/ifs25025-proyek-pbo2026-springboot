package com.cekdulu.framework.api;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import com.cekdulu.domain.entity.Role;
import com.cekdulu.usecase.AuthUseCase;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:cekdulu-api-test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "app.ai.provider=mock",
        "app.root-username=admin",
        "app.root-password=admin12345"
})
@AutoConfigureMockMvc
class PeriksaApiIntegrationTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private AuthUseCase authUseCase;

    @Test
    void endpointPemeriksaanMengharuskanAutentikasi() throws Exception {
        mockMvc.perform(post("/api/v1/periksa")
                        .contentType("application/json")
                        .content("""
                                {"jenis":"PESAN_TEKS","isi":"Pesan biasa","mode":"SEDERHANA"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void requestTidakValidMengembalikanError400() throws Exception {
        String basic = Base64.getEncoder().encodeToString(
                "admin:admin12345".getBytes(StandardCharsets.UTF_8));

        mockMvc.perform(post("/api/v1/periksa")
                        .header("Authorization", "Basic " + basic)
                        .contentType("application/json")
                        .content("""
                                {"jenis":"PESAN_TEKS","isi":" ","mode":"SEDERHANA"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Input tidak valid"));
    }

    @Test
    void adminDapatMengelolaPolaDanRequestDivalidasi() throws Exception {
        String authorization = basic("admin", "admin12345");

        mockMvc.perform(post("/api/v1/admin/pola")
                        .header("Authorization", authorization)
                        .contentType("application/json")
                        .content("""
                                {"jenisPenipuan":"PHISHING","kataKunci":"verifikasi akun","deskripsi":"Tautan meminta data akun"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.kataKunci").value("verifikasi akun"));

        mockMvc.perform(post("/api/v1/admin/pola")
                        .header("Authorization", authorization)
                        .contentType("application/json")
                        .content("""
                                {"jenisPenipuan":null,"kataKunci":" ","deskripsi":""}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void pemeriksaanTerautentikasiTersimpanDiRiwayatJdbc() throws Exception {
        String basic = Base64.getEncoder().encodeToString(
                "admin:admin12345".getBytes(StandardCharsets.UTF_8));
        String authorization = "Basic " + basic;

        mockMvc.perform(post("/api/v1/periksa")
                        .header("Authorization", authorization)
                        .contentType("application/json")
                        .content("""
                                {"jenis":"PESAN_TEKS","isi":"Pesan biasa","mode":"DETAIL"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tingkatRisiko").value("AMAN"));

        mockMvc.perform(get("/api/v1/periksa/riwayat")
                        .header("Authorization", authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].jenis").value("PESAN_TEKS"))
                .andExpect(jsonPath("$[0].isi").value("Pesan biasa"))
                .andExpect(jsonPath("$[0].tingkatRisiko").value("AMAN"))
                .andExpect(jsonPath("$[0].skor").isNumber())
                .andExpect(jsonPath("$[0].penjelasan").isNotEmpty())
                .andExpect(jsonPath("$[0].indikator").exists());
    }

    @Test
    void notifikasiRisikoTinggiHanyaDikirimKePendampingYangMenerima() throws Exception {
        String owner = "owner-" + java.util.UUID.randomUUID().toString().substring(0, 8);
        String supporter = "support-" + java.util.UUID.randomUUID().toString().substring(0, 8);
        authUseCase.register(owner, "Pengguna", "sandi12345", Role.USER);
        authUseCase.register(supporter, "Pendamping", "sandi12345", Role.PENDAMPING);
        String ownerAuth = basic(owner, "sandi12345");
        String supporterAuth = basic(supporter, "sandi12345");

        String relation = mockMvc.perform(post("/api/v1/keluarga")
                        .header("Authorization", ownerAuth)
                        .contentType("application/json")
                        .content("{\"usernamePendamping\":\"" + supporter + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("MENUNGGU"))
                .andReturn()
                .getResponse()
                .getContentAsString();
        long relationId = new com.fasterxml.jackson.databind.ObjectMapper()
                .readTree(relation).get("id").asLong();

        mockMvc.perform(post("/api/v1/keluarga/" + relationId + "/putusan")
                        .header("Authorization", supporterAuth)
                        .contentType("application/json")
                        .content("{\"diterima\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("AKTIF"));

        mockMvc.perform(post("/api/v1/periksa")
                        .header("Authorization", ownerAuth)
                        .contentType("application/json")
                        .content("""
                                {"jenis":"PESAN_TEKS","isi":"Segera transfer uang dan kirim kode OTP","mode":"DETAIL"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tingkatRisiko").value("BAHAYA"));

        mockMvc.perform(get("/api/v1/notifikasi").header("Authorization", supporterAuth))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Peringatan untuk anggota keluarga")));
    }

    private String basic(String username, String password) {
        return "Basic " + Base64.getEncoder().encodeToString(
                (username + ":" + password).getBytes(StandardCharsets.UTF_8));
    }
}
