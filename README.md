# SinarMart POS

Aplikasi kasir desktop Java Swing untuk studi kasus **Toko Sinar Mart** pada
SAS Pemrograman Berbasis Teks dan Grafis (XI RPL).

Project NetBeans: `SinarMartPOS`

## Hak akses (login 3 peran)

| Peran | Menu yang tersedia |
|---|---|
| **Kasir** | Buka shift, transaksi, pembayaran, riwayat, tutup kasir |
| **Admin Gudang** | Data barang, barang masuk dari pemasok, stok menipis |
| **Pemilik** | Semua menu: barang, stok, laporan, retur, riwayat, kasir |

Aturan satu kasir hanya boleh punya satu shift terbuka tetap diterapkan.

## Fitur

### Kasir
- Buka shift dengan nama kasir dan modal awal laci.
- Cari barang, pilih barang, ubah jumlah, batalkan item, kosongkan keranjang.
- Subtotal, diskon 5% hanya jika total **lebih dari** Rp100.000, total, dan
  kembalian.
- Validasi stok, nominal tunai, shift ganda, dan transaksi lunas.
- Pembayaran tunai, QRIS, dan transfer bank.
- Struk sesuai format contoh, pratinjau, dan simpan `.txt`.
- Nomor transaksi otomatis `TRX-yyyymmdd-nnnn`.
- Indikator online/offline + simulasi putus koneksi.
- Antrean lokal `Menunggu kirim` / `Terkirim`, kirim ulang aman dengan kunci
  unik agar tidak tercatat ganda.
- Tutup shift: rekap tunai/non-tunai, uang seharusnya, uang fisik, selisih,
  lalu shift terkunci.

### Admin Gudang
- Master barang: tambah, ubah, aktif/nonaktif, harga beli/jual, stok minimum, serta pencegahan duplikasi kode barcode.
- Validasi harga jual tidak boleh di bawah harga beli (pemilik dapat menyetujui pengecualian).
- **Purchase Order (PO) & Utang Dagang**: pembuatan PO ke 12 pemasok tetap dengan pembayaran Tunai atau Utang Dagang (jatuh tempo 30 hari), pemisahan barang baik vs rusak saat penerimaan fisik, serta verifikasi retur pemasok oleh Pemilik.
- Barang masuk langsung dari pemasok: jumlah diterima, jumlah rusak, nama pemasok, nomor faktur.
- Daftar stok menipis.

### Pemilik
- Laporan berkala (**Hari ini**, **Minggu ini**, **Bulan ini**, **Semua**): total penjualan, jumlah transaksi, retur, penjualan bersih, laba kotor per barang, stok menipis, serta ekspor CSV.
- Barang terlaris dan rekap per metode pembayaran.
- **Otorisasi Retur Pelanggan**: Kasir mengajukan retur maksimal 2 hari menggunakan struk sah ke antrean Pemilik; Pemilik menyetujui/menolak (barang layak jual menambah stok, barang rusak/bocor dicatat sebagai biaya kerusakan tanpa masuk stok jual).
- Akses penuh ke master barang, stok, dan verifikasi retur pemasok pada PO.

## Struktur kelas

```
src/
├── model/
│   ├── Barang.java              (barang, harga, stok, status aktif)
│   ├── DetailTransaksi.java     (barang + jumlah + subtotal)
│   ├── Transaksi.java           (keranjang, diskon, pembayaran, kunci unik)
│   ├── Shift.java               (shift tunggal, rekap, selisih)
│   ├── Struk.java               (format & simpan struk)
│   ├── AntreanKirim.java        (antrean lokal JSON)
│   ├── NomorTransaksi.java      (TRX-yyyymmdd-nnnn)
│   ├── Gudang.java              (master barang + persistensi)
│   ├── RiwayatPenjualan.java    (arsip penjualan + detail item)
│   ├── ReturService.java        (aturan retur 2 hari)
│   ├── ReturBarang.java
│   ├── ArsipPenerimaan.java     (barang masuk + tambah stok)
│   ├── PenerimaanBarang.java
│   ├── LaporanPenjualan.java    (laba, terlaris, stok menipis)
│   ├── Pengguna.java / Peran.java
│   └── DataBarang.java          (12 barang contoh)
├── pembayaran/
│   ├── Pembayaran.java (abstract), Tunai.java, NonTunai.java
├── server/
│   └── LayananServer.java       (simulasi server + idempotensi kunci)
├── gui/
│   ├── MainFrame.java           (navigasi & hak akses)
│   ├── LoginPanel.java
│   ├── BukaShiftPanel.java
│   ├── KasirPanel.java
│   ├── PembayaranDialog.java
│   ├── StrukDialog.java
│   ├── RiwayatPanel.java
│   ├── TutupShiftPanel.java
│   ├── AdminPanel.java
│   ├── BarangDialog.java
│   ├── LaporanPanel.java
│   ├── ReturPanel.java
│   ├── Angka.java / FormatUang.java
├── pengujian/
│   └── PengujianOtomatis.java   (48 pengujian otomatis)
└── sinarmartpos/
    └── SinarMartPOS.java        (main class)
```

## Cara menjalankan

1. Buka project `SinarMartPOS` di NetBeans.
2. Klik **Run Project** (F6).
3. Login sesuai peran:
   - Kasir: `Rina`
   - Admin Gudang: `Budi`
   - Pemilik: `Pak Hadi`
4. Kasir mengisi modal awal, contoh `200000`.

Data tersimpan otomatis di folder `data/`:

| Berkas | Isi |
|---|---|
| `barang.json` | master barang dan stok |
| `penjualan.txt` | arsip transaksi + detail item |
| `retur.txt` | riwayat retur |
| `penerimaan.txt` | riwayat barang masuk |
| `antrean.json` | antrean kirim offline |
| `server_kunci.txt` | kunci unik yang sudah diterima server |
| `nomor.txt` | penghitung nomor transaksi |

## Pengujian otomatis

Buka `src/pengujian/PengujianOtomatis.java`, klik kanan > **Run File**.
Hasil yang diharapkan:

```
HASIL: 48 lulus, 0 gagal
```

Mencakup diskon batas Rp100.000, kembalian, nominal kurang, stok, nomor
transaksi, shift tunggal, transaksi lunas, idempotensi kirim ulang, format
struk, persistensi gudang, laporan laba, retur 2 hari, dan penerimaan barang.

## Skenario uji manual

### Kasir + offline (Bukti 1–2)
1. Login Kasir, buka shift modal `200000`.
2. Tambahkan barang hingga total di atas Rp100.000.
3. Klik **Putuskan Koneksi**.
4. Bayar tunai dan simpan struk; riwayat berstatus **Menunggu kirim**.
5. Coba **Kirim Ulang Antrean** saat offline: ditolak.
6. Klik **Sambungkan Koneksi**: antrean terkirim, status **Terkirim**.
7. Kirim ulang lagi: server mengabaikan kunci yang sama, tidak ada transaksi
   ganda.

### Admin gudang (P1–P2)
1. Login Admin Gudang.
2. Tambah barang baru atau ubah harga/stok minimum.
3. Buka tab **Barang Masuk**, isi jumlah diterima dan rusak, lalu catat.
4. Stok bertambah hanya sejumlah barang baik.
5. Cek tab **Stok Menipis**.

### Pemilik + retur (P5–P6)
1. Login Pemilik, buka **Laporan** untuk melihat penjualan dan laba.
2. Buka **Retur**, pilih transaksi, pilih barang, isi jumlah dan kondisi.
3. Retur lebih dari 2 hari atau melebihi jumlah beli akan ditolak.
4. Barang layak jual menambah stok; barang rusak dicatat kerugian.
5. Laporan langsung diperbarui.

## Aturan bisnis yang diterapkan

| Aturan | Implementasi |
|---|---|
| Harga jual tidak di bawah harga beli | `BarangDialog` |
| Stok tidak cukup ditolak | `DetailTransaksi` + `Transaksi.tambahBarang()` |
| Diskon 5% hanya total > Rp100.000 | `Transaksi.hitungDiskon()` |
| Tunai kurang ditolak, kelebihan jadi kembalian | `Transaksi.bayar()` |
| Nomor transaksi otomatis berurutan | `NomorTransaksi` |
| Transaksi lunas tidak dapat diubah | `Transaksi.pastikanBelumLunas()` |
| Retur maksimal 2 hari | `ReturService.proses()` |
| Stok minimum | `Barang.stokMenipis()` + `Gudang.getStokMenipis()` |
| Satu kasir satu shift terbuka | `Shift.buka()` |
| Hak akses 3 peran | `MainFrame` + `Peran` |
| Kirim ulang tidak menggandakan | `Transaksi.kunciUnik` + `LayananServer` |
