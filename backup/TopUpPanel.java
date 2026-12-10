/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package view;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.sql.*;
import java.text.NumberFormat;
import java.util.*;
import java.util.List;
/**
 *
 * @author LENOVO
 */
public class TopUpPanel extends javax.swing.JPanel {

   // === KONFIGURASI DATABASE ===
    private static final String DB_URL = "jdbc:postgresql://localhost:5432/amane_store_v2";
    private static final String DB_USER = "postgres";
    private static final String DB_PASSWORD = "weslali";

    // === TEMA AMANE STORE ===
    private static final Color BG = new Color(3, 17, 39);
    private static final Color PANEL = new Color(4, 27, 59, 225);
    private static final Color BLUE = new Color(0, 145, 255);
    private static final Color YELLOW = new Color(255, 211, 0);
    private static final Color WHITE = new Color(238, 245, 255);
    private static final Color MUTED = new Color(153, 180, 212);
    private static final Color RED = new Color(235, 65, 75);
    private static final Color GREEN = new Color(0, 205, 130);

    private final DefaultTableModel model;
    private final JTable table;
    private final JTextField txtSearch = new JTextField();
    private final JComboBox<GameItem> cbFilterGame = new JComboBox<>();
    private final JComboBox<String> cbFilterStatus = new JComboBox<>(new String[]{"Semua Status", "ACTIVE", "INACTIVE"});
    private final JLabel lblInfo = new JLabel("Memuat data...");
    private final TableRowSorter<DefaultTableModel> sorter;
    private List<GameItem> games = new ArrayList<>();
    private JPanel toolbarPanel;

    public TopUpPanel() {
        setLayout(new BorderLayout(0, 15));
        setOpaque(false);
        setBorder(new EmptyBorder(20, 22, 20, 22));

        // Toolbar
        toolbarPanel = new JPanel(new GridBagLayout());
        toolbarPanel.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(0, 0, 0, 12);
        c.gridy = 0;
        c.fill = GridBagConstraints.HORIZONTAL;

        txtSearch.setToolTipText("Cari game atau nama produk...");
        styleInput(txtSearch);
        c.gridx = 0; c.weightx = 1; c.gridwidth = 1;
        toolbarPanel.add(txtSearch, c);

        styleCombo(cbFilterGame);
        cbFilterGame.addItem(new GameItem(0, "Semua Game"));
        c.gridx = 1; c.weightx = 0.25;
        toolbarPanel.add(cbFilterGame, c);

        styleCombo(cbFilterStatus);
        c.gridx = 2; c.weightx = 0.2;
        toolbarPanel.add(cbFilterStatus, c);

        JButton btnTambah = neonButton("＋ Tambah Data", YELLOW, YELLOW);
        c.gridx = 3; c.weightx = 0;
        c.insets = new Insets(0, 0, 0, 0);
        toolbarPanel.add(btnTambah, c);

        // Tabel: nama kolom disesuaikan dengan skema SQL
        model = new DefaultTableModel(new Object[]{"No", "Game", "Nama Produk", "Stok", "Harga", "Status", "Metode", "Aksi"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return col == 7; }
        };
        table = new JTable(model);
        table.setRowHeight(48);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setForeground(WHITE);
        table.setOpaque(false);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(new Color(0, 110, 220, 100));
        table.setSelectionForeground(Color.WHITE);
        table.setFillsViewportHeight(true);
        table.setAutoCreateColumnsFromModel(true);
        table.setDefaultRenderer(Object.class, new NeonCellRenderer());
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setForeground(WHITE);
        table.getTableHeader().setBackground(new Color(5, 48, 100));
        table.getTableHeader().setOpaque(true);
        table.getTableHeader().setPreferredSize(new Dimension(0, 48));
        table.getTableHeader().setBorder(new MatteBorder(0, 0, 2, 0, BLUE));

        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        table.getColumnModel().getColumn(0).setPreferredWidth(45);
        table.getColumnModel().getColumn(1).setPreferredWidth(140);
        table.getColumnModel().getColumn(2).setPreferredWidth(190);
        table.getColumnModel().getColumn(7).setPreferredWidth(180);
        table.getColumnModel().getColumn(7).setCellRenderer(new ActionRenderer());
        table.getColumnModel().getColumn(7).setCellEditor(new ActionEditor());

        JScrollPane scroll = new JScrollPane(table);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createLineBorder(BLUE, 1));
        scroll.getViewport().setBackground(new Color(0, 0, 0, 0));
        add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        lblInfo.setForeground(MUTED);
        footer.add(lblInfo, BorderLayout.WEST);
        JButton refresh = neonButton("⟳ Refresh", BLUE, WHITE);
        footer.add(refresh, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);

        btnTambah.addActionListener(e -> showForm(null));
        refresh.addActionListener(e -> loadAll());
        txtSearch.getDocument().addDocumentListener((SimpleDocumentListener) e -> applyFilter());
        cbFilterGame.addActionListener(e -> applyFilter());
        cbFilterStatus.addActionListener(e -> applyFilter());

        loadAll();
    }

    // Mengambil toolbar agar dapat dipasang terpisah di dashboard_admin.
    public JPanel getToolbarPanel() {
        return toolbarPanel;
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    private void loadAll() {
        model.setRowCount(0);
        games.clear();
        try (Connection con = connect()) {
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT id_game, nama_game FROM public.game ORDER BY nama_game" );
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) games.add(new GameItem(rs.getLong(1), rs.getString(2)));
            }
            cbFilterGame.removeAllItems();
            cbFilterGame.addItem(new GameItem(0, "Semua Game"));
            for (GameItem g : games) cbFilterGame.addItem(g);

            String sql = "SELECT b.id_barang, b.id_game, g.nama_game, b.nama_barang, b.nominal, b.harga, b.sts_aktif, " +
                    "COALESCE(db.sku,''), COALESCE(db.provider_sku,''), COALESCE(db.delivery_mode,'MANUAL') " +
                    "FROM public.barang b JOIN public.game g ON g.id_game=b.id_game " +
                    "LEFT JOIN public.\"detailBarang\" db ON db.id_barang=b.id_barang ORDER BY b.id_barang";
            try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                int no = 1;
                while (rs.next()) {
                    Product p = new Product(rs.getLong("id_barang"), rs.getLong("id_game"), rs.getString("nama_game"),
                            rs.getString("nama_barang"), rs.getInt("nominal"), rs.getBigDecimal("harga"),
                            rs.getString("sts_aktif"), rs.getString(8), rs.getString(9), rs.getString(10));
                    model.addRow(new Object[]{no++, p.gameName, p.name, p.nominal, rupiah(p.price), p.status, p.delivery, p});
                }
            }
            applyFilter();
        } catch (SQLException ex) {
            showError("Gagal mengambil data. Periksa koneksi database dan struktur tabel.\n" + ex.getMessage());
        }
    }

    private void applyFilter() {
        String q = txtSearch.getText().trim();
        List<RowFilter<Object, Object>> filters = new ArrayList<>();
        if (!q.isEmpty()) filters.add(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(q), 1, 2));
        GameItem selected = (GameItem) cbFilterGame.getSelectedItem();
        if (selected != null && selected.id != 0) {
            filters.add(new RowFilter<Object, Object>() {
                public boolean include(Entry<?, ?> e) {
                    Product p = (Product) e.getValue(7);
                    return p.gameId == selected.id;
                }
            });
        }
        String status = (String) cbFilterStatus.getSelectedItem();
        if (status != null && !status.equals("Semua Status"))
            filters.add(RowFilter.regexFilter("^" + status + "$", 5));
        sorter.setRowFilter(filters.isEmpty() ? null : RowFilter.andFilter(filters));
        lblInfo.setText("Menampilkan " + table.getRowCount() + " dari " + model.getRowCount() + " data");
    }

    private void showForm(Product old) {
        JDialog d = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), old == null ? "Tambah Produk Top Up" : "Edit Produk Top Up", true);
        d.setSize(540, 570);
        d.setLocationRelativeTo(this);
        d.setResizable(false);
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(BG);
        root.setBorder(new CompoundBorder(new LineBorder(YELLOW, 2), new EmptyBorder(22, 24, 22, 24)));
        JLabel title = new JLabel(old == null ? "＋  TAMBAH PRODUK TOP UP" : "✎  EDIT PRODUK TOP UP");
        title.setForeground(YELLOW); title.setFont(new Font("Segoe UI", Font.BOLD, 19));
        root.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout()); form.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints(); c.insets = new Insets(7, 4, 7, 4); c.fill = GridBagConstraints.HORIZONTAL;
        JComboBox<GameItem> game = new JComboBox<>(); for (GameItem g : games) game.addItem(g); styleCombo(game);
        JTextField nama = new JTextField(); styleInput(nama);
        JTextField nominal = new JTextField(); styleInput(nominal);
        JTextField harga = new JTextField(); styleInput(harga);
        JComboBox<String> status = new JComboBox<>(new String[]{"ACTIVE", "INACTIVE"}); styleCombo(status);
        JTextField sku = new JTextField(); styleInput(sku);
        JTextField providerSku = new JTextField(); styleInput(providerSku);
        JComboBox<String> delivery = new JComboBox<>(new String[]{"MANUAL", "AUTO", "BOTH"}); styleCombo(delivery);
        if (old != null) {
            for (int i=0; i<game.getItemCount(); i++) if (game.getItemAt(i).id == old.gameId) game.setSelectedIndex(i);
            nama.setText(old.name); nominal.setText(String.valueOf(old.nominal)); harga.setText(old.price.toPlainString());
            status.setSelectedItem(old.status); sku.setText(old.sku); providerSku.setText(old.providerSku); delivery.setSelectedItem(old.delivery);
        }
        addField(form, c, 0, "Game", game); addField(form, c, 1, "Nama Produk", nama);
        addField(form, c, 2, "Nominal", nominal); addField(form, c, 3, "Harga (Rp)", harga);
        addField(form, c, 4, "Status", status); addField(form, c, 5, "SKU", sku);
        addField(form, c, 6, "Provider SKU", providerSku); addField(form, c, 7, "Metode Pengiriman", delivery);
        root.add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT)); buttons.setOpaque(false);
        JButton cancel = neonButton("Batal", BLUE, WHITE); JButton save = neonButton("Simpan", YELLOW, BG);
        buttons.add(cancel); buttons.add(save); root.add(buttons, BorderLayout.SOUTH);
        cancel.addActionListener(e -> d.dispose());
        save.addActionListener(e -> {
            try {
                GameItem g = (GameItem) game.getSelectedItem();
                if (g == null) throw new IllegalArgumentException("Game harus dipilih.");
                String n = nama.getText().trim();
                if (n.isEmpty()) throw new IllegalArgumentException("Nama produk wajib diisi.");
                int nom = Integer.parseInt(nominal.getText().trim());
                BigDecimal h = new BigDecimal(harga.getText().trim());
                if (nom < 0 || h.signum() < 0) throw new IllegalArgumentException("Nominal dan harga tidak boleh negatif.");
                saveProduct(old, g.id, n, nom, h, (String)status.getSelectedItem(), sku.getText().trim(), providerSku.getText().trim(), (String)delivery.getSelectedItem());
                d.dispose(); loadAll();
            } catch (NumberFormatException ex) { showError("Nominal harus angka bulat dan harga harus angka yang valid."); }
              catch (IllegalArgumentException ex) { showError(ex.getMessage()); }
              catch (SQLException ex) { showError("Gagal menyimpan: " + ex.getMessage()); }
        });
        d.setContentPane(root); d.setVisible(true);
    }

    private void saveProduct(Product old, long gameId, String name, int nominal, BigDecimal price,
                             String status, String sku, String providerSku, String delivery) throws SQLException {
        String sqlInsert = "INSERT INTO public.barang (id_game,nama_barang,nominal,harga,sts_aktif) VALUES (?,?,?,?,?) RETURNING id_barang";
        String sqlUpdate = "UPDATE public.barang SET id_game=?,nama_barang=?,nominal=?,harga=?,sts_aktif=?,tgl_updated=CURRENT_TIMESTAMP WHERE id_barang=?";
        try (Connection con = connect()) {
            con.setAutoCommit(false);
            try {
                long id;
                if (old == null) {
                    try (PreparedStatement ps = con.prepareStatement(sqlInsert)) {
                        bindProduct(ps, gameId, name, nominal, price, status); try (ResultSet rs = ps.executeQuery()) { rs.next(); id = rs.getLong(1); }
                    }
                } else {
                    id = old.id;
                    try (PreparedStatement ps = con.prepareStatement(sqlUpdate)) {
                        bindProduct(ps, gameId, name, nominal, price, status); ps.setLong(6, id); ps.executeUpdate();
                    }
                }
                String detailSql = "INSERT INTO public.\"detailBarang\" (id_barang,sku,provider_sku,delivery_mode) VALUES (?,?,?,?) " +
                        "ON CONFLICT (id_barang) DO UPDATE SET sku=EXCLUDED.sku, provider_sku=EXCLUDED.provider_sku, delivery_mode=EXCLUDED.delivery_mode";
                try (PreparedStatement ps = con.prepareStatement(detailSql)) {
                    ps.setLong(1, id); ps.setString(2, sku.isEmpty()?null:sku); ps.setString(3, providerSku.isEmpty()?null:providerSku); ps.setString(4, delivery); ps.executeUpdate();
                }
                con.commit();
            } catch (SQLException ex) { con.rollback(); throw ex; }
            finally { con.setAutoCommit(true); }
        }
    }

    private void bindProduct(PreparedStatement ps, long gameId, String name, int nominal, BigDecimal price, String status) throws SQLException {
        ps.setLong(1, gameId); ps.setString(2, name); ps.setInt(3, nominal); ps.setBigDecimal(4, price); ps.setString(5, status);
    }

    private void viewProduct(Product p) {
        String info = "ID Barang : " + p.id + "\nGame : " + p.gameName + "\nNama Produk : " + p.name +
                "\nNominal : " + p.nominal + "\nHarga : " + rupiah(p.price) + "\nStatus : " + p.status +
                "\nSKU : " + (p.sku.isEmpty()?"-":p.sku) + "\nProvider SKU : " + (p.providerSku.isEmpty()?"-":p.providerSku) + "\nMetode : " + p.delivery;
        JTextArea area = new JTextArea(info); area.setEditable(false); area.setOpaque(false); area.setForeground(WHITE);
        area.setFont(new Font("Segoe UI", Font.PLAIN, 15)); area.setBorder(new EmptyBorder(12,12,12,12));
        JOptionPane.showMessageDialog(this, area, "Detail Produk Top Up", JOptionPane.INFORMATION_MESSAGE);
    }

    private void deleteProduct(Product p) {
        int confirm = JOptionPane.showConfirmDialog(this, "Hapus produk '" + p.name + "'?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        try (Connection con = connect(); PreparedStatement ps = con.prepareStatement("DELETE FROM public.barang WHERE id_barang=?")) {
            ps.setLong(1, p.id); ps.executeUpdate(); loadAll();
        } catch (SQLException ex) { showError("Gagal menghapus. Produk mungkin sudah digunakan pada transaksi.\n" + ex.getMessage()); }
    }

    private class ActionRenderer extends JPanel implements TableCellRenderer {
        private final JButton view = smallButton("◉", BLUE), edit = smallButton("✎", YELLOW), del = smallButton("▣", RED);
        ActionRenderer() { setOpaque(false); setLayout(new FlowLayout(FlowLayout.CENTER, 6, 6)); add(view); add(edit); add(del); }
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) { return this; }
    }
    private class ActionEditor extends AbstractCellEditor implements TableCellEditor {
        private final JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 6));
        private final JButton view = smallButton("◉", BLUE), edit = smallButton("✎", YELLOW), del = smallButton("▣", RED);
        private Product current;
        ActionEditor() {
            panel.setOpaque(false); panel.add(view); panel.add(edit); panel.add(del);
            view.addActionListener(e -> { fireEditingStopped(); viewProduct(current); });
            edit.addActionListener(e -> { fireEditingStopped(); showForm(current); });
            del.addActionListener(e -> { fireEditingStopped(); deleteProduct(current); });
        }
        public Component getTableCellEditorComponent(JTable t, Object v, boolean s, int r, int c) { current = (Product)t.getValueAt(r, 7); return panel; }
        public Object getCellEditorValue() { return current; }
    }

    private class NeonCellRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object value, boolean selected, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, value, selected, focus, row, col);
            setForeground(WHITE); setBorder(new EmptyBorder(0, 12, 0, 8));
            setBackground(selected ? new Color(0, 100, 190, 170) : (row % 2 == 0 ? new Color(2, 25, 55, 150) : new Color(4, 39, 78, 115)));
            if (col == 5) setForeground("ACTIVE".equals(value) ? GREEN : new Color(255, 105, 105));
            if (col == 4) setForeground(YELLOW);
            return this;
        }
    }

    private static void addField(JPanel p, GridBagConstraints c, int row, String label, JComponent input) {
        c.gridy = row; c.gridx = 0; c.weightx = 0; c.gridwidth = 1;
        JLabel l = new JLabel(label); l.setForeground(WHITE); l.setFont(new Font("Segoe UI", Font.BOLD, 13)); p.add(l, c);
        c.gridx = 1; c.weightx = 1; p.add(input, c);
    }
    private static void styleInput(JTextField f) {
        f.setBackground(new Color(2, 24, 52)); f.setForeground(WHITE); f.setCaretColor(YELLOW);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14)); f.setBorder(new CompoundBorder(new LineBorder(BLUE, 1), new EmptyBorder(9, 12, 9, 12)));
        f.setPreferredSize(new Dimension(150, 42));
    }
    private static void styleCombo(JComboBox<?> cb) {
        cb.setBackground(new Color(3, 35, 75)); cb.setForeground(WHITE); cb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cb.setBorder(new LineBorder(BLUE, 1)); cb.setPreferredSize(new Dimension(150, 42));
    }
    private static JButton neonButton(String text, Color border, Color foreground) {
        JButton b = new JButton(text); b.setForeground(foreground); b.setBackground(new Color(3, 29, 62));
        b.setFont(new Font("Segoe UI", Font.BOLD, 13)); b.setFocusPainted(false);
        b.setBorder(new CompoundBorder(new LineBorder(border, 2), new EmptyBorder(9, 15, 9, 15)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); return b;
    }
    private static JButton smallButton(String text, Color color) {
        JButton b = new JButton(text); b.setForeground(color); b.setBackground(new Color(2, 28, 60));
        b.setFont(new Font("Segoe UI", Font.BOLD, 17)); b.setFocusPainted(false);
        b.setBorder(new LineBorder(color, 2)); b.setPreferredSize(new Dimension(42, 34));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); return b;
    }
    private static String rupiah(BigDecimal n) {
        NumberFormat f = NumberFormat.getNumberInstance(new Locale("id", "ID")); f.setMaximumFractionDigits(0);
        return "Rp " + f.format(n);
    }
    private static void showError(String msg) { JOptionPane.showMessageDialog(null, msg, "AMANE STORE", JOptionPane.ERROR_MESSAGE); }

    private static class GameItem {
        final long id; final String name;
        GameItem(long id, String name) { this.id=id; this.name=name; }
        @Override public String toString() { return name; }
    }
    private static class Product {
        final long id, gameId; final String gameName, name, status, sku, providerSku, delivery; final int nominal; final BigDecimal price;
        Product(long id,long gameId,String gameName,String name,int nominal,BigDecimal price,String status,String sku,String providerSku,String delivery) {
            this.id=id; this.gameId=gameId; this.gameName=gameName; this.name=name; this.nominal=nominal; this.price=price;
            this.status=status; this.sku=sku; this.providerSku=providerSku; this.delivery=delivery;
        }
    }
    @FunctionalInterface private interface SimpleDocumentListener extends javax.swing.event.DocumentListener {
        void update(javax.swing.event.DocumentEvent e);
        @Override default void insertUpdate(javax.swing.event.DocumentEvent e) { update(e); }
        @Override default void removeUpdate(javax.swing.event.DocumentEvent e) { update(e); }
        @Override default void changedUpdate(javax.swing.event.DocumentEvent e) { update(e); }
    }

    // Jalankan class ini langsung untuk preview mandiri.
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("AMANE STORE - Produk Top Up");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1250, 760); frame.setLocationRelativeTo(null);
            JPanel background = new JPanel(new BorderLayout(0, 15)); background.setBackground(BG);
            TopUpPanel panel = new TopUpPanel();
            background.add(panel.getToolbarPanel(), BorderLayout.NORTH);
            background.add(panel, BorderLayout.CENTER);
            frame.setContentPane(background); frame.setVisible(true);
        });
    }
    
}
