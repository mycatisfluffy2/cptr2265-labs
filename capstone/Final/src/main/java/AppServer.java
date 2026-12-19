import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

public class AppServer {

    private static final Logger LOG = LoggerFactory.getLogger(AppServer.class);

    private static String env(String name) {
        String v = System.getenv(name);
        if (v == null || v.isBlank()) {
            throw new IllegalStateException("Missing required environment variable: " + name);
        }
        return v;
    }

    private static String PORT;
    private static String DATABASE_URL;
    private static String DATABASE_USER;
    private static String DATABASE_PASSWORD;

    private static volatile boolean dbReady = false;

    public static void main(String[] args) throws IOException {
        try {
            PORT = env("PORT");
            DATABASE_URL = env("DATABASE_URL");
            DATABASE_USER = env("DATABASE_USER");
            DATABASE_PASSWORD = env("DATABASE_PASSWORD");
            LOG.atInfo().addKeyValue("event", "application_starting")
                    .addKeyValue("port", PORT).log("Starting Notes & Logs API");
            initDatabase();
            HttpServer server = HttpServer.create(new InetSocketAddress(Integer.parseInt(PORT)), 0);
            server.createContext("/health", withRequestLogging(AppServer::handleHealth));
            server.createContext("/calculate", withRequestLogging(AppServer::handleCalculate));
            server.createContext("/history", withRequestLogging(AppServer::handleHistory));
            server.createContext("/", withRequestLogging(AppServer::handleRoot));
            server.setExecutor(java.util.concurrent.Executors.newFixedThreadPool(8));
            server.start();
            LOG.atInfo().addKeyValue("event", "application_started")
                    .addKeyValue("port", server.getAddress().getPort())
                    .addKeyValue("database_ready", dbReady).log("Notes & Logs API listening");
        } catch (IOException | RuntimeException e) {
            LOG.atError().addKeyValue("event", "startup_error").setCause(e)
                    .log("Application startup failed");
            throw e;
        }
    }

    // Wrap all HTTP handlers so successful and unsuccessful requests are logged.
    private static HttpHandler withRequestLogging(HttpHandler handler) {
        return ex -> {
            long started = System.nanoTime();
            try {
                String path = ex.getRequestURI().getPath();
                if (!List.of("/", "/health", "/calculate", "/history").contains(path)) {
                    respond(ex, 404, "{\"error\":\"not found\"}");
                } else if (!"GET".equals(ex.getRequestMethod())) {
                    ex.getResponseHeaders().set("Allow", "GET");
                    respond(ex, 405, "{\"error\":\"method not allowed\"}");
                } else {
                    handler.handle(ex);
                }
            } catch (Exception e) {
                logRequestError(ex, "request_error", e);
                if (ex.getResponseCode() == -1) {
                    try {
                        respond(ex, 500, "{\"error\":\"internal server error\"}");
                    } catch (IOException | RuntimeException responseError) {
                        logRequestError(ex, "response_error", responseError);
                    }
                }
            } finally {
                int status = ex.getResponseCode();
                long latencyMs = java.util.concurrent.TimeUnit.NANOSECONDS
                        .toMillis(System.nanoTime() - started);
                LOG.atInfo().addKeyValue("event", "http_request")
                        .addKeyValue("method", ex.getRequestMethod())
                        .addKeyValue("path", ex.getRequestURI().getRawPath())
                        .addKeyValue("status", status)
                        .addKeyValue("latency_ms", latencyMs)
                        .log("HTTP request completed");
                ex.close();
            }
        };
    }

    private static void logRequestError(HttpExchange ex, String event, Exception error) {
        LOG.atError().addKeyValue("event", event)
                .addKeyValue("method", ex.getRequestMethod())
                .addKeyValue("path", ex.getRequestURI().getRawPath())
                .setCause(error).log("Request processing error");
    }

    private static Connection connect() throws Exception {
        return DriverManager.getConnection(DATABASE_URL, DATABASE_USER, DATABASE_PASSWORD);
    }

    private static void initDatabase() {
        for (int attempt = 1; attempt <= 30; attempt++) {
            try (Connection c = connect(); Statement st = c.createStatement()) {
                st.execute("CREATE TABLE IF NOT EXISTS calculations ("
                        + "id BIGSERIAL PRIMARY KEY, "
                        + "expression TEXT NOT NULL, "
                        + "result TEXT NOT NULL, "
                        + "created_at TIMESTAMPTZ NOT NULL DEFAULT now())");
                dbReady = true;
                LOG.atInfo().addKeyValue("event", "database_ready").log("Database ready");
                return;
            } catch (Exception e) {
                LOG.atError().addKeyValue("event", "database_connection_error")
                        .addKeyValue("attempt", attempt).setCause(e).log("Database connection failed");
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    LOG.atError().addKeyValue("event", "database_init_interrupted")
                            .setCause(ie).log("Database initialization interrupted");
                    return;
                }
            }
        }
        LOG.atWarn().addKeyValue("event", "database_degraded")
                .log("Database unavailable at startup - serving in degraded mode");
    }

    private static void handleRoot(HttpExchange ex) throws IOException {
        if (!"/".equals(ex.getRequestURI().getPath())) {
            respond(ex, 404, "{\"error\":\"not found\"}");
            return;
        }
        respond(ex, 200, "{\"service\":\"notes-logs\",\"endpoints\":[\"/health\",\"/calculate?expr=2%2B2\",\"/history\"]}");
    }

    private static void handleHealth(HttpExchange ex) throws IOException {
        boolean up = false;
        try (Connection c = connect(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT 1")) {
            up = rs.next();
        } catch (Exception e) {
            logRequestError(ex, "health_check_error", e);
        }
        dbReady = up;
        String json = "{\"status\":\"" + (up ? "ok" : "degraded") + "\",\"database\":\"" + (up ? "up" : "down") + "\"}";
        respond(ex, up ? 200 : 503, json);
    }

    private static void handleCalculate(HttpExchange ex) throws IOException {
        String expr;
        try {
            expr = queryParam(ex, "expr");
        } catch (IllegalArgumentException e) {
            logRequestError(ex, "invalid_query", e);
            respond(ex, 400, "{\"error\":\"invalid query parameter\"}");
            return;
        }
        if (expr == null || expr.isBlank()) {
            respond(ex, 400, "{\"error\":\"missing required query parameter: expr\"}");
            return;
        }
        if (expr.length() > 512) {
            respond(ex, 400, "{\"error\":\"expression too long\"}");
            return;
        }
        String value;
        try {
            value = new ExpressionParser(expr).parse().stripTrailingZeros().toPlainString();
        } catch (IllegalArgumentException | ArithmeticException e) {
            logRequestError(ex, "calculation_error", e);
            respond(ex, 400, "{\"error\":\"invalid expression\"}");
            return;
        }
        String saved = "saved";
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO calculations (expression, result) VALUES (?, ?)")) {
            ps.setString(1, expr);
            ps.setString(2, value);
            ps.executeUpdate();
        } catch (Exception e) {
            logRequestError(ex, "calculation_storage_error", e);
            saved = "not-saved";
        }
        respond(ex, 200, "{\"expression\":\"" + json(expr) + "\",\"result\":\""
                + json(value) + "\",\"storage\":\"" + saved + "\"}");
    }

    private static void handleHistory(HttpExchange ex) throws IOException {
        List<String> items = new ArrayList<>();
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT expression, result, created_at FROM calculations ORDER BY id DESC LIMIT 20");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                items.add("{\"expression\":\"" + json(rs.getString(1))
                        + "\",\"result\":\"" + json(rs.getString(2))
                        + "\",\"created_at\":\"" + rs.getString(3) + "\"}");
            }
        } catch (Exception e) {
            logRequestError(ex, "history_database_error", e);
            respond(ex, 503, "{\"error\":\"database unavailable\"}");
            return;
        }
        respond(ex, 200, "{\"count\":" + items.size() + ",\"items\":[" + String.join(",", items) + "]}");
    }

    private static String queryParam(HttpExchange ex, String name) {
        String q = ex.getRequestURI().getRawQuery();
        if (q == null) return null;
        for (String pair : q.split("&")) {
            int i = pair.indexOf('=');
            if (i < 0) continue;
            if (name.equals(URLDecoder.decode(pair.substring(0, i), StandardCharsets.UTF_8))) {
                return URLDecoder.decode(pair.substring(i + 1), StandardCharsets.UTF_8);
            }
        }
        return null;
    }

    static String json(String s) {
        if (s == null) return "";
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '\\' -> out.append("\\\\");
                case '"' -> out.append("\\\"");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                case '\b' -> out.append("\\b");
                case '\f' -> out.append("\\f");
                default -> {
                    if (c < 0x20) out.append(String.format("\\u%04x", (int) c));
                    else out.append(c);
                }
            }
        }
        return out.toString();
    }

    private static void respond(HttpExchange ex, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        ex.getResponseHeaders().add("Cache-Control", "no-store");
        ex.getResponseHeaders().add("X-Content-Type-Options", "nosniff");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }

    /** Same BigDecimal expression engine used by the Swing calculator. */
    static class ExpressionParser {
        private final String s;
        private int pos = 0;
        ExpressionParser(String s) {
            this.s = s.replace("×", "*").replace("÷", "/").replace("−", "-");
        }
        java.math.BigDecimal parse() {
            java.math.BigDecimal v = expression();
            skip();
            if (pos != s.length()) throw new IllegalArgumentException("Unexpected token");
            return v;
        }
        private java.math.BigDecimal expression() {
            java.math.BigDecimal v = term();
            while (true) {
                skip();
                if (take('+')) v = v.add(term());
                else if (take('-')) v = v.subtract(term());
                else return v;
            }
        }
        private java.math.BigDecimal term() {
            java.math.BigDecimal v = factor();
            while (true) {
                skip();
                if (take('*')) v = v.multiply(factor());
                else if (take('/')) v = v.divide(factor(), java.math.MathContext.DECIMAL64);
                else return v;
            }
        }
        private java.math.BigDecimal factor() {
            skip();
            if (take('+')) return factor();
            if (take('-')) return factor().negate();
            if (take('(')) {
                java.math.BigDecimal v = expression();
                skip();
                if (!take(')')) throw new IllegalArgumentException("Missing )");
                return v;
            }
            int start = pos;
            while (pos < s.length() && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '.')) pos++;
            if (start == pos) throw new IllegalArgumentException("Expected number");
            return new java.math.BigDecimal(s.substring(start, pos));
        }
        private void skip() { while (pos < s.length() && Character.isWhitespace(s.charAt(pos))) pos++; }
        private boolean take(char c) { if (pos < s.length() && s.charAt(pos) == c) { pos++; return true; } return false; }
    }
}
