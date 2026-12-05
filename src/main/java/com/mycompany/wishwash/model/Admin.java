package com.mycompany.wishwash.model;

/** Pengguna dengan peran admin: mengelola layanan, jam operasional, pesanan, dan laporan. */
public class Admin extends Pengguna {

    /**
     * Membuat admin baru.
     *
     * @param nama      nama lengkap
     * @param noHp      nomor HP / nama login
     * @param kataSandi kata sandi
     */
    public Admin(String nama, String noHp, String kataSandi) {
        super(nama, noHp, kataSandi);
    }

    /**
     * Membuat admin dari kata sandi yang sudah ter-hash (saat memuat data tersimpan).
     *
     * @param nama      nama lengkap
     * @param noHp      nomor HP
     * @param kataSandi kata sandi ter-hash
     */
    public Admin(String nama, String noHp, KataSandi kataSandi) {
        super(nama, noHp, kataSandi);
    }

    @Override
    public String getPeran() {
        return "Admin";
    }
}
