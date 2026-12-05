package com.mycompany.wishwash.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Pintu masuk lapisan Model: menyimpan seluruh data (pengguna, layanan, pesanan, antrean)
 * dan menjalankan aturan bisnis WishWash. Kelas ini tidak mengenal tampilan (JavaFX).
 */
public class WishWashModel {
    private static final String PESAN_PILIH_LAYANAN = "Pilih layanan terlebih dahulu.";
    private static final String PESAN_PILIH_PESANAN = "Pilih pesanan terlebih dahulu.";

    private final List<Pengguna> daftarPengguna = new ArrayList<>();
    private final List<Layanan> daftarLayanan = new ArrayList<>();
    private final List<Pesanan> daftarPesanan = new ArrayList<>();
    private AntreanLaundry antrean = new AntreanLaundry();
    private PenyimpananData penyimpanan = model -> { };

    /** Membuat model berisi satu akun admin bawaan dan lima layanan awal. */
    public WishWashModel() {
        daftarPengguna.add(new Admin("Admin WishWash", "0800", "admin123"));
        daftarLayanan.add(new LayananKiloan("Cuci Kering", 6000, 3));
        daftarLayanan.add(new LayananKiloan("Cuci Setrika", 8000, 4));
        daftarLayanan.add(new LayananKiloan("Setrika Saja", 5000, 2));
        daftarLayanan.add(new LayananSatuan("Selimut", 25000, 5));
        daftarLayanan.add(new LayananSatuan("Jaket", 15000, 3));
    }

    // ===== Penyimpanan =====

    /**
     * Memasang penyimpanan data. Setelah dipasang, setiap perubahan data disimpan otomatis.
     *
     * @param penyimpanan penyimpanan yang dipakai
     * @throws IllegalArgumentException jika penyimpanan kosong
     */
    public void setPenyimpanan(PenyimpananData penyimpanan) {
        if (penyimpanan == null) {
            throw new IllegalArgumentException("Penyimpanan data wajib ada.");
        }
        this.penyimpanan = penyimpanan;
    }

    /**
     * Menyimpan seluruh data sekarang juga.
     *
     * @throws PenyimpananException jika penyimpanan gagal
     */
    public void simpanData() {
        penyimpanan.simpan(this);
    }

    /** Mengosongkan semua data sebelum diisi ulang dari penyimpanan. Hanya dipakai penyimpanan data. */
    void kosongkanData() {
        daftarPengguna.clear();
        daftarLayanan.clear();
        daftarPesanan.clear();
        antrean = new AntreanLaundry();
    }

    /** Memulihkan satu pengguna dari data tersimpan. */
    void pulihkanPengguna(Pengguna pengguna) {
        daftarPengguna.add(pengguna);
    }

    /** Memulihkan satu layanan dari data tersimpan. */
    void pulihkanLayanan(Layanan layanan) {
        daftarLayanan.add(layanan);
    }

    /** Memulihkan satu pesanan dari data tersimpan; pesanan yang masih dikerjakan masuk antrean lagi. */
    void pulihkanPesanan(Pesanan pesanan) {
        daftarPesanan.add(pesanan);
        if (pesanan.sedangDikerjakan()) {
            antrean.tambah(pesanan);
        }
    }

    /** Memulihkan jam operasional dari data tersimpan (harus dipanggil sebelum memulihkan pesanan). */
    void pulihkanJam(int buka, int tutup) {
        antrean.setJamOperasional(buka, tutup);
    }

    // ===== Akun =====

    /**
     * Mengambil seluruh pengguna.
     *
     * @return daftar pengguna (tidak dapat diubah langsung)
     */
    public List<Pengguna> getDaftarPengguna() {
        return Collections.unmodifiableList(daftarPengguna);
    }

    /**
     * Memeriksa login.
     *
     * @param noHp      nomor HP
     * @param kataSandi kata sandi
     * @return pengguna yang cocok, atau kosong jika nomor HP/kata sandi salah
     * @throws IllegalArgumentException jika nomor HP atau kata sandi kosong
     */
    public Optional<Pengguna> login(String noHp, String kataSandi) {
        if (noHp == null || noHp.trim().isEmpty() || kataSandi == null || kataSandi.isEmpty()) {
            throw new IllegalArgumentException("No. HP dan kata sandi wajib diisi.");
        }
        for (Pengguna p : daftarPengguna) {
            if (p.cekLogin(noHp.trim(), kataSandi)) {
                return Optional.of(p);
            }
        }
        return Optional.empty();
    }

    /**
     * Mendaftarkan pelanggan baru.
     *
     * @param nama      nama lengkap (teks, tanpa angka)
     * @param noHp      nomor HP (08xxxxxxxxxx)
     * @param kataSandi kata sandi (minimal 4 karakter)
     * @return pelanggan yang baru terdaftar
     * @throws IllegalArgumentException jika data tidak valid atau nomor HP sudah terdaftar
     */
    public Pelanggan registrasi(String nama, String noHp, String kataSandi) {
        String namaValid = ValidasiInput.validasiNama(nama, "Nama");
        String noHpValid = ValidasiInput.validasiNoHp(noHp);
        String sandiValid = ValidasiInput.validasiKataSandi(kataSandi);
        for (Pengguna p : daftarPengguna) {
            if (p.getNoHp().equals(noHpValid)) {
                throw new IllegalArgumentException("No. HP sudah terdaftar.");
            }
        }
        Pelanggan baru = new Pelanggan(namaValid, noHpValid, sandiValid);
        daftarPengguna.add(baru);
        simpanData();
        return baru;
    }

    // ===== Layanan =====

    /**
     * Mengambil seluruh layanan.
     *
     * @return daftar layanan (tidak dapat diubah langsung)
     */
    public List<Layanan> getDaftarLayanan() {
        return Collections.unmodifiableList(daftarLayanan);
    }

    /**
     * Menambah layanan baru.
     *
     * @param jenis     jenis layanan (kiloan/satuan)
     * @param nama      nama layanan (teks, tanpa angka, tidak boleh kembar)
     * @param harga     harga per satuan
     * @param durasiJam durasi pengerjaan dalam jam
     * @return layanan yang ditambahkan
     * @throws IllegalArgumentException jika data tidak valid atau nama layanan sudah ada
     */
    public Layanan tambahLayanan(JenisLayanan jenis, String nama, double harga, int durasiJam) {
        if (jenis == null) {
            throw new IllegalArgumentException("Jenis layanan wajib dipilih.");
        }
        Layanan baru = jenis.buat(nama, harga, durasiJam);
        for (Layanan l : daftarLayanan) {
            if (l.getNama().equalsIgnoreCase(baru.getNama())) {
                throw new IllegalArgumentException("Layanan dengan nama itu sudah ada.");
            }
        }
        daftarLayanan.add(baru);
        simpanData();
        return baru;
    }

    /**
     * Mengubah harga dan durasi layanan, lalu menghitung ulang estimasi antrean.
     *
     * @param layanan   layanan yang diubah
     * @param harga     harga baru
     * @param durasiJam durasi baru dalam jam
     * @throws IllegalArgumentException jika layanan kosong atau harga/durasi tidak valid
     */
    public void ubahLayanan(Layanan layanan, double harga, int durasiJam) {
        if (layanan == null) {
            throw new IllegalArgumentException(PESAN_PILIH_LAYANAN);
        }
        ValidasiInput.pastikanPositif(harga, "Harga");
        ValidasiInput.pastikanPositif(durasiJam, "Durasi");
        layanan.setHarga(harga);
        layanan.setDurasi(durasiJam);
        antrean.perbaruiEstimasi();
        simpanData();
    }

    /**
     * Menghapus layanan dari daftar.
     *
     * @param layanan layanan yang dihapus
     * @throws IllegalArgumentException jika layanan kosong
     */
    public void hapusLayanan(Layanan layanan) {
        if (layanan == null) {
            throw new IllegalArgumentException(PESAN_PILIH_LAYANAN);
        }
        daftarLayanan.remove(layanan);
        simpanData();
    }

    // ===== Pesanan =====

    /**
     * Menghitung perkiraan biaya sebelum memesan.
     *
     * @param layanan layanan yang dipilih
     * @param jumlah  berat (kg) atau banyak item
     * @return perkiraan biaya dalam rupiah
     * @throws IllegalArgumentException jika layanan kosong atau jumlah tidak lebih dari 0
     */
    public double perkiraanBiaya(Layanan layanan, double jumlah) {
        if (layanan == null) {
            throw new IllegalArgumentException(PESAN_PILIH_LAYANAN);
        }
        return layanan.hitungBiaya(ValidasiInput.pastikanPositif(jumlah, "Berat/jumlah"));
    }

    /**
     * Menghitung perkiraan waktu selesai jika layanan dipesan sekarang.
     *
     * @param layanan layanan yang dipilih
     * @return perkiraan waktu selesai
     * @throws IllegalArgumentException jika layanan kosong
     */
    public LocalDateTime perkiraanSelesai(Layanan layanan) {
        if (layanan == null) {
            throw new IllegalArgumentException(PESAN_PILIH_LAYANAN);
        }
        return antrean.hitungEstimasiBaru(layanan);
    }

    /**
     * Membuat pesanan dan memasukkannya ke antrean.
     *
     * @param pelanggan pemesan
     * @param layanan   layanan yang dipesan
     * @param jumlah    berat (kg) atau banyak item
     * @return pesanan yang dibuat
     * @throws IllegalArgumentException jika layanan kosong atau jumlah tidak valid
     */
    public Pesanan buatPesanan(Pelanggan pelanggan, Layanan layanan, double jumlah) {
        if (layanan == null) {
            throw new IllegalArgumentException(PESAN_PILIH_LAYANAN);
        }
        Pesanan pesanan = new Pesanan(pelanggan, layanan, jumlah);
        daftarPesanan.add(pesanan);
        antrean.tambah(pesanan);
        simpanData();
        return pesanan;
    }

    /**
     * Mengambil pesanan milik satu pelanggan (estimasi diperbarui lebih dulu).
     *
     * @param pelanggan pemilik pesanan
     * @return daftar pesanan pelanggan tersebut
     */
    public List<Pesanan> getPesananPelanggan(Pelanggan pelanggan) {
        antrean.perbaruiEstimasi();
        List<Pesanan> milik = new ArrayList<>();
        for (Pesanan p : daftarPesanan) {
            if (p.getPelanggan() == pelanggan) {
                milik.add(p);
            }
        }
        return milik;
    }

    /**
     * Mengambil semua pesanan (estimasi diperbarui lebih dulu).
     *
     * @return daftar seluruh pesanan
     */
    public List<Pesanan> getSemuaPesanan() {
        antrean.perbaruiEstimasi();
        return Collections.unmodifiableList(daftarPesanan);
    }

    /**
     * Mengoreksi berat/jumlah pesanan hasil timbang ulang.
     *
     * @param pesanan pesanan yang dikoreksi
     * @param jumlah  jumlah baru
     * @throws IllegalArgumentException jika pesanan kosong atau jumlah tidak valid
     */
    public void koreksiJumlah(Pesanan pesanan, double jumlah) {
        pastikanPesananDipilih(pesanan).setJumlah(jumlah);
        simpanData();
    }

    /**
     * Memajukan status pesanan; jika sudah tidak dikerjakan, pesanan keluar dari antrean.
     *
     * @param pesanan pesanan yang dimajukan
     * @return {@code true} jika status maju, {@code false} jika pesanan sudah selesai
     * @throws IllegalArgumentException jika pesanan kosong
     */
    public boolean lanjutkanStatus(Pesanan pesanan) {
        Pesanan p = pastikanPesananDipilih(pesanan);
        if (!p.lanjutStatus()) {
            return false;
        }
        if (!p.sedangDikerjakan()) {
            antrean.keluarkan(p);
        }
        simpanData();
        return true;
    }

    /**
     * Membalik status pembayaran pesanan (lunas menjadi belum lunas, dan sebaliknya).
     *
     * @param pesanan pesanan yang diubah
     * @throws IllegalArgumentException jika pesanan kosong
     */
    public void ubahStatusPembayaran(Pesanan pesanan) {
        Pesanan p = pastikanPesananDipilih(pesanan);
        p.setLunas(!p.isLunas());
        simpanData();
    }

    private Pesanan pastikanPesananDipilih(Pesanan pesanan) {
        if (pesanan == null) {
            throw new IllegalArgumentException(PESAN_PILIH_PESANAN);
        }
        return pesanan;
    }

    // ===== Jam operasional =====

    /**
     * Mengambil jam buka.
     *
     * @return jam buka (0-23)
     */
    public int getJamBuka() {
        return antrean.getJamBuka();
    }

    /**
     * Mengambil jam tutup.
     *
     * @return jam tutup (1-24)
     */
    public int getJamTutup() {
        return antrean.getJamTutup();
    }

    /**
     * Mengatur jam operasional.
     *
     * @param buka  jam buka (0-23)
     * @param tutup jam tutup (1-24)
     * @throws IllegalArgumentException jika rentang jam tidak valid
     */
    public void aturJamOperasional(int buka, int tutup) {
        antrean.setJamOperasional(buka, tutup);
        simpanData();
    }

    // ===== Laporan =====

    /**
     * Menghitung pendapatan dari pesanan lunas yang dibuat pada tanggal tertentu.
     *
     * @param tanggal tanggal pesanan dibuat
     * @return total pendapatan pada tanggal itu
     */
    public double hitungPendapatan(LocalDate tanggal) {
        double total = 0;
        for (Pesanan p : daftarPesanan) {
            if (p.isLunas() && p.getWaktuDibuat().toLocalDate().equals(tanggal)) {
                total += p.getBiaya();
            }
        }
        return total;
    }

    /**
     * Menghitung total pendapatan seluruh pesanan lunas.
     *
     * @return total pendapatan
     */
    public double hitungTotalPendapatan() {
        double total = 0;
        for (Pesanan p : daftarPesanan) {
            if (p.isLunas()) {
                total += p.getBiaya();
            }
        }
        return total;
    }

    /**
     * Menghitung banyaknya pesanan sejak aplikasi dijalankan.
     *
     * @return jumlah seluruh pesanan (lunas maupun belum)
     */
    public int getJumlahPesanan() {
        return daftarPesanan.size();
    }
}
