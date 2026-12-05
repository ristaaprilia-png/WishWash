package com.mycompany.wishwash.view;

import com.mycompany.wishwash.model.Layanan;
import com.mycompany.wishwash.model.Pelanggan;
import com.mycompany.wishwash.model.Pesanan;
import java.util.List;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

/** Tampilan menu pelanggan: daftar layanan, buat pesanan, dan riwayat pesanan. */
public class PelangganView {
    private static final double JARAK = 10;
    private static final String KOSONG = "-";

    private final VBox root;
    private final Button btnLogout = new Button("Logout");
    private final TableView<Layanan> tabelLayanan = Komponen.buatTabelLayanan();
    private final ComboBox<Layanan> pilihLayanan = new ComboBox<>();
    private final TextField inputJumlah = new TextField();
    private final Label labelBiaya = new Label(KOSONG);
    private final Label labelEstimasi = new Label(KOSONG);
    private final Button btnHitung = new Button("Hitung Perkiraan");
    private final Button btnPesan = new Button("Buat Pesanan");
    private final TableView<Pesanan> tabelRiwayat = Komponen.buatTabelPesanan();
    private final Button btnMuatRiwayat = new Button("Muat ulang");
    private final Tab tabPesan = new Tab("Buat Pesanan");
    private final Tab tabRiwayat = new Tab("Pesanan & Riwayat");

    /**
     * Menyusun seluruh komponen menu pelanggan.
     *
     * @param pelanggan pelanggan yang sedang login (untuk sapaan di header)
     */
    public PelangganView(Pelanggan pelanggan) {
        Tab tabLayanan = new Tab("Daftar Layanan", tabelLayanan);
        tabPesan.setContent(buatFormPesanan());
        VBox kotakRiwayat = new VBox(JARAK, btnMuatRiwayat, tabelRiwayat);
        kotakRiwayat.setPadding(new Insets(JARAK));
        VBox.setVgrow(tabelRiwayat, Priority.ALWAYS);
        tabRiwayat.setContent(kotakRiwayat);

        TabPane tabs = new TabPane(tabLayanan, tabPesan, tabRiwayat);
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        root = new VBox(Komponen.buatHeader(pelanggan, btnLogout), tabs);
        VBox.setVgrow(tabs, Priority.ALWAYS);
        root.setStyle(Komponen.TEMA);
    }

    private GridPane buatFormPesanan() {
        pilihLayanan.setPromptText("Pilih layanan");
        pilihLayanan.setConverter(new StringConverter<Layanan>() {
            @Override
            public String toString(Layanan layanan) {
                return layanan == null ? "" : layanan.getNama() + " - "
                    + Format.rupiah(layanan.getHarga()) + "/" + layanan.getSatuan();
            }

            @Override
            public Layanan fromString(String teks) {
                return null;
            }
        });
        inputJumlah.setPromptText("Berat (kg) / jumlah item");

        GridPane form = Komponen.buatForm();
        form.add(new Label("Layanan"), 0, 0);
        form.add(pilihLayanan, 1, 0);
        form.add(new Label("Berat / jumlah"), 0, 1);
        form.add(inputJumlah, 1, 1);
        form.add(new Label("Perkiraan biaya"), 0, 2);
        form.add(labelBiaya, 1, 2);
        form.add(new Label("Estimasi selesai"), 0, 3);
        form.add(labelEstimasi, 1, 3);
        form.add(new HBox(JARAK, btnHitung, btnPesan), 1, 4);
        return form;
    }

    /**
     * Mengambil tata letak utama untuk dipasang ke Scene.
     *
     * @return node akar menu pelanggan
     */
    public Parent getRoot() {
        return root;
    }

    /**
     * Menampilkan daftar layanan pada tabel dan pilihan layanan (pilihan yang masih ada dipertahankan).
     *
     * @param daftar layanan yang ditampilkan
     */
    public void setDaftarLayanan(List<Layanan> daftar) {
        Layanan dipilih = pilihLayanan.getValue();
        tabelLayanan.getItems().setAll(daftar);
        pilihLayanan.getItems().setAll(daftar);
        if (dipilih != null && daftar.contains(dipilih)) {
            pilihLayanan.setValue(dipilih);
        }
    }

    /**
     * Menampilkan riwayat pesanan pelanggan.
     *
     * @param daftar pesanan yang ditampilkan
     */
    public void setRiwayat(List<Pesanan> daftar) {
        tabelRiwayat.getItems().setAll(daftar);
        tabelRiwayat.refresh();
    }

    /**
     * Mengambil layanan yang dipilih di form pesanan.
     *
     * @return layanan terpilih, atau {@code null} jika belum memilih
     */
    public Layanan getLayananDipilih() {
        return pilihLayanan.getValue();
    }

    /**
     * Mengambil isi kolom berat/jumlah.
     *
     * @return teks berat/jumlah
     */
    public String getJumlah() {
        return inputJumlah.getText();
    }

    /**
     * Menampilkan hasil perhitungan perkiraan.
     *
     * @param biaya    teks perkiraan biaya
     * @param estimasi teks estimasi selesai
     */
    public void setPerkiraan(String biaya, String estimasi) {
        labelBiaya.setText(biaya);
        labelEstimasi.setText(estimasi);
    }

    /** Mengosongkan form pesanan setelah pesanan berhasil dibuat. */
    public void kosongkanForm() {
        inputJumlah.clear();
        pilihLayanan.setValue(null);
        setPerkiraan(KOSONG, KOSONG);
    }

    /**
     * Menentukan aksi saat tombol Hitung Perkiraan diklik.
     *
     * @param aksi kode yang dijalankan
     */
    public void setOnHitung(Runnable aksi) {
        Komponen.aksi(btnHitung, aksi);
    }

    /**
     * Menentukan aksi saat tombol Buat Pesanan diklik.
     *
     * @param aksi kode yang dijalankan
     */
    public void setOnPesan(Runnable aksi) {
        Komponen.aksi(btnPesan, aksi);
    }

    /**
     * Menentukan aksi saat tombol Muat ulang riwayat diklik.
     *
     * @param aksi kode yang dijalankan
     */
    public void setOnMuatRiwayat(Runnable aksi) {
        Komponen.aksi(btnMuatRiwayat, aksi);
    }

    /**
     * Menentukan aksi saat tombol Logout diklik.
     *
     * @param aksi kode yang dijalankan
     */
    public void setOnLogout(Runnable aksi) {
        Komponen.aksi(btnLogout, aksi);
    }

    /**
     * Menentukan aksi saat tab Buat Pesanan dibuka.
     *
     * @param aksi kode yang dijalankan
     */
    public void setOnTabPesanDipilih(Runnable aksi) {
        Komponen.saatDipilih(tabPesan, aksi);
    }

    /**
     * Menentukan aksi saat tab Riwayat dibuka.
     *
     * @param aksi kode yang dijalankan
     */
    public void setOnTabRiwayatDipilih(Runnable aksi) {
        Komponen.saatDipilih(tabRiwayat, aksi);
    }
}
