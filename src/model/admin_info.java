/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author user7
 */
public class admin_info {
    private final long userId;
    private final String nama;
    private final String email;
    private final String stsAktif;
    
    public admin_info(long userId, String nama, String email, String stsAktif) {
        this.userId = userId;
        this.nama = nama;
        this.email = email;
        this.stsAktif = stsAktif;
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
    public boolean isAktif() {
        return "ACTIVE".equalsIgnoreCase(stsAktif);
    }
}