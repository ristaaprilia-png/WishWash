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

/** Tampilan halaman registrasi pelanggan baru. Hanya berisi komponen visual. */
public class RegistrasiView {
    private static final double JARAK = 10;

    private final VBox root;
    private final TextField inputNama = new TextField();
    private final TextField inputNoHp = new TextField();
    private final PasswordField inputSandi = new PasswordField();
    private final Button btnSimpan = new Button("Daftar");
    private final Button btnKembali = new Button("Kembali");

    /** Menyusun seluruh komponen halaman registrasi. */
    public RegistrasiView() {
        inputNama.setPromptText("Nama lengkap (huruf)");
        inputNoHp.setPromptText("08xxxxxxxxxx");
        inputSandi.setPromptText("Minimal 4 karakter");

        GridPane form = new GridPane();
        form.setHgap(JARAK);
        form.setVgap(JARAK);
        form.setAlignment(Pos.CENTER);
        form.add(new Label("Nama"), 0, 0);
        form.add(inputNama, 1, 0);
        form.add(new Label("No. HP"), 0, 1);
        form.add(inputNoHp, 1, 1);
        form.add(new Label("Kata sandi"), 0, 2);
        form.add(inputSandi, 1, 2);
        form.add(new HBox(JARAK, btnSimpan, btnKembali), 1, 3);

        root = new VBox(2 * JARAK, Komponen.judul("Registrasi Pelanggan"), form);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(3 * JARAK));
        root.setStyle(Komponen.TEMA);
    }

    /**
     * Mengambil tata letak utama untuk dipasang ke Scene.
     *
     * @return node akar halaman registrasi
     */
    public Parent getRoot() {
        return root;
    }

    /**
     * Mengambil isi kolom nama.
     *
     * @return teks nama
     */
    public String getNama() {
        return inputNama.getText();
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
     * Menentukan aksi saat tombol Daftar diklik.
     *
     * @param aksi kode yang dijalankan
     */
    public void setOnSimpan(Runnable aksi) {
        Komponen.aksi(btnSimpan, aksi);
    }

    /**
     * Menentukan aksi saat tombol Kembali diklik.
     *
     * @param aksi kode yang dijalankan
     */
    public void setOnKembali(Runnable aksi) {
        Komponen.aksi(btnKembali, aksi);
    }
}
