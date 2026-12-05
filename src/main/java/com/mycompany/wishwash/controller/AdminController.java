package com.mycompany.wishwash.controller;

import com.mycompany.wishwash.model.Layanan;
import com.mycompany.wishwash.model.PenyimpananException;
import com.mycompany.wishwash.model.ValidasiInput;
import com.mycompany.wishwash.model.WishWashModel;
import com.mycompany.wishwash.view.AdminView;
import com.mycompany.wishwash.view.DialogHelper;
import com.mycompany.wishwash.view.Format;
import java.time.LocalDate;

/** Penghubung menu admin dengan Model: layanan, jam operasional, pesanan, dan laporan. */
public class AdminController {
    private static final String LABEL_HARGA = "Harga";
    private static final String LABEL_DURASI = "Durasi";
    private static final String LABEL_JUMLAH = "Berat/jumlah";

    private final AdminView view;
    private final WishWashModel model;

    /**
     * Membuat controller, memasang aksi tombol, lalu memuat data awal ke View.
     *
     * @param view      tampilan menu admin
     * @param model     data dan logika bisnis
     * @param navigasi  pengatur perpindahan halaman
     */
    public AdminController(AdminView view, WishWashModel model, MainController navigasi) {
        this.view = view;
        this.model = model;
        pasangAksiLayanan();
        pasangAksiJam();
        pasangAksiPesanan();
        view.setOnMuatLaporan(this::muatLaporan);
        view.setOnTabLaporanDipilih(this::muatLaporan);
        view.setOnLogout(navigasi::tampilLogin);
        muatLayanan();
        muatJam();
        muatPesanan();
        muatLaporan();
    }

    private void pasangAksiLayanan() {
        view.setOnTambah(this::tambahLayanan);
        view.setOnUbah(this::ubahLayanan);
        view.setOnHapus(this::hapusLayanan);
    }

    private void pasangAksiJam() {
        view.setOnSimpanJam(this::simpanJam);
    }

    private void pasangAksiPesanan() {
        view.setOnKoreksi(this::koreksiJumlah);
        view.setOnStatusBerikutnya(this::statusBerikutnya);
        view.setOnUbahPembayaran(this::ubahPembayaran);
        view.setOnMuatPesanan(this::muatPesanan);
        view.setOnTabPesananDipilih(this::muatPesanan);
    }

    // ===== Layanan =====

    private void muatLayanan() {
        view.setDaftarLayanan(model.getDaftarLayanan());
    }

    private void tambahLayanan() {
        try {
            String nama = ValidasiInput.validasiNama(view.getNamaLayanan(), "Nama layanan");
            double harga = ValidasiInput.parseAngkaPositif(view.getHarga(), LABEL_HARGA);
            int durasi = ValidasiInput.parseBilanganBulatPositif(view.getDurasi(), LABEL_DURASI);
            model.tambahLayanan(view.getJenis(), nama, harga, durasi);
            muatLayanan();
            view.kosongkanFormLayanan();
        } catch (IllegalArgumentException | PenyimpananException e) {
            DialogHelper.peringatan(e.getMessage());
        }
    }

    private void ubahLayanan() {
        try {
            double harga = ValidasiInput.parseAngkaPositif(view.getHarga(), LABEL_HARGA);
            int durasi = ValidasiInput.parseBilanganBulatPositif(view.getDurasi(), LABEL_DURASI);
            model.ubahLayanan(view.getLayananDipilih(), harga, durasi);
            muatLayanan();
        } catch (IllegalArgumentException | PenyimpananException e) {
            DialogHelper.peringatan(e.getMessage());
        }
    }

    private void hapusLayanan() {
        try {
            Layanan layanan = view.getLayananDipilih();
            if (layanan == null) {
                throw new IllegalArgumentException("Pilih layanan terlebih dahulu.");
            }
            if (DialogHelper.konfirmasi("Hapus layanan", "Hapus layanan \"" + layanan.getNama() + "\"?")) {
                model.hapusLayanan(layanan);
                muatLayanan();
            }
        } catch (IllegalArgumentException | PenyimpananException e) {
            DialogHelper.peringatan(e.getMessage());
        }
    }

    // ===== Jam operasional =====

    private void muatJam() {
        view.setJamSaatIni("Jam operasional saat ini: " + model.getJamBuka() + ":00 - " + model.getJamTutup() + ":00");
    }

    private void simpanJam() {
        try {
            int buka = ValidasiInput.parseBilanganBulat(view.getJamBuka(), "Jam buka");
            int tutup = ValidasiInput.parseBilanganBulat(view.getJamTutup(), "Jam tutup");
            model.aturJamOperasional(buka, tutup);
            muatJam();
            DialogHelper.info("Berhasil", "Jam operasional diperbarui.");
        } catch (IllegalArgumentException | PenyimpananException e) {
            DialogHelper.peringatan(e.getMessage());
        }
    }

    // ===== Pesanan =====

    private void muatPesanan() {
        view.setDaftarPesanan(model.getSemuaPesanan());
    }

    private void koreksiJumlah() {
        try {
            double jumlah = ValidasiInput.parseAngkaPositif(view.getJumlahKoreksi(), LABEL_JUMLAH);
            model.koreksiJumlah(view.getPesananDipilih(), jumlah);
            view.kosongkanKoreksi();
            view.segarkanTabelPesanan();
        } catch (IllegalArgumentException | PenyimpananException e) {
            DialogHelper.peringatan(e.getMessage());
        }
    }

    private void statusBerikutnya() {
        try {
            if (model.lanjutkanStatus(view.getPesananDipilih())) {
                muatPesanan();
            } else {
                DialogHelper.info("Info", "Pesanan sudah selesai.");
            }
        } catch (IllegalArgumentException | PenyimpananException e) {
            DialogHelper.peringatan(e.getMessage());
        }
    }

    private void ubahPembayaran() {
        try {
            model.ubahStatusPembayaran(view.getPesananDipilih());
            view.segarkanTabelPesanan();
        } catch (IllegalArgumentException | PenyimpananException e) {
            DialogHelper.peringatan(e.getMessage());
        }
    }

    // ===== Laporan =====

    private void muatLaporan() {
        view.setLaporan(Format.rupiah(model.hitungPendapatan(LocalDate.now())),
            Format.rupiah(model.hitungTotalPendapatan()),
            String.valueOf(model.getJumlahPesanan()));
    }
}
