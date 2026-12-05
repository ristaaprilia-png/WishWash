package com.mycompany.wishwash.view;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

/** Pembuat pop-up (Alert) yang seragam untuk seluruh aplikasi. */
public final class DialogHelper {

    private DialogHelper() {
    }

    /**
     * Menampilkan pop-up informasi.
     *
     * @param judul judul jendela pop-up
     * @param pesan isi pesan
     */
    public static void info(String judul, String pesan) {
        tampilkan(Alert.AlertType.INFORMATION, judul, pesan);
    }

    /**
     * Menampilkan pop-up peringatan (misalnya input kurang atau tidak valid).
     *
     * @param pesan isi peringatan
     */
    public static void peringatan(String pesan) {
        tampilkan(Alert.AlertType.WARNING, "Peringatan", pesan);
    }

    /**
     * Menampilkan pop-up kesalahan.
     *
     * @param judul judul jendela pop-up
     * @param pesan isi pesan kesalahan
     */
    public static void error(String judul, String pesan) {
        tampilkan(Alert.AlertType.ERROR, judul, pesan);
    }

    /**
     * Menampilkan pop-up konfirmasi Ya/Tidak.
     *
     * @param judul judul jendela pop-up
     * @param pesan pertanyaan konfirmasi
     * @return {@code true} jika pengguna memilih Ya
     */
    public static boolean konfirmasi(String judul, String pesan) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, pesan, ButtonType.YES, ButtonType.NO);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        return alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    private static void tampilkan(Alert.AlertType tipe, String judul, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }
}
