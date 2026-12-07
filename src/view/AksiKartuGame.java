/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

import model.game;

/**
 * Dipakai supaya KartuGame tidak perlu tahu soal database atau DAO.
 * Kartu hanya "melapor" lewat sini saat tombolnya diklik;
 * page.java (controller) yang memutuskan apa yang terjadi selanjutnya.
 */
public interface AksiKartuGame {
    void onEdit(game data);
    void onHapus(game data);
}