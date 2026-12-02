// GANTI / UPDATE METODE `handlePost` yang berada di dalam `Static File Handler / BarangApiHandler`:

private void handlePost(HttpExchange exchange) throws IOException {
    String body = readBody(exchange.getRequestBody());
    Map<String, String> data = parseSimpleJson(body);

    String nama = data.getOrDefault("nama", "").trim();
    String kategori = data.getOrDefault("kategori", "Lainnya").trim();
    String kondisi = data.getOrDefault("kondisi", "Bekas Layak Pakai").trim();
    String penjual = data.getOrDefault("penjual", "").trim();
    String kontak = data.getOrDefault("kontak", "").trim();
    String deskripsi = data.getOrDefault("deskripsi", "").trim();
    String gambar = data.getOrDefault("gambar", "").trim(); // ambil dari json

    int harga;
    try {
        harga = Integer.parseInt(data.getOrDefault("harga", "0").trim());
    } catch (NumberFormatException e) {
        sendJson(exchange, 400, "{\"error\":\"Harga harus berupa angka valid\"}");
        return;
    }

    if (nama.isEmpty() || penjual.isEmpty() || kontak.isEmpty() || harga <= 0) {
        sendJson(exchange, 400, "{\"error\":\"Nama barang, penjual, kontak, dan harga wajib diisi\"}");
        return;
    }

    // Pass variable `gambar` ke penambahan
    Barang baru = repository.tambahBarang(nama, kategori, kondisi, harga, penjual, kontak, deskripsi, gambar);
    sendJson(exchange, 201, baru.toJson());
}