package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Dokumen Purchase Order (PO) pengadaan barang ke pemasok tetap,
 * mendukung pemisahan barang baik/rusak serta opsi pembayaran Tunai / Utang Dagang.
 */
public class PurchaseOrder {

    private final String nomorPo;
    private final LocalDateTime tanggalOrder;
    private final String pemasok;
    private final String kodeBarang;
    private final String namaBarang;
    private final int jumlahOrder;
    private final double hargaBeliSatuan;
    private final String metodeBayar; // TUNAI atau UTANG_DAGANG
    private final LocalDate jatuhTempo;
    private String status; // MENUNGGU_PENERIMAAN, SELESAI, VERIFIKASI_RUSAK, DIRETUR_PEMASOK
    private int jumlahBaikDiterima;
    private int jumlahRusakDiterima;

    public PurchaseOrder(String nomorPo, LocalDateTime tanggalOrder,
            String pemasok, String kodeBarang, String namaBarang,
            int jumlahOrder, double hargaBeliSatuan, String metodeBayar,
            LocalDate jatuhTempo, String status,
            int jumlahBaikDiterima, int jumlahRusakDiterima) {
        this.nomorPo = nomorPo;
        this.tanggalOrder = tanggalOrder;
        this.pemasok = pemasok;
        this.kodeBarang = kodeBarang;
        this.namaBarang = namaBarang;
        this.jumlahOrder = jumlahOrder;
        this.hargaBeliSatuan = hargaBeliSatuan;
        this.metodeBayar = metodeBayar;
        this.jatuhTempo = jatuhTempo;
        this.status = status;
        this.jumlahBaikDiterima = jumlahBaikDiterima;
        this.jumlahRusakDiterima = jumlahRusakDiterima;
    }

    public String getNomorPo() { return nomorPo; }
    public LocalDateTime getTanggalOrder() { return tanggalOrder; }
    public String getPemasok() { return pemasok; }
    public String getKodeBarang() { return kodeBarang; }
    public String getNamaBarang() { return namaBarang; }
    public int getJumlahOrder() { return jumlahOrder; }
    public double getHargaBeliSatuan() { return hargaBeliSatuan; }
    public double getTotalNominal() { return jumlahOrder * hargaBeliSatuan; }
    public String getMetodeBayar() { return metodeBayar; }
    public LocalDate getJatuhTempo() { return jatuhTempo; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getJumlahBaikDiterima() { return jumlahBaikDiterima; }
    public void setJumlahBaikDiterima(int jumlahBaikDiterima) { this.jumlahBaikDiterima = jumlahBaikDiterima; }
    public int getJumlahRusakDiterima() { return jumlahRusakDiterima; }
    public void setJumlahRusakDiterima(int jumlahRusakDiterima) { this.jumlahRusakDiterima = jumlahRusakDiterima; }
}
