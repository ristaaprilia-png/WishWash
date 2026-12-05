package com.mycompany.wishwash.model;

/** Layanan yang dihitung per item (misalnya selimut atau jaket). */
public class LayananSatuan extends Layanan {
    private static final String SATUAN = "item";

    /**
     * Membuat layanan satuan.
     *
     * @param nama      nama layanan
     * @param harga     harga per item
     * @param durasiJam durasi pengerjaan dalam jam
     */
    public LayananSatuan(String nama, double harga, int durasiJam) {
        super(nama, harga, durasiJam);
    }

    /**
     * Menghitung biaya berdasarkan banyak item (pecahan dibulatkan ke atas).
     *
     * @param jumlahItem banyak item
     * @return harga per item dikali jumlah item yang dibulatkan ke atas
     */
    @Override
    public double hitungBiaya(double jumlahItem) {
        return getHarga() * Math.ceil(jumlahItem);
    }

    @Override
    public JenisLayanan getJenis() {
        return JenisLayanan.SATUAN;
    }

    @Override
    public String getSatuan() {
        return SATUAN;
    }
}
