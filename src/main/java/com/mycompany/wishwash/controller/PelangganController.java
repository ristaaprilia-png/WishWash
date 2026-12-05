package com.mycompany.wishwash.controller;

import com.mycompany.wishwash.model.Layanan;
import com.mycompany.wishwash.model.Pelanggan;
import com.mycompany.wishwash.model.PenyimpananException;
import com.mycompany.wishwash.model.Pesanan;
import com.mycompany.wishwash.model.ValidasiInput;
import com.mycompany.wishwash.model.WishWashModel;
import com.mycompany.wishwash.view.DialogHelper;
import com.mycompany.wishwash.view.Format;
import com.mycompany.wishwash.view.PelangganView;

/** Penghubung menu pelanggan dengan Model: hitung perkiraan, buat pesanan, dan riwayat. */
public class PelangganController {
    private static final String LABEL_JUMLAH = "Berat/jumlah";

    private final PelangganView view;
    private final WishWashModel model;
    private final Pelanggan pelanggan;

    /**
     * Membuat controller, memasang aksi tombol, lalu memuat data awal ke View.
     *
     * @param view      tampilan menu pelanggan
     * @param model     data dan logika bisnis
     * @param pelanggan pelanggan yang sedang login
     * @param navigasi  pengatur perpindahan halaman
     */
    public PelangganController(PelangganView view, WishWashModel model, Pelanggan pelanggan,
                               MainController navigasi) {
        this.view = view;
        this.model = model;
        this.pelanggan = pelanggan;
        view.setOnHitung(this::hitungPerkiraan);
        view.setOnPesan(this::buatPesanan);
        view.setOnMuatRiwayat(this::muatRiwayat);
        view.setOnLogout(navigasi::tampilLogin);
        view.setOnTabPesanDipilih(this::muatLayanan);
        view.setOnTabRiwayatDipilih(this::muatRiwayat);
        muatLayanan();
        muatRiwayat();
    }

    private void muatLayanan() {
        view.setDaftarLayanan(model.getDaftarLayanan());
    }

    private void muatRiwayat() {
        view.setRiwayat(model.getPesananPelanggan(pelanggan));
    }

    private void hitungPerkiraan() {
        try {
            Layanan layanan = view.getLayananDipilih();
            double jumlah = ValidasiInput.parseAngkaPositif(view.getJumlah(), LABEL_JUMLAH);
            view.setPerkiraan(Format.rupiah(model.perkiraanBiaya(layanan, jumlah)),
                Format.waktu(model.perkiraanSelesai(layanan)));
        } catch (IllegalArgumentException | PenyimpananException e) {
            DialogHelper.peringatan(e.getMessage());
        }
    }

    private void buatPesanan() {
        try {
            Layanan layanan = view.getLayananDipilih();
            double jumlah = ValidasiInput.parseAngkaPositif(view.getJumlah(), LABEL_JUMLAH);
            double biaya = model.perkiraanBiaya(layanan, jumlah);
            String ringkasan = String.format(
                "%s %.1f %s%nPerkiraan biaya: %s%nEstimasi selesai: %s%n%nKonfirmasi pesanan?",
                layanan.getNama(), jumlah, layanan.getSatuan(), Format.rupiah(biaya),
                Format.waktu(model.perkiraanSelesai(layanan)));
            if (DialogHelper.konfirmasi("Konfirmasi Pesanan", ringkasan)) {
                Pesanan pesanan = model.buatPesanan(pelanggan, layanan, jumlah);
                DialogHelper.info("Pesanan dibuat",
                    "Nomor pesanan: " + pesanan.getNomor() + "\nSilakan bawa cucian ke laundry.");
                view.kosongkanForm();
                muatRiwayat();
            }
        } catch (IllegalArgumentException | PenyimpananException e) {
            DialogHelper.peringatan(e.getMessage());
        }
    }
}
