# Cek Dulu

Cek Dulu membantu pengguna memeriksa pesan dan tautan yang dicurigai sebagai penipuan digital. Aplikasi menggunakan analisis berbasis aturan dan dapat meminta penjelasan AI; AI bukan pengganti verifikasi dari bank atau pihak berwenang.

> Panduan proyek PBO menjadi acuan arsitektur dan delivery. Contoh domain Stok P3K di dalamnya tidak disalin; domain aplikasi ini tetap Cek Dulu.

## Stack dan arsitektur

- Java 25, Spring Boot 4.1.2, Vaadin 25.3.4.
- JDBC murni melalui `JdbcTemplate`; tidak menggunakan ORM.
- PostgreSQL dipakai saat aplikasi berjalan; pengujian memakai H2 mode PostgreSQL.
- Clean Architecture: `domain/` berisi model, aturan dan port; `usecase/` berisi alur aplikasi; `adapter/` berisi JDBC, AI dan penyimpanan file; `framework/` berisi API dan Vaadin; `config/AppConfig` merangkai dependency.
- Repository domain menggunakan kontrak generik `IRepository<T, ID>`.
- Password baru di-hash dengan BCrypt. Hash SHA-256 lama dikenali untuk migrasi ke BCrypt saat pengguna berhasil login.

## Fitur saat ini

- Registrasi, login, logout, peran ADMIN/USER/PENDAMPING dan pemeriksaan otorisasi.
- Pemeriksaan pesan/tautan, skor risiko, penjelasan, riwayat, serta notifikasi.
- Edukasi dan pengelolaan pola penipuan oleh admin.
- Admin dapat membaca daftar pengguna dan riwayat secara read-only.
- Profil dapat mengubah nama/password dan mengunggah foto PNG/JPEG.
- Provider AI mock untuk development/test dan OpenAI-compatible untuk penggunaan nyata.

Menu/fitur seperti katalog stok obat, rekomendasi pengadaan AI, dan zoom foto katalog tidak relevan dengan domain Cek Dulu dan tidak ditambahkan. Pipeline deploy juga memerlukan konfigurasi akun Jenkins, SonarQube, Trivy dan Delcom sebelum dapat dijalankan end-to-end.

## Menjalankan lokal

1. Pasang JDK 25 dan pastikan `java -version` menampilkan Java 25.
2. Salin `.env.example` menjadi `.env` jika file tersebut belum ada. Atur `ROOT_PASSWORD` dan `DB_PASSWORD`; jangan commit `.env`.
3. Jalankan PostgreSQL lokal:

   ```powershell
   docker compose up -d
   ```

   Jika PowerShell tidak mengenali `docker`, coba lokasi CLI Docker Desktop:

   ```powershell
   & "$env:LOCALAPPDATA\Programs\DockerDesktop\resources\bin\docker.exe" compose up -d
   ```

4. Dari folder proyek, jalankan:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

5. Buka http://localhost:8080. Pengguna baru dapat membuat akun lewat halaman registrasi.

Admin awal dibuat dari `ROOT_USERNAME` dan `ROOT_PASSWORD` hanya jika akun tersebut belum ada. Jangan memakai password kosong pada lingkungan yang dapat diakses pihak lain.

### Database dan upload

PostgreSQL lokal dijalankan oleh `docker-compose.yml` dan menyimpan data dalam volume `cekdulu-postgres`. Konfigurasi dapat diubah lewat `DB_NAME`, `DB_URL`, `DB_USERNAME`, dan `DB_PASSWORD`. Nilai default pada compose hanya untuk development lokal; ganti kredensial sebelum deployment. Skema, seed contoh Cek Dulu, dan seed admin dibuat idempoten oleh `SchemaInitializer`. Database H2 lama di `data/cekdulu` tidak dihapus atau dimigrasikan otomatis.

Foto profil berada di `uploads/profile-photos/` dan disajikan melalui `/uploads/**`. Untuk deployment, siapkan storage persisten yang sesuai dengan platform; jangan mengandalkan filesystem sementara.

### Provider AI

`AI_PROVIDER=mock` menjadi default dan tidak memerlukan kunci API. Untuk endpoint OpenAI-compatible:

```text
AI_PROVIDER=openai
OPENAI_ENDPOINT=https://api.openai.com/v1/chat/completions
OPENAI_KEY=<simpan sebagai environment secret>
OPENAI_MODEL=gpt-4o-mini
```

Jangan menaruh kunci API di source code atau mengirimkannya ke Git.

## Pengujian dan coverage

Jalankan seluruh tes:

```powershell
.\mvnw.cmd test
```

Laporan JaCoCo dibuat di `target/site/jacoco/`. Tes mencakup domain, use case, penyimpanan JDBC, keamanan API, dan foto profil. `pom.xml` sudah menetapkan target coverage 100% untuk instruction, branch, line, method, dan class; halaman Vaadin serta auth framework dikecualikan sesuai panduan.

**Status verifikasi terakhir (10 Desember 2026):** `.\mvnw.cmd clean test` lulus dengan 82 tes. `.\mvnw.cmd verify` berhasil mengompilasi, menjalankan seluruh tes, dan membangun JAR, tetapi gagal pada gate JaCoCo: instruction 95,78%, branch 85,93%, line 95,32%, method 94,81%, dan class 100% (target masing-masing 100%). Jadi build belum lulus gate coverage; jangan melewati gate atau mengklaim proyek sudah sepenuhnya memenuhi target.

Tes UI menggunakan Karibu Testing 2.7.3 untuk memverifikasi ID field login yang dipakai dalam pengujian UI.

## Jenkins, SonarQube, Trivy dan Delcom

`Jenkinsfile` mendefinisikan delapan stage: Checkout, Build & Test, Trivy, SonarQube Analysis, Quality Gate, Package, Publish, dan Deploy. Sebelum mengaktifkan pipeline:

1. Siapkan Jenkins dengan Java 25, Trivy, plugin SonarQube Scanner, plugin Pipeline: Stage View dan Credentials Binding; daftarkan instalasi SonarQube bernama `SonarQube` dan tool `SonarScanner`.
2. Tambahkan credential secret text Jenkins `delcom-deploy-token`. Isi `URL_REDEPLOY`, `URL_PROGRESS`, `WEBSITE_ID`, `ARTIFACT_URL`, serta opsional `MAVEN_LOCAL_REPO` sebagai environment job.
3. Pastikan `ARTIFACT_URL` dapat diakses oleh Delcom dan sesuaikan bentuk request/status pada stage Deploy dengan kontrak API yang diberikan halaman Detail Website Delcom. Pipeline saat ini mengirim `website_id` dan `artifact_url`, lalu menganggap status `SUCCESS`/`COMPLETED`/`DEPLOYED` sebagai sukses; format aktual Delcom perlu dikonfirmasi sebelum deploy.
4. Ganti `sonar.projectKey` di `sonar-project.properties` dengan key kelas yang diwajibkan pengajar. Konfigurasi Quality Gate dilakukan di server SonarQube.
5. Atur webhook GitHub dan job Jenkins pada branch `main`; simpan seluruh token/password hanya di Jenkins Credentials atau environment secret.

Trivy akan menggagalkan pipeline jika menemukan kerentanan HIGH/CRITICAL. Deployment publik belum dapat diverifikasi tanpa endpoint/token Delcom dan konfigurasi service PostgreSQL.

## REST API

API menggunakan HTTP Basic:

- `POST /api/v1/periksa` — contoh body: `{"jenis":"PESAN_TEKS","isi":"Pesan yang ingin diperiksa","mode":"SEDERHANA"}`
- `GET /api/v1/periksa/riwayat` dan `DELETE /api/v1/periksa/riwayat/{id}`
- `GET/POST /api/v1/admin/pola`, `DELETE /api/v1/admin/pola/{id}`
- `GET /api/v1/edukasi`
- `GET/POST /api/v1/keluarga`, `GET /api/v1/keluarga/permintaan`, `POST /api/v1/keluarga/{id}/putusan`
- `GET /api/v1/notifikasi`, `PATCH /api/v1/notifikasi/{id}/dibaca`

`/api/v1/admin/**` memerlukan peran ADMIN. Jangan mengirim kredensial melalui koneksi HTTP yang tidak terenkripsi di lingkungan publik.

## Referensi desain

Tampilan mengambil inspirasi umum dari [referensi Dribbble](https://dribbble.com/shots/27635519-AI-Scam-Protection-App-Call-Message-Security-Mobile-App); aset aslinya tidak disalin. Cek Dulu tidak melakukan penyaringan panggilan telepon.
