package com.mycompany.wishwash.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class AntreanLaundryTest {
    private final AntreanLaundry antrean = new AntreanLaundry();

    @Test
    void jamOperasionalAwalPukul8Sampai20() {
        assertEquals(8, antrean.getJamBuka());
        assertEquals(20, antrean.getJamTutup());
    }

    @Test
    void durasiDalamJamKerjaTidakMelewatiJamTutup() {
        LocalDateTime hasil = antrean.tambahJamKerja(LocalDateTime.of(2026, 12, 7, 9, 0), 3);

        assertEquals(LocalDateTime.of(2026, 12, 7, 12, 0), hasil);
    }

    @Test
    void sisaDurasiPindahKeHariBerikutnya() {
        LocalDateTime hasil = antrean.tambahJamKerja(LocalDateTime.of(2026, 12, 7, 18, 0), 4);

        assertEquals(LocalDateTime.of(2026, 12, 8, 10, 0), hasil);
    }

    @Test
    void mulaiSebelumJamBukaDiundurKeJamBuka() {
        LocalDateTime hasil = antrean.tambahJamKerja(LocalDateTime.of(2026, 12, 7, 6, 0), 2);

        assertEquals(LocalDateTime.of(2026, 12, 7, 10, 0), hasil);
    }

    @Test
    void mulaiSetelahJamTutupDiundurKeHariBerikutnya() {
        LocalDateTime hasil = antrean.tambahJamKerja(LocalDateTime.of(2026, 12, 7, 21, 0), 1);

        assertEquals(LocalDateTime.of(2026, 12, 8, 9, 0), hasil);
    }

    @Test
    void buka24JamMelewatiTengahMalam() {
        antrean.setJamOperasional(0, 24);

        LocalDateTime hasil = antrean.tambahJamKerja(LocalDateTime.of(2026, 12, 7, 23, 0), 2);

        assertEquals(LocalDateTime.of(2026, 12, 8, 1, 0), hasil);
    }

    @Test
    void jamOperasionalValidDiterima() {
        antrean.setJamOperasional(7, 22);

        assertEquals(7, antrean.getJamBuka());
        assertEquals(22, antrean.getJamTutup());
    }

    @Test
    void jamOperasionalTidakValidDitolak() {
        assertThrows(IllegalArgumentException.class, () -> antrean.setJamOperasional(10, 10));
        assertThrows(IllegalArgumentException.class, () -> antrean.setJamOperasional(12, 8));
        assertThrows(IllegalArgumentException.class, () -> antrean.setJamOperasional(-1, 20));
        assertThrows(IllegalArgumentException.class, () -> antrean.setJamOperasional(8, 25));
    }
}
