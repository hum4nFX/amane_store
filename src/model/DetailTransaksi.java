
package model;

import java.math.BigDecimal;

public class DetailTransaksi {

    private long idDetail;
    private long idTransaksi;
    private String namaItem;
    private String jenisItem;
    private int jumlah;
    private BigDecimal hargaSatuan;
    private BigDecimal subtotal;

    public DetailTransaksi(
            long idDetail,
            long idTransaksi,
            String namaItem,
            String jenisItem,
            int jumlah,
            BigDecimal hargaSatuan,
            BigDecimal subtotal) {

        this.idDetail = idDetail;
        this.idTransaksi = idTransaksi;
        this.namaItem = namaItem;
        this.jenisItem = jenisItem;
        this.jumlah = jumlah;
        this.hargaSatuan = hargaSatuan;
        this.subtotal = subtotal;
    }

    public long getIdDetail() {
        return idDetail;
    }

    public long getIdTransaksi() {
        return idTransaksi;
    }

    public String getNamaItem() {
        return namaItem;
    }

    public String getJenisItem() {
        return jenisItem;
    }

    public int getJumlah() {
        return jumlah;
    }

    public BigDecimal getHargaSatuan() {
        return hargaSatuan;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }
}
