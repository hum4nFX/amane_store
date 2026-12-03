/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 *
 * @author user7
 * Model untuk satu data transaksi yang ditampilkan pada dashboard admin.
 */
public class transaksi {
    private final String kodeTransaksi;
    private final Timestamp tanggal;
    private final String namaPelanggan;
    private final String idPlayer;
    private final String idServer;
    private final String namaMetode;
    private final String status;
    private final String statusPembayaran;
    private final BigDecimal total;
    
    
    
    public transaksi(String kodeTransaksi, Timestamp tanggal, String namaPelanggan, String idPlayer, String idServer, String namaMetode, String status, String statusPembayaran, BigDecimal total) {
        this.kodeTransaksi = kodeTransaksi;
        this.tanggal = tanggal;
        this.namaPelanggan = namaPelanggan;
        this.idPlayer = idPlayer;
        this.idServer = idServer;
        this.namaMetode = namaMetode;
        this.status = status;
        this.statusPembayaran = statusPembayaran;
        this.total = total;
    }
    
    
    
    public String getKodeTransaksi() {
        return kodeTransaksi;
    }
    public Timestamp getTanggal() {
        return tanggal;
    }
    public String getNamaPelanggan() {
        return namaPelanggan;
    }
    public String getIdPlayer() {
        return idPlayer;
    }
    public String getIdServer() {
        return idServer;
    }
    public String getNamaMetode() {
        return namaMetode;
    }
    public String getStatus() {
        return status;
    }
    public String getStatusPembayaran() {
        return statusPembayaran;
    }
    public BigDecimal getTotal() {
        return total;
    }
}