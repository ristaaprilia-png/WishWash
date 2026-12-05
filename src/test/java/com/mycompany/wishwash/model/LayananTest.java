package com.mycompany.wishwash.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LayananTest {

    @Test
    void biayaKiloanDihitungPerBerat() {
        Layanan layanan = new LayananKiloan("Cuci Kering", 6000, 3);

        double biaya = layanan.hitungBiaya(2.5);

        assertEquals(15000.0, biaya, 0.001);
        assertEquals("kg", layanan.getSatuan());
    }

    @Test
    void biayaSatuanDibulatkanKeAtas() {
        Layanan layanan = new LayananSatuan("Selimut", 25000, 5);

        assertEquals(50000.0, layanan.hitungBiaya(1.2), 0.001);
        assertEquals("item", layanan.getSatuan());
    }

    @Test
    void jenisLayananMembuatObjekYangTepat() {
        assertTrue(JenisLayanan.KILOAN.buat("Cuci Kering", 6000, 3) instanceof LayananKiloan);
        assertTrue(JenisLayanan.SATUAN.buat("Jaket", 15000, 3) instanceof LayananSatuan);
    }

    @Test
    void namaLayananAngkaDitolak() {
        assertThrows(IllegalArgumentException.class, () -> new LayananKiloan("12345", 6000, 3));
    }

    @Test
    void hargaDanDurasiHarusPositif() {
        assertThrows(IllegalArgumentException.class, () -> new LayananKiloan("Cuci Kering", 0, 3));
        assertThrows(IllegalArgumentException.class, () -> new LayananKiloan("Cuci Kering", 6000, -1));
    }

    @Test
    void ubahHargaYangTidakValidDitolakDanNilaiLamaTetap() {
        Layanan layanan = new LayananKiloan("Cuci Kering", 6000, 3);

        assertThrows(IllegalArgumentException.class, () -> layanan.setHarga(-10));

        assertEquals(6000.0, layanan.getHarga(), 0.001);
    }
}
