package com.cekdulu.framework.api;

import java.security.Principal;
import java.util.List;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cekdulu.domain.entity.PolaPenipuan;
import com.cekdulu.usecase.PolaUseCase;

@RestController
@RequestMapping("/api/v1/admin/pola")
public class AdminPolaController {
    private final PolaUseCase polaUseCase;

    public AdminPolaController(PolaUseCase polaUseCase) {
        this.polaUseCase = polaUseCase;
    }

    @GetMapping
    public List<PolaPenipuan> polaAktif() {
        return polaUseCase.semuaAktif();
    }

    @PostMapping
    public PolaPenipuan tambah(@Valid @RequestBody PolaRequest request, Principal principal) {
        return polaUseCase.tambah(
                principal.getName(), request.jenisPenipuan(), request.kataKunci(), request.deskripsi());
    }

    @DeleteMapping("/{id}")
    public void hapus(@PathVariable Long id, Principal principal) {
        polaUseCase.hapus(principal.getName(), id);
    }
}
