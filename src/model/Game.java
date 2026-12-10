package model;

/** Model untuk tabel public.game. */
public class Game {

    private final long idGame;
    private final String namaGame;

    public Game(long idGame, String namaGame) {
        this.idGame = idGame;
        this.namaGame = namaGame;
    }

    public long getIdGame() {
        return idGame;
    }

    public String getNamaGame() {
        return namaGame;
    }

    // Dipakai oleh JComboBox untuk menampilkan nama game.
    @Override
    public String toString() {
        return namaGame;
    }
}
