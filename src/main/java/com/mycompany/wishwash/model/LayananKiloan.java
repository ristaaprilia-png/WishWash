package com.mycompany.wishwash.model;

/** Layanan yang dihitung per kilogram. */
public class LayananKiloan extends Layanan {
    private static final String SATUAN = "kg";

    /**
     * Membuat layanan kiloan.
     *
     * @param nama      nama layanan
     * @param harga     harga per kg
     * @param durasiJam durasi pengerjaan dalam jam
     */
    public LayananKiloan(String nama, double harga, int durasiJam) {
        super(nama, harga, durasiJam);
    }

    /**
     * Menghitung biaya berdasarkan berat.
     *
     * @param berat berat cucian dalam kg
     * @return harga per kg dikali berat
     */
    @Override
    public double hitungBiaya(double berat) {
        return getHarga() * berat;
    }

    @Override
    public JenisLayanan getJenis() {
        return JenisLayanan.KILOAN;
    }

    @Override
    public String getSatuan() {
        return SATUAN;
    }
}
