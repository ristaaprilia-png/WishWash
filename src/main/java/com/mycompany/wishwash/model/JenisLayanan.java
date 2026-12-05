package com.mycompany.wishwash.model;

/** Jenis layanan yang dapat dibuat admin. Setiap jenis tahu cara membuat objek {@link Layanan}-nya. */
public enum JenisLayanan {
    /** Layanan yang dihitung per kg. */
    KILOAN("Kiloan") {
        @Override
        public Layanan buat(String nama, double harga, int durasiJam) {
            return new LayananKiloan(nama, harga, durasiJam);
        }
    },
    /** Layanan yang dihitung per item. */
    SATUAN("Satuan") {
        @Override
        public Layanan buat(String nama, double harga, int durasiJam) {
            return new LayananSatuan(nama, harga, durasiJam);
        }
    };

    private final String label;

    JenisLayanan(String label) {
        this.label = label;
    }

    /**
     * Membuat layanan sesuai jenis ini.
     *
     * @param nama      nama layanan
     * @param harga     harga per satuan
     * @param durasiJam durasi pengerjaan dalam jam
     * @return objek layanan yang sesuai
     * @throws IllegalArgumentException jika data layanan tidak valid
     */
    public abstract Layanan buat(String nama, double harga, int durasiJam);

    @Override
    public String toString() {
        return label;
    }
}
