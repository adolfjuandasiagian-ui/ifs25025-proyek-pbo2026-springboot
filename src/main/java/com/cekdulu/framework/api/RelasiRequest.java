package com.cekdulu.framework.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RelasiRequest(@NotBlank @Size(max = 100) String usernamePendamping) {
}
