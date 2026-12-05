package com.mycompany.wishwash.model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * Kata sandi yang disimpan dalam bentuk hash SHA-256 dengan salt acak,
 * sehingga teks aslinya tidak pernah disimpan di memori maupun di berkas.
 */
public final class KataSandi {
    private static final String ALGORITMA = "SHA-256";
    private static final String PEMISAH = ":";
    private static final int PANJANG_SALT_BYTE = 16;
    private static final int BAGIAN_TERSIMPAN = 2;

    private final String salt;
    private final String hash;

    private KataSandi(String salt, String hash) {
        this.salt = salt;
        this.hash = hash;
    }

    /**
     * Membuat kata sandi baru dari teks asli (salt dibuat acak).
     *
     * @param teks kata sandi asli
     * @return kata sandi ter-hash
     * @throws IllegalArgumentException jika teks kosong
     */
    public static KataSandi dariTeks(String teks) {
        if (teks == null || teks.isEmpty()) {
            throw new IllegalArgumentException("Kata sandi wajib diisi.");
        }
        byte[] acak = new byte[PANJANG_SALT_BYTE];
        new SecureRandom().nextBytes(acak);
        String salt = keHeks(acak);
        return new KataSandi(salt, hitungHash(salt, teks));
    }

    /**
     * Memulihkan kata sandi dari bentuk yang tersimpan di berkas.
     *
     * @param tersimpan teks hasil {@link #untukDisimpan()}
     * @return kata sandi ter-hash
     * @throws IllegalArgumentException jika formatnya salah
     */
    public static KataSandi dariTersimpan(String tersimpan) {
        String[] bagian = tersimpan == null ? new String[0] : tersimpan.split(PEMISAH, -1);
        if (bagian.length != BAGIAN_TERSIMPAN || bagian[0].isEmpty() || bagian[1].isEmpty()) {
            throw new IllegalArgumentException("Format kata sandi tersimpan tidak valid.");
        }
        return new KataSandi(bagian[0], bagian[1]);
    }

    /**
     * Mencocokkan teks yang diketik pengguna dengan kata sandi ini.
     *
     * @param teks kata sandi yang diketik
     * @return {@code true} jika cocok
     */
    public boolean cocok(String teks) {
        if (teks == null) {
            return false;
        }
        byte[] seharusnya = hash.getBytes(StandardCharsets.UTF_8);
        byte[] dihitung = hitungHash(salt, teks).getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(seharusnya, dihitung);
    }

    /**
     * Mengubah kata sandi menjadi teks untuk disimpan ke berkas.
     *
     * @return teks berformat "salt:hash"
     */
    public String untukDisimpan() {
        return salt + PEMISAH + hash;
    }

    private static String hitungHash(String salt, String teks) {
        try {
            MessageDigest digest = MessageDigest.getInstance(ALGORITMA);
            return keHeks(digest.digest((salt + teks).getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(ALGORITMA + " tidak tersedia di JVM ini.", e);
        }
    }

    private static String keHeks(byte[] data) {
        StringBuilder hasil = new StringBuilder();
        for (byte b : data) {
            hasil.append(String.format("%02x", b));
        }
        return hasil.toString();
    }
}
