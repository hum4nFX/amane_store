package model;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.table.AbstractTableModel;

/**
 * TableModel daftar produk top up. Kolom terakhir (Aksi) menyimpan objek
 * Barang agar tombol aksi tahu baris mana yang dipilih.
 */
public class barang_tabel extends AbstractTableModel {

    private static final String[] KOLOM = {"No", "Game", "Nama Produk", "Stok", "Harga", "Status", "Metode", "Aksi"};

    private List<Barang> data = new ArrayList<>();

    public void setData(List<Barang> baru) {
        this.data = new ArrayList<>(baru);
        fireTableDataChanged();
    }

    public Barang getBarang(int barisModel) {
        return data.get(barisModel);
    }

    @Override
    public int getRowCount() {
        return data.size();
    }

    @Override
    public int getColumnCount() {
        return KOLOM.length;
    }

    @Override
    public String getColumnName(int c) {
        return KOLOM[c];
    }

    @Override
    public boolean isCellEditable(int r, int c) {
        return c == 7;
    }

    @Override
    public Object getValueAt(int r, int c) {
        Barang b = data.get(r);
        switch (c) {
            case 0:
                return r + 1;
            case 1:
                return b.getNamaGame();
            case 2:
                return b.getNamaBarang();
            case 3:
                return b.getNominal();
            case 4:
                return rupiah(b);
            case 5:
                return b.getStatus();
            case 6:
                return b.getDelivery();
            case 7:
                return b;
            default:
                return null;
        }
    }

    private static String rupiah(Barang b) {
        NumberFormat f = NumberFormat.getNumberInstance(new Locale("id", "ID"));
        f.setMaximumFractionDigits(0);
        return "Rp " + f.format(b.getHarga());
    }
}
