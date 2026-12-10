package controller;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Barang;
import model.Game;
import skema.barang.BarangDAO;
import skema.game.GameDAO;
import view_admin.TopUpPanel;

/**
 * Controller khusus panel produk top up (barang).
 * Menghubungkan TopUpPanel (view) dengan BarangDAO & GameDAO (database).
 */
public class BarangController implements TopUpPanel.AksiBarang {

    private final TopUpPanel view;
    private final BarangDAO barangDao = new BarangDAO();
    private final GameDAO gameDao = new GameDAO();
    private List<Game> daftarGame = new ArrayList<>();

    public BarangController(TopUpPanel view) {
        this.view = view;
        view.TPset_aksi(this);
        view.TPget_tambah_btn().addActionListener(e -> ubah(null));
        view.TPget_refresh_btn().addActionListener(e -> muatUlang());
        muatUlang();
    }

    /** Mengambil ulang data game & barang dari database lalu menampilkannya. */
    @Override
    public void muatUlang() {
        view.kosongkanTabel();
        daftarGame = new ArrayList<>();
        try {
            daftarGame = gameDao.getAll();
            view.setDaftarGame(daftarGame);
            view.setDaftarBarang(barangDao.getAll());
        } catch (SQLException ex) {
            TopUpPanel.showError("Gagal mengambil data. Periksa koneksi database dan struktur tabel.\n" + ex.getMessage());
        }
    }

    @Override
    public void lihat(Barang barang) {
        view.tampilDetail(barang);
    }

    /** Barang null berarti form tambah data baru. */
    @Override
    public void ubah(Barang barang) {
        // SQLException dilempar ke dialog form agar pesan error tampil & form tetap terbuka
        view.tampilForm(barang, daftarGame, baru -> barangDao.simpan(baru));
    }

    @Override
    public void hapus(Barang barang) {
        if (!view.konfirmasiHapus(barang)) {
            return;
        }
        try {
            barangDao.hapus(barang.getIdBarang());
            muatUlang();
        } catch (SQLException ex) {
            TopUpPanel.showError("Gagal menghapus. Produk mungkin sudah digunakan pada transaksi.\n" + ex.getMessage());
        }
    }
}
