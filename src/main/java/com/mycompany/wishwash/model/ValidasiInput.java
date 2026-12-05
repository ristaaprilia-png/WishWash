package com.mycompany.wishwash.model;

import java.util.regex.Pattern;

/**
 * Kumpulan aturan validasi input yang dipakai oleh seluruh lapisan Model.
 * Semua method melempar {@link IllegalArgumentException} dengan pesan yang
 * siap ditampilkan ke pengguna jika input tidak valid.
 */
public final class ValidasiInput {

    /** Panjang minimum nama (pengguna maupun layanan). */
    public static final int PANJANG_NAMA_MIN = 3;
    /** Panjang maksimum nama (pengguna maupun layanan). */
    public static final int PANJANG_NAMA_MAKS = 40;
    /** Panjang minimum kata sandi. */
    public static final int PANJANG_SANDI_MIN = 4;

    /** Nama harus diawali huruf dan hanya berisi huruf, spasi, titik, apostrof, atau strip. */
    private static final Pattern POLA_NAMA = Pattern.compile("^\\p{L}[\\p{L} .'-]*$");
    /** Nomor HP Indonesia: diawali 08 lalu 8-11 digit. */
    private static final Pattern POLA_NO_HP = Pattern.compile("^08\\d{8,11}$");

    private ValidasiInput() {
    }

    /**
     * Memvalidasi nama berupa teks (tidak boleh kosong dan tidak boleh mengandung angka).
     *
     * @param teks  nama yang diketik pengguna
     * @param label nama kolom, dipakai pada pesan kesalahan (misalnya "Nama layanan")
     * @return nama yang sudah dirapikan (spasi di tepi dibuang)
     * @throws IllegalArgumentException jika kosong, terlalu pendek/panjang, atau mengandung angka/simbol
     */
    public static String validasiNama(String teks, String label) {
        String nama = teks == null ? "" : teks.trim();
        if (nama.isEmpty()) {
            throw new IllegalArgumentException(label + " wajib diisi.");
        }
        if (nama.length() < PANJANG_NAMA_MIN || nama.length() > PANJANG_NAMA_MAKS) {
            throw new IllegalArgumentException(label + " harus terdiri dari " + PANJANG_NAMA_MIN
                + "-" + PANJANG_NAMA_MAKS + " karakter.");
        }
        if (!POLA_NAMA.matcher(nama).matches()) {
            throw new IllegalArgumentException(label + " harus berupa teks (huruf dan spasi), tanpa angka.");
        }
        return nama;
    }

    /**
     * Memvalidasi nomor HP.
     *
     * @param teks nomor HP yang diketik pengguna
     * @return nomor HP yang sudah dirapikan
     * @throws IllegalArgumentException jika kosong atau formatnya bukan 08xxxxxxxxxx (10-13 digit)
     */
    public static String validasiNoHp(String teks) {
        String noHp = teks == null ? "" : teks.trim();
        if (noHp.isEmpty()) {
            throw new IllegalArgumentException("No. HP wajib diisi.");
        }
        if (!POLA_NO_HP.matcher(noHp).matches()) {
            throw new IllegalArgumentException("No. HP harus berupa angka, diawali 08, dan 10-13 digit.");
        }
        return noHp;
    }

    /**
     * Memvalidasi kata sandi.
     *
     * @param sandi kata sandi yang diketik pengguna
     * @return kata sandi apa adanya
     * @throws IllegalArgumentException jika kosong atau kurang dari {@value #PANJANG_SANDI_MIN} karakter
     */
    public static String validasiKataSandi(String sandi) {
        if (sandi == null || sandi.isEmpty()) {
            throw new IllegalArgumentException("Kata sandi wajib diisi.");
        }
        if (sandi.length() < PANJANG_SANDI_MIN) {
            throw new IllegalArgumentException("Kata sandi minimal " + PANJANG_SANDI_MIN + " karakter.");
        }
        return sandi;
    }

    /**
     * Mengubah teks menjadi angka desimal yang lebih besar dari 0.
     *
     * @param teks  teks yang diketik pengguna (boleh memakai koma sebagai pemisah desimal)
     * @param label nama kolom untuk pesan kesalahan
     * @return nilai angka yang valid
     * @throws IllegalArgumentException jika kosong, bukan angka, atau tidak lebih dari 0
     */
    public static double parseAngkaPositif(String teks, String label) {
        if (teks == null || teks.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " wajib diisi.");
        }
        double nilai;
        try {
            nilai = Double.parseDouble(teks.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " harus berupa angka.", e);
        }
        if (Double.isNaN(nilai) || Double.isInfinite(nilai)) {
            throw new IllegalArgumentException(label + " harus berupa angka.");
        }
        return pastikanPositif(nilai, label);
    }

    /**
     * Mengubah teks menjadi bilangan bulat (boleh 0 atau negatif).
     *
     * @param teks  teks yang diketik pengguna
     * @param label nama kolom untuk pesan kesalahan
     * @return bilangan bulat hasil konversi
     * @throws IllegalArgumentException jika kosong atau bukan bilangan bulat
     */
    public static int parseBilanganBulat(String teks, String label) {
        if (teks == null || teks.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " wajib diisi.");
        }
        try {
            return Integer.parseInt(teks.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " harus berupa bilangan bulat.", e);
        }
    }

    /**
     * Mengubah teks menjadi bilangan bulat yang lebih besar dari 0.
     *
     * @param teks  teks yang diketik pengguna
     * @param label nama kolom untuk pesan kesalahan
     * @return bilangan bulat positif
     * @throws IllegalArgumentException jika kosong, bukan bilangan bulat, atau tidak lebih dari 0
     */
    public static int parseBilanganBulatPositif(String teks, String label) {
        return pastikanPositif(parseBilanganBulat(teks, label), label);
    }

    /**
     * Memastikan nilai desimal lebih besar dari 0.
     *
     * @param nilai nilai yang diperiksa
     * @param label nama besaran untuk pesan kesalahan
     * @return nilai yang sama jika valid
     * @throws IllegalArgumentException jika nilai tidak lebih dari 0
     */
    public static double pastikanPositif(double nilai, String label) {
        if (nilai <= 0) {
            throw new IllegalArgumentException(label + " harus lebih dari 0.");
        }
        return nilai;
    }

    /**
     * Memastikan bilangan bulat lebih besar dari 0.
     *
     * @param nilai nilai yang diperiksa
     * @param label nama besaran untuk pesan kesalahan
     * @return nilai yang sama jika valid
     * @throws IllegalArgumentException jika nilai tidak lebih dari 0
     */
    public static int pastikanPositif(int nilai, String label) {
        if (nilai <= 0) {
            throw new IllegalArgumentException(label + " harus lebih dari 0.");
        }
        return nilai;
    }
}
