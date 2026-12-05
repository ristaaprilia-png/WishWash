package com.mycompany.wishwash.model;

/**
 * Pengguna aplikasi WishWash (kelas abstrak). Turunannya adalah {@link Pelanggan} dan {@link Admin}.
 */
public abstract class Pengguna {
    private final String nama;
    private final String noHp;
    private final KataSandi kataSandi;

    /**
     * Membuat pengguna baru.
     *
     * @param nama      nama lengkap pengguna
     * @param noHp      nomor HP (dipakai sebagai nama login)
     * @param kataSandi kata sandi
     */
    protected Pengguna(String nama, String noHp, String kataSandi) {
        this(nama, noHp, KataSandi.dariTeks(kataSandi));
    }

    /**
     * Membuat pengguna dari kata sandi yang sudah ter-hash (dipakai saat memuat data tersimpan).
     *
     * @param nama      nama lengkap pengguna
     * @param noHp      nomor HP (dipakai sebagai nama login)
     * @param kataSandi kata sandi ter-hash
     */
    protected Pengguna(String nama, String noHp, KataSandi kataSandi) {
        this.nama = nama;
        this.noHp = noHp;
        this.kataSandi = kataSandi;
    }

    /**
     * Mengambil nama pengguna.
     *
     * @return nama lengkap
     */
    public String getNama() {
        return nama;
    }

    /**
     * Mengambil nomor HP pengguna.
     *
     * @return nomor HP
     */
    public String getNoHp() {
        return noHp;
    }

    /**
     * Mencocokkan nomor HP dan kata sandi dengan data pengguna ini.
     *
     * @param noHp      nomor HP yang dimasukkan
     * @param kataSandi kata sandi yang dimasukkan
     * @return {@code true} jika keduanya cocok
     */
    public boolean cekLogin(String noHp, String kataSandi) {
        return this.noHp.equals(noHp) && this.kataSandi.cocok(kataSandi);
    }

    /**
     * Mengambil kata sandi dalam bentuk hash untuk disimpan ke berkas.
     *
     * @return teks berformat "salt:hash"
     */
    public String getSandiTersimpan() {
        return kataSandi.untukDisimpan();
    }

    /**
     * Mengambil nama peran pengguna.
     *
     * @return teks peran, misalnya "Admin" atau "Pelanggan"
     */
    public abstract String getPeran();
}
