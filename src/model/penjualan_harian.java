/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Menyimpan total penjualan pada satu tanggal.
 */
public class penjualan_harian {
    private final LocalDate tanggal;
    private final BigDecimal totalPenjualan;
    
    public penjualan_harian(LocalDate tanggal, BigDecimal totalPenjualan) {
        this.tanggal = tanggal;
        this.totalPenjualan = totalPenjualan == null ? BigDecimal.ZERO : totalPenjualan;
    }
    public LocalDate getTanggal() {
        return tanggal;
    }
    public BigDecimal getTotalPenjualan() {
        return totalPenjualan;
    }
}
