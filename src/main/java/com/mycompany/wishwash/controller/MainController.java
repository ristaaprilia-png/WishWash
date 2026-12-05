package com.mycompany.wishwash.controller;

import com.mycompany.wishwash.model.Admin;
import com.mycompany.wishwash.model.Pelanggan;
import com.mycompany.wishwash.model.Pengguna;
import com.mycompany.wishwash.model.WishWashModel;
import com.mycompany.wishwash.view.AdminView;
import com.mycompany.wishwash.view.LoginView;
import com.mycompany.wishwash.view.PelangganView;
import com.mycompany.wishwash.view.RegistrasiView;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Pengatur perpindahan antar halaman: membuat View dan Controller tiap halaman. */
public class MainController {
    private static final double LEBAR_LOGIN = 520;
    private static final double TINGGI_LOGIN = 320;
    private static final double TINGGI_REGISTRASI = 360;
    private static final double LEBAR_PELANGGAN = 900;
    private static final double TINGGI_PELANGGAN = 520;
    private static final double LEBAR_ADMIN = 1000;
    private static final double TINGGI_ADMIN = 560;

    private final Stage stage;
    private final WishWashModel model;

    /**
     * Membuat pengatur halaman.
     *
     * @param stage jendela utama aplikasi
     * @param model data dan logika bisnis aplikasi
     */
    public MainController(Stage stage, WishWashModel model) {
        this.stage = stage;
        this.model = model;
    }

    /** Menampilkan halaman login. */
    public void tampilLogin() {
        LoginView view = new LoginView();
        new LoginController(view, model, this);
        tampilkan(view.getRoot(), LEBAR_LOGIN, TINGGI_LOGIN);
    }

    /** Menampilkan halaman registrasi pelanggan. */
    public void tampilRegistrasi() {
        RegistrasiView view = new RegistrasiView();
        new RegistrasiController(view, model, this);
        tampilkan(view.getRoot(), LEBAR_LOGIN, TINGGI_REGISTRASI);
    }

    /**
     * Menampilkan menu sesuai peran pengguna yang berhasil login.
     *
     * @param pengguna pengguna yang login (admin atau pelanggan)
     */
    public void tampilBeranda(Pengguna pengguna) {
        if (pengguna instanceof Admin) {
            AdminView view = new AdminView((Admin) pengguna);
            new AdminController(view, model, this);
            tampilkan(view.getRoot(), LEBAR_ADMIN, TINGGI_ADMIN);
        } else {
            PelangganView view = new PelangganView((Pelanggan) pengguna);
            new PelangganController(view, model, (Pelanggan) pengguna, this);
            tampilkan(view.getRoot(), LEBAR_PELANGGAN, TINGGI_PELANGGAN);
        }
    }

    private void tampilkan(Parent root, double lebar, double tinggi) {
        stage.setScene(new Scene(root, lebar, tinggi));
    }
}
