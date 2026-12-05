package com.mycompany.wishwash.controller;

import com.mycompany.wishwash.model.PenyimpananException;
import com.mycompany.wishwash.model.WishWashModel;
import com.mycompany.wishwash.view.DialogHelper;
import com.mycompany.wishwash.view.RegistrasiView;

/** Penghubung halaman registrasi dengan Model. */
public class RegistrasiController {
    private final RegistrasiView view;
    private final WishWashModel model;
    private final MainController navigasi;

    /**
     * Membuat controller dan memasang aksi tombol pada View.
     *
     * @param view      tampilan registrasi
     * @param model     data dan logika bisnis
     * @param navigasi  pengatur perpindahan halaman
     */
    public RegistrasiController(RegistrasiView view, WishWashModel model, MainController navigasi) {
        this.view = view;
        this.model = model;
        this.navigasi = navigasi;
        view.setOnSimpan(this::prosesRegistrasi);
        view.setOnKembali(navigasi::tampilLogin);
    }

    private void prosesRegistrasi() {
        try {
            model.registrasi(view.getNama(), view.getNoHp(), view.getKataSandi());
            DialogHelper.info("Berhasil", "Registrasi berhasil. Silakan login.");
            navigasi.tampilLogin();
        } catch (IllegalArgumentException | PenyimpananException e) {
            DialogHelper.peringatan(e.getMessage());
        }
    }
}
