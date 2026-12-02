package repository;

import model.Barang;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class BarangRepository {
    private final Map<Integer, Barang> storage = new ConcurrentHashMap<>();
    private final AtomicInteger idGenerator = new AtomicInteger(1);

    public BarangRepository() {
        // Data awal yang dilengkapi URL gambar realistis
        tambahBarang(
                "Lampu Meja LED USB",
                "Elektronik",
                "95% Seperti Baru",
                45000,
                "Salsa - Arsitektur",
                "087834567893",
                "3 mode cahaya, cocok untuk lembur tugas besar.",
                "https://images.unsplash.com/photo-1534349762230-e0cadf78f5ea?w=500&auto=format&fit=crop"
        );
        tambahBarang(
                "Meja Belajar Lipat Kayu",
                "Perlengkapan Kost",
                "80% Kokoh",
                55000,
                "Bima - Manajemen",
                "085234567892",
                "Dijual karena mau pindah kost setelah wisuda. COD depan gerbang kampus.",
                "https://images.unsplash.com/photo-1518455027359-f3f8164ba6bd?w=500&auto=format&fit=crop"
        );
        tambahBarang(
                "Kalkulator Scientific Casio fx-991EX",
                "Elektronik",
                "85% Normal",
                210000,
                "Dina - Teknik Sipil",
                "082345678901",
                "Semua tombol empuk, baterai baru diganti, lengkap dengan tutup.",
                "https://images.unsplash.com/photo-1627914742456-e9c56ca12c1c?w=500&auto=format&fit=crop"
        );
        tambahBarang(
                "Buku Algoritma & Pemrograman",
                "Buku & Modul",
                "90% Mulus",
                65000,
                "Raka - Teknik Informatika",
                "081234567890",
                "Edisi terbaru, tidak ada coretan pulpen, bekas semester 2.",
                "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?w=500&auto=format&fit=crop"
        );
    }

    public Barang tambahBarang(String nama, String kategori, String kondisi, int harga,
                               String penjual, String kontak, String deskripsi, String gambar) {
        int id = idGenerator.getAndIncrement();

        // Atur fallback gambar jika input kosong
        String realGambar = (gambar == null || gambar.isBlank())
                ? "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=500&auto=format&fit=crop"
                : gambar;

        Barang barang = new Barang(id, nama, kategori, kondisi, harga, penjual, kontak, deskripsi, realGambar, false);
        storage.put(id, barang);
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
        return true;
    }

    public boolean hapusBarang(int id) {
        return storage.remove(id) != null;
    }
}