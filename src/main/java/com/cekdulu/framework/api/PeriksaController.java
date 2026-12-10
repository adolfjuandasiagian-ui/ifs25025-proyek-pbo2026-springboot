package com.cekdulu.framework.api;

import java.security.Principal;
import java.util.List;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;

import jakarta.validation.Valid;

import com.cekdulu.domain.entity.HasilAnalisis;
import com.cekdulu.domain.repository.IRiwayatRepository;
import com.cekdulu.usecase.PeriksaUseCase;
import com.cekdulu.usecase.RiwayatUseCase;

@RestController
@RequestMapping("/api/v1/periksa")
public class PeriksaController {
    private final PeriksaUseCase periksaUseCase;
    private final IRiwayatRepository riwayatRepository;
    private final RiwayatUseCase riwayatUseCase;

    public PeriksaController(
            PeriksaUseCase periksaUseCase,
            IRiwayatRepository riwayatRepository,
            RiwayatUseCase riwayatUseCase) {
        this.periksaUseCase = periksaUseCase;
        this.riwayatRepository = riwayatRepository;
        this.riwayatUseCase = riwayatUseCase;
    }

    @PostMapping
    public HasilAnalisis periksa(@Valid @RequestBody PeriksaRequest request, Principal principal) {
        return periksaUseCase.periksa(
                request.jenis(), request.isi(), request.mode(), principal.getName());
    }

    @GetMapping("/riwayat")
    public List<RiwayatResponse> riwayat(Principal principal) {
        return riwayatRepository.findForUser(principal.getName()).stream()
                .map(RiwayatResponse::from)
                .toList();
    }

    @DeleteMapping("/riwayat/{id}")
    public void hapusRiwayat(@PathVariable Long id, Principal principal) {
        riwayatUseCase.hapus(principal.getName(), id);
    }
}
