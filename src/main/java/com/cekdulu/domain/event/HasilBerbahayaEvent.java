package com.cekdulu.domain.event;

import com.cekdulu.domain.entity.HasilAnalisis;

public record HasilBerbahayaEvent(String username, HasilAnalisis hasil) {
    public HasilBerbahayaEvent(HasilAnalisis hasil) {
        this(null, hasil);
    }
}
