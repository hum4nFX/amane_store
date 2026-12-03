/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 * Satu baris dari tabel game, dilengkapi jumlah paket yang dimilikinya
 * (hasil JOIN ke tabel paket, bukan kolom asli tabel game).
 */
public class game {
    private final long idGame;
    private final String namaGame;
    private final String developer;
    private final String deskripsi;
    private final String stsAktif;
    private final String gambarUrl;
    private final long jumlahPaket;
    
    public game(long idGame,
            String namaGame,
            String developer,
            String deskripsi,
            String stsAktif,
            String gambarUrl,
            long jumlahPaket) {
        this.idGame = idGame;
        this.namaGame = namaGame;
        this.developer = developer;
        this.deskripsi = deskripsi;
        this.stsAktif = stsAktif;
        this.gambarUrl = gambarUrl;
        this.jumlahPaket = jumlahPaket;
    }
    public long getIdGame() {
        return idGame;
    }
    public String getNamaGame() {
        return namaGame;
    }
    public String getDeveloper() {
        return developer;
    }
    public String getDeskripsi() {
        return deskripsi;
    }
    public String getStsAktif() {
        return stsAktif;
    }
    public String getGambarUrl() {
        return gambarUrl;
    }
    public long getJumlahPaket() {
        return jumlahPaket;
    }
    
    
    
    public boolean isAktif() {
        return "ACTIVE".equalsIgnoreCase(stsAktif);
    }
}