package model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Transaksi {

    private long idTransaksi;
    private String kodeTransaksi;
    private String namaPelanggan;
    private String namaMetode;
    private Timestamp tanggal;
    private String idPlayer;
    private String idServer;
    private String processMode;
    private String status;
    private String paymentStatus;
    private BigDecimal subtotal;
    private BigDecimal diskon;
    private BigDecimal total;

    public Transaksi(
            long idTransaksi,
            String kodeTransaksi,
            String namaPelanggan,
            String namaMetode,
            Timestamp tanggal,
            String idPlayer,
            String idServer,
            String processMode,
            String status,
            String paymentStatus,
            BigDecimal subtotal,
            BigDecimal diskon,
            BigDecimal total) {

        this.idTransaksi = idTransaksi;
        this.kodeTransaksi = kodeTransaksi;
        this.namaPelanggan = namaPelanggan;
        this.namaMetode = namaMetode;
        this.tanggal = tanggal;
        this.idPlayer = idPlayer;
        this.idServer = idServer;
        this.processMode = processMode;
        this.status = status;
        this.paymentStatus = paymentStatus;
        this.subtotal = subtotal;
        this.diskon = diskon;
        this.total = total;
    }

    public long getIdTransaksi() {
        return idTransaksi;
    }

    public String getKodeTransaksi() {
        return kodeTransaksi;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public String getNamaMetode() {
        return namaMetode;
    }

    public Timestamp getTanggal() {
        return tanggal;
    }

    public String getIdPlayer() {
        return idPlayer;
    }

    public String getIdServer() {
        return idServer;
    }

    public String getProcessMode() {
        return processMode;
    }

    public String getStatus() {
        return status;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getDiskon() {
        return diskon;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }
}
