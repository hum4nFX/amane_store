/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package model;

/**
 * Model untuk akun pengguna yang berhasil login.
 *
 * @author Lorem Ipsum25
 */
public class Akun {

    private final Long idPengguna;
    private final String nama;
    private final String role;

    public Akun(Long idPengguna, String nama, String role) {
        this.idPengguna = idPengguna;
        this.nama = nama;
        this.role = role;
    }

    public Long getIdPengguna() {
        return idPengguna;
    }

    public String getNama() {
        return nama;
    }

    public String getRole() {
        return role;
    }

    public boolean memilikiPeran(String peran) {
        return this.role != null
                && this.role.equalsIgnoreCase(peran);
    }

    public boolean isAdmin() {
        return memilikiPeran("admin");
    }

    public boolean isKasir() {
        return memilikiPeran("kasir");
    }
}
