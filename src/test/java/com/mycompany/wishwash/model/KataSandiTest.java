package com.mycompany.wishwash.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class KataSandiTest {

    @Test
    void sandiYangBenarCocokDanYangSalahTidak() {
        KataSandi sandi = KataSandi.dariTeks("rahasia123");

        assertTrue(sandi.cocok("rahasia123"));
        assertFalse(sandi.cocok("Rahasia123"));
        assertFalse(sandi.cocok(""));
        assertFalse(sandi.cocok(null));
    }

    @Test
    void teksAsliTidakIkutTersimpan() {
        String tersimpan = KataSandi.dariTeks("rahasia123").untukDisimpan();

        assertFalse(tersimpan.contains("rahasia123"));
    }

    @Test
    void sandiSamaMenghasilkanHashBerbedaKarenaSalt() {
        String pertama = KataSandi.dariTeks("rahasia123").untukDisimpan();
        String kedua = KataSandi.dariTeks("rahasia123").untukDisimpan();

        assertFalse(pertama.equals(kedua));
    }

    @Test
    void bentukTersimpanBisaDipulihkanDanTetapCocok() {
        String tersimpan = KataSandi.dariTeks("rahasia123").untukDisimpan();

        KataSandi pulih = KataSandi.dariTersimpan(tersimpan);

        assertTrue(pulih.cocok("rahasia123"));
        assertEquals(tersimpan, pulih.untukDisimpan());
    }

    @Test
    void formatTersimpanYangSalahDitolak() {
        assertThrows(IllegalArgumentException.class, () -> KataSandi.dariTersimpan("tanpa-pemisah"));
        assertThrows(IllegalArgumentException.class, () -> KataSandi.dariTersimpan("a:b:c"));
        assertThrows(IllegalArgumentException.class, () -> KataSandi.dariTersimpan(null));
    }

    @Test
    void sandiKosongDitolak() {
        assertThrows(IllegalArgumentException.class, () -> KataSandi.dariTeks(""));
        assertThrows(IllegalArgumentException.class, () -> KataSandi.dariTeks(null));
    }
}
