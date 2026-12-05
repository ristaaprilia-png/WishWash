package com.mycompany.wishwash.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class WishWashModelTest {
    private final WishWashModel model = new WishWashModel();

    // ===== Login & registrasi =====

    @Test
    void adminBawaanBisaLogin() {
        Optional<Pengguna> hasil = model.login("0800", "admin123");

        assertTrue(hasil.isPresent());
        assertEquals("Admin", hasil.get().getPeran());
    }

    @Test
    void sandiSalahTidakBisaLogin() {
        assertFalse(model.login("0800", "salah").isPresent());
    }

    @Test
    void loginDenganKolomKosongMelemparException() {
        assertThrows(IllegalArgumentException.class, () -> model.login("", "admin123"));
        assertThrows(IllegalArgumentException.class, () -> model.login("0800", ""));
    }

    @Test
    void pelangganBaruBisaLoginSetelahRegistrasi() {
        model.registrasi("Rista Aprilia", "081234567890", "rahasia");

        Optional<Pengguna> hasil = model.login("081234567890", "rahasia");

        assertTrue(hasil.isPresent());
        assertEquals("Pelanggan", hasil.get().getPeran());
    }

    @Test
    void noHpKembarDitolak() {
        model.registrasi("Rista Aprilia", "081234567890", "rahasia");

        assertThrows(IllegalArgumentException.class,
            () -> model.registrasi("Orang Lain", "081234567890", "sandi123"));
    }

    @Test
    void registrasiDenganDataTidakValidDitolak() {
        assertThrows(IllegalArgumentException.class, () -> model.registrasi("12345", "081234567890", "rahasia"));
        assertThrows(IllegalArgumentException.class, () -> model.registrasi("Rista", "100", "rahasia"));
        assertThrows(IllegalArgumentException.class, () -> model.registrasi("Rista", "081234567890", "123"));
    }

    // ===== Layanan =====

    @Test
    void layananAwalBerjumlahLima() {
        assertEquals(5, model.getDaftarLayanan().size());
    }

    @Test
    void tambahLayananBaruBerhasil() {
        Layanan baru = model.tambahLayanan(JenisLayanan.KILOAN, "Cuci Express", 10000, 2);

        assertEquals(6, model.getDaftarLayanan().size());
        assertEquals("Cuci Express", baru.getNama());
    }

    @Test
    void namaLayananBerupaAngkaDitolak() {
        assertThrows(IllegalArgumentException.class,
            () -> model.tambahLayanan(JenisLayanan.KILOAN, "12345", 10000, 2));
        assertEquals(5, model.getDaftarLayanan().size());
    }

    @Test
    void namaLayananKembarDitolakWalaupunBedaHurufBesar() {
        assertThrows(IllegalArgumentException.class,
            () -> model.tambahLayanan(JenisLayanan.SATUAN, "jaket", 15000, 3));
    }

    @Test
    void ubahLayananMengubahHargaDanDurasi() {
        Layanan layanan = model.getDaftarLayanan().get(0);

        model.ubahLayanan(layanan, 7000, 5);

        assertEquals(7000.0, layanan.getHarga(), 0.001);
        assertEquals(5, layanan.getDurasi());
    }

    @Test
    void ubahLayananTanpaPilihanDitolak() {
        assertThrows(IllegalArgumentException.class, () -> model.ubahLayanan(null, 7000, 5));
    }

    @Test
    void hapusLayananMengurangiDaftar() {
        model.hapusLayanan(model.getDaftarLayanan().get(0));

        assertEquals(4, model.getDaftarLayanan().size());
    }

    // ===== Pesanan =====

    @Test
    void buatPesananMenghitungBiayaDanEstimasi() {
        Pelanggan pelanggan = model.registrasi("Rista Aprilia", "081234567890", "rahasia");
        Layanan layanan = model.getDaftarLayanan().get(0);

        Pesanan pesanan = model.buatPesanan(pelanggan, layanan, 3);

        assertEquals(18000.0, pesanan.getBiaya(), 0.001);
        assertNotNull(pesanan.getEstimasiSelesai());
        assertEquals(1, model.getPesananPelanggan(pelanggan).size());
    }

    @Test
    void pesananTanpaLayananAtauJumlahNolDitolak() {
        Pelanggan pelanggan = model.registrasi("Rista Aprilia", "081234567890", "rahasia");
        Layanan layanan = model.getDaftarLayanan().get(0);

        assertThrows(IllegalArgumentException.class, () -> model.buatPesanan(pelanggan, null, 2));
        assertThrows(IllegalArgumentException.class, () -> model.buatPesanan(pelanggan, layanan, 0));
        assertEquals(0, model.getJumlahPesanan());
    }

    @Test
    void riwayatHanyaMemuatPesananMilikPelangganItu() {
        Pelanggan a = model.registrasi("Rista Aprilia", "081234567890", "rahasia");
        Pelanggan b = model.registrasi("Budi Santoso", "081298765432", "rahasia");
        Layanan layanan = model.getDaftarLayanan().get(0);
        model.buatPesanan(a, layanan, 1);
        model.buatPesanan(b, layanan, 1);
        model.buatPesanan(b, layanan, 2);

        assertEquals(1, model.getPesananPelanggan(a).size());
        assertEquals(2, model.getPesananPelanggan(b).size());
    }

    @Test
    void lanjutkanStatusSampaiSelesaiLaluDitolak() {
        Pelanggan pelanggan = model.registrasi("Rista Aprilia", "081234567890", "rahasia");
        Pesanan pesanan = model.buatPesanan(pelanggan, model.getDaftarLayanan().get(0), 1);

        for (int i = 0; i < 4; i++) {
            assertTrue(model.lanjutkanStatus(pesanan));
        }

        assertEquals("Selesai", pesanan.getStatus());
        assertFalse(model.lanjutkanStatus(pesanan));
    }

    @Test
    void aksiTanpaMemilihPesananDitolak() {
        assertThrows(IllegalArgumentException.class, () -> model.lanjutkanStatus(null));
        assertThrows(IllegalArgumentException.class, () -> model.koreksiJumlah(null, 2));
        assertThrows(IllegalArgumentException.class, () -> model.ubahStatusPembayaran(null));
    }

    // ===== Penyimpanan otomatis =====

    @Test
    void setiapPerubahanDataMemicuPenyimpanan() {
        int[] jumlahSimpan = {0};
        model.setPenyimpanan(m -> jumlahSimpan[0]++);

        model.registrasi("Rista Aprilia", "081234567890", "rahasia");
        model.tambahLayanan(JenisLayanan.KILOAN, "Cuci Express", 10000, 2);
        model.aturJamOperasional(9, 21);

        assertEquals(3, jumlahSimpan[0]);
    }

    @Test
    void perubahanYangDitolakTidakMemicuPenyimpanan() {
        int[] jumlahSimpan = {0};
        model.setPenyimpanan(m -> jumlahSimpan[0]++);

        assertThrows(IllegalArgumentException.class, () -> model.registrasi("12345", "081234567890", "rahasia"));
        assertThrows(IllegalArgumentException.class, () -> model.aturJamOperasional(21, 9));

        assertEquals(0, jumlahSimpan[0]);
    }

    @Test
    void penyimpananKosongDitolak() {
        assertThrows(IllegalArgumentException.class, () -> model.setPenyimpanan(null));
    }

    // ===== Jam operasional & laporan =====

    @Test
    void aturJamOperasionalValidDanTidakValid() {
        model.aturJamOperasional(9, 21);

        assertEquals(9, model.getJamBuka());
        assertEquals(21, model.getJamTutup());
        assertThrows(IllegalArgumentException.class, () -> model.aturJamOperasional(21, 9));
        assertEquals(9, model.getJamBuka());
    }

    @Test
    void pendapatanHanyaMenghitungPesananLunas() {
        Pelanggan pelanggan = model.registrasi("Rista Aprilia", "081234567890", "rahasia");
        Layanan layanan = model.getDaftarLayanan().get(0);
        Pesanan lunas = model.buatPesanan(pelanggan, layanan, 2);
        model.buatPesanan(pelanggan, layanan, 5);

        model.ubahStatusPembayaran(lunas);

        assertEquals(12000.0, model.hitungPendapatan(LocalDate.now()), 0.001);
        assertEquals(12000.0, model.hitungTotalPendapatan(), 0.001);
        assertEquals(0.0, model.hitungPendapatan(LocalDate.now().minusDays(1)), 0.001);
        assertEquals(2, model.getJumlahPesanan());
    }

    @Test
    void pembayaranBisaDibatalkan() {
        Pelanggan pelanggan = model.registrasi("Rista Aprilia", "081234567890", "rahasia");
        Pesanan pesanan = model.buatPesanan(pelanggan, model.getDaftarLayanan().get(0), 2);

        model.ubahStatusPembayaran(pesanan);
        model.ubahStatusPembayaran(pesanan);

        assertFalse(pesanan.isLunas());
        assertEquals(0.0, model.hitungTotalPendapatan(), 0.001);
    }
}
