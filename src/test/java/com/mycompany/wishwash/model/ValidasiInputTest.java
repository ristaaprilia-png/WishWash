package com.mycompany.wishwash.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ValidasiInputTest {

    @Test
    void namaBerupaTeksDiterimaDanDirapikan() {
        assertEquals("Cuci Kering", ValidasiInput.validasiNama("  Cuci Kering  ", "Nama layanan"));
    }

    @Test
    void namaHanyaAngkaDitolak() {
        assertThrows(IllegalArgumentException.class, () -> ValidasiInput.validasiNama("12345", "Nama layanan"));
    }

    @Test
    void namaCampurAngkaDitolak() {
        assertThrows(IllegalArgumentException.class, () -> ValidasiInput.validasiNama("Cuci5", "Nama layanan"));
    }

    @Test
    void namaKosongDanNullDitolak() {
        assertThrows(IllegalArgumentException.class, () -> ValidasiInput.validasiNama("   ", "Nama"));
        assertThrows(IllegalArgumentException.class, () -> ValidasiInput.validasiNama(null, "Nama"));
    }

    @Test
    void namaTerlaluPendekDitolak() {
        assertThrows(IllegalArgumentException.class, () -> ValidasiInput.validasiNama("Ab", "Nama"));
    }

    @Test
    void noHpValidDiterima() {
        assertEquals("081234567890", ValidasiInput.validasiNoHp("081234567890"));
    }

    @Test
    void noHpTidakValidDitolak() {
        assertThrows(IllegalArgumentException.class, () -> ValidasiInput.validasiNoHp("100"));
        assertThrows(IllegalArgumentException.class, () -> ValidasiInput.validasiNoHp("abc"));
        assertThrows(IllegalArgumentException.class, () -> ValidasiInput.validasiNoHp("6281234567890"));
        assertThrows(IllegalArgumentException.class, () -> ValidasiInput.validasiNoHp(""));
    }

    @Test
    void kataSandiPendekDitolak() {
        assertEquals("abcd", ValidasiInput.validasiKataSandi("abcd"));
        assertThrows(IllegalArgumentException.class, () -> ValidasiInput.validasiKataSandi("abc"));
        assertThrows(IllegalArgumentException.class, () -> ValidasiInput.validasiKataSandi(""));
    }

    @Test
    void angkaDesimalDenganKomaDiterima() {
        assertEquals(2.5, ValidasiInput.parseAngkaPositif("2,5", "Berat"), 0.001);
    }

    @Test
    void angkaTidakValidMelemparException() {
        assertThrows(IllegalArgumentException.class, () -> ValidasiInput.parseAngkaPositif("abc", "Berat"));
        assertThrows(IllegalArgumentException.class, () -> ValidasiInput.parseAngkaPositif("NaN", "Berat"));
        assertThrows(IllegalArgumentException.class, () -> ValidasiInput.parseAngkaPositif("", "Berat"));
    }

    @Test
    void angkaNolDanNegatifDitolak() {
        assertThrows(IllegalArgumentException.class, () -> ValidasiInput.parseAngkaPositif("0", "Berat"));
        assertThrows(IllegalArgumentException.class, () -> ValidasiInput.parseAngkaPositif("-3", "Berat"));
    }

    @Test
    void bilanganBulatPositif() {
        assertEquals(4, ValidasiInput.parseBilanganBulatPositif(" 4 ", "Durasi"));
        assertThrows(IllegalArgumentException.class, () -> ValidasiInput.parseBilanganBulatPositif("2.5", "Durasi"));
        assertThrows(IllegalArgumentException.class, () -> ValidasiInput.parseBilanganBulatPositif("0", "Durasi"));
    }

    @Test
    void bilanganBulatBolehNol() {
        assertEquals(0, ValidasiInput.parseBilanganBulat("0", "Jam buka"));
    }
}
