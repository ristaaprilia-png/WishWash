package com.mycompany.wishwash.view;

import com.mycompany.wishwash.model.Admin;
import com.mycompany.wishwash.model.JenisLayanan;
import com.mycompany.wishwash.model.Layanan;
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

/**
 * Tampilan menu admin: kelola layanan, jam operasional, pesanan dan antrean, serta laporan.
 * Kelas ini hanya menyusun komponen dan meneruskan aksi ke Controller.
 */
public class AdminView {
    private static final double JARAK = 10;

    private final VBox root;
    private final Button btnLogout = new Button("Logout");

    private final TableView<Layanan> tabelLayanan = Komponen.buatTabelLayanan();
    private final TextField inputNamaLayanan = new TextField();
    private final ComboBox<JenisLayanan> pilihJenis = new ComboBox<>();
    private final TextField inputHarga = new TextField();
    private final TextField inputDurasi = new TextField();
    private final Button btnTambah = new Button("Tambah");
    private final Button btnUbah = new Button("Ubah Harga/Durasi (terpilih)");
    private final Button btnHapus = new Button("Hapus (terpilih)");

    private final Label labelJamSaatIni = new Label();
    private final TextField inputJamBuka = new TextField();
    private final TextField inputJamTutup = new TextField();
    private final Button btnSimpanJam = new Button("Simpan");

    private final TableView<Pesanan> tabelPesanan = Komponen.buatTabelPesanan();
    private final TextField inputKoreksi = new TextField();
    private final Button btnKoreksi = new Button("Koreksi Berat/Jumlah");
    private final Button btnStatus = new Button("Status Berikutnya");
    private final Button btnBayar = new Button("Ubah Status Pembayaran");
    private final Button btnMuatPesanan = new Button("Muat Ulang");
    private final Tab tabPesanan = new Tab("Pesanan & Antrean");

    private final Label labelHariIni = new Label();
    private final Label labelTotal = new Label();
    private final Label labelJumlah = new Label();
    private final Button btnMuatLaporan = new Button("Muat Ulang");
    private final Tab tabLaporan = new Tab("Laporan Pendapatan");

    /**
     * Menyusun seluruh komponen menu admin.
     *
     * @param admin admin yang sedang login (untuk sapaan di header)
     */
    public AdminView(Admin admin) {
        TabPane tabs = new TabPane(buatTabLayanan(), buatTabJam(), buatTabPesanan(), buatTabLaporan());
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        root = new VBox(Komponen.buatHeader(admin, btnLogout), tabs);
        VBox.setVgrow(tabs, Priority.ALWAYS);
        root.setStyle(Komponen.TEMA);
    }

    private Tab buatTabLayanan() {
        inputNamaLayanan.setPromptText("Nama layanan (huruf)");
        pilihJenis.getItems().setAll(JenisLayanan.values());
        pilihJenis.setValue(JenisLayanan.KILOAN);
        inputHarga.setPromptText("Harga");
        inputDurasi.setPromptText("Durasi (jam)");

        // Memilih baris tabel mengisi form agar mudah diubah (perilaku tampilan murni).
        tabelLayanan.getSelectionModel().selectedItemProperty().addListener((obs, lama, baru) -> {
            if (baru != null) {
                inputNamaLayanan.setText(baru.getNama());
                inputHarga.setText(String.valueOf((long) baru.getHarga()));
                inputDurasi.setText(String.valueOf(baru.getDurasi()));
            }
        });

        VBox kotak = new VBox(JARAK, tabelLayanan,
            new HBox(JARAK, inputNamaLayanan, pilihJenis, inputHarga, inputDurasi),
            new HBox(JARAK, btnTambah, btnUbah, btnHapus));
        kotak.setPadding(new Insets(JARAK));
        VBox.setVgrow(tabelLayanan, Priority.ALWAYS);
        return new Tab("Kelola Layanan", kotak);
    }

    private Tab buatTabJam() {
        inputJamBuka.setPromptText("0-23");
        inputJamTutup.setPromptText("1-24");
        GridPane form = Komponen.buatForm();
        form.add(labelJamSaatIni, 0, 0, 2, 1);
        form.add(new Label("Jam buka"), 0, 1);
        form.add(inputJamBuka, 1, 1);
        form.add(new Label("Jam tutup"), 0, 2);
        form.add(inputJamTutup, 1, 2);
        form.add(btnSimpanJam, 1, 3);
        return new Tab("Jam Operasional", form);
    }

    private Tab buatTabPesanan() {
        inputKoreksi.setPromptText("Berat/jumlah hasil timbang");
        VBox kotak = new VBox(JARAK, tabelPesanan,
            new HBox(JARAK, inputKoreksi, btnKoreksi, btnStatus, btnBayar, btnMuatPesanan));
        kotak.setPadding(new Insets(JARAK));
        VBox.setVgrow(tabelPesanan, Priority.ALWAYS);
        tabPesanan.setContent(kotak);
        return tabPesanan;
    }

    private Tab buatTabLaporan() {
        GridPane form = Komponen.buatForm();
        form.add(new Label("Pendapatan hari ini"), 0, 0);
        form.add(labelHariIni, 1, 0);
        form.add(new Label("Total pendapatan"), 0, 1);
        form.add(labelTotal, 1, 1);
        form.add(new Label("Total pesanan (semua)"), 0, 2);
        form.add(labelJumlah, 1, 2);
        form.add(btnMuatLaporan, 1, 3);
        tabLaporan.setContent(form);
        return tabLaporan;
    }

    /**
     * Mengambil tata letak utama untuk dipasang ke Scene.
     *
     * @return node akar menu admin
     */
    public Parent getRoot() {
        return root;
    }

    // ===== Tab layanan =====

    /**
     * Menampilkan daftar layanan pada tabel.
     *
     * @param daftar layanan yang ditampilkan
     */
    public void setDaftarLayanan(List<Layanan> daftar) {
        tabelLayanan.getItems().setAll(daftar);
        tabelLayanan.refresh();
    }

    /**
     * Mengambil layanan yang dipilih di tabel.
     *
     * @return layanan terpilih, atau {@code null} jika belum memilih
     */
    public Layanan getLayananDipilih() {
        return tabelLayanan.getSelectionModel().getSelectedItem();
    }

    /**
     * Mengambil isi kolom nama layanan.
     *
     * @return teks nama layanan
     */
    public String getNamaLayanan() {
        return inputNamaLayanan.getText();
    }

    /**
     * Mengambil jenis layanan yang dipilih.
     *
     * @return jenis layanan (kiloan atau satuan)
     */
    public JenisLayanan getJenis() {
        return pilihJenis.getValue();
    }

    /**
     * Mengambil isi kolom harga.
     *
     * @return teks harga
     */
    public String getHarga() {
        return inputHarga.getText();
    }

    /**
     * Mengambil isi kolom durasi.
     *
     * @return teks durasi
     */
    public String getDurasi() {
        return inputDurasi.getText();
    }

    /** Mengosongkan form layanan setelah layanan ditambahkan. */
    public void kosongkanFormLayanan() {
        inputNamaLayanan.clear();
        inputHarga.clear();
        inputDurasi.clear();
    }

    /**
     * Menentukan aksi saat tombol Tambah layanan diklik.
     *
     * @param aksi kode yang dijalankan
     */
    public void setOnTambah(Runnable aksi) {
        Komponen.aksi(btnTambah, aksi);
    }

    /**
     * Menentukan aksi saat tombol Ubah layanan diklik.
     *
     * @param aksi kode yang dijalankan
     */
    public void setOnUbah(Runnable aksi) {
        Komponen.aksi(btnUbah, aksi);
    }

    /**
     * Menentukan aksi saat tombol Hapus layanan diklik.
     *
     * @param aksi kode yang dijalankan
     */
    public void setOnHapus(Runnable aksi) {
        Komponen.aksi(btnHapus, aksi);
    }

    // ===== Tab jam operasional =====

    /**
     * Menampilkan jam operasional saat ini.
     *
     * @param teks kalimat jam operasional
     */
    public void setJamSaatIni(String teks) {
        labelJamSaatIni.setText(teks);
    }

    /**
     * Mengambil isi kolom jam buka.
     *
     * @return teks jam buka
     */
    public String getJamBuka() {
        return inputJamBuka.getText();
    }

    /**
     * Mengambil isi kolom jam tutup.
     *
     * @return teks jam tutup
     */
    public String getJamTutup() {
        return inputJamTutup.getText();
    }

    /**
     * Menentukan aksi saat tombol Simpan jam operasional diklik.
     *
     * @param aksi kode yang dijalankan
     */
    public void setOnSimpanJam(Runnable aksi) {
        Komponen.aksi(btnSimpanJam, aksi);
    }

    // ===== Tab pesanan =====

    /**
     * Menampilkan daftar pesanan pada tabel.
     *
     * @param daftar pesanan yang ditampilkan
     */
    public void setDaftarPesanan(List<Pesanan> daftar) {
        tabelPesanan.getItems().setAll(daftar);
        tabelPesanan.refresh();
    }

    /**
     * Mengambil pesanan yang dipilih di tabel.
     *
     * @return pesanan terpilih, atau {@code null} jika belum memilih
     */
    public Pesanan getPesananDipilih() {
        return tabelPesanan.getSelectionModel().getSelectedItem();
    }

    /**
     * Mengambil isi kolom koreksi berat/jumlah.
     *
     * @return teks koreksi
     */
    public String getJumlahKoreksi() {
        return inputKoreksi.getText();
    }

    /** Mengosongkan kolom koreksi setelah koreksi berhasil. */
    public void kosongkanKoreksi() {
        inputKoreksi.clear();
    }

    /** Menyegarkan tampilan baris tabel pesanan tanpa mengganti isinya. */
    public void segarkanTabelPesanan() {
        tabelPesanan.refresh();
    }

    /**
     * Menentukan aksi saat tombol Koreksi diklik.
     *
     * @param aksi kode yang dijalankan
     */
    public void setOnKoreksi(Runnable aksi) {
        Komponen.aksi(btnKoreksi, aksi);
    }

    /**
     * Menentukan aksi saat tombol Status Berikutnya diklik.
     *
     * @param aksi kode yang dijalankan
     */
    public void setOnStatusBerikutnya(Runnable aksi) {
        Komponen.aksi(btnStatus, aksi);
    }

    /**
     * Menentukan aksi saat tombol Ubah Status Pembayaran diklik.
     *
     * @param aksi kode yang dijalankan
     */
    public void setOnUbahPembayaran(Runnable aksi) {
        Komponen.aksi(btnBayar, aksi);
    }

    /**
     * Menentukan aksi saat tombol Muat Ulang pesanan diklik.
     *
     * @param aksi kode yang dijalankan
     */
    public void setOnMuatPesanan(Runnable aksi) {
        Komponen.aksi(btnMuatPesanan, aksi);
    }

    /**
     * Menentukan aksi saat tab Pesanan dan Antrean dibuka.
     *
     * @param aksi kode yang dijalankan
     */
    public void setOnTabPesananDipilih(Runnable aksi) {
        Komponen.saatDipilih(tabPesanan, aksi);
    }

    // ===== Tab laporan =====

    /**
     * Menampilkan angka laporan pendapatan.
     *
     * @param hariIni pendapatan hari ini
     * @param total   total pendapatan
     * @param jumlah  jumlah seluruh pesanan
     */
    public void setLaporan(String hariIni, String total, String jumlah) {
        labelHariIni.setText(hariIni);
        labelTotal.setText(total);
        labelJumlah.setText(jumlah);
    }

    /**
     * Menentukan aksi saat tombol Muat Ulang laporan diklik.
     *
     * @param aksi kode yang dijalankan
     */
    public void setOnMuatLaporan(Runnable aksi) {
        Komponen.aksi(btnMuatLaporan, aksi);
    }

    /**
     * Menentukan aksi saat tab Laporan dibuka.
     *
     * @param aksi kode yang dijalankan
     */
    public void setOnTabLaporanDipilih(Runnable aksi) {
        Komponen.saatDipilih(tabLaporan, aksi);
    }

    /**
     * Menentukan aksi saat tombol Logout diklik.
     *
     * @param aksi kode yang dijalankan
     */
    public void setOnLogout(Runnable aksi) {
        Komponen.aksi(btnLogout, aksi);
    }
}
