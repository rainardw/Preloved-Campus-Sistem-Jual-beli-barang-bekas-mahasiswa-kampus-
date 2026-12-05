package server;

import model.Barang;
import repository.BarangRepository;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class PrelovedServer {
    private static final int PORT = 8080;
    private static final BarangRepository repository = new BarangRepository();

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("====================================================");
            System.out.println("  Preloved Campus (TCP Socket + Multithreading)");
            System.out.println("  Server aktif di: http://localhost:" + PORT);
            System.out.println("====================================================");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(clientSocket);
                Thread clientThread = new Thread(handler);
                clientThread.start();
            }
        } catch (IOException e) {
            System.err.println("Server gagal dijalankan: " + e.getMessage());
        }
    }

    static class ClientHandler implements Runnable {
        private final Socket clientSocket;

        public ClientHandler(Socket clientSocket) {
            this.clientSocket = clientSocket;
        }

        @Override
        public void run() {
            try (Socket socket = this.clientSocket;
                 InputStream inputStream = socket.getInputStream();
                 OutputStream outputStream = socket.getOutputStream()) {

                String requestLine = readLine(inputStream);
                if (requestLine == null || requestLine.isBlank()) {
                    return;
                }

                String[] requestParts = requestLine.split(" ");
                if (requestParts.length < 2) {
                    return;
                }

                String method = requestParts[0].toUpperCase();
                String rawTarget = requestParts[1];

                int contentLength = 0;
                String headerLine;
                while ((headerLine = readLine(inputStream)) != null && !headerLine.isEmpty()) {
                    int colonIdx = headerLine.indexOf(':');
                    if (colonIdx > 0) {
                        String headerName = headerLine.substring(0, colonIdx).trim();
                        String headerVal = headerLine.substring(colonIdx + 1).trim();
                        if ("Content-Length".equalsIgnoreCase(headerName)) {
                            contentLength = Integer.parseInt(headerVal);
                        }
                    }
                }

                String body = "";
                if (contentLength > 0) {
                    byte[] bodyBytes = new byte[contentLength];
                    int totalRead = 0;
                    while (totalRead < contentLength) {
                        int read = inputStream.read(bodyBytes, totalRead, contentLength - totalRead);
                        if (read == -1) break;
                        totalRead += read;
                    }
                    body = new String(bodyBytes, 0, totalRead, StandardCharsets.UTF_8);
                }

                String path = rawTarget;
                String rawQuery = null;
                int queryIdx = rawTarget.indexOf('?');
                if (queryIdx != -1) {
                    path = rawTarget.substring(0, queryIdx);
                    rawQuery = rawTarget.substring(queryIdx + 1);
                }

                System.out.println("[" + Thread.currentThread().getName() + "] " + method + " " + rawTarget);

                if ("OPTIONS".equals(method)) {
                    sendResponse(outputStream, 204, "No Content", "text/plain", new byte[0]);
                } else if ("/".equals(path) || "/index.html".equals(path)) {
                    serveHtmlFile(outputStream);
                } else if (path.startsWith("/images/")) {
                    serveProductSvg(path, outputStream);
                } else if ("/api/barang".equals(path)) {
                    handleApiBarang(method, rawQuery, body, outputStream);
                } else {
                    sendJson(outputStream, 404, "Not Found", "{\"error\":\"Endpoint tidak ditemukan\"}");
                }

            } catch (Exception e) {
                System.err.println("Error menangani klien: " + e.getMessage());
            }
        }

        private void serveHtmlFile(OutputStream outputStream) throws IOException {
            File htmlFile = new File("public/index.html");
            if (!htmlFile.exists()) {
                String msg = "File public/index.html tidak ditemukan.";
                sendResponse(outputStream, 404, "Not Found", "text/plain; charset=UTF-8",
                        msg.getBytes(StandardCharsets.UTF_8));
                return;
            }

            try (FileInputStream fis = new FileInputStream(htmlFile)) {
                byte[] htmlBytes = fis.readAllBytes();
                sendResponse(outputStream, 200, "OK", "text/html; charset=UTF-8", htmlBytes);
            }
        }

        private void serveProductSvg(String path, OutputStream outputStream) throws IOException {
            String bg = "#fef08a";
            String label = "PRELOVED CAMPUS";
            String illustration;

            switch (path) {
                case "/images/buku-algo.svg":
                    bg = "#fbcfe8";
                    label = "JAVA & ALGORITMA";
                    illustration = "<rect x='145' y='45' width='110' height='145' rx='10' fill='#2563eb' stroke='#111' stroke-width='4'/>"
                            + "<rect x='155' y='45' width='14' height='145' fill='#1d4ed8' stroke='#111' stroke-width='3'/>"
                            + "<rect x='180' y='70' width='60' height='26' rx='5' fill='#fef08a' stroke='#111' stroke-width='3'/>"
                            + "<line x1='180' y1='115' x2='238' y2='115' stroke='#fff' stroke-width='4' stroke-linecap='round'/>"
                            + "<line x1='180' y1='130' x2='225' y2='130' stroke='#fff' stroke-width='4' stroke-linecap='round'/>";
                    break;
                case "/images/modul-jarkom.svg":
                    bg = "#e9d5ff";
                    label = "MODUL JARKOM";
                    illustration = "<rect x='140' y='48' width='120' height='142' rx='8' fill='#fff' stroke='#111' stroke-width='4'/>"
                            + "<circle cx='140' cy='72' r='6' fill='#111'/><circle cx='140' cy='98' r='6' fill='#111'/>"
                            + "<circle cx='140' cy='124' r='6' fill='#111'/><circle cx='140' cy='150' r='6' fill='#111'/>"
                            + "<circle cx='205' cy='95' r='16' fill='#38bdf8' stroke='#111' stroke-width='3'/>"
                            + "<circle cx='178' cy='142' r='13' fill='#a7f3d0' stroke='#111' stroke-width='3'/>"
                            + "<circle cx='232' cy='142' r='13' fill='#fde047' stroke='#111' stroke-width='3'/>"
                            + "<line x1='196' y1='109' x2='184' y2='130' stroke='#111' stroke-width='3'/>"
                            + "<line x1='214' y1='109' x2='226' y2='130' stroke='#111' stroke-width='3'/>";
                    break;
                case "/images/lampu-meja.svg":
                    bg = "#fed7aa";
                    label = "LAMPU MEJA LED";
                    illustration = "<ellipse cx='200' cy='182' rx='46' ry='12' fill='#38bdf8' stroke='#111' stroke-width='4'/>"
                            + "<polyline points='195,176 168,125 208,78' fill='none' stroke='#111' stroke-width='7' stroke-linecap='round' stroke-linejoin='round'/>"
                            + "<polygon points='192,66 244,86 226,108 182,86' fill='#fde047' stroke='#111' stroke-width='4'/>"
                            + "<line x1='225' y1='115' x2='238' y2='135' stroke='#f59e0b' stroke-width='3' stroke-dasharray='4,4'/>"
                            + "<line x1='208' y1='112' x2='214' y2='136' stroke='#f59e0b' stroke-width='3' stroke-dasharray='4,4'/>";
                    break;
                case "/images/kalkulator.svg":
                    bg = "#bae6fd";
                    label = "CASIO FX-991EX";
                    illustration = "<rect x='148' y='38' width='104' height='154' rx='14' fill='#334155' stroke='#111' stroke-width='4'/>"
                            + "<rect x='162' y='52' width='76' height='34' rx='6' fill='#bbf7d0' stroke='#111' stroke-width='3'/>"
                            + "<text x='230' y='75' text-anchor='end' font-family='monospace' font-size='15' font-weight='bold' fill='#111'>sin(45)</text>"
                            + "<circle cx='172' cy='106' r='7' fill='#f87171' stroke='#111' stroke-width='2'/>"
                            + "<circle cx='200' cy='106' r='7' fill='#fde047' stroke='#111' stroke-width='2'/>"
                            + "<circle cx='228' cy='106' r='7' fill='#38bdf8' stroke='#111' stroke-width='2'/>"
                            + "<rect x='164' y='124' width='16' height='14' rx='3' fill='#fff' stroke='#111' stroke-width='2'/>"
                            + "<rect x='192' y='124' width='16' height='14' rx='3' fill='#fff' stroke='#111' stroke-width='2'/>"
                            + "<rect x='220' y='124' width='16' height='14' rx='3' fill='#fff' stroke='#111' stroke-width='2'/>"
                            + "<rect x='164' y='148' width='16' height='14' rx='3' fill='#fff' stroke='#111' stroke-width='2'/>"
                            + "<rect x='192' y='148' width='16' height='14' rx='3' fill='#fff' stroke='#111' stroke-width='2'/>"
                            + "<rect x='220' y='148' width='16' height='14' rx='3' fill='#34d399' stroke='#111' stroke-width='2'/>";
                    break;
                case "/images/headset.svg":
                    bg = "#fecdd3";
                    label = "HEADSET KULIAH";
                    illustration = "<path d='M145,125 A55,55 0 0,1 255,125' fill='none' stroke='#111' stroke-width='9' stroke-linecap='round'/>"
                            + "<rect x='132' y='112' width='24' height='48' rx='10' fill='#38bdf8' stroke='#111' stroke-width='4'/>"
                            + "<rect x='244' y='112' width='24' height='48' rx='10' fill='#38bdf8' stroke='#111' stroke-width='4'/>"
                            + "<path d='M145,155 Q150,182 192,180' fill='none' stroke='#111' stroke-width='4' stroke-linecap='round'/>"
                            + "<circle cx='195' cy='180' r='6' fill='#fde047' stroke='#111' stroke-width='3'/>";
                    break;
                case "/images/meja-lipat.svg":
                    bg = "#bbf7d0";
                    label = "MEJA LIPAT KAYU";
                    illustration = "<polygon points='115,112 285,112 265,82 135,82' fill='#d97706' stroke='#111' stroke-width='4' stroke-linejoin='round'/>"
                            + "<rect x='115' y='112' width='170' height='12' fill='#b45309' stroke='#111' stroke-width='4'/>"
                            + "<line x1='138' y1='124' x2='124' y2='182' stroke='#111' stroke-width='6' stroke-linecap='round'/>"
                            + "<line x1='262' y1='124' x2='276' y2='182' stroke='#111' stroke-width='6' stroke-linecap='round'/>"
                            + "<line x1='162' y1='124' x2='154' y2='168' stroke='#111' stroke-width='5' stroke-linecap='round'/>"
                            + "<line x1='238' y1='124' x2='246' y2='168' stroke='#111' stroke-width='5' stroke-linecap='round'/>";
                    break;
                case "/images/rice-cooker.svg":
                    bg = "#a7f3d0";
                    label = "MINI RICE COOKER";
                    illustration = "<rect x='142' y='88' width='116' height='92' rx='22' fill='#fff' stroke='#111' stroke-width='4'/>"
                            + "<path d='M148,88 Q200,56 252,88 Z' fill='#fb7185' stroke='#111' stroke-width='4'/>"
                            + "<rect x='184' y='58' width='32' height='12' rx='5' fill='#111'/>"
                            + "<rect x='182' y='125' width='36' height='24' rx='6' fill='#fef08a' stroke='#111' stroke-width='3'/>"
                            + "<circle cx='200' cy='137' r='5' fill='#ef4444'/>";
                    break;
                case "/images/jas-lab.svg":
                    bg = "#ddd6fe";
                    label = "JAS LABORATORIUM";
                    illustration = "<polygon points='155,55 182,45 200,72 218,45 245,55 268,110 245,120 236,88 236,184 164,184 164,88 155,120 132,110' fill='#fff' stroke='#111' stroke-width='4' stroke-linejoin='round'/>"
                            + "<line x1='200' y1='72' x2='200' y2='184' stroke='#111' stroke-width='3'/>"
                            + "<rect x='210' y='96' width='18' height='20' rx='3' fill='#bae6fd' stroke='#111' stroke-width='2'/>";
                    break;
                default:
                    bg = "#fef08a";
                    label = "BARANG PRELOVED";
                    illustration = "<rect x='145' y='75' width='110' height='95' rx='14' fill='#fb923c' stroke='#111' stroke-width='4'/>"
                            + "<line x1='145' y1='105' x2='255' y2='105' stroke='#111' stroke-width='4'/>"
                            + "<circle cx='200' cy='135' r='14' fill='#fff' stroke='#111' stroke-width='3'/>";
                    break;
            }

            String svg = "<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 400 240'>"
                    + "<rect width='400' height='240' fill='" + bg + "'/>"
                    + "<circle cx='45' cy='40' r='14' fill='#fff' stroke='#111' stroke-width='3'/>"
                    + "<circle cx='355' cy='195' r='18' fill='#fff' stroke='#111' stroke-width='3'/>"
                    + illustration
                    + "<rect x='110' y='200' width='180' height='26' rx='13' fill='#fff' stroke='#111' stroke-width='3'/>"
                    + "<text x='200' y='218' text-anchor='middle' font-family='Segoe UI, sans-serif' font-size='12' font-weight='800' fill='#111'>"
                    + label + "</text>"
                    + "</svg>";

            sendResponse(outputStream, 200, "OK", "image/svg+xml; charset=UTF-8",
                    svg.getBytes(StandardCharsets.UTF_8));
        }

        private void handleApiBarang(String method, String rawQuery, String body, OutputStream outputStream) throws IOException {
            Map<String, String> params = parseQuery(rawQuery);

            switch (method) {
                case "GET": {
                    String kategori = params.get("kategori");
                    String keyword = params.get("q");
                    List<Barang> daftar = repository.cariSemua(kategori, keyword);
                    String jsonArray = "[" + daftar.stream()
                            .map(Barang::toJson)
                            .collect(Collectors.joining(",")) + "]";
                    sendJson(outputStream, 200, "OK", jsonArray);
                    break;
                }
                case "POST": {
                    Map<String, String> data = parseSimpleJson(body);
                    String nama = data.getOrDefault("nama", "").trim();
                    String kategori = data.getOrDefault("kategori", "Lainnya").trim();
                    String kondisi = data.getOrDefault("kondisi", "Bekas Layak Pakai").trim();
                    String penjual = data.getOrDefault("penjual", "").trim();
                    String kontak = data.getOrDefault("kontak", "").trim();
                    String deskripsi = data.getOrDefault("deskripsi", "").trim();
                    String gambar = data.getOrDefault("gambar", "").trim();

                    int harga;
                    try {
                        harga = Integer.parseInt(data.getOrDefault("harga", "0").trim());
                    } catch (NumberFormatException e) {
                        sendJson(outputStream, 400, "Bad Request", "{\"error\":\"Harga harus berupa angka valid\"}");
                        return;
                    }

                    if (nama.isEmpty() || penjual.isEmpty() || kontak.isEmpty() || harga <= 0) {
                        sendJson(outputStream, 400, "Bad Request",
                                "{\"error\":\"Nama barang, penjual, kontak, dan harga wajib diisi\"}");
                        return;
                    }

                    Barang baru = repository.tambahBarang(nama, kategori, kondisi, harga, penjual, kontak, deskripsi, gambar);
                    sendJson(outputStream, 201, "Created", baru.toJson());
                    break;
                }
                case "PUT": {
                    Integer id = parseId(params.get("id"));
                    if (id == null) {
                        sendJson(outputStream, 400, "Bad Request", "{\"error\":\"Parameter id tidak valid\"}");
                        return;
                    }
                    if (!repository.tandaiTerjual(id)) {
                        sendJson(outputStream, 404, "Not Found", "{\"error\":\"Barang tidak ditemukan\"}");
                        return;
                    }
                    sendJson(outputStream, 200, "OK", "{\"message\":\"Status barang diubah menjadi TERJUAL\"}");
                    break;
                }
                case "DELETE": {
                    Integer id = parseId(params.get("id"));
                    if (id == null) {
                        sendJson(outputStream, 400, "Bad Request", "{\"error\":\"Parameter id tidak valid\"}");
                        return;
                    }
                    if (!repository.hapusBarang(id)) {
                        sendJson(outputStream, 404, "Not Found", "{\"error\":\"Barang tidak ditemukan\"}");
                        return;
                    }
                    sendJson(outputStream, 200, "OK", "{\"message\":\"Barang berhasil dihapus\"}");
                    break;
                }
                default:
                    sendJson(outputStream, 405, "Method Not Allowed", "{\"error\":\"Method tidak didukung\"}");
            }
        }

        private String readLine(InputStream in) throws IOException {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            int b;
            while ((b = in.read()) != -1) {
                if (b == '\n') break;
                if (b != '\r') buffer.write(b);
            }
            if (b == -1 && buffer.size() == 0) {
                return null;
            }
            return buffer.toString(StandardCharsets.UTF_8);
        }

        private void sendJson(OutputStream out, int code, String statusText, String json) throws IOException {
            sendResponse(out, code, statusText, "application/json; charset=UTF-8",
                    json.getBytes(StandardCharsets.UTF_8));
        }

        private void sendResponse(OutputStream out, int code, String statusText,
                                  String contentType, byte[] bodyBytes) throws IOException {
            String headers = "HTTP/1.1 " + code + " " + statusText + "\r\n"
                    + "Content-Type: " + contentType + "\r\n"
                    + "Content-Length: " + bodyBytes.length + "\r\n"
                    + "Access-Control-Allow-Origin: *\r\n"
                    + "Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS\r\n"
                    + "Access-Control-Allow-Headers: Content-Type\r\n"
                    + "Connection: close\r\n\r\n";

            out.write(headers.getBytes(StandardCharsets.UTF_8));
            out.write(bodyBytes);
            out.flush();
        }

        private Integer parseId(String rawId) {
            if (rawId == null) return null;
            try {
                return Integer.parseInt(rawId);
            } catch (NumberFormatException e) {
                return null;
            }
        }

        private Map<String, String> parseQuery(String query) {
            Map<String, String> result = new HashMap<>();
            if (query == null || query.isBlank()) return result;
            for (String pair : query.split("&")) {
                String[] parts = pair.split("=", 2);
                String key = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
                String val = parts.length > 1 ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8) : "";
                result.put(key, val);
            }
            return result;
        }

        private Map<String, String> parseSimpleJson(String json) {
            Map<String, String> map = new HashMap<>();
            if (json == null) return map;
            String s = json.trim();
            if (s.startsWith("{")) s = s.substring(1);
            if (s.endsWith("}")) s = s.substring(0, s.length() - 1);

            int i = 0;
            int len = s.length();
            while (i < len) {
                while (i < len && (Character.isWhitespace(s.charAt(i)) || s.charAt(i) == ',')) i++;
                if (i >= len || s.charAt(i) != '"') break;

                i++;
                StringBuilder key = new StringBuilder();
                while (i < len && s.charAt(i) != '"') {
                    if (s.charAt(i) == '\\' && i + 1 < len) i++;
                    key.append(s.charAt(i++));
                }
                i++;

                while (i < len && (Character.isWhitespace(s.charAt(i)) || s.charAt(i) == ':')) i++;
                if (i >= len) break;

                StringBuilder val = new StringBuilder();
                if (s.charAt(i) == '"') {
                    i++;
                    while (i < len && s.charAt(i) != '"') {
                        if (s.charAt(i) == '\\' && i + 1 < len) {
                            char next = s.charAt(++i);
                            if (next == 'n') val.append('\n');
                            else if (next == 'r') val.append('\r');
                            else if (next == 't') val.append('\t');
                            else val.append(next);
                            i++;
                        } else {
                            val.append(s.charAt(i++));
                        }
                    }
                    i++;
                } else {
                    while (i < len && s.charAt(i) != ',' && s.charAt(i) != '}') {
                        val.append(s.charAt(i++));
                    }
                }
                map.put(key.toString().trim(), val.toString().trim());
            }
            return map;
        }
    }
}