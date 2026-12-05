package repository;

import model.Barang;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class BarangRepository {
    private static final String FILE_PATH = "data/barang.txt";
    private final Map<Integer, Barang> storage = new ConcurrentHashMap<>();
    private final AtomicInteger idGenerator = new AtomicInteger(1);

    public BarangRepository() {
        muatDariFile();
        if (storage.isEmpty()) {
            isiDataAwal();
        }
    }

    private void isiDataAwal() {
        tambahBarang(
                "Jas Laboratorium Lengan Panjang (Size L)",
                "Lainnya",
                "95% Bersih & Rapi",
                75000,
                "Gilang - Kimia",
                "081934567897",
                "Baru dipakai 1 semester praktikum, kancing lengkap, sudah dicuci bersih.",
                "/images/jas-lab.svg"
        );
        tambahBarang(
                "Mini Rice Cooker Cosmos 0.6 Liter",
                "Perlengkapan Kost",
                "88% Berfungsi Normal",
                120000,
                "Tari - Akuntansi",
                "085734567896",
                "Hemat listrik anak kost, panci anti lengket masih mulus, lengkap dengan centong.",
                "/images/rice-cooker.svg"
        );
        tambahBarang(
                "Headset Kuliah & Zoom Rexus Vonix",
                "Elektronik",
                "90% Suara Jernih",
                95000,
                "Farhan - Sistem Informasi",
                "081334567895",
                "Mic jernih buat presentasi online & diskusi kelompok, busa empuk.",
                "/images/headset.svg"
        );
        tambahBarang(
                "Modul Praktikum Jaringan Komputer",
                "Buku & Modul",
                "85% Lengkap + Catatan",
                35000,
                "Nabila - Teknik Informatika",
                "089634567894",
                "Sudah dijilid rapi, bonus catatan konfigurasi subnetting & socket.",
                "/images/modul-jarkom.svg"
        );
        tambahBarang(
                "Lampu Meja LED USB Fleksibel",
                "Elektronik",
                "95% Seperti Baru",
                45000,
                "Salsa - Arsitektur",
                "087834567893",
                "3 mode cahaya, cocok untuk lembur tugas besar dan gambar teknik.",
                "/images/lampu-meja.svg"
        );
        tambahBarang(
                "Meja Belajar Lipat Kayu Portable",
                "Perlengkapan Kost",
                "80% Kokoh",
                55000,
                "Bima - Manajemen",
                "085234567892",
                "Dijual karena mau pindah kost setelah wisuda. COD depan gerbang kampus.",
                "/images/meja-lipat.svg"
        );
        tambahBarang(
                "Kalkulator Scientific Casio fx-991EX",
                "Elektronik",
                "85% Normal",
                210000,
                "Dina - Teknik Sipil",
                "082345678901",
                "Semua tombol empuk, baterai baru diganti, lengkap dengan tutup.",
                "/images/kalkulator.svg"
        );
        tambahBarang(
                "Buku Algoritma & Pemrograman Java",
                "Buku & Modul",
                "90% Mulus",
                65000,
                "Raka - Teknik Informatika",
                "081234567890",
                "Edisi terbaru, tidak ada coretan pulpen, bekas semester 2.",
                "/images/buku-algo.svg"
        );
    }

    public Barang tambahBarang(String nama, String kategori, String kondisi, int harga,
                               String penjual, String kontak, String deskripsi, String gambar) {
        int id = idGenerator.getAndIncrement();
        String realGambar = (gambar == null || gambar.isBlank())
                ? "/images/default.svg"
                : gambar;

        Barang barang = new Barang(id, nama, kategori, kondisi, harga, penjual, kontak, deskripsi, realGambar, false);
        storage.put(id, barang);
        simpanKeFile();
        return barang;
    }

    public List<Barang> cariSemua(String kategori, String keyword) {
        return storage.values().stream()
                .filter(b -> kategori == null || kategori.isBlank() || kategori.equalsIgnoreCase("Semua")
                        || b.getKategori().equalsIgnoreCase(kategori))
                .filter(b -> {
                    if (keyword == null || keyword.isBlank()) return true;
                    String q = keyword.toLowerCase();
                    return b.getNama().toLowerCase().contains(q)
                            || b.getDeskripsi().toLowerCase().contains(q)
                            || b.getPenjual().toLowerCase().contains(q);
                })
                .sorted(Comparator.comparingInt(Barang::getId).reversed())
                .collect(Collectors.toList());
    }

    public boolean tandaiTerjual(int id) {
        Barang barang = storage.get(id);
        if (barang == null) return false;
        barang.setTerjual(true);
        simpanKeFile();
        return true;
    }

    public boolean hapusBarang(int id) {
        boolean terhapus = storage.remove(id) != null;
        if (terhapus) {
            simpanKeFile();
        }
        return terhapus;
    }

    private synchronized void simpanKeFile() {
        File file = new File(FILE_PATH);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }

        try (FileOutputStream fos = new FileOutputStream(file);
             OutputStreamWriter osw = new OutputStreamWriter(fos, StandardCharsets.UTF_8);
             BufferedWriter writer = new BufferedWriter(osw)) {

            for (Barang b : storage.values()) {
                String baris = b.getId() + "|"
                        + b.getHarga() + "|"
                        + b.isTerjual() + "|"
                        + encode(b.getNama()) + "|"
                        + encode(b.getKategori()) + "|"
                        + encode(b.getKondisi()) + "|"
                        + encode(b.getPenjual()) + "|"
                        + encode(b.getKontak()) + "|"
                        + encode(b.getDeskripsi()) + "|"
                        + encode(b.getGambar());
                writer.write(baris);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Gagal menyimpan data ke file: " + e.getMessage());
        }
    }

    private void muatDariFile() {
        File file = new File(FILE_PATH);
        if (!file.exists()) return;

        int maxId = 0;
        try (FileInputStream fis = new FileInputStream(file);
             InputStreamReader isr = new InputStreamReader(fis, StandardCharsets.UTF_8);
             BufferedReader reader = new BufferedReader(isr)) {

            String baris;
            while ((baris = reader.readLine()) != null) {
                if (baris.isBlank()) continue;
                String[] parts = baris.split("\\|", -1);
                if (parts.length < 10) continue;

                int id = Integer.parseInt(parts[0]);
                int harga = Integer.parseInt(parts[1]);
                boolean terjual = Boolean.parseBoolean(parts[2]);

                Barang barang = new Barang(
                        id,
                        decode(parts[3]),
                        decode(parts[4]),
                        decode(parts[5]),
                        harga,
                        decode(parts[6]),
                        decode(parts[7]),
                        decode(parts[8]),
                        decode(parts[9]),
                        terjual
                );
                storage.put(id, barang);
                if (id > maxId) maxId = id;
            }
            idGenerator.set(maxId + 1);
        } catch (IOException | NumberFormatException e) {
            System.err.println("Gagal memuat data dari file: " + e.getMessage());
        }
    }

    private String encode(String text) {
        if (text == null) text = "";
        return Base64.getEncoder().encodeToString(text.getBytes(StandardCharsets.UTF_8));
    }

    private String decode(String b64) {
        return new String(Base64.getDecoder().decode(b64), StandardCharsets.UTF_8);
    }
}