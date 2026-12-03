package model;

/**
 * Model pengguna yang berhasil login.
 * Atribut disesuaikan dengan kolom yang dikembalikan fungsi login_user():
 * user_id (bigint), nama (varchar), role (varchar: ADMIN / CUSTOMER).
 */
public class users {

    private final long idUser;
    private final String nama;
    private final String role;

    public users(long idUser, String nama, String role) {
        this.idUser = idUser;
        this.nama = nama;
        this.role = role;
    }

    public long getIdUser() {
        return idUser;
    }

    public String getNama() {
        return nama;
    }

    public String getRole() {
        return role;
    }

    public boolean memilikiPeran(String peran) {
        return role != null && role.equalsIgnoreCase(peran);
    }
}