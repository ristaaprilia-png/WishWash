package com.mycompany.wishwash.view;

import com.mycompany.wishwash.model.Layanan;
import com.mycompany.wishwash.model.Pengguna;
import com.mycompany.wishwash.model.Pesanan;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/** Komponen UI yang dipakai bersama oleh beberapa View (tabel, header, form, tema). */
final class Komponen {
    /** Warna dasar aplikasi: putih kebiruan dengan aksen biru. */
    static final String TEMA = "-fx-base: #f5faff; -fx-accent: #42a5f5;";

    private static final double JARAK = 10;
    private static final double LEBAR_KOLOM_BESAR = 250;
    private static final double LEBAR_KOLOM_SEDANG = 150;
    private static final double LEBAR_KOLOM_KECIL = 100;

    private Komponen() {
    }

    static <S> TableColumn<S, String> kolom(String judul, double lebar, Function<S, String> isi) {
        TableColumn<S, String> kolom = new TableColumn<>(judul);
        kolom.setPrefWidth(lebar);
        kolom.setCellValueFactory(c -> new ReadOnlyStringWrapper(isi.apply(c.getValue())));
        return kolom;
    }

    static TableView<Layanan> buatTabelLayanan() {
        TableView<Layanan> tabel = new TableView<>();
        tabel.getColumns().add(kolom("Layanan", LEBAR_KOLOM_BESAR, Layanan::getNama));
        tabel.getColumns().add(kolom("Harga", LEBAR_KOLOM_SEDANG,
            l -> Format.rupiah(l.getHarga()) + "/" + l.getSatuan()));
        tabel.getColumns().add(kolom("Durasi", LEBAR_KOLOM_KECIL, l -> l.getDurasi() + " jam"));
        return tabel;
    }

    static TableView<Pesanan> buatTabelPesanan() {
        TableView<Pesanan> tabel = new TableView<>();
        tabel.getColumns().add(kolom("No", 80, Pesanan::getNomor));
        tabel.getColumns().add(kolom("Pelanggan", LEBAR_KOLOM_SEDANG, p -> p.getPelanggan().getNama()));
        tabel.getColumns().add(kolom("Layanan", LEBAR_KOLOM_SEDANG, p -> p.getLayanan().getNama()));
        tabel.getColumns().add(kolom("Jumlah", LEBAR_KOLOM_KECIL,
            p -> String.format("%.1f %s", p.getJumlah(), p.getLayanan().getSatuan())));
        tabel.getColumns().add(kolom("Biaya", LEBAR_KOLOM_KECIL, p -> Format.rupiah(p.getBiaya())));
        tabel.getColumns().add(kolom("Status", LEBAR_KOLOM_KECIL, Pesanan::getStatus));
        tabel.getColumns().add(kolom("Estimasi", LEBAR_KOLOM_SEDANG,
            p -> p.sedangDikerjakan() ? Format.waktu(p.getEstimasiSelesai()) : "-"));
        tabel.getColumns().add(kolom("Bayar", LEBAR_KOLOM_KECIL, p -> p.isLunas() ? "LUNAS" : "BELUM LUNAS"));
        return tabel;
    }

    static HBox buatHeader(Pengguna pengguna, Button tombolLogout) {
        Label sapaan = new Label("Selamat datang, " + pengguna.getNama() + " (" + pengguna.getPeran() + ")");
        sapaan.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        Region pengisi = new Region();
        HBox.setHgrow(pengisi, Priority.ALWAYS);
        HBox header = new HBox(JARAK, sapaan, pengisi, tombolLogout);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(JARAK));
        return header;
    }

    static GridPane buatForm() {
        GridPane form = new GridPane();
        form.setHgap(JARAK);
        form.setVgap(JARAK);
        form.setPadding(new Insets(2 * JARAK));
        return form;
    }

    static Label judul(String teks) {
        Label label = new Label(teks);
        label.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        return label;
    }

    static void aksi(Button tombol, Runnable aksi) {
        tombol.setOnAction(e -> aksi.run());
    }

    static void saatDipilih(Tab tab, Runnable aksi) {
        tab.setOnSelectionChanged(e -> {
            if (tab.isSelected()) {
                aksi.run();
            }
        });
    }
}
