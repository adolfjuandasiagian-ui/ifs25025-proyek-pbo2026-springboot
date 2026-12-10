package com.cekdulu.framework.api;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cekdulu.domain.entity.KartuEdukasi;
import com.cekdulu.usecase.EdukasiUseCase;

@RestController
@RequestMapping("/api/v1/edukasi")
public class EdukasiController {
    private final EdukasiUseCase edukasiUseCase;

    public EdukasiController(EdukasiUseCase edukasiUseCase) {
        this.edukasiUseCase = edukasiUseCase;
    }

    @GetMapping
    public List<KartuEdukasi> semua() {
        return edukasiUseCase.semua();
    }
}
