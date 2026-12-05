package com.mycompany.wishwash.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Tampilan halaman login. Hanya berisi komponen visual; tidak ada logika. */
public class LoginView {
    private static final double JARAK = 10;

    private final VBox root;
    private final TextField inputNoHp = new TextField();
    private final PasswordField inputSandi = new PasswordField();
    private final Button btnLogin = new Button("Login");
    private final Button btnDaftar = new Button("Registrasi Pelanggan");

    /** Menyusun seluruh komponen halaman login. */
    public LoginView() {
        inputNoHp.setPromptText("No. HP");
        inputSandi.setPromptText("Kata sandi");

        GridPane form = new GridPane();
        form.setHgap(JARAK);
        form.setVgap(JARAK);
        form.setAlignment(Pos.CENTER);
        form.add(new Label("No. HP"), 0, 0);
        form.add(inputNoHp, 1, 0);
        form.add(new Label("Kata sandi"), 0, 1);
        form.add(inputSandi, 1, 1);
        form.add(new HBox(JARAK, btnLogin, btnDaftar), 1, 2);

        root = new VBox(2 * JARAK, Komponen.judul("WISHWASH - Sistem Informasi Laundry"), form);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(3 * JARAK));
        root.setStyle(Komponen.TEMA);
    }

    /**
     * Mengambil tata letak utama untuk dipasang ke Scene.
     *
     * @return node akar halaman login
     */
    public Parent getRoot() {
        return root;
    }

    /**
     * Mengambil isi kolom No. HP.
     *
     * @return teks No. HP
     */
    public String getNoHp() {
        return inputNoHp.getText();
    }

    /**
     * Mengambil isi kolom kata sandi.
     *
     * @return teks kata sandi
     */
    public String getKataSandi() {
        return inputSandi.getText();
    }

    /**
     * Menentukan aksi saat tombol Login diklik.
     *
     * @param aksi kode yang dijalankan
     */
    public void setOnLogin(Runnable aksi) {
        Komponen.aksi(btnLogin, aksi);
    }

    /**
     * Menentukan aksi saat tombol Registrasi diklik.
     *
     * @param aksi kode yang dijalankan
     */
    public void setOnDaftar(Runnable aksi) {
        Komponen.aksi(btnDaftar, aksi);
    }
}
