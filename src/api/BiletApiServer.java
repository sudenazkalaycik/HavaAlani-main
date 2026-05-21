package api;

import bilet.Bilet;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import facade.HavaAlaniSistemiFacade;
import observer.UcusTakipMerkezi;
import observer.Yolcu;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class BiletApiServer {

    private static final HavaAlaniSistemiFacade facade = new HavaAlaniSistemiFacade();
    private static final UcusTakipMerkezi takipMerkezi = new UcusTakipMerkezi();
    private static final int PORT = 8080;

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        server.createContext("/api/bilet", BiletApiServer::biletHandler);
        server.createContext("/api/checkin", BiletApiServer::checkInHandler);
        server.createContext("/api/rezervasyon", BiletApiServer::rezervasyonHandler);
        server.createContext("/api/ucus-durumu", BiletApiServer::ucusDurumuHandler);

        takipMerkezi.attach(new Yolcu("WebKullanici", "TK1903"));

        server.setExecutor(null);
        System.out.println("BiletApiServer http://localhost:" + PORT + " uzerinde calisiyor");
        server.start();
    }

    private static void biletHandler(HttpExchange exchange) throws IOException {
        if (handleCors(exchange)) return;
        if (!"POST".equals(exchange.getRequestMethod())) {
            respond(exchange, 405, "{\"hata\":\"Sadece POST kabul edilir\"}");
            return;
        }

        Map<String, String> body = parseJson(readBody(exchange));
        int tip = parseIntOr(body.get("tip"), 1);
        String ucusKodu = body.getOrDefault("ucusKodu", "");
        String kalkis = body.getOrDefault("kalkis", "");
        String varis = body.getOrDefault("varis", "");
        boolean yurtDisi = Boolean.parseBoolean(body.getOrDefault("yurtDisi", "false"));

        try {
            Bilet bilet = facade.biletOlustur(tip, ucusKodu, kalkis, varis, yurtDisi);
            System.out.println(bilet);
            String json = String.format(
                    "{\"ok\":true,\"ucusKodu\":\"%s\",\"kalkis\":\"%s\",\"varis\":\"%s\",\"fiyat\":%s,\"avantajlar\":\"%s\",\"yurtDisi\":%s,\"tip\":%d}",
                    esc(ucusKodu), esc(kalkis), esc(varis),
                    bilet.fiyatHesapla(), esc(bilet.getAvantajlar()),
                    yurtDisi, tip);
            respond(exchange, 200, json);
        } catch (IllegalArgumentException e) {
            respond(exchange, 400, "{\"ok\":false,\"hata\":\"" + esc(e.getMessage()) + "\"}");
        }
    }

    private static void checkInHandler(HttpExchange exchange) throws IOException {
        if (handleCors(exchange)) return;
        if (!"POST".equals(exchange.getRequestMethod())) {
            respond(exchange, 405, "{\"hata\":\"Sadece POST kabul edilir\"}");
            return;
        }

        Map<String, String> body = parseJson(readBody(exchange));
        String pnr = body.getOrDefault("pnr", "");

        String konsolCikti = withCapturedStdout(() -> facade.checkInYap(pnr));
        System.out.print(konsolCikti);

        respond(exchange, 200,
                "{\"ok\":true,\"pnr\":\"" + esc(pnr) + "\",\"mesaj\":\"" + esc(konsolCikti.trim()) + "\"}");
    }

    private static void rezervasyonHandler(HttpExchange exchange) throws IOException {
        if (handleCors(exchange)) return;
        if (!"POST".equals(exchange.getRequestMethod())) {
            respond(exchange, 405, "{\"hata\":\"Sadece POST kabul edilir\"}");
            return;
        }

        Map<String, String> body = parseJson(readBody(exchange));
        String pnr = body.getOrDefault("pnr", "");

        String konsolCikti = withCapturedStdout(() -> facade.rezervasyonYap(pnr));
        System.out.print(konsolCikti);

        respond(exchange, 200,
                "{\"ok\":true,\"pnr\":\"" + esc(pnr) + "\",\"mesaj\":\"" + esc(konsolCikti.trim()) + "\"}");
    }

    private static void ucusDurumuHandler(HttpExchange exchange) throws IOException {
        if (handleCors(exchange)) return;
        if (!"POST".equals(exchange.getRequestMethod())) {
            respond(exchange, 405, "{\"hata\":\"Sadece POST kabul edilir\"}");
            return;
        }

        Map<String, String> body = parseJson(readBody(exchange));
        String ucusKodu = body.getOrDefault("ucusKodu", "");
        String durum = body.getOrDefault("durum", "");

        String konsolCikti = withCapturedStdout(() -> takipMerkezi.durumGuncelle(ucusKodu, durum));
        System.out.print(konsolCikti);

        respond(exchange, 200,
                "{\"ok\":true,\"ucusKodu\":\"" + esc(ucusKodu) + "\",\"durum\":\"" + esc(durum) + "\"}");
    }

    private static boolean handleCors(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "POST, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
        if ("OPTIONS".equals(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            return true;
        }
        return false;
    }

    private static void respond(HttpExchange exchange, int code, String body) throws IOException {
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String readBody(HttpExchange exchange) throws IOException {
        return new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }

    private static Map<String, String> parseJson(String json) {
        Map<String, String> out = new HashMap<>();
        if (json == null) return out;
        String t = json.trim();
        if (t.startsWith("{")) t = t.substring(1);
        if (t.endsWith("}")) t = t.substring(0, t.length() - 1);

        boolean inString = false;
        StringBuilder buf = new StringBuilder();
        java.util.List<String> pairs = new java.util.ArrayList<>();
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (c == '"' && (i == 0 || t.charAt(i - 1) != '\\')) inString = !inString;
            if (c == ',' && !inString) {
                pairs.add(buf.toString());
                buf.setLength(0);
            } else {
                buf.append(c);
            }
        }
        if (buf.length() > 0) pairs.add(buf.toString());

        for (String pair : pairs) {
            int colon = pair.indexOf(':');
            if (colon < 0) continue;
            String key = strip(pair.substring(0, colon));
            String val = strip(pair.substring(colon + 1));
            out.put(key, val);
        }
        return out;
    }

    private static String strip(String s) {
        String t = s.trim();
        if (t.length() >= 2 && t.startsWith("\"") && t.endsWith("\"")) {
            t = t.substring(1, t.length() - 1);
        }
        return t;
    }

    private static int parseIntOr(String s, int def) {
        try { return Integer.parseInt(s); } catch (Exception e) { return def; }
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }

    private static String withCapturedStdout(Runnable action) {
        PrintStream original = System.out;
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buf, true, StandardCharsets.UTF_8));
        try {
            action.run();
        } finally {
            System.setOut(original);
        }
        return buf.toString(StandardCharsets.UTF_8);
    }
}
