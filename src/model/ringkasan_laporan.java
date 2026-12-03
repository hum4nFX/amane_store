/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.math.BigDecimal;
/**
 *
 * @author user7
 */
public class ringkasan_laporan {
    private final long totalTransaksi;
    private final BigDecimal totalPendapatan;
    private final long totalPelanggan;
    
    public ringkasan_laporan(long totalTransaksi, BigDecimal totalPendapatan, long totalPelanggan) {
        this.totalTransaksi = totalTransaksi;
        this.totalPendapatan = totalPendapatan;
        this.totalPelanggan = totalPelanggan;
    }
    
    
    
    public long getTotalTransaksi() {
        return totalTransaksi;
    }
    public BigDecimal getTotalPendapatan() {
        return totalPendapatan;
    }
    public long getTotalPelanggan() {
        return totalPelanggan;
    }
}