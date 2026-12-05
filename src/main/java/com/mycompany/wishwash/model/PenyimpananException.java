package com.mycompany.wishwash.model;

/** Kesalahan saat menyimpan atau membaca data aplikasi (misalnya folder tidak bisa ditulis atau berkas rusak). */
public class PenyimpananException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    /**
     * Membuat kesalahan penyimpanan.
     *
     * @param pesan  penjelasan yang siap ditampilkan ke pengguna
     * @param sebab  kesalahan asal (boleh {@code null})
     */
    public PenyimpananException(String pesan, Throwable sebab) {
        super(pesan, sebab);
    }
}
