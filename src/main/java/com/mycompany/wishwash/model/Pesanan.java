package com.mycompany.wishwash.model;

import java.time.LocalDateTime;
import java.util.List;

/** Satu pesanan laundry milik seorang pelanggan beserta status pengerjaan dan pembayarannya. */
public class Pesanan {
    private static final List<String> TAHAP = List.of(
        "Diterima", "Dicuci", "Disetrika", "Siap Diambil", "Selesai");
    /** Tahap dengan indeks di bawah ini masih dikerjakan (masuk antrean). */
    private static final int INDEKS_SIAP_DIAMBIL = 3;
    private static final String AWALAN_NOMOR = "WW-";
    private static final String FORMAT_NOMOR = AWALAN_NOMOR + "%03d";

    private static int jumlahDibuat = 0;

    private String nomor;
    private final Pelanggan pelanggan;
    private final Layanan layanan;
    private LocalDateTime waktuDibuat;
    private double jumlah;
    private int indeksStatus = 0;
    private boolean lunas = false;
    private LocalDateTime estimasiSelesai;
    private LocalDateTime waktuMulai;

    /**
     * Membuat pesanan baru dengan status "Diterima" dan belum lunas.
     *
     * @param pelanggan pemilik pesanan
     * @param layanan   layanan yang dipesan
     * @param jumlah    berat (kg) atau banyak item (harus &gt; 0)
     * @throws IllegalArgumentException jika pelanggan/layanan kosong atau jumlah tidak lebih dari 0
     */
    public Pesanan(Pelanggan pelanggan, Layanan layanan, double jumlah) {
        if (pelanggan == null || layanan == null) {
            throw new IllegalArgumentException("Pelanggan dan layanan wajib ada.");
        }
        this.jumlah = ValidasiInput.pastikanPositif(jumlah, "Berat/jumlah");
        this.pelanggan = pelanggan;
        this.layanan = layanan;
        this.waktuDibuat = LocalDateTime.now();
        jumlahDibuat++;
        this.nomor = String.format(FORMAT_NOMOR, jumlahDibuat);
    }

    /**
     * Memulihkan identitas pesanan dari data tersimpan dan menyelaraskan penomoran berikutnya.
     * Hanya dipakai oleh penyimpanan data.
     */
    void pulihkanIdentitas(String nomorTersimpan, LocalDateTime waktuTersimpan) {
        if (nomorTersimpan == null || !nomorTersimpan.startsWith(AWALAN_NOMOR)) {
            throw new IllegalArgumentException("Nomor pesanan tidak valid: " + nomorTersimpan);
        }
        int urutan = Integer.parseInt(nomorTersimpan.substring(AWALAN_NOMOR.length()));
        this.nomor = nomorTersimpan;
        this.waktuDibuat = waktuTersimpan;
        jumlahDibuat = Math.max(jumlahDibuat, urutan);
    }

    /** Memulihkan tahap status dari data tersimpan. Hanya dipakai oleh penyimpanan data. */
    void pulihkanStatus(int indeks) {
        if (indeks < 0 || indeks >= TAHAP.size()) {
            throw new IllegalArgumentException("Status pesanan tidak valid: " + indeks);
        }
        this.indeksStatus = indeks;
    }

    /** Mengambil nomor urut tahap saat ini (untuk disimpan). Hanya dipakai oleh penyimpanan data. */
    int getIndeksStatus() {
        return indeksStatus;
    }

    /**
     * Mengambil nomor pesanan.
     *
     * @return nomor berformat WW-001, WW-002, dan seterusnya
     */
    public String getNomor() {
        return nomor;
    }

    /**
     * Mengambil pemilik pesanan.
     *
     * @return pelanggan pemesan
     */
    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    /**
     * Mengambil layanan yang dipesan.
     *
     * @return layanan pesanan ini
     */
    public Layanan getLayanan() {
        return layanan;
    }

    /**
     * Mengambil berat atau jumlah item.
     *
     * @return berat (kg) atau banyak item
     */
    public double getJumlah() {
        return jumlah;
    }

    /**
     * Mengoreksi berat/jumlah (misalnya setelah ditimbang ulang).
     *
     * @param jumlah jumlah baru (harus &gt; 0)
     * @throws IllegalArgumentException jika jumlah tidak lebih dari 0
     */
    public void setJumlah(double jumlah) {
        this.jumlah = ValidasiInput.pastikanPositif(jumlah, "Berat/jumlah");
    }

    /**
     * Menghitung biaya pesanan berdasarkan layanan dan jumlah saat ini.
     *
     * @return biaya dalam rupiah
     */
    public double getBiaya() {
        return layanan.hitungBiaya(jumlah);
    }

    /**
     * Mengambil status pengerjaan saat ini.
     *
     * @return salah satu dari Diterima, Dicuci, Disetrika, Siap Diambil, Selesai
     */
    public String getStatus() {
        return TAHAP.get(indeksStatus);
    }

    /**
     * Memajukan status ke tahap berikutnya.
     *
     * @return {@code true} jika status maju, {@code false} jika sudah "Selesai"
     */
    public boolean lanjutStatus() {
        if (indeksStatus < TAHAP.size() - 1) {
            indeksStatus++;
            return true;
        }
        return false;
    }

    /**
     * Menandakan apakah pesanan masih dikerjakan (belum "Siap Diambil").
     *
     * @return {@code true} jika masih dikerjakan
     */
    public boolean sedangDikerjakan() {
        return indeksStatus < INDEKS_SIAP_DIAMBIL;
    }

    /**
     * Mengecek status pembayaran.
     *
     * @return {@code true} jika sudah lunas
     */
    public boolean isLunas() {
        return lunas;
    }

    /**
     * Mengubah status pembayaran.
     *
     * @param lunas {@code true} jika sudah dibayar lunas
     */
    public void setLunas(boolean lunas) {
        this.lunas = lunas;
    }

    /**
     * Mengambil perkiraan waktu selesai.
     *
     * @return waktu estimasi, atau {@code null} jika belum dihitung
     */
    public LocalDateTime getEstimasiSelesai() {
        return estimasiSelesai;
    }

    /**
     * Mengatur perkiraan waktu selesai.
     *
     * @param estimasiSelesai waktu estimasi baru
     */
    public void setEstimasiSelesai(LocalDateTime estimasiSelesai) {
        this.estimasiSelesai = estimasiSelesai;
    }

    /**
     * Mengambil waktu pesanan dibuat.
     *
     * @return waktu pembuatan pesanan
     */
    public LocalDateTime getWaktuDibuat() {
        return waktuDibuat;
    }

    /**
     * Mengambil waktu pengerjaan dimulai.
     *
     * @return waktu mulai, atau {@code null} jika belum dikerjakan
     */
    public LocalDateTime getWaktuMulai() {
        return waktuMulai;
    }

    /**
     * Mengatur waktu pengerjaan dimulai.
     *
     * @param waktuMulai waktu mulai pengerjaan
     */
    public void setWaktuMulai(LocalDateTime waktuMulai) {
        this.waktuMulai = waktuMulai;
    }
}
