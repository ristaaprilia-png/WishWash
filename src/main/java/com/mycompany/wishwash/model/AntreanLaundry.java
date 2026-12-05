package com.mycompany.wishwash.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedList;
import java.util.Queue;

/**
 * Antrean pesanan yang sedang dikerjakan, sekaligus penghitung estimasi selesai
 * berdasarkan jam operasional laundry.
 */
public class AntreanLaundry {
    private static final int JAM_BUKA_AWAL = 8;
    private static final int JAM_TUTUP_AWAL = 20;
    private static final int JAM_SEHARI = 24;
    private static final int MENIT_PER_JAM = 60;

    private final Queue<Pesanan> antrean = new LinkedList<>();
    private int jamBuka = JAM_BUKA_AWAL;
    private int jamTutup = JAM_TUTUP_AWAL;

    /** Membuat antrean kosong dengan jam operasional awal pukul 08.00-20.00. */
    public AntreanLaundry() {
        // Nilai awal sudah ditetapkan pada deklarasi field.
    }

    /**
     * Mengambil jam buka.
     *
     * @return jam buka (0-23)
     */
    public int getJamBuka() {
        return jamBuka;
    }

    /**
     * Mengambil jam tutup.
     *
     * @return jam tutup (1-24)
     */
    public int getJamTutup() {
        return jamTutup;
    }

    /**
     * Mengatur jam operasional lalu menghitung ulang estimasi seluruh antrean.
     *
     * @param buka  jam buka (0-23)
     * @param tutup jam tutup (1-24), harus lebih besar dari jam buka
     * @throws IllegalArgumentException jika rentang jam tidak valid
     */
    public void setJamOperasional(int buka, int tutup) {
        if (buka < 0 || tutup > JAM_SEHARI || buka >= tutup) {
            throw new IllegalArgumentException(
                "Jam buka harus 0-23, jam tutup 1-24, dan jam buka harus lebih kecil dari jam tutup.");
        }
        this.jamBuka = buka;
        this.jamTutup = tutup;
        perbaruiEstimasi();
    }

    /**
     * Menambah durasi kerja ke waktu mulai dengan hanya menghitung jam operasional.
     *
     * @param mulai waktu mulai
     * @param jam   durasi dalam jam kerja
     * @return waktu selesai
     */
    public LocalDateTime tambahJamKerja(LocalDateTime mulai, int jam) {
        LocalDateTime t = sesuaikanJamKerja(mulai);
        int sisaMenit = jam * MENIT_PER_JAM;
        while (sisaMenit > 0) {
            int tersediaHariIni = (int) java.time.Duration.between(t, waktuTutup(t.toLocalDate())).toMinutes();
            if (sisaMenit <= tersediaHariIni) {
                return t.plusMinutes(sisaMenit);
            }
            sisaMenit -= tersediaHariIni;
            t = t.toLocalDate().plusDays(1).atTime(jamBuka, 0);
        }
        return t;
    }

    /**
     * Menghitung estimasi selesai untuk pesanan baru dengan layanan tertentu
     * jika pesanan itu masuk di belakang antrean saat ini.
     *
     * @param layanan layanan yang akan dipesan
     * @return perkiraan waktu selesai
     */
    public LocalDateTime hitungEstimasiBaru(Layanan layanan) {
        perbaruiEstimasi();
        LocalDateTime kursor = LocalDateTime.now();
        for (Pesanan p : antrean) {
            kursor = p.getEstimasiSelesai();
        }
        return tambahJamKerja(kursor, layanan.getDurasi());
    }

    /**
     * Memasukkan pesanan ke belakang antrean.
     *
     * @param p pesanan yang masuk
     */
    public void tambah(Pesanan p) {
        antrean.add(p);
        perbaruiEstimasi();
    }

    /**
     * Mengeluarkan pesanan dari antrean (pengerjaan selesai).
     *
     * @param p pesanan yang keluar
     */
    public void keluarkan(Pesanan p) {
        antrean.remove(p);
        perbaruiEstimasi();
    }

    /** Menghitung ulang estimasi selesai semua pesanan di antrean. */
    public void perbaruiEstimasi() {
        LocalDateTime sekarang = LocalDateTime.now();
        LocalDateTime kursor = sekarang;
        boolean terdepan = true;
        for (Pesanan p : antrean) {
            LocalDateTime selesai = terdepan
                ? hitungSelesaiTerdepan(p, sekarang)
                : tambahJamKerja(kursor, p.getLayanan().getDurasi());
            terdepan = false;
            p.setEstimasiSelesai(selesai);
            kursor = selesai;
        }
    }

    private LocalDateTime hitungSelesaiTerdepan(Pesanan p, LocalDateTime sekarang) {
        if (p.getWaktuMulai() == null) {
            p.setWaktuMulai(sekarang);
        }
        LocalDateTime selesai = tambahJamKerja(p.getWaktuMulai(), p.getLayanan().getDurasi());
        return selesai.isBefore(sekarang) ? sekarang : selesai;
    }

    private LocalDateTime waktuTutup(LocalDate tanggal) {
        if (jamTutup == JAM_SEHARI) {
            return tanggal.plusDays(1).atStartOfDay();
        }
        return tanggal.atTime(jamTutup, 0);
    }

    private LocalDateTime sesuaikanJamKerja(LocalDateTime t) {
        LocalTime buka = LocalTime.of(jamBuka, 0);
        if (t.toLocalTime().isBefore(buka)) {
            return t.toLocalDate().atTime(buka);
        }
        if (jamTutup < JAM_SEHARI && !t.toLocalTime().isBefore(LocalTime.of(jamTutup, 0))) {
            return t.toLocalDate().plusDays(1).atTime(buka);
        }
        return t;
    }
}
