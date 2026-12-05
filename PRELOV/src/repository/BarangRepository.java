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
        // Semua data awal memakai PIN default "1234" untuk kebutuhan demo
        tambahBarang(
                "Helm Half Face KYT Kyoto (Size M)",
                "Lainnya",
                "88% Mulus + Kaca Bening",
                185000,
                "Dimas - Teknik Mesin",
                "081239876541",
                "Busa dalam masih tebal & wangi baru dicuci, visor bening minim baret, aman buat ngampus.",
                "/images/helm.svg",
                "1234"
        );
        tambahBarang(
                "Tas Ransel Laptop Anti Air 15.6 Inch",
                "Lainnya",
                "92% Resleting Lancar",
                110000,
                "Ayu - Ilmu Komunikasi",
                "085339876542",
                "Muat laptop 15 inch + buku tebal, ada slot botol minum & port USB charger.",
                "/images/tas-ransel.svg",
                "1234"
        );
        tambahBarang(
                "Dispenser Galon Mini Portable Miyako",
                "Perlengkapan Kost",
                "90% Normal & Bersih",
                85000,
                "Putri - Farmasi",
                "087839876543",
                "Praktis buat di kamar kost biar tidak perlu angkat galon tinggi, kran tidak bocor.",
                "/images/dispenser.svg",
                "1234"
        );
        tambahBarang(
                "Rak Sepatu Susun 4 Tingkat Rangka Besi",
                "Perlengkapan Kost",
                "85% Kuat & Ringan",
                40000,
                "Rizky - Ekonomi Pembangunan",
                "082139876544",
                "Bisa dibongkar pasang jadi gampang dibawa pakai motor saat pindah kost.",
                "/images/rak-sepatu.svg",
                "1234"
        );
        tambahBarang(
                "Mouse Wireless Logitech M221 Silent",
                "Elektronik",
                "93% Klik Senyap",
                115000,
                "Nadia - Teknik Informatika",
                "089539876545",
                "Klik tidak berisik saat ngerjain tugas di perpustakaan, lengkap dengan USB receiver.",
                "/images/mouse-wireless.svg",
                "1234"
        );
        tambahBarang(
                "Kipas Angin Meja Mini 8 Inch",
                "Elektronik",
                "87% Angin Kencang",
                65000,
                "Fajar - Agroteknologi",
                "081939876546",
                "2 tingkat kecepatan, tidak berisik, cocok ditaruh di meja belajar kost.",
                "/images/kipas-angin.svg",
                "1234"
        );
        tambahBarang(
                "Buku Panduan & Latihan Soal TOEFL ITP",
                "Buku & Modul",
                "94% Bersih Tanpa Coretan",
                70000,
                "Laras - Pendidikan Bahasa Inggris",
                "085739876547",
                "Bekas persiapan syarat wisuda, lengkap dengan kunci jawaban & audio script.",
                "/images/buku-toefl.svg",
                "1234"
        );
        tambahBarang(
                "Buku Sistem Basis Data & SQL Lengkap",
                "Buku & Modul",
                "89% Terawat",
                60000,
                "Hendra - Teknik Informatika",
                "081339876548",
                "Materi ERD, normalisasi, sampai query PostgreSQL/MySQL, sampul sudah dilaminasi.",
                "/images/buku-db.svg",
                "1234"
        );
        tambahBarang(
                "Jas Laboratorium Lengan Panjang (Size L)",
                "Lainnya",
                "95% Bersih & Rapi",
                75000,
                "Gilang - Kimia",
                "081934567897",
                "Baru dipakai 1 semester praktikum, kancing lengkap, sudah dicuci bersih.",
                "/images/jas-lab.svg",
                "1234"
        );
        tambahBarang(
                "Mini Rice Cooker Cosmos 0.6 Liter",
                "Perlengkapan Kost",
                "88% Berfungsi Normal",
                120000,
                "Tari - Akuntansi",
                "085734567896",
                "Hemat listrik anak kost, panci anti lengket masih mulus, lengkap dengan centong.",
                "/images/rice-cooker.svg",
                "1234"
        );
        tambahBarang(
                "Headset Kuliah & Zoom Rexus Vonix",
                "Elektronik",
                "90% Suara Jernih",
                95000,
                "Farhan - Sistem Informasi",
                "081334567895",
                "Mic jernih buat presentasi online & diskusi kelompok, busa empuk.",
                "/images/headset.svg",
                "1234"
        );
        tambahBarang(
                "Modul Praktikum Jaringan Komputer",
                "Buku & Modul",
                "85% Lengkap + Catatan",
                35000,
                "Nabila - Teknik Informatika",
                "089634567894",
                "Sudah dijilid rapi, bonus catatan konfigurasi subnetting & socket.",
                "/images/modul-jarkom.svg",
                "1234"
        );
        tambahBarang(
                "Lampu Meja LED USB Fleksibel",
                "Elektronik",
                "95% Seperti Baru",
                45000,
                "Salsa - Arsitektur",
                "087834567893",
                "3 mode cahaya, cocok untuk lembur tugas besar dan gambar teknik.",
                "/images/lampu-meja.svg",
                "1234"
        );
        tambahBarang(
                "Meja Belajar Lipat Kayu Portable",
                "Perlengkapan Kost",
                "80% Kokoh",
                55000,
                "Bima - Manajemen",
                "085234567892",
                "Dijual karena mau pindah kost setelah wisuda. COD depan gerbang kampus.",
                "/images/meja-lipat.svg",
                "1234"
        );
        tambahBarang(
                "Kalkulator Scientific Casio fx-991EX",
                "Elektronik",
                "85% Normal",
                210000,
                "Dina - Teknik Sipil",
                "082345678901",
                "Semua tombol empuk, baterai baru diganti, lengkap dengan tutup.",
                "/images/kalkulator.svg",
                "1234"
        );
        tambahBarang(
                "Buku Algoritma & Pemrograman Java",
                "Buku & Modul",
                "90% Mulus",
                65000,
                "Raka - Teknik Informatika",
                "081234567890",
                "Edisi terbaru, tidak ada coretan pulpen, bekas semester 2.",
                "/images/buku-algo.svg",
                "1234"
        );
    }
    public Barang tambahBarang(String nama, String kategori, String kondisi, int harga,
                               String penjual, String kontak, String deskripsi,
                               String gambar, String pin) {
        int id = idGenerator.getAndIncrement();
        String realGambar = (gambar == null || gambar.isBlank())
                ? "/images/default.svg"
                : gambar;
        String realPin = (pin == null || pin.isBlank()) ? "1234" : pin.trim();

        Barang barang = new Barang(id, nama, kategori, kondisi, harga, penjual, kontak,
                deskripsi, realGambar, realPin, false);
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

    // Mengembalikan status HTTP: 200 (Berhasil), 403 (PIN Salah), 404 (Barang Tidak Ditemukan)
    public int hapusBarang(int id, String inputPin) {
        Barang barang = storage.get(id);
        if (barang == null) {
            return 404;
        }
        if (inputPin == null || !barang.getPin().equals(inputPin.trim())) {
            return 403;
        }
        storage.remove(id);
        simpanKeFile();
        return 200;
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
                        + encode(b.getGambar()) + "|"
                        + encode(b.getPin());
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
                if (parts.length < 11) continue;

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
                        decode(parts[10]),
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