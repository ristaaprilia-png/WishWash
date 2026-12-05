package com.mycompany.wishwash.model;

/**
 * Layanan laundry (kelas abstrak). Cara menghitung biaya ditentukan oleh turunannya:
 * {@link LayananKiloan} dan {@link LayananSatuan}.
 */
public abstract class Layanan {
    private final String nama;
    private double harga;
    private int durasiJam;

    /**
     * Membuat layanan baru dengan validasi.
     *
     * @param nama      nama layanan (teks, tanpa angka)
     * @param harga     harga per satuan (harus &gt; 0)
     * @param durasiJam lama pengerjaan dalam jam kerja (harus &gt; 0)
     * @throws IllegalArgumentException jika nama, harga, atau durasi tidak valid
     */
    protected Layanan(String nama, double harga, int durasiJam) {
        this.nama = ValidasiInput.validasiNama(nama, "Nama layanan");
        this.harga = ValidasiInput.pastikanPositif(harga, "Harga");
        this.durasiJam = ValidasiInput.pastikanPositif(durasiJam, "Durasi");
    }

    /**
     * Mengambil nama layanan.
     *
     * @return nama layanan
     */
    public String getNama() {
        return nama;
    }

    /**
     * Mengambil harga per satuan.
     *
     * @return harga per satuan
     */
    public double getHarga() {
        return harga;
    }

    /**
     * Mengubah harga per satuan.
     *
     * @param harga harga baru (harus &gt; 0)
     * @throws IllegalArgumentException jika harga tidak lebih dari 0
     */
    public void setHarga(double harga) {
        this.harga = ValidasiInput.pastikanPositif(harga, "Harga");
    }

    /**
     * Mengambil durasi pengerjaan.
     *
     * @return durasi dalam jam kerja
     */
    public int getDurasi() {
        return durasiJam;
    }

    /**
     * Mengubah durasi pengerjaan.
     *
     * @param durasiJam durasi baru dalam jam (harus &gt; 0)
     * @throws IllegalArgumentException jika durasi tidak lebih dari 0
     */
    public void setDurasi(int durasiJam) {
        this.durasiJam = ValidasiInput.pastikanPositif(durasiJam, "Durasi");
    }

    /**
     * Menghitung biaya untuk jumlah tertentu.
     *
     * @param jumlah berat (kg) atau banyaknya item, tergantung jenis layanan
     * @return total biaya dalam rupiah
     */
    public abstract double hitungBiaya(double jumlah);

    /**
     * Mengambil jenis layanan.
     *
     * @return {@link JenisLayanan#KILOAN} atau {@link JenisLayanan#SATUAN}
     */
    public abstract JenisLayanan getJenis();

    /**
     * Mengambil nama satuan layanan.
     *
     * @return "kg" atau "item"
     */
    public abstract String getSatuan();
}
