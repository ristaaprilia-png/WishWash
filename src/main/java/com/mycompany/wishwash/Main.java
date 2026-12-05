package com.mycompany.wishwash;

import com.mycompany.wishwash.controller.MainController;
import com.mycompany.wishwash.model.PenyimpananCsv;
import com.mycompany.wishwash.model.PenyimpananException;
import com.mycompany.wishwash.model.WishWashModel;
import com.mycompany.wishwash.view.DialogHelper;
import java.nio.file.Paths;
import javafx.application.Application;
import javafx.stage.Stage;

/** Titik masuk aplikasi WishWash (JavaFX): merangkai Model, View, dan Controller. */
public class Main extends Application {
    private static final String FOLDER_DATA = "data";

    private String peringatanAwal;

    /** Membuat objek aplikasi,, JavaFX memanggilnya otomatis saat {@link #main(String[])} dijalankan. */
    public Main() {
        super();
    }

    @Override
    public void start(Stage stage) {
        stage.setTitle("WishWash - Sistem Informasi Laundry");
        new MainController(stage, siapkanModel()).tampilLogin();
        stage.show();
        if (peringatanAwal != null) {
            DialogHelper.peringatan(peringatanAwal);
        }
    }

    /** Memuat data tersimpan (kalau ada), memasang penyimpanan otomatis, lalu menulis berkas awal. */
    private WishWashModel siapkanModel() {
        PenyimpananCsv penyimpanan = new PenyimpananCsv(Paths.get(FOLDER_DATA));
        WishWashModel model;
        try {
            model = penyimpanan.muat().orElseGet(WishWashModel::new);
        } catch (PenyimpananException e) {
            peringatanAwal = e.getMessage() + "\nAplikasi dimulai dengan data baru.";
            model = new WishWashModel();
        }
        model.setPenyimpanan(penyimpanan);
        try {
            model.simpanData();
        } catch (PenyimpananException e) {
            peringatanAwal = e.getMessage() + "\nPerubahan data tidak akan tersimpan.";
        }
        return model;
    }

    /**
     * Menjalankan aplikasi.
     *
     * @param args argumen baris perintah
     */
    public static void main(String[] args) {
        launch(args);
    }
}
