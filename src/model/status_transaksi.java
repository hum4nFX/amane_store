/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 * Jumlah transaksi untuk satu status (PENDING, PROCESSING, SUCCESS, FAILED, CANCELLED).
 * Dipakai oleh grafik "Status Transaksi" di menu Laporan.
 */
public class status_transaksi {
    private final String status;
    private final long jumlah;
    
    public status_transaksi(String status, long jumlah) {
        this.status = status;
        this.jumlah = jumlah;
    }
    
    
    
    public String getStatus() {
        return status;
    }
    public long getJumlah() {
        return jumlah;
    }
}