package com.cekdulu.domain.entity;

import java.util.List;

public class HasilAnalisis {
    private final double skor;
    private final TingkatRisiko tingkatRisiko;
    private final List<String> indikator;
    private final List<String> langkahAman;
    private final List<String> dataTerekstrak;
    private final String penjelasan;

    public HasilAnalisis(
            double skor,
            List<String> indikator,
            List<String> langkahAman,
            List<String> dataTerekstrak,
            String penjelasan) {
        this.skor = Math.max(0, Math.min(1, skor));
        this.tingkatRisiko = TingkatRisiko.dariSkor(this.skor);
        this.indikator = List.copyOf(indikator);
        this.langkahAman = List.copyOf(langkahAman);
        this.dataTerekstrak = List.copyOf(dataTerekstrak);
        this.penjelasan = penjelasan == null ? "" : penjelasan;
    }

    public double getSkor() { return skor; }
    public TingkatRisiko getTingkatRisiko() { return tingkatRisiko; }
    public List<String> getIndikator() { return indikator; }
    public List<String> getLangkahAman() { return langkahAman; }
    public List<String> getDataTerekstrak() { return dataTerekstrak; }
    public String getPenjelasan() { return penjelasan; }
}
