# Preloved Campus ✨

**Marketplace Barang Bekas Mahasiswa Berbasis Java HTTP Server & REST API**

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![HTML5](https://img.shields.io/badge/HTML5-E34F26?style=for-the-badge&logo=html5&logoColor=white)
![CSS3](https://img.shields.io/badge/CSS3-1572B6?style=for-the-badge&logo=css3&logoColor=white)
![JavaScript](https://img.shields.io/badge/JavaScript-F7DF1E?style=for-the-badge&logo=javascript&logoColor=black)

---

## Tentang Proyek

**Preloved Campus** adalah aplikasi web *client-server* yang dirancang untuk memfasilitasi mahasiswa dalam menjual maupun mencari barang bekas layak pakai di lingkungan kampus—mulai dari buku kuliah, kalkulator *scientific*, lampu meja belajar, hingga perlengkapan kost—dengan sistem transaksi langsung (COD sekitaran kampus).

Proyek ini dikembangkan untuk memenuhi **Tugas Besar Mata Kuliah Pemrograman Internet** dengan mengimplementasikan jaringan berbasis HTTP secara native menggunakan **Pure Java** (`com.sun.net.httpserver.HttpServer`) tanpa framework eksternal, serta mendukung pemrosesan *request* secara paralel (*multithreading*).

---

## Fitur Utama

* **Katalog & Foto Produk:** Menampilkan daftar barang bekas mahasiswa lengkap dengan foto produk, harga, kondisi barang, rating visual, serta info kontak WhatsApp penjual.
* **Pencarian & Filter Kategori Real-Time:** Menyaring katalog berdasarkan kata kunci (nama barang, deskripsi, atau penjual) maupun kategori (`Buku & Modul`, `Elektronik`, `Perlengkapan Kost`, dan `Lainnya`).
* **Posting Barang Baru (`POST`):** Formulir modal interaktif untuk menambahkan listing barang baru lengkap dengan tautan URL gambar dan fallback gambar otomatis.
* **Manajemen Status & Hapus Listing (`PUT` & `DELETE`):** Menandai barang yang sudah laku menjadi status `TERJUAL` atau menghapus listing dari katalog secara *real-time* menggunakan `fetch()` API.
* **Arsitektur Multithreading & Thread-Safe:** Menggunakan `ExecutorService` (`FixedThreadPool`) untuk menangani banyak klien secara bersamaan, serta `ConcurrentHashMap` dan `AtomicInteger` agar operasi baca-tulis data tetap aman dari *race condition*.
* **Antarmuka Fashluxe / Neo-Brutalism Pastel UI:** Desain modern dengan palet warna krem hangat, kartu berbingkai tegas (*bold border*), efek bayangan (*hard shadow*), dan tata letak responsif.

---

## Struktur Direktori

```text
PrelovedCampus/
├── src/
│   ├── model/
│   │   └── Barang.java              # Entitas model data barang & serialisasi JSON manual
│   ├── repository/
│   │   └── BarangRepository.java    # Penyimpanan data thread-safe (ConcurrentHashMap)
│   └── server/
│       └── PrelovedServer.java      # HTTP Server, routing REST API, & thread pool
├── public/
│   └── index.html                   # Antarmuka web frontend (HTML, CSS, Vanilla JS)
└── README.md
```

# Dokumentasi REST API

Server berjalan pada port default `8080` (`http://localhost:8080`) dan menyediakan endpoint berikut:

| Method | Endpoint | Parameter / Body | Deskripsi |
| :--- | :--- | :--- | :--- |
| `GET` | `/` | - | Menyajikan halaman antarmuka utama (`public/index.html`) |
| `GET` | `/api/barang` | `?kategori={kat}&q={keyword}` | Mengambil seluruh daftar barang atau menyaring berdasarkan kategori dan kata kunci |
| `POST` | `/api/barang` | JSON Body | Menambahkan data barang bekas baru ke dalam katalog |
| `PUT` | `/api/barang` | `?id={id}` | Mengubah status ketersediaan barang menjadi `TERJUAL` |
| `DELETE` | `/api/barang` | `?id={id}` | Menghapus data barang berdasarkan `id` |

### Contoh Payload `POST /api/barang`

```json
{
  "nama": "Buku Jaringan Komputer",
  "kategori": "Buku & Modul",
  "kondisi": "90% Mulus, pemakaian 1 semester",
  "harga": 65000,
  "penjual": "Kurnia - Teknik Informatika",
  "kontak": "081234567890",
  "gambar": "[https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?w=500](https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?w=500)",
  "deskripsi": "Buku pegangan kuliah Pemrograman Internet, COD depan fakultas."
}
```

---

## Cara Menjalankan Proyek

### Prasyarat
* **Java Development Kit (JDK)** versi 11 atau lebih baru (direkomendasikan JDK 17 / 21 / 25).
* Browser modern (Chrome, Edge, Firefox, atau Safari).

### Langkah Kompilasi & Eksekusi

1. **Clone repository ini** dan masuk ke direktori root proyek:
   ```bash
   git clone [https://github.com/username-kamu/PrelovedCampus.git](https://github.com/username-kamu/PrelovedCampus.git)
   cd PrelovedCampus
   ```

2. **Kompilasi seluruh file sumber Java** ke dalam folder `out`:
   ```bash
   javac -d out src/model/Barang.java src/repository/BarangRepository.java src/server/PrelovedServer.java
   ```

3. **Jalankan server HTTP**:
   ```bash
   java -cp out server.PrelovedServer
   ```

4. **Akses aplikasi** melalui browser pada alamat:
   ```text
   http://localhost:8080
   ```

---

## Pengembang

* **Program Studi:** Teknik Informatika — Universitas Mataram
* **Mata Kuliah:** Pemrograman Internet
