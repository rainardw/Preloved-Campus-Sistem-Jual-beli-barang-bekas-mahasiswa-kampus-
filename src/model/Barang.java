package model;

public class Barang {
    private int id;
    private String nama;
    private String kategori;
    private String kondisi;
    private int harga;
    private String penjual;
    private String kontak;
    private String deskripsi;
    private String gambar; // Atribut baru untuk foto produk
    private boolean terjual;

    public Barang(int id, String nama, String kategori, String kondisi, int harga,
                  String penjual, String kontak, String deskripsi, String gambar, boolean terjual) {
        this.id = id;
        this.nama = nama;
        this.kategori = kategori;
        this.kondisi = kondisi;
        this.harga = harga;
        this.penjual = penjual;
        this.kontak = kontak;
        this.deskripsi = deskripsi;
        this.gambar = gambar;
        this.terjual = terjual;
    }

    public int getId() { return id; }
    public String getNama() { return nama; }
    public String getKategori() { return kategori; }
    public String getKondisi() { return kondisi; }
    public int getHarga() { return harga; }
    public String getPenjual() { return penjual; }
    public String getKontak() { return kontak; }
    public String getDeskripsi() { return deskripsi; }
    public String getGambar() { return gambar; }
    public boolean isTerjual() { return terjual; }

    public void setTerjual(boolean terjual) {
        this.terjual = terjual;
    }

    public String toJson() {
        return "{"
                + "\"id\":" + id + ","
                + "\"nama\":\"" + escapeJson(nama) + "\","
                + "\"kategori\":\"" + escapeJson(kategori) + "\","
                + "\"kondisi\":\"" + escapeJson(kondisi) + "\","
                + "\"harga\":" + harga + ","
                + "\"penjual\":\"" + escapeJson(penjual) + "\","
                + "\"kontak\":\"" + escapeJson(kontak) + "\","
                + "\"deskripsi\":\"" + escapeJson(deskripsi) + "\","
                + "\"gambar\":\"" + escapeJson(gambar) + "\","
                + "\"terjual\":" + terjual
                + "}";
    }

    private String escapeJson(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}