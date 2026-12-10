package com.cekdulu.adapter.notification;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.cekdulu.domain.entity.Notifikasi;
import com.cekdulu.domain.event.HasilBerbahayaEvent;
import com.cekdulu.domain.repository.INotifikasiRepository;
import com.cekdulu.domain.repository.IRelasiKeluargaRepository;

@Component
public class NotifikasiListener {
    private final INotifikasiRepository notifikasiRepository;
    private final IRelasiKeluargaRepository relasiRepository;

    public NotifikasiListener(
            INotifikasiRepository notifikasiRepository,
            IRelasiKeluargaRepository relasiRepository) {
        this.notifikasiRepository = notifikasiRepository;
        this.relasiRepository = relasiRepository;
    }

    @EventListener
    public void saatHasilBerbahaya(HasilBerbahayaEvent event) {
        if (event.username() == null || event.username().isBlank()) {
            return;
        }
        notifikasiRepository.save(new Notifikasi(
                event.username(),
                "Peringatan risiko tinggi",
                "Pemeriksaan menemukan tanda risiko tinggi. Jangan kirim uang, OTP, atau data pribadi.",
                "riwayat"));
        relasiRepository.findAktifByPengguna(event.username()).forEach(relasi ->
                notifikasiRepository.save(new Notifikasi(
                        relasi.getUsernamePendamping(),
                        "Peringatan untuk anggota keluarga",
                        "Akun yang Anda dampingi mendapat hasil pemeriksaan berisiko tinggi.",
                        "keluarga")));
    }

}
