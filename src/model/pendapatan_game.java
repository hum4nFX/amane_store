/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.math.BigDecimal;

/**
 * Total pendapatan satu game, dari transaksi yang statusnya SUCCESS.
 * Dipakai oleh grafik "Pendapatan per Game" di menu Laporan.
 */
public class pendapatan_game {
    private final String namaGame;
    private final BigDecimal totalPendapatan;

    public pendapatan_game(String namaGame, BigDecimal totalPendapatan) {
        this.namaGame = namaGame;
        this.totalPendapatan = totalPendapatan;
    }
    
    
    
    public String getNamaGame() {
        return namaGame;
    }
    public BigDecimal getTotalPendapatan() {
        return totalPendapatan;
    }
}
