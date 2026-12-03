/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.time.LocalDate;

/**
 *
 * @author user7
 */
public class transaksi_harian {
    private final LocalDate tanggal;
    private final long jumlahTransaksi;
    
    public transaksi_harian(LocalDate tanggal, long jumlahTransaksi) {
        this.tanggal = tanggal;
        this.jumlahTransaksi = jumlahTransaksi;
    }
    
    
    
    public LocalDate getTanggal() {
        return tanggal;
    }
    public long getJumlahTransaksi() {
        return jumlahTransaksi;
    }
}