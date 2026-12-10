package com.cekdulu.framework.api;

import java.security.Principal;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cekdulu.domain.entity.Notifikasi;
import com.cekdulu.usecase.NotifikasiUseCase;

@RestController
@RequestMapping("/api/v1/notifikasi")
public class NotifikasiController {
    private final NotifikasiUseCase notifikasiUseCase;

    public NotifikasiController(NotifikasiUseCase notifikasiUseCase) {
        this.notifikasiUseCase = notifikasiUseCase;
    }

    @GetMapping
    public List<Notifikasi> semua(Principal principal) {
        return notifikasiUseCase.untukPengguna(principal.getName());
    }

    @PatchMapping("/{id}/dibaca")
    public void tandaiDibaca(@PathVariable Long id, Principal principal) {
        notifikasiUseCase.tandaiDibaca(principal.getName(), id);
    }
}
