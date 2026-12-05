package com.mycompany.wishwash.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class PenyimpananCsvTest {

    private Path folderBaru() throws IOException {
        return Files.createTempDirectory("wishwash-test").resolve("data");
    }

    @Test
    void folderKosongBelumAdaDataTersimpan() throws IOException {
        PenyimpananCsv csv = new PenyimpananCsv(folderBaru());

        assertFalse(csv.muat().isPresent());
    }

    @Test
    void dataSetelahDisimpanDanDimuatSamaPersis() throws IOException {
        PenyimpananCsv csv = new PenyimpananCsv(folderBaru());
        WishWashModel asli = new WishWashModel();
        Pelanggan pelanggan = asli.registrasi("Rista Aprilia", "081234567890", "rahasia");
        Pesanan pesanan = asli.buatPesanan(pelanggan, asli.getDaftarLayanan().get(0), 2.5);
        asli.lanjutkanStatus(pesanan);
        asli.ubahStatusPembayaran(pesanan);
        asli.aturJamOperasional(7, 22);
        csv.simpan(asli);

        WishWashModel pulih = csv.muat().get();

        assertEquals(asli.getDaftarPengguna().size(), pulih.getDaftarPengguna().size());
        assertTrue(pulih.login("081234567890", "rahasia").isPresent());
        assertFalse(pulih.login("081234567890", "salah").isPresent());
        assertTrue(pulih.login("0800", "admin123").isPresent());
        assertEquals(5, pulih.getDaftarLayanan().size());
        assertEquals(1, pulih.getJumlahPesanan());
        Pesanan p = pulih.getSemuaPesanan().get(0);
        assertEquals(pesanan.getNomor(), p.getNomor());
        assertEquals("Dicuci", p.getStatus());
        assertTrue(p.isLunas());
        assertEquals(15000.0, p.getBiaya(), 0.001);
        assertEquals(7, pulih.getJamBuka());
        assertEquals(22, pulih.getJamTutup());
    }

    @Test
    void sandiDiBerkasBukanTeksAsli() throws IOException {
        Path folder = folderBaru();
        WishWashModel model = new WishWashModel();
        model.registrasi("Rista Aprilia", "081234567890", "rahasia");

        new PenyimpananCsv(folder).simpan(model);

        String isi = new String(Files.readAllBytes(folder.resolve("pengguna.csv")), StandardCharsets.UTF_8);
        assertTrue(isi.contains("Rista Aprilia"));
        assertFalse(isi.contains("rahasia"));
        assertFalse(isi.contains("admin123"));
    }

    @Test
    void perubahanDisimpanOtomatisSetelahPenyimpananDipasang() throws IOException {
        PenyimpananCsv csv = new PenyimpananCsv(folderBaru());
        WishWashModel model = new WishWashModel();
        model.setPenyimpanan(csv);

        model.registrasi("Rista Aprilia", "081234567890", "rahasia");

        Optional<WishWashModel> pulih = csv.muat();
        assertTrue(pulih.isPresent());
        assertTrue(pulih.get().login("081234567890", "rahasia").isPresent());
    }

    @Test
    void pesananTetaAdaWalauLayanannyaSudahDihapus() throws IOException {
        PenyimpananCsv csv = new PenyimpananCsv(folderBaru());
        WishWashModel model = new WishWashModel();
        Pelanggan pelanggan = model.registrasi("Rista Aprilia", "081234567890", "rahasia");
        Layanan layanan = model.getDaftarLayanan().get(0);
        model.buatPesanan(pelanggan, layanan, 2);
        model.hapusLayanan(layanan);
        csv.simpan(model);

        WishWashModel pulih = csv.muat().get();

        assertEquals(4, pulih.getDaftarLayanan().size());
        assertEquals(1, pulih.getJumlahPesanan());
        assertEquals("Cuci Kering", pulih.getSemuaPesanan().get(0).getLayanan().getNama());
        assertEquals(12000.0, pulih.getSemuaPesanan().get(0).getBiaya(), 0.001);
    }

    @Test
    void nomorPesananBaruMelanjutkanNomorTersimpan() throws IOException {
        PenyimpananCsv csv = new PenyimpananCsv(folderBaru());
        WishWashModel model = new WishWashModel();
        Pelanggan pelanggan = model.registrasi("Rista Aprilia", "081234567890", "rahasia");
        Pesanan lama = model.buatPesanan(pelanggan, model.getDaftarLayanan().get(0), 1);
        csv.simpan(model);

        WishWashModel pulih = csv.muat().get();
        Pelanggan pelangganPulih = (Pelanggan) pulih.login("081234567890", "rahasia").get();
        Pesanan baru = pulih.buatPesanan(pelangganPulih, pulih.getDaftarLayanan().get(0), 1);

        assertTrue(angka(baru.getNomor()) > angka(lama.getNomor()));
    }

    @Test
    void berkasRusakDipindahkanKeCadanganDanMelemparException() throws IOException {
        Path folder = folderBaru();
        PenyimpananCsv csv = new PenyimpananCsv(folder);
        csv.simpan(new WishWashModel());
        Files.write(folder.resolve("layanan.csv"),
            List.of("jenis,nama,harga,durasi", "KILOAN,Cuci Kering,bukan-angka,3"), StandardCharsets.UTF_8);

        assertThrows(PenyimpananException.class, csv::muat);

        assertFalse(Files.exists(folder.resolve("pengguna.csv")));
        assertFalse(csv.muat().isPresent());
    }

    @Test
    void barisDenganJumlahKolomSalahDianggapRusak() throws IOException {
        Path folder = folderBaru();
        PenyimpananCsv csv = new PenyimpananCsv(folder);
        csv.simpan(new WishWashModel());
        Files.write(folder.resolve("pengguna.csv"),
            List.of("peran,nama,noHp,sandi", "Admin,Admin WishWash"), StandardCharsets.UTF_8);

        assertThrows(PenyimpananException.class, csv::muat);
    }

    private int angka(String nomor) {
        return Integer.parseInt(nomor.substring("WW-".length()));
    }
}
