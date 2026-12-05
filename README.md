# WishWash - Sistem Informasi Laundry (JavaFX, MVC)

Aplikasi desktop untuk mengelola pesanan laundry. Dibuat untuk mata kuliah Pemrograman Berorientasi Objek,
S1 Sistem Informasi, Universitas Lampung. Dikerjakan oleh **Rista Aprilia (2517052036)**, kelas SI-A.

## Deskripsi Aplikasi

WishWash punya dua peran pengguna:

- **Pelanggan**: registrasi dan login, melihat daftar layanan, menghitung perkiraan biaya dan estimasi selesai,
  membuat pesanan, serta memantau riwayat pesanan.
- **Admin**: mengelola layanan (tambah, ubah harga/durasi, hapus), mengatur jam operasional, mengoreksi berat,
  memajukan status cucian, mencatat pembayaran, dan melihat laporan pendapatan.

Akun admin bawaan: **No. HP `0800`**, **kata sandi `admin123`**.

Aturan validasi input:

| Input | Aturan |
|---|---|
| Nama pengguna dan nama layanan | Berupa teks (huruf, spasi, titik, apostrof, strip), 3-40 karakter, **tanpa angka** |
| No. HP | Diawali `08`, total 10-13 digit, belum terdaftar |
| Kata sandi | Minimal 4 karakter |
| Berat/jumlah, harga, durasi | Angka lebih dari 0 |
| Jam operasional | Jam buka 0-23, jam tutup 1-24, jam buka lebih kecil dari jam tutup |
| Nama layanan | Tidak boleh kembar (huruf besar/kecil dianggap sama) |

Input yang salah memunculkan pop-up peringatan (`Alert`) dan tidak membuat program berhenti.

## Struktur MVC

```
src/main/java/com/mycompany/wishwash/
├── Main.java                  # titik masuk aplikasi (JavaFX Application)
├── model/                     # MODEL: data dan logika bisnis (tanpa JavaFX)
│   ├── WishWashModel.java     #   pintu masuk Model: login, registrasi, layanan, pesanan, laporan
│   ├── Pengguna, Pelanggan, Admin
│   ├── Layanan, LayananKiloan, LayananSatuan, JenisLayanan
│   ├── Pesanan, AntreanLaundry
│   ├── ValidasiInput.java     #   semua aturan validasi
│   ├── KataSandi.java         #   kata sandi ter-hash (SHA-256 + salt)
│   └── PenyimpananData, PenyimpananCsv, PenyimpananException   # penyimpanan data ke CSV
├── view/                      # VIEW: tampilan saja, tanpa logika bisnis
│   ├── LoginView, RegistrasiView, PelangganView, AdminView
│   └── Komponen, Format, DialogHelper
└── controller/                # CONTROLLER: penghubung View dan Model
    ├── MainController.java    #   perpindahan halaman
    └── LoginController, RegistrasiController, PelangganController, AdminController
src/test/java/com/mycompany/wishwash/model/   # unit test JUnit 5 untuk Model
```

Alur singkat: pengguna menekan tombol di **View**, **Controller** menangkap aksinya (`setOnAction`),
membaca input dari View, meminta **Model** memproses (dan memvalidasi) data, lalu menampilkan hasilnya
kembali ke View. Model tidak mengenal View, dan View tidak berisi rumus perhitungan.

Konsep OOP yang dipakai: inheritance (`Pengguna` -> `Pelanggan`/`Admin`, `Layanan` -> `LayananKiloan`/`LayananSatuan`),
polymorphism (`hitungBiaya`, `getPeran`, `JenisLayanan.buat`), abstraction (kelas abstrak), dan encapsulation
(atribut `private` dengan getter/setter yang memvalidasi).

## Penyimpanan Data (CSV)

Data aplikasi tersimpan otomatis di folder `data/` (di folder project, dibuat otomatis) setiap kali ada
perubahan, sehingga tidak hilang saat aplikasi ditutup:

| Berkas | Isi |
|---|---|
| `pengguna.csv` | Admin dan pelanggan (kata sandi disimpan sebagai hash, bukan teks asli) |
| `layanan.csv` | Daftar layanan beserta harga dan durasi |
| `pesanan.csv` | Seluruh pesanan, status, dan pembayaran |
| `pengaturan.csv` | Jam operasional |

- Saat pertama kali dijalankan (belum ada folder `data/`), aplikasi dimulai dengan akun admin dan lima layanan bawaan.
- Untuk mengembalikan data ke kondisi awal, tutup aplikasi lalu hapus folder `data/`.
- Jika berkas CSV rusak, folder `data/` dipindahkan menjadi `data-rusak-<waktu>/` dan aplikasi dimulai dengan data baru
  (data lama tidak tertimpa).
- Folder `data/` masuk `.gitignore`, jadi tidak ikut ter-push ke GitHub.

## Prasyarat

- JDK 11 atau lebih baru (diuji dengan JDK 21)
- Apache Maven 3.8 atau lebih baru (atau NetBeans dengan Maven bawaan)
- Koneksi internet saat pertama kali build (mengunduh JavaFX dan JUnit)

## Cara Menjalankan Program

Lewat terminal, dari folder yang berisi `pom.xml`:

```
mvn clean javafx:run
```

Lewat NetBeans: buka project, lalu klik **Run Project** (F6).

## Cara Menjalankan Pengujian

Lewat terminal:

```
mvn test
```

Lewat NetBeans: klik kanan project, lalu pilih **Test** (Alt+F6). Hasilnya tampil di jendela Test Results.

Pengujian mencakup skenario normal, kasus batas, dan exception pada lapisan Model:
validasi input, perhitungan biaya, status pesanan, estimasi jam kerja, login/registrasi, layanan, laporan,
hash kata sandi, serta penyimpanan dan pemuatan data CSV (termasuk berkas yang rusak).
