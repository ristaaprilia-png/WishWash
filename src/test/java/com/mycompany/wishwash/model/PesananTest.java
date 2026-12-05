package com.mycompany.wishwash.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PesananTest {
    private final Pelanggan pelanggan = new Pelanggan("Rista", "081234567890", "rahasia");
    private final Layanan layanan = new LayananKiloan("Cuci Kering", 6000, 3);

    @Test
    void pesananBaruBerstatusDiterimaDanBelumLunas() {
        Pesanan pesanan = new Pesanan(pelanggan, layanan, 2);

        assertEquals("Diterima", pesanan.getStatus());
        assertFalse(pesanan.isLunas());
        assertEquals(12000.0, pesanan.getBiaya(), 0.001);
        assertTrue(pesanan.getNomor().startsWith("WW-"));
    }

    @Test
    void statusMajuSampaiSelesaiLaluBerhenti() {
        Pesanan pesanan = new Pesanan(pelanggan, layanan, 1);

        assertTrue(pesanan.lanjutStatus());
        assertEquals("Dicuci", pesanan.getStatus());
        assertTrue(pesanan.lanjutStatus());
        assertTrue(pesanan.lanjutStatus());
        assertEquals("Siap Diambil", pesanan.getStatus());
        assertTrue(pesanan.lanjutStatus());
        assertEquals("Selesai", pesanan.getStatus());

        assertFalse(pesanan.lanjutStatus());
        assertEquals("Selesai", pesanan.getStatus());
    }

    @Test
    void masihDikerjakanSampaiSebelumSiapDiambil() {
        Pesanan pesanan = new Pesanan(pelanggan, layanan, 1);
        pesanan.lanjutStatus();
        pesanan.lanjutStatus();
        assertTrue(pesanan.sedangDikerjakan());

        pesanan.lanjutStatus();

        assertFalse(pesanan.sedangDikerjakan());
    }

    @Test
    void jumlahNolDanNegatifDitolak() {
        assertThrows(IllegalArgumentException.class, () -> new Pesanan(pelanggan, layanan, 0));
        assertThrows(IllegalArgumentException.class, () -> new Pesanan(pelanggan, layanan, -2));
    }

    @Test
    void koreksiJumlahMengubahBiaya() {
        Pesanan pesanan = new Pesanan(pelanggan, layanan, 2);

        pesanan.setJumlah(3);

        assertEquals(18000.0, pesanan.getBiaya(), 0.001);
        assertThrows(IllegalArgumentException.class, () -> pesanan.setJumlah(0));
    }

    @Test
    void layananKosongDitolak() {
        assertThrows(IllegalArgumentException.class, () -> new Pesanan(pelanggan, null, 1));
    }
}
