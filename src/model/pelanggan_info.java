/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author user7
 */
public class pelanggan_info {
    private final long userId;
    private final String nama;
    private final String email;
    private final String stsAktif;
    private final long jumlahTransaksi;
    
    public pelanggan_info(long userId, String nama, String email, String stsAktif, long jumlahTransaksi) {
        this.userId = userId;
        this.nama = nama;
        this.email = email;
        this.stsAktif = stsAktif;
        this.jumlahTransaksi = jumlahTransaksi;
    }
    
    
    
    public long getUserId() {
        return userId;
    }
    public String getNama() {
        return nama;
    }
    public String getEmail() {
        return email;
    }
    public String getStsAktif() {
        return stsAktif;
    }
    public long getJumlahTransaksi() {
        return jumlahTransaksi;
    }
}