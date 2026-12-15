package br.edu.unifan.medstock.server;

import br.edu.unifan.medstock.model.*;
import br.edu.unifan.medstock.repository.MedStockRepository;
import br.edu.unifan.medstock.service.*;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Controlador HTTP/REST embutido utilizando JDK {@link HttpServer} (sem frameworks externos).
 *
 * <p>Expõe os endpoints da API REST sob {@code /api/} e serve os arquivos estáticos
 * da interface Web a partir do disco ou do classpath.</p>
 */
public class ApiController {
    private static final int JANELA_VENCIMENTO_DIAS = 60;

    private final MedStockRepository repository;
    private final AuthService authService;
    private final EstoqueService estoqueService;
    private final ReceitaService receitaService;
    private final AlarmeService alarmeService;
    private final Path webRoot;

    /**
     * Inicializa o controlador HTTP com suas dependências de serviço.
     *
     * @param repository repositório compartilhado de dados
     * @param webRoot pasta local dos arquivos estáticos web, ou {@code null} para usar recursos do classpath
     */
    public ApiController(MedStockRepository repository, Path webRoot) {
        this.repository = Objects.requireNonNull(repository, "Repositório obrigatório.");
        this.authService = new AuthService(repository);
        this.estoqueService = new EstoqueService(repository);
        this.receitaService = new ReceitaService(repository, estoqueService);
        this.alarmeService = new AlarmeService(repository);
        this.webRoot = webRoot;
    }

    /**
     * Registra os contextos {@code /api/} e {@code /} no servidor HTTP.
     *
     * @param server instância do {@link HttpServer}
     */
    public void registerRoutes(HttpServer server) {
        server.createContext("/api/", this::handleApi);
        server.createContext("/", this::handleStatic);
    }

    private void handleApi(HttpExchange exchange) throws IOException {
        addCorsHeaders(exchange);
        String method = exchange.getRequestMethod().toUpperCase(Locale.ROOT);
        if ("OPTIONS".equals(method)) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }

        String path = exchange.getRequestURI().getPath();
        try {
            if (routeApiRequest(exchange, method, path)) {
                return;
            }
            sendJson(exchange, 404, Map.of("erro", "Rota não encontrada: " + path));
        } catch (IllegalArgumentException | IllegalStateException e) {
            sendJson(exchange, 400, Map.of("erro", e.getMessage()));
        } catch (Exception e) {
            sendJson(exchange, 500, Map.of("erro", "Erro interno: " + e.getMessage()));
        }
    }

    private boolean routeApiRequest(HttpExchange exchange, String method, String path) throws IOException {
        if ("POST".equals(method) && "/api/auth/login".equals(path)) {
            handleLogin(exchange);
            return true;
        }
        if ("GET".equals(method) && "/api/dashboard".equals(path)) {
            handleDashboard(exchange);
            return true;
        }
        if ("GET".equals(method) && "/api/usuarios".equals(path)) {
            handleUsuarios(exchange);
            return true;
        }
        if (path.startsWith("/api/medicamentos")) {
            return handleMedicamentos(exchange, method, path);
        }
        if ("/api/movimentacoes".equals(path)) {
            return handleMovimentacoes(exchange, method);
        }
        if (path.startsWith("/api/receitas")) {
            return handleReceitas(exchange, method, path);
        }
        if (path.startsWith("/api/alarmes")) {
            return handleAlarmes(exchange, method, path);
        }
        return false;
    }

    private void handleLogin(HttpExchange exchange) throws IOException {
        Map<String, Object> body = readJsonBody(exchange);
        String email = str(body, "email");
        String senha = str(body, "senha");
        Optional<Usuario> userOpt = authService.autenticar(email, senha);
        if (userOpt.isEmpty()) {
            sendJson(exchange, 401, Map.of("erro", "E-mail ou senha inválidos."));
            return;
        }
        sendJson(exchange, 200, Map.of("usuario", MedStockRepository.toPublicUserMap(userOpt.get())));
    }

    private void handleDashboard(HttpExchange exchange) throws IOException {
        List<Medicamento> meds = estoqueService.listarMedicamentos();
        int totalUnidades = meds.stream().mapToInt(Medicamento::getQuantidadeAtual).sum();
        long alertasBaixo = estoqueService.listarAlertasEstoqueBaixo().size();
        long alertasValidade = estoqueService.listarProximosVencimentos(JANELA_VENCIMENTO_DIAS).size();
        long receitasPendentes = receitaService.listarReceitas().stream()
                .filter(r -> "PENDENTE".equals(r.getStatus()))
                .count();
        long alarmesAtivos = alarmeService.listarAlarmes().stream()
                .filter(AlarmeDose::isAtivo)
                .count();

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalMedicamentos", meds.size());
        summary.put("totalUnidades", totalUnidades);
        summary.put("alertasEstoqueBaixo", alertasBaixo);
        summary.put("alertasValidade", alertasValidade);
        summary.put("receitasPendentes", receitasPendentes);
        summary.put("alarmesAtivos", alarmesAtivos);
        sendJson(exchange, 200, summary);
    }

    private void handleUsuarios(HttpExchange exchange) throws IOException {
        List<Map<String, Object>> list = repository.getUsuarios().stream()
                .map(MedStockRepository::toPublicUserMap)
                .toList();
        sendJson(exchange, 200, Map.of("usuarios", list));
    }

    private boolean handleMedicamentos(HttpExchange exchange, String method, String path) throws IOException {
        if ("/api/medicamentos".equals(path)) {
            if ("GET".equals(method)) {
                List<Map<String, Object>> list = estoqueService.listarMedicamentos().stream()
                        .map(MedStockRepository::toMap)
                        .toList();
                sendJson(exchange, 200, Map.of("medicamentos", list));
                return true;
            }
            if ("POST".equals(method)) {
                Map<String, Object> body = readJsonBody(exchange);
                Medicamento med = new Medicamento(
                        null,
                        str(body, "codigoBarras"),
                        str(body, "nome"),
                        str(body, "principioAtivo"),
                        str(body, "categoria"),
                        str(body, "dosagem"),
                        str(body, "fabricante"),
                        str(body, "lote"),
                        str(body, "dataValidade"),
                        num(body, "quantidadeAtual"),
                        num(body, "estoqueMinimo"),
                        strOrDefault(body, "unidadeMedida", "Comprimidos"),
                        str(body, "localizacao"),
                        bool(body, "controlado")
                );
                Usuario operador = resolveOperador(str(body, "usuarioId"));
                Medicamento criado = estoqueService.cadastrarMedicamento(med, operador);
                sendJson(exchange, 201, Map.of("medicamento", MedStockRepository.toMap(criado)));
                return true;
            }
        }
        if ("DELETE".equals(method) && path.startsWith("/api/medicamentos/")) {
            String id = path.substring("/api/medicamentos/".length());
            estoqueService.removerMedicamento(id);
            sendJson(exchange, 200, Map.of("removido", true));
            return true;
        }
        return false;
    }

    private boolean handleMovimentacoes(HttpExchange exchange, String method) throws IOException {
        if ("GET".equals(method)) {
            List<Map<String, Object>> list = repository.getMovimentacoes().stream()
                    .map(MedStockRepository::toMap)
                    .toList();
            sendJson(exchange, 200, Map.of("movimentacoes", list));
            return true;
        }
        if ("POST".equals(method)) {
            Map<String, Object> body = readJsonBody(exchange);
            Usuario operador = resolveOperador(str(body, "usuarioId"));
            MovimentacaoEstoque mov = estoqueService.movimentarEstoque(
                    str(body, "medicamentoId"),
                    TipoMovimentacao.valueOf(str(body, "tipo")),
                    num(body, "quantidade"),
                    str(body, "observacao"),
                    operador
            );
            sendJson(exchange, 201, Map.of("movimentacao", MedStockRepository.toMap(mov)));
            return true;
        }
        return false;
    }

    private boolean handleReceitas(HttpExchange exchange, String method, String path) throws IOException {
        if ("/api/receitas".equals(path)) {
            if ("GET".equals(method)) {
                List<Map<String, Object>> list = receitaService.listarReceitas().stream()
                        .map(MedStockRepository::toMap)
                        .toList();
                sendJson(exchange, 200, Map.of("receitas", list));
                return true;
            }
            if ("POST".equals(method)) {
                Map<String, Object> body = readJsonBody(exchange);
                Receita criada = receitaService.emitirReceita(
                        str(body, "medicoId"),
                        str(body, "pacienteId"),
                        str(body, "medicamentoId"),
                        num(body, "quantidadePrescrita"),
                        str(body, "posologia"),
                        numOrDefault(body, "diasValidade", 10)
                );
                sendJson(exchange, 201, Map.of("receita", MedStockRepository.toMap(criada)));
                return true;
            }
        }
        if ("POST".equals(method) && path.startsWith("/api/receitas/") && path.endsWith("/dispensar")) {
            String id = path.substring("/api/receitas/".length(), path.length() - "/dispensar".length());
            Map<String, Object> body = readJsonBody(exchange);
            Usuario farmaceutico = resolveOperador(str(body, "usuarioId"));
            Receita atualizada = receitaService.dispensarReceita(id, farmaceutico);
            sendJson(exchange, 200, Map.of("receita", MedStockRepository.toMap(atualizada)));
            return true;
        }
        return false;
    }

    private boolean handleAlarmes(HttpExchange exchange, String method, String path) throws IOException {
        if ("/api/alarmes".equals(path)) {
            if ("GET".equals(method)) {
                List<Map<String, Object>> list = alarmeService.listarAlarmes().stream()
                        .map(MedStockRepository::toMap)
                        .toList();
                sendJson(exchange, 200, Map.of("alarmes", list));
                return true;
            }
            if ("POST".equals(method)) {
                Map<String, Object> body = readJsonBody(exchange);
                AlarmeDose criado = alarmeService.criarAlarme(
                        strOrDefault(body, "pacienteId", "usr-3"),
                        str(body, "medicamentoId"),
                        str(body, "horario"),
                        str(body, "dosagemInstrucao")
                );
                sendJson(exchange, 201, Map.of("alarme", MedStockRepository.toMap(criado)));
                return true;
            }
        }
        if ("POST".equals(method) && path.startsWith("/api/alarmes/") && path.endsWith("/toggle")) {
            String id = path.substring("/api/alarmes/".length(), path.length() - "/toggle".length());
            AlarmeDose alarme = alarmeService.alternarDoseTomada(id);
            sendJson(exchange, 200, Map.of("alarme", MedStockRepository.toMap(alarme)));
            return true;
        }
        if ("DELETE".equals(method) && path.startsWith("/api/alarmes/")) {
            String id = path.substring("/api/alarmes/".length());
            alarmeService.removerAlarme(id);
            sendJson(exchange, 200, Map.of("removido", true));
            return true;
        }
        return false;
    }

    private void handleStatic(HttpExchange exchange) throws IOException {
        String rawPath = exchange.getRequestURI().getPath();
        String relPath = "/".equals(rawPath) ? "index.html" : rawPath.substring(1);

        if (relPath.contains("..")) {
            exchange.sendResponseHeaders(403, -1);
            return;
        }

        byte[] content = loadStaticContent(relPath);
        if (content == null) {
            byte[] notFound = "Arquivo não encontrado".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(404, notFound.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(notFound);
            }
            return;
        }

        exchange.getResponseHeaders().set("Content-Type", contentType(relPath));
        exchange.sendResponseHeaders(200, content.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(content);
        }
    }

    private byte[] loadStaticContent(String relPath) throws IOException {
        if (webRoot != null) {
            Path diskFile = webRoot.resolve(relPath).normalize();
            if (diskFile.startsWith(webRoot.normalize()) && Files.isRegularFile(diskFile)) {
                return Files.readAllBytes(diskFile);
            }
        }
        try (InputStream is = ApiController.class.getResourceAsStream("/web/" + relPath)) {
            return is != null ? is.readAllBytes() : null;
        }
    }

    private Usuario resolveOperador(String usuarioId) {
        if (usuarioId != null && !usuarioId.isBlank()) {
            return repository.findUsuarioById(usuarioId).orElse(defaultOperador());
        }
        return defaultOperador();
    }

    private Usuario defaultOperador() {
        return repository.getUsuarios().isEmpty() ? null : repository.getUsuarios().get(0);
    }

    private static Map<String, Object> readJsonBody(HttpExchange exchange) throws IOException {
        byte[] bytes = exchange.getRequestBody().readAllBytes();
        String raw = new String(bytes, StandardCharsets.UTF_8);
        return raw.isBlank() ? Map.of() : JsonUtil.parseObject(raw);
    }

    private static void sendJson(HttpExchange exchange, int status, Object payload) throws IOException {
        byte[] bytes = JsonUtil.stringify(payload).getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static void addCorsHeaders(HttpExchange exchange) {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
    }

    private static String contentType(String file) {
        if (file.endsWith(".html")) return "text/html; charset=UTF-8";
        if (file.endsWith(".css")) return "text/css; charset=UTF-8";
        if (file.endsWith(".js")) return "application/javascript; charset=UTF-8";
        if (file.endsWith(".json")) return "application/json; charset=UTF-8";
        if (file.endsWith(".svg")) return "image/svg+xml";
        return "application/octet-stream";
    }

    private static String str(Map<String, Object> m, String key) {
        Object val = m.get(key);
        return val == null ? "" : String.valueOf(val);
    }

    private static String strOrDefault(Map<String, Object> m, String key, String fallback) {
        String s = str(m, key);
        return s.isBlank() ? fallback : s;
    }

    private static int num(Map<String, Object> m, String key) {
        Object val = m.get(key);
        if (val instanceof Number n) return n.intValue();
        try {
            return Integer.parseInt(String.valueOf(val));
        } catch (Exception e) {
            return 0;
        }
    }

    private static int numOrDefault(Map<String, Object> m, String key, int fallback) {
        int val = num(m, key);
        return val == 0 ? fallback : val;
    }

    private static boolean bool(Map<String, Object> m, String key) {
        Object val = m.get(key);
        return val instanceof Boolean b ? b : "true".equalsIgnoreCase(String.valueOf(val));
    }
}
