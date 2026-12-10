package com.cekdulu.usecase;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.springframework.context.ApplicationEventPublisher;

import com.cekdulu.domain.checker.HasilPemeriksaan;
import com.cekdulu.domain.checker.PemeriksaFactory;
import com.cekdulu.domain.checker.SkorRisikoStrategy;
import com.cekdulu.domain.entity.HasilAnalisis;
import com.cekdulu.domain.entity.ItemPeriksa;
import com.cekdulu.domain.entity.JenisInput;
import com.cekdulu.domain.entity.ModeTampilan;
import com.cekdulu.domain.entity.TingkatRisiko;
import com.cekdulu.domain.event.HasilBerbahayaEvent;
import com.cekdulu.domain.exception.AiServiceException;
import com.cekdulu.domain.exception.ValidationException;
import com.cekdulu.domain.explanation.PenjelasanDetail;
import com.cekdulu.domain.explanation.PenjelasanSederhana;
import com.cekdulu.domain.explanation.PenjelasanStrategy;
import com.cekdulu.domain.repository.IRiwayatRepository;
import com.cekdulu.domain.repository.IAiAnalyzer;

public class PeriksaUseCase {
    private static final Logger LOGGER = Logger.getLogger(PeriksaUseCase.class.getName());

    private final PemeriksaFactory pemeriksaFactory;
    private final IAiAnalyzer pemeriksaAi;
    private final SkorRisikoStrategy skorStrategy;
    private final ApplicationEventPublisher eventPublisher;
    private final IRiwayatRepository riwayatRepository;

    public PeriksaUseCase(
            PemeriksaFactory pemeriksaFactory,
            IAiAnalyzer pemeriksaAi,
            SkorRisikoStrategy skorStrategy,
            ApplicationEventPublisher eventPublisher,
            IRiwayatRepository riwayatRepository) {
        this.pemeriksaFactory = pemeriksaFactory;
        this.pemeriksaAi = pemeriksaAi;
        this.skorStrategy = skorStrategy;
        this.eventPublisher = eventPublisher;
        this.riwayatRepository = riwayatRepository;
    }

    public HasilAnalisis periksa(JenisInput jenis, String isi, ModeTampilan mode) {
        return periksa(jenis, isi, mode, null);
    }

    public HasilAnalisis periksa(JenisInput jenis, String isi, ModeTampilan mode, String username) {
        if (mode == null) {
            throw new ValidationException("Mode penjelasan wajib dipilih");
        }
        ItemPeriksa item = ItemPeriksa.buat(jenis, isi);
        item.validasi();

        List<HasilPemeriksaan> hasilAturan = pemeriksaFactory.untuk(item).stream()
                .map(pemeriksa -> pemeriksa.periksa(item))
                .toList();
        List<String> indikator = new ArrayList<>();
        hasilAturan.forEach(hasil -> indikator.addAll(hasil.indikator()));

        HasilPemeriksaan hasilAi = null;
        try {
            hasilAi = pemeriksaAi.periksa(item);
            indikator.addAll(hasilAi.indikator());
        } catch (AiServiceException exception) {
            LOGGER.log(Level.WARNING,
                    "Pemeriksaan AI gagal; hasil berbasis aturan tetap digunakan: {0}",
                    exception.getMessage());
        }

        List<HasilPemeriksaan> hasilGabungan = new ArrayList<>(hasilAturan);
        if (hasilAi != null) {
            hasilGabungan.add(hasilAi);
        }
        double skor = skorStrategy.hitung(hasilGabungan);
        List<String> langkahAman = hasilAi == null ? List.of() : hasilAi.langkahAman();
        List<String> dataTerekstrak = hasilAi == null ? List.of() : hasilAi.dataTerekstrak();

        PenjelasanStrategy strategi = mode == ModeTampilan.DETAIL
                ? new PenjelasanDetail() : new PenjelasanSederhana();
        HasilAnalisis sementara = new HasilAnalisis(
                skor, indikator.stream().distinct().toList(), langkahAman, dataTerekstrak, "");
        String penjelasan = strategi.susun(sementara);
        if (hasilAi != null) {
            try {
                String jawaban = pemeriksaAi.jelaskan(
                        skor,
                        sementara.getTingkatRisiko().getLabel(),
                        sementara.getIndikator(),
                        mode.name());
                if (jawaban != null && !jawaban.isBlank()) {
                    penjelasan = jawaban.trim();
                }
            } catch (AiServiceException exception) {
                LOGGER.log(Level.WARNING,
                        "Penjelasan AI gagal; penjelasan lokal digunakan: {0}",
                        exception.getMessage());
            }
        }

        HasilAnalisis hasil = new HasilAnalisis(
                skor, sementara.getIndikator(), langkahAman, dataTerekstrak, penjelasan);
        if (username != null && !username.isBlank()) {
            riwayatRepository.save(new com.cekdulu.domain.entity.RiwayatPeriksa(
                    username,
                    item.getJenis(),
                    item.getIsi(),
                    hasil.getSkor(),
                    hasil.getTingkatRisiko(),
                    hasil.getIndikator(),
                    hasil.getPenjelasan()));
        }
        if (hasil.getTingkatRisiko() == TingkatRisiko.BAHAYA) {
            eventPublisher.publishEvent(new HasilBerbahayaEvent(username, hasil));
        }
        return hasil;
    }
}
