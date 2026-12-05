package com.mycompany.wishwash.controller;

import com.mycompany.wishwash.model.Pengguna;
import com.mycompany.wishwash.model.PenyimpananException;
import com.mycompany.wishwash.model.WishWashModel;
import com.mycompany.wishwash.view.DialogHelper;
import com.mycompany.wishwash.view.LoginView;
import java.util.Optional;

/** Penghubung halaman login dengan Model: memeriksa login lalu berpindah halaman. */
public class LoginController {
    private final LoginView view;
    private final WishWashModel model;
    private final MainController navigasi;

    /**
     * Membuat controller dan memasang aksi tombol pada View.
     *
     * @param view      tampilan login
     * @param model     data dan logika bisnis
     * @param navigasi  pengatur perpindahan halaman
     */
    public LoginController(LoginView view, WishWashModel model, MainController navigasi) {
        this.view = view;
        this.model = model;
        this.navigasi = navigasi;
        view.setOnLogin(this::prosesLogin);
        view.setOnDaftar(navigasi::tampilRegistrasi);
    }

    private void prosesLogin() {
        try {
            Optional<Pengguna> hasil = model.login(view.getNoHp(), view.getKataSandi());
            if (hasil.isPresent()) {
                navigasi.tampilBeranda(hasil.get());
            } else {
                DialogHelper.error("Login gagal", "No. HP atau kata sandi salah.");
            }
        } catch (IllegalArgumentException | PenyimpananException e) {
            DialogHelper.peringatan(e.getMessage());
        }
    }
}
