# Pengujian

Jalankan tes dan pemeriksaan coverage dengan JDK 25:

```powershell
.\mvnw.cmd clean verify
```

Tes unit/use case tidak memerlukan layanan AI eksternal. Tes repository dan API menggunakan H2 dalam mode PostgreSQL. Laporan HTML/XML JaCoCo tersedia di `target/site/jacoco/`; laporan JUnit tersedia di `target/surefire-reports/`.

Target yang ditetapkan pada `pom.xml` adalah 100% instruction, branch, line, method, dan class. `framework/view/**` dan `framework/auth/**` dikecualikan. Tes UI Karibu memverifikasi ID field login.

## Status terakhir

Pada 9 Desember 2026, `.\mvnw.cmd clean test` lulus dengan 39 tes. `.\mvnw.cmd clean verify -Pproduction` berhasil membangun JAR, tetapi gagal pada gate JaCoCo:

| Counter | Coverage | Target |
|---|---:|---:|
| Instruction | 78,43% | 100% |
| Branch | 56,28% | 100% |
| Line | 81,80% | 100% |
| Method | 81,20% | 100% |
| Class | 100% | 100% |

Coverage belum memenuhi target. Jangan lewati gate; tambahkan tes untuk kode yang belum tercakup sebelum menyatakan `verify` berhasil.
