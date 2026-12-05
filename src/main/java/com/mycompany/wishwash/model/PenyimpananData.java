package com.mycompany.wishwash.model;

/** Kontrak penyimpanan data aplikasi. Model memanggilnya setiap kali data berubah. */
@FunctionalInterface
public interface PenyimpananData {

    /**
     * Menyimpan seluruh isi model.
     *
     * @param model model yang akan disimpan
     * @throws PenyimpananException jika penyimpanan gagal
     */
    void simpan(WishWashModel model);
}
