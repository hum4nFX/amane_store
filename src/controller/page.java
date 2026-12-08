package controller;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JOptionPane;
import library.autentikasi_exception;
import library.pengguna_dao;
import model.users;
import view.dashboard_admin;
import view.frontpage;
import view.login;
import view.Daftar;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import java.sql.SQLException;
import library.game_dao;
import library.laporan_dao;
import library.transaksi_dao;



public class page {
    private final frontpage fp = new frontpage();
    private final login lg = new login();
    private final dashboard_admin da = new dashboard_admin();
    private final Daftar df = new Daftar();
    private final pengguna_dao dao = new pengguna_dao();
    private users penggunaAktif;   // null = belum ada yang login
    private final transaksi_dao tDao = new transaksi_dao();
    private final laporan_dao lDao = new laporan_dao();
    private final game_dao gDao = new game_dao();
    
    
    
    public page() {
        fp.get_btn_login().addActionListener(new login_btn_listener());
        lg.get_login_btn().addActionListener(new login_klik_btn_listener());
        lg.get_close_btn().addActionListener(new login_close_btn_listener());   // baru
        lg.get_daftar_btn().addActionListener(new daftar_btn_listener());
        df.get_close_btn().addActionListener(new daftar_close_btn_listener());
        df.get_btn_daftar().addActionListener(new daftar_simpan_btn_listener());
        da.get_dashboard_btn().addActionListener(new menu_listener(dashboard_admin.Halaman.DASHBOARD));
        da.get_kelola_btn().addActionListener(new menu_listener(dashboard_admin.Halaman.KELOLA_GAME));
        da.get_transaksi_btn().addActionListener(new menu_listener(dashboard_admin.Halaman.TRANSAKSI));
        da.get_laporan_btn().addActionListener(new menu_listener(dashboard_admin.Halaman.LAPORAN));
        da.get_logout_btn().addActionListener(new logout_btn_listener());
        da.getFieldCariTransaksi().addActionListener(e -> cari_transaksi());   // tekan Enter
        da.getBtnCariTransaksi().addActionListener(e -> cari_transaksi());
        da.getFieldCariTanggal().addActionListener(e -> cari_transaksi());
        da.getComboStatus().addActionListener(e -> cari_transaksi());
        da.getComboJenisItem().addActionListener(e -> cari_transaksi());
        da.get_pengaturan_btn().addActionListener(new menu_listener(dashboard_admin.Halaman.PENGATURAN));
        fp.setVisible(true);
        
        
        
        for (javax.swing.JFrame jendela : new javax.swing.JFrame[]{fp, lg, df, da}) {
            jendela.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    konfirmasi_keluar(e.getWindow());
                }
            });
        }
        
        
        
        da.get_btn_tambah_game().addActionListener(e -> tambah_game());
        da.setAksiKartuGame(new view.AksiKartuGame() {
            @Override
            public void onEdit(model.game data) {
                ubah_game(data);
            }

            @Override
            public void onHapus(model.game data) {
                hapus_game(data);
            }
        });
        
        
        
        da.get_btn_ubah_password().addActionListener(e -> ubah_password());
        
        da.get_btn_tambah_admin().addActionListener(e -> tambah_admin());
        
        da.get_btn_kelola_admin().addActionListener(e -> kelola_admin());
        
        da.get_btn_kelola_pengguna().addActionListener(e -> kelola_pengguna());
    }
    
    
    
    private void cari_transaksi() {
        String kode = da.getFieldCariTransaksi().getText().trim();
        String tanggal = da.getFieldCariTanggal().getText().trim();
        String status = (String) da.getComboStatus().getSelectedItem();
        String jenisItem = (String) da.getComboJenisItem().getSelectedItem();
        try {
            da.tampilkanDataTransaksi(tDao.cariTransaksi(kode, tanggal, status, jenisItem));
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(da, ex.getMessage(), "FORMAT TANGGAL", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(da, "GAGAL MEMUAT TRANSAKSI:\n" + ex.getMessage(), "KESALAHAN DATABASE!", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    
    
    private class menu_listener implements ActionListener {
        private final dashboard_admin.Halaman tujuan;
        menu_listener(dashboard_admin.Halaman tujuan) {
            this.tujuan = tujuan;
        }
        
        
        
        @Override
        public void actionPerformed(ActionEvent e) {
            // mengganti halaman
            da.tampilkan_halaman(tujuan);
            if (tujuan == dashboard_admin.Halaman.DASHBOARD) {
                // memuat transaksi terbaru
                muat_data_transaksi_terbaru();
                
                // memuat grafik statistik penjualan
                muat_data_statistik_penjualan();
            } else if (tujuan == dashboard_admin.Halaman.TRANSAKSI) {
                muat_data_transaksi();
            } else if (tujuan == dashboard_admin.Halaman.LAPORAN) {
                muat_data_laporan();
            }
            if (tujuan == dashboard_admin.Halaman.TRANSAKSI) {
                muat_data_transaksi();
            } else if (tujuan == dashboard_admin.Halaman.LAPORAN) {
                muat_data_laporan();
            } else if (tujuan == dashboard_admin.Halaman.DASHBOARD) {
                muat_data_dashboard();
            } else if (tujuan == dashboard_admin.Halaman.KELOLA_GAME) {
                muat_data_kelola_game();
            }
        }
    }
    
    
    
    private void muat_data_dashboard() {
        try {
            da.tampilkanRingkasanHariIni(lDao.ambilRingkasanHariIni());
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(da, "GAGAL MEMUAT DATA DASHBOARD!\n" + ex.getMessage(), "KESALAHAN DATABASE!", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    
    
    private void muat_data_transaksi() {
        try {
            da.tampilkanDataTransaksi(tDao.ambilSemuaTransaksi());
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(da, "GAGAL MEMUAT TRANSAKSI:\n" + ex.getMessage(), "KESALAHAN DATABASE!", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    
    
    private void muat_data_laporan() {
            try {
                // memuat ringkasan Laporan
                da.tampilkanRingkasanLaporan(lDao.ambilRingkasan());
                
                // memuat data transaksi 7 hari terakhir
                da.tampilkanGrafikTransaksiHarian(lDao.ambilTransaksiPerHari());
                
                da.tampilkanPendapatangame(lDao.ambilPendapatanPerGame());   // baru
                
                da.tampilkanStatusTransaksi(lDao.ambilStatusTransaksi());
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(da, "GAGAL MEMUAT DATA LAPORAN:\n" + ex.getMessage(), "KESALAHAN DATABASE!", JOptionPane.ERROR_MESSAGE);
            }
        }
    
    
    
    // Saat tombol "Logout" pada dashboard diklik
    private class logout_btn_listener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            proses_logout();
        }
    }
    
    
    
    private void proses_logout() {
        int pilihan = JOptionPane.showConfirmDialog(da, "Apakah anda yakin ingin logout?", "Konfirmasi Logout", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (pilihan != JOptionPane.YES_OPTION) {
            return;  // batal, tetap di dashboard
        }
        
        penggunaAktif = null;  // hapus data sesi
        da.tampilkanDataTransaksi(new java.util.ArrayList<>());  // kosongkan tabel
        lg.getField_username().setText("");  // bersihkan form login
        lg.getField_password().setText("");
        lg.setVisible(true);  // tampilkan login dulu
        da.tampilkan_halaman(dashboard_admin.Halaman.DASHBOARD);
        da.dispose();  // baru tutup dashboard
    }
    
    
    
    // Saat tombol silang (X) pada halaman Daftar diklik
    private class daftar_close_btn_listener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            kembali_ke_login();
        }
    }
    
    
    
    // Dari halaman login menuju halaman daftar
    private class daftar_btn_listener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            df.getField_email().setText("");
            df.getField_username().setText("");
            df.getField_password().setText("");
            df.getField_password2().setText("");
            df.setVisible(true);  // tampilkan halaman Daftar dulu
            lg.dispose();  // baru tutup halaman login
        }
    }
    
    
    
    private void kembali_ke_login() {
        df.getField_email().setText("");
        df.getField_username().setText("");
        df.getField_password().setText("");
        df.getField_password2().setText("");
        lg.setVisible(true);   // tampilkan login dulu
        df.dispose();          // baru tutup halaman Daftar
    }
    
    

    // Dari halaman depan menuju halaman login
    private class login_btn_listener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            lg.setVisible(true);
            fp.dispose();
        }
    }

    
    
    // Saat tombol "Masuk" pada halaman login diklik
    private class login_klik_btn_listener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            proses_login();
        }
    }
    
    
    
    // Saat tombol silang (X) pada halaman login diklik
    private class login_close_btn_listener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            kembali_ke_frontpage();
        }
    }
    
    
    
    private void kembali_ke_frontpage() {
        lg.getField_username().setText("");   // bersihkan input
        lg.getField_password().setText("");
        fp.setVisible(true);                  // tampilkan frontpage dulu
        lg.dispose();                         // baru tutup halaman login
    }
    
    
    
    private void proses_login() {
        String username = lg.getField_username().getText().trim();
        String password = new String(lg.getField_password().getPassword());

        // Validasi input kosong
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(lg, "Username dan password wajib diisi.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            penggunaAktif = dao.login(username, password);
            lg.dispose(); //tutup halaman login
            da.setVisible(true);
            
            // memuat 3 konten dashboard
            muat_konten_dashboard();
            
            JOptionPane.showMessageDialog(da, "Selamat datang, " + penggunaAktif.getNama() + "-san", "Login Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (autentikasi_exception ex) {
            JOptionPane.showMessageDialog(lg, ex.getMessage(), "Login Gagal", JOptionPane.ERROR_MESSAGE);
            lg.getField_password().setText("");
        }
    }
    
    
    
    // Saat tombol "Daftar" pada halaman Daftar diklik
    private class daftar_simpan_btn_listener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            proses_daftar();
        }
    }
    
    
    
    private void proses_daftar() {
        String email    = df.getField_email().getText().trim();
        String username = df.getField_username().getText().trim();
        String password = new String(df.getField_password().getPassword());
        String konfirmasi = new String(df.getField_password2().getPassword());
        
        // Validasi cepat di sisi aplikasi
        if (email.isEmpty() || username.isEmpty() || password.isEmpty() || konfirmasi.isEmpty()) {
            JOptionPane.showMessageDialog(df, "WAJIB ISI SEMUA FIELD!", "PERINGATAN!", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (password.length() < 6) {
            JOptionPane.showMessageDialog(df, "PASSWORD MINIMAL 6 KARAKTER!", "PERINGATAN!", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (!password.equals((konfirmasi))) {
            JOptionPane.showMessageDialog(df, "PASSWORD TIDAK SAMA!", "PERINGATAN", JOptionPane.WARNING_MESSAGE);
            df.getField_password().setText("");
            df.getField_password2().setText("");
             return;
        }
        
        if (username.length() < 3) {
            JOptionPane.showMessageDialog(df, "Username minimal 3 karakter.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            JOptionPane.showMessageDialog(df, "Format email tidak valid.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            dao.daftar(username, email, password);
            
            JOptionPane.showMessageDialog(df, "AKUN BERHASIL DIBUAT! SILAKAN LOGIN MENGGUNAKAN AKUN BARU ANDA!.", "PENDAFTARAN BERHASIL!", JOptionPane.INFORMATION_MESSAGE);
            
            lg.getField_username().setText(username);   // bantu pengguna: username sudah terisi
            kembali_ke_login();
        
        } catch (autentikasi_exception ex) {
            JOptionPane.showMessageDialog(df, ex.getMessage(), "Pendaftaran Gagal", JOptionPane.ERROR_MESSAGE);
            df.getField_password().setText("");
        }
    }
    
    
    
    private void konfirmasi_keluar(java.awt.Component parent) {
        int pilihan = JOptionPane.showConfirmDialog(parent, "Apakah anda yakin ingin keluar?", "Konfirmasi Keluar", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }
        
//        Pesan perpisahan hanya untuk pengguna yang sudah login (dashboard). Di frontpage, login, dan daftar penggunaAktif bernilai null → langsung keluar.
        if (penggunaAktif != null) {
            JOptionPane.showOptionDialog(parent, "we miss u, " + penggunaAktif.getNama() + "-san... (つT_T)つ", "goodbye...", JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, new Object[]{"me too... ⊂(T_T⊂)"}, "me too ⊂(T_T⊂)");
        }
        System.exit(0);
    }
    
    
    
    /**
     * Memuat lima transaksi terbaru untuk Dashboard.
     */
    private void muat_data_transaksi_terbaru() {
        try {
            // mengambil lima transaksi terbaru dari database
            java.util.List<model.transaksi> data = tDao.ambilTransaksiTerbaru();
            
            // mengirim data menuju view
            da.tampilkanDataTransaksiTerbaru(data);
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(da, "GAGAL MEMUAT TRANSAKSI TERBARU:\n" + ex.getMessage(), "KESALAHAN DATABASE!", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    
    
    private void muat_data_statistik_penjualan() {
        try {
            // mengambil pendapatan harian dari postgresql
            da.tampilkanGrafikPenjualanHarian(lDao.ambilPenjualanPerHari());
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(da, "GAGAL MEMUAT STATISTIK PENJUALAN!\n" + ex.getMessage(), "KESALAHAN DATABASE!", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    
    
    private void muat_konten_dashboard() {
        muat_data_statistik_penjualan();
        muat_data_transaksi_terbaru();
        muat_data_dashboard();
    }
    
    
    
    private void muat_data_kelola_game() {
        try {
            da.tampilkanDaftarGame(gDao.ambilSemuaGame());
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(da, "GAGAL MEMUAT DATA GAME!\n" + ex.getMessage(), "KESALAHAN DATABASE!", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    
    
    private void tambah_game() {
        model.game hasil = view.FormGameDialog.tampilkan(da, null);   // null = mode tambah
        if (hasil == null) {
            return;   // pengguna menekan Batal
        }
        try {
            gDao.tambahGame(hasil.getNamaGame(), hasil.getDeveloper(), hasil.getDeskripsi(),
                    hasil.getStsAktif(), hasil.getGambarUrl());
            JOptionPane.showMessageDialog(da, "Game berhasil ditambahkan.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            muat_data_kelola_game();   // refresh grid
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(da, "Gagal menambah game:\n" + ex.getMessage(),
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    
    
    private void ubah_game(model.game dataLama) {
        model.game hasil = view.FormGameDialog.tampilkan(da, dataLama);   // terisi otomatis
        if (hasil == null) {
            return;
        }
        try {
            gDao.updateGame(dataLama.getIdGame(), hasil.getNamaGame(), hasil.getDeveloper(),
                    hasil.getDeskripsi(), hasil.getStsAktif(), hasil.getGambarUrl());
            JOptionPane.showMessageDialog(da, "Game berhasil diubah.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            muat_data_kelola_game();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(da, "Gagal mengubah game:\n" + ex.getMessage(),
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    
    
    private void hapus_game(model.game data) {
        int pilihan = JOptionPane.showConfirmDialog(da,
                "Yakin ingin menghapus \"" + data.getNamaGame() + "\"?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            gDao.hapusGame(data.getIdGame());
            JOptionPane.showMessageDialog(da, "Game berhasil dihapus.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            muat_data_kelola_game();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(da, ex.getMessage(), "Tidak Bisa Menghapus", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    
    
    private void ubah_password() {
        String[] hasil = view.FormUbahPasswordDialog.tampilkan(da);
        if (hasil == null) {
            return;   // pengguna menekan Batal
        }

        String passwordLama = hasil[0];
        String passwordBaru = hasil[1];

        try {
            dao.ubahPassword(penggunaAktif.getIdUser(), passwordLama, passwordBaru);
            JOptionPane.showMessageDialog(da, "Password berhasil diubah.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (autentikasi_exception ex) {
            JOptionPane.showMessageDialog(da, ex.getMessage(), "Gagal Mengubah Password", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    
    
    private void tambah_admin() {
        String[] hasil = view.FormTambahAdminDialog.tampilkan(da);
        if (hasil == null) {
            return;   // pengguna menekan Batal
        }

        String nama = hasil[0];
        String email = hasil[1];
        String password = hasil[2];

        try {
            dao.tambahAdmin(nama, email, password);
            JOptionPane.showMessageDialog(da, "Admin \"" + nama + "\" berhasil ditambahkan.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (autentikasi_exception ex) {
            JOptionPane.showMessageDialog(da, ex.getMessage(), "Gagal Menambah Admin", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    
    
    private view.FormKelolaAdminDialog dialogKelolaAdmin;
    
    
    
    private void kelola_admin() {
        dialogKelolaAdmin = new view.FormKelolaAdminDialog(da, data -> ubah_status_admin(data));
        muat_daftar_admin();
        dialogKelolaAdmin.setVisible(true);   // modal, baris ini menunggu sampai dialog ditutup
    }
    
    
    
    private void muat_daftar_admin() {
        try {
            dialogKelolaAdmin.setDaftarAdmin(dao.ambilSemuaAdmin());
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(da, "Gagal memuat daftar admin:\n" + ex.getMessage(),
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    
    
    private void ubah_status_admin(model.admin_info data) {
        String statusBaru = data.isAktif() ? "INACTIVE" : "ACTIVE";
        String aksiTeks = data.isAktif() ? "menonaktifkan" : "mengaktifkan";

        int pilihan = JOptionPane.showConfirmDialog(dialogKelolaAdmin,
                "Yakin ingin " + aksiTeks + " admin \"" + data.getNama() + "\"?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            dao.ubahStatusAdmin(data.getUserId(), statusBaru, penggunaAktif.getIdUser());
            muat_daftar_admin();   // refresh daftar supaya status & tombol ikut berubah
        } catch (autentikasi_exception ex) {
            JOptionPane.showMessageDialog(dialogKelolaAdmin, ex.getMessage(),
                    "Tidak Bisa Mengubah Status", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    
    
    private view.FormKelolaPelangganDialog dialogKelolaPelanggan;
    
    
    
    private void kelola_pengguna() {
        dialogKelolaPelanggan = new view.FormKelolaPelangganDialog(da, data -> hapus_pelanggan(data));
        muat_daftar_pelanggan();
        dialogKelolaPelanggan.setVisible(true);
    }
    
    
    
    private void muat_daftar_pelanggan() {
        try {
            dialogKelolaPelanggan.setDaftarPelanggan(dao.ambilSemuaPelanggan());
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(da, "Gagal memuat daftar pelanggan:\n" + ex.getMessage(),
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    
    
    private void hapus_pelanggan(model.pelanggan_info data) {
        int pilihan = JOptionPane.showConfirmDialog(dialogKelolaPelanggan,
                "Yakin ingin MENGHAPUS PERMANEN akun \"" + data.getNama() + "\"?\n"
                + "Tindakan ini tidak bisa dibatalkan.",
                "Konfirmasi Hapus Permanen", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.hapusPelanggan(data.getUserId());
            muat_daftar_pelanggan();   // refresh daftar
        } catch (autentikasi_exception ex) {
            JOptionPane.showMessageDialog(dialogKelolaPelanggan, ex.getMessage(),
                    "Tidak Bisa Menghapus", JOptionPane.ERROR_MESSAGE);
        }
    }
}