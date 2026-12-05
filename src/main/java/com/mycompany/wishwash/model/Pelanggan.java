package com.mycompany.wishwash.model;

/** Pengguna dengan peran pelanggan: dapat membuat dan memantau pesanan. */
public class Pelanggan extends Pengguna {

    /**
     * Membuat pelanggan baru.
     *
     * @param nama      nama lengkap
     * @param noHp      nomor HP
     * @param kataSandi kata sandi
     */
    public Pelanggan(String nama, String noHp, String kataSandi) {
        super(nama, noHp, kataSandi);
    }

    /**
     * Membuat pelanggan dari kata sandi yang sudah ter-hash (saat memuat data tersimpan).
     *
     * @param nama      nama lengkap
     * @param noHp      nomor HP
     * @param kataSandi kata sandi ter-hash
     */
    public Pelanggan(String nama, String noHp, KataSandi kataSandi) {
        super(nama, noHp, kataSandi);
    }

    @Override
    public String getPeran() {
        return "Pelanggan";
    }
}
