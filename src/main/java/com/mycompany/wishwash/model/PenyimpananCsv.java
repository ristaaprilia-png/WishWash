package com.mycompany.wishwash.model;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Penyimpanan data ke berkas CSV di sebuah folder: pengguna.csv, layanan.csv, pesanan.csv,
 * dan pengaturan.csv. Kata sandi disimpan sebagai hash, bukan teks asli.
 */
public class PenyimpananCsv implements PenyimpananData {
    private static final String PEMISAH = ",";
    private static final String BARIS_BARU = "\n";
    private static final String SUFIKS_SEMENTARA = ".tmp";

    private static final String BERKAS_PENGGUNA = "pengguna.csv";
    private static final String BERKAS_LAYANAN = "layanan.csv";
    private static final String BERKAS_PESANAN = "pesanan.csv";
    private static final String BERKAS_PENGATURAN = "pengaturan.csv";

    private static final String HEADER_PENGGUNA = "peran,nama,noHp,sandi";
    private static final String HEADER_LAYANAN = "jenis,nama,harga,durasi";
    private static final String HEADER_PESANAN =
        "nomor,noHp,jenis,layanan,harga,durasi,jumlah,status,lunas,dibuat,mulai";
    private static final String HEADER_PENGATURAN = "jamBuka,jamTutup";

    private static final int KOLOM_PENGGUNA = 4;
    private static final int KOLOM_LAYANAN = 4;
    private static final int KOLOM_PESANAN = 11;
    private static final int KOLOM_PENGATURAN = 2;

    private final Path folder;

    /**
     * Membuat penyimpanan CSV.
     *
     * @param folder folder tempat berkas CSV disimpan (dibuat otomatis jika belum ada)
     */
    public PenyimpananCsv(Path folder) {
        this.folder = folder;
    }

    // ===== Menyimpan =====

    @Override
    public void simpan(WishWashModel model) {
        try {
            Files.createDirectories(folder);
            tulis(BERKAS_PENGGUNA, HEADER_PENGGUNA, barisPengguna(model));
            tulis(BERKAS_LAYANAN, HEADER_LAYANAN, barisLayanan(model));
            tulis(BERKAS_PESANAN, HEADER_PESANAN, barisPesanan(model));
            tulis(BERKAS_PENGATURAN, HEADER_PENGATURAN, barisPengaturan(model));
        } catch (IOException e) {
            throw new PenyimpananException(
                "Gagal menyimpan data ke folder " + folder + ": " + e.getMessage(), e);
        }
    }

    private List<String> barisPengguna(WishWashModel model) {
        List<String> baris = new ArrayList<>();
        for (Pengguna p : model.getDaftarPengguna()) {
            baris.add(gabung(p.getPeran(), p.getNama(), p.getNoHp(), p.getSandiTersimpan()));
        }
        return baris;
    }

    private List<String> barisLayanan(WishWashModel model) {
        List<String> baris = new ArrayList<>();
        for (Layanan l : model.getDaftarLayanan()) {
            baris.add(gabung(l.getJenis().name(), l.getNama(),
                String.valueOf(l.getHarga()), String.valueOf(l.getDurasi())));
        }
        return baris;
    }

    private List<String> barisPesanan(WishWashModel model) {
        List<String> baris = new ArrayList<>();
        for (Pesanan p : model.getSemuaPesanan()) {
            Layanan l = p.getLayanan();
            baris.add(gabung(p.getNomor(), p.getPelanggan().getNoHp(), l.getJenis().name(), l.getNama(),
                String.valueOf(l.getHarga()), String.valueOf(l.getDurasi()),
                String.valueOf(p.getJumlah()), String.valueOf(p.getIndeksStatus()),
                String.valueOf(p.isLunas()), p.getWaktuDibuat().toString(),
                p.getWaktuMulai() == null ? "" : p.getWaktuMulai().toString()));
        }
        return baris;
    }

    private List<String> barisPengaturan(WishWashModel model) {
        List<String> baris = new ArrayList<>();
        baris.add(gabung(String.valueOf(model.getJamBuka()), String.valueOf(model.getJamTutup())));
        return baris;
    }

    private String gabung(String... kolom) {
        for (String k : kolom) {
            if (k.contains(PEMISAH) || k.contains(BARIS_BARU)) {
                throw new PenyimpananException("Data mengandung karakter terlarang untuk CSV: " + k, null);
            }
        }
        return String.join(PEMISAH, kolom);
    }

    private void tulis(String berkas, String header, List<String> baris) throws IOException {
        List<String> isi = new ArrayList<>();
        isi.add(header);
        isi.addAll(baris);
        Path sementara = folder.resolve(berkas + SUFIKS_SEMENTARA);
        Files.write(sementara, isi, StandardCharsets.UTF_8);
        Files.move(sementara, folder.resolve(berkas), StandardCopyOption.REPLACE_EXISTING);
    }

    // ===== Memuat =====

    /**
     * Memuat data dari folder penyimpanan.
     * Jika berkasnya rusak, seluruh folder dipindahkan menjadi cadangan agar tidak tertimpa.
     *
     * @return model berisi data tersimpan, atau kosong jika belum pernah ada data tersimpan
     * @throws PenyimpananException jika data tersimpan rusak (sudah dipindahkan ke cadangan)
     */
    public Optional<WishWashModel> muat() {
        if (!Files.exists(folder.resolve(BERKAS_PENGGUNA))) {
            return Optional.empty();
        }
        try {
            return Optional.of(bacaModel());
        } catch (IOException | RuntimeException e) {
            Path cadangan = pindahkanKeCadangan();
            throw new PenyimpananException("Data tersimpan rusak (" + e.getMessage()
                + "). Berkas lama dipindahkan ke " + cadangan + ".", e);
        }
    }

    private WishWashModel bacaModel() throws IOException {
        WishWashModel model = new WishWashModel();
        model.kosongkanData();

        List<String[]> pengaturan = bacaBaris(BERKAS_PENGATURAN, KOLOM_PENGATURAN);
        if (pengaturan.size() != 1) {
            throw new IllegalArgumentException("pengaturan.csv harus berisi tepat satu baris data");
        }
        model.pulihkanJam(Integer.parseInt(pengaturan.get(0)[0]), Integer.parseInt(pengaturan.get(0)[1]));

        for (String[] k : bacaBaris(BERKAS_PENGGUNA, KOLOM_PENGGUNA)) {
            model.pulihkanPengguna(buatPengguna(k));
        }
        for (String[] k : bacaBaris(BERKAS_LAYANAN, KOLOM_LAYANAN)) {
            model.pulihkanLayanan(buatLayanan(k[0], k[1], k[2], k[3]));
        }
        for (String[] k : bacaBaris(BERKAS_PESANAN, KOLOM_PESANAN)) {
            model.pulihkanPesanan(buatPesanan(model, k));
        }
        return model;
    }

    private List<String[]> bacaBaris(String berkas, int jumlahKolom) throws IOException {
        List<String> semua = Files.readAllLines(folder.resolve(berkas), StandardCharsets.UTF_8);
        List<String[]> hasil = new ArrayList<>();
        for (int i = 1; i < semua.size(); i++) {
            String baris = semua.get(i);
            if (baris.trim().isEmpty()) {
                continue;
            }
            String[] kolom = baris.split(PEMISAH, -1);
            if (kolom.length != jumlahKolom) {
                throw new IllegalArgumentException(berkas + " baris " + (i + 1)
                    + " harus berisi " + jumlahKolom + " kolom");
            }
            hasil.add(kolom);
        }
        return hasil;
    }

    private Pengguna buatPengguna(String[] k) {
        KataSandi sandi = KataSandi.dariTersimpan(k[3]);
        if ("Admin".equals(k[0])) {
            return new Admin(k[1], k[2], sandi);
        }
        if ("Pelanggan".equals(k[0])) {
            return new Pelanggan(k[1], k[2], sandi);
        }
        throw new IllegalArgumentException("Peran tidak dikenal: " + k[0]);
    }

    private Layanan buatLayanan(String jenis, String nama, String harga, String durasi) {
        return JenisLayanan.valueOf(jenis).buat(nama, Double.parseDouble(harga), Integer.parseInt(durasi));
    }

    private Pesanan buatPesanan(WishWashModel model, String[] k) {
        Pelanggan pelanggan = cariPelanggan(model, k[1]);
        Layanan layanan = cariLayanan(model, k[3]);
        if (layanan == null) {
            // Layanan sudah dihapus admin: pesanan lama tetap memakai data layanan saat dipesan.
            layanan = buatLayanan(k[2], k[3], k[4], k[5]);
        }
        Pesanan pesanan = new Pesanan(pelanggan, layanan, Double.parseDouble(k[6]));
        pesanan.pulihkanIdentitas(k[0], LocalDateTime.parse(k[9]));
        pesanan.pulihkanStatus(Integer.parseInt(k[7]));
        pesanan.setLunas(Boolean.parseBoolean(k[8]));
        if (!k[10].isEmpty()) {
            pesanan.setWaktuMulai(LocalDateTime.parse(k[10]));
        }
        return pesanan;
    }

    private Pelanggan cariPelanggan(WishWashModel model, String noHp) {
        for (Pengguna p : model.getDaftarPengguna()) {
            if (p instanceof Pelanggan && p.getNoHp().equals(noHp)) {
                return (Pelanggan) p;
            }
        }
        throw new IllegalArgumentException("Pelanggan dengan No. HP " + noHp + " tidak ditemukan");
    }

    private Layanan cariLayanan(WishWashModel model, String nama) {
        for (Layanan l : model.getDaftarLayanan()) {
            if (l.getNama().equalsIgnoreCase(nama)) {
                return l;
            }
        }
        return null;
    }

    private Path pindahkanKeCadangan() {
        Path cadangan = folder.resolveSibling(folder.getFileName() + "-rusak-" + System.currentTimeMillis());
        try {
            Files.move(folder, cadangan);
        } catch (IOException e) {
            throw new PenyimpananException("Gagal memindahkan data rusak: " + e.getMessage(), e);
        }
        return cadangan;
    }
}
