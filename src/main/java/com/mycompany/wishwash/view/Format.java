package com.mycompany.wishwash.view;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Pengubah nilai (uang dan waktu) menjadi teks yang ditampilkan di layar. */
public final class Format {
    private static final DateTimeFormatter FORMAT_WAKTU = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Format() {
    }

    /**
     * Mengubah angka menjadi teks rupiah.
     *
     * @param nilai jumlah uang
     * @return teks seperti "Rp36.000"
     */
    public static String rupiah(double nilai) {
        return String.format("Rp%,.0f", nilai);
    }

    /**
     * Mengubah waktu menjadi teks tanggal dan jam.
     *
     * @param waktu waktu yang ditampilkan (boleh {@code null})
     * @return teks "dd/MM/yyyy HH:mm", atau "-" jika waktu kosong
     */
    public static String waktu(LocalDateTime waktu) {
        return waktu == null ? "-" : waktu.format(FORMAT_WAKTU);
    }
}
