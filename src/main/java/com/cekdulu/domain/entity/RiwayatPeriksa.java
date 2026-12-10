package com.cekdulu.domain.entity;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class RiwayatPeriksa {
    private Long id;

    private String username;

    private JenisInput jenis;

    private String isi;

    private double skor;

    private TingkatRisiko tingkatRisiko;

    private List<String> indikator = new ArrayList<>();

    private String penjelasan;

    private Instant dibuatPada;

    public RiwayatPeriksa(
            String username,
            JenisInput jenis,
            String isi,
            double skor,
            TingkatRisiko tingkatRisiko,
            List<String> indikator,
            String penjelasan) {
        this(null, username, jenis, isi, skor, tingkatRisiko, indikator, penjelasan, Instant.now());
    }

    public RiwayatPeriksa(
            Long id,
            String username,
            JenisInput jenis,
            String isi,
            double skor,
            TingkatRisiko tingkatRisiko,
            List<String> indikator,
            String penjelasan,
            Instant dibuatPada) {
        this.id = id;
        this.username = username;
        this.jenis = jenis;
        this.isi = isi;
        this.skor = skor;
        this.tingkatRisiko = tingkatRisiko;
        this.indikator = new ArrayList<>(indikator);
        this.penjelasan = penjelasan;
        this.dibuatPada = dibuatPada;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public JenisInput getJenis() { return jenis; }
    public String getIsi() { return isi; }
    public double getSkor() { return skor; }
    public TingkatRisiko getTingkatRisiko() { return tingkatRisiko; }
    public List<String> getIndikator() { return List.copyOf(indikator); }
    public String getPenjelasan() { return penjelasan; }
    public Instant getDibuatPada() { return dibuatPada; }
}
