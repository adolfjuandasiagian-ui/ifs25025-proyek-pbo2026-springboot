package com.cekdulu.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.cekdulu.adapter.repository.InMemoryUserRepository;
import com.cekdulu.domain.entity.RelasiKeluarga;
import com.cekdulu.domain.entity.Role;
import com.cekdulu.domain.entity.StatusPendamping;
import com.cekdulu.domain.entity.User;
import com.cekdulu.domain.exception.EntityNotFoundException;
import com.cekdulu.domain.exception.ValidationException;
import com.cekdulu.domain.repository.INotifikasiRepository;
import com.cekdulu.domain.repository.IRelasiKeluargaRepository;

class KeluargaUseCaseTest {
    @Test
    void memintaDanMemutuskanPendampingMengirimNotifikasi() {
        InMemoryUserRepository users = users();
        IRelasiKeluargaRepository relasi = mock(IRelasiKeluargaRepository.class);
        INotifikasiRepository notifications = mock(INotifikasiRepository.class);
        KeluargaUseCase useCase = new KeluargaUseCase(relasi, users, notifications);
        when(relasi.findByPenggunaAndPendamping("pemilik", "pendamping"))
                .thenReturn(Optional.empty());
        when(relasi.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        RelasiKeluarga created = useCase.mintaPendamping("pemilik", "pendamping");

        assertEquals(StatusPendamping.MENUNGGU, created.getStatus());
        verify(notifications).save(any());

        when(relasi.findByIdAndPendamping(7L, "pendamping"))
                .thenReturn(Optional.of(created));
        RelasiKeluarga accepted = useCase.putuskan("pendamping", 7L, true);

        assertEquals(StatusPendamping.AKTIF, accepted.getStatus());
        verify(relasi, org.mockito.Mockito.times(2)).save(any());
        verify(notifications, org.mockito.Mockito.times(2)).save(any());
    }

    @Test
    void menolakPermintaanYangTidakValid() {
        InMemoryUserRepository users = users();
        IRelasiKeluargaRepository relasi = mock(IRelasiKeluargaRepository.class);
        KeluargaUseCase useCase = new KeluargaUseCase(
                relasi, users, mock(INotifikasiRepository.class));

        assertThrows(ValidationException.class, () -> useCase.mintaPendamping(" ", "pendamping"));
        assertThrows(EntityNotFoundException.class, () -> useCase.mintaPendamping("hilang", "pendamping"));
        assertThrows(ValidationException.class, () -> useCase.mintaPendamping("pemilik", "pemilik"));
        assertThrows(ValidationException.class, () -> useCase.mintaPendamping("pemilik", "pengguna"));
        when(relasi.findByPenggunaAndPendamping("pemilik", "pendamping"))
                .thenReturn(Optional.of(new RelasiKeluarga("pemilik", "pendamping")));
        assertThrows(ValidationException.class, () -> useCase.mintaPendamping("pemilik", "pendamping"));

        assertThrows(EntityNotFoundException.class, () -> useCase.putuskan("pendamping", 9L, false));
        verify(relasi, never()).save(any());
    }

    @Test
    void mengambilDaftarRelasiDanMenolakNonPendampingMemutuskan() {
        InMemoryUserRepository users = users();
        IRelasiKeluargaRepository relasi = mock(IRelasiKeluargaRepository.class);
        INotifikasiRepository notifications = mock(INotifikasiRepository.class);
        KeluargaUseCase useCase = new KeluargaUseCase(relasi, users, notifications);
        List<RelasiKeluarga> list = List.of(new RelasiKeluarga("pemilik", "pendamping"));
        when(relasi.findByPengguna("pemilik")).thenReturn(list);
        when(relasi.findByPendampingAndStatus("pendamping", StatusPendamping.MENUNGGU))
                .thenReturn(list);
        when(relasi.findByPendampingAndStatus("pendamping", StatusPendamping.AKTIF))
                .thenReturn(list);
        assertEquals(list, useCase.relasiMilik("pemilik"));
        assertEquals(list, useCase.permintaanMasuk("pendamping"));
        assertEquals(list, useCase.penggunaYangDidampingi("pendamping"));

        RelasiKeluarga relation = new RelasiKeluarga("pemilik", "pendamping");
        when(relasi.findByIdAndPendamping(8L, "pengguna"))
                .thenReturn(Optional.of(relation));
        assertThrows(ValidationException.class, () -> useCase.putuskan("pengguna", 8L, true));
        verify(notifications, never()).save(any());
    }

    private static InMemoryUserRepository users() {
        InMemoryUserRepository users = new InMemoryUserRepository();
        users.save(new User(0, "pemilik", "Pemilik", "hash", null, Role.USER));
        users.save(new User(0, "pendamping", "Pendamping", "hash", null, Role.PENDAMPING));
        users.save(new User(0, "pengguna", "Pengguna", "hash", null, Role.USER));
        return users;
    }

}
