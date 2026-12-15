package br.edu.unifan.medstock;

import br.edu.unifan.medstock.model.Medicamento;
import br.edu.unifan.medstock.model.PerfilUsuario;
import br.edu.unifan.medstock.model.Usuario;
import br.edu.unifan.medstock.repository.MedStockRepository;
import br.edu.unifan.medstock.server.ApiController;
import br.edu.unifan.medstock.server.JsonUtil;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes de integração ponta a ponta dos endpoints REST e arquivos estáticos via {@link ApiController}.
 */
class ApiControllerIntegrationTest {

    private HttpServer server;
    private HttpClient client;
    private String baseUrl;

    @BeforeEach
    void startServer() throws IOException {
        MedStockRepository repository = new MedStockRepository(null);
        repository.getUsuarios().add(new Usuario(
                "usr-1", "Ana Paula Souza", "farmacia@unifan.edu.br", "123456",
                PerfilUsuario.ADMIN_FARMACIA, "CRF-GO 8412"
        ));
        repository.getUsuarios().add(new Usuario(
                "usr-2", "Dr. Carlos Eduardo", "medico@unifan.edu.br", "123456",
                PerfilUsuario.MEDICO, "CRM-GO 19450"
        ));
        repository.getUsuarios().add(new Usuario(
                "usr-3", "Lucas Ferreira", "paciente@unifan.edu.br", "123456",
                PerfilUsuario.PACIENTE, "Prontuário #1"
        ));
        repository.getMedicamentos().add(new Medicamento(
                "med-1", "7891000100011", "Amoxicilina 500mg", "Amoxicilina", "Antibiótico",
                "500 mg", "Medley", "LOT-1", "2028-06-15", 50, 15, "Cápsulas", "Prateleira A-01", true
        ));

        ApiController controller = new ApiController(repository, Path.of("src", "main", "resources", "web"));
        server = HttpServer.create(new InetSocketAddress(0), 0);
        controller.registerRoutes(server);
        server.start();

        baseUrl = "http://localhost:" + server.getAddress().getPort();
        client = HttpClient.newHttpClient();
    }

    @AfterEach
    void stopServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void deveAutenticarERejeitarCredenciaisInvalidas() throws Exception {
        HttpResponse<String> ok = post("/api/auth/login", "{\"email\":\"farmacia@unifan.edu.br\",\"senha\":\"123456\"}");
        assertEquals(200, ok.statusCode());
        assertTrue(ok.body().contains("ADMIN_FARMACIA"));

        HttpResponse<String> fail = post("/api/auth/login", "{\"email\":\"farmacia@unifan.edu.br\",\"senha\":\"errada\"}");
        assertEquals(401, fail.statusCode());
    }

    @Test
    @SuppressWarnings("unchecked")
    void deveExecutarCicloCompletoDeEstoqueReceitasEAlarmesViaHttp() throws Exception {
        // Dashboard e usuários
        assertEquals(200, get("/api/dashboard").statusCode());
        assertEquals(200, get("/api/usuarios").statusCode());

        // Cadastrar medicamento
        String medJson = """
                {
                  "codigoBarras": "789999111",
                  "nome": "Dipirona 500mg",
                  "principioAtivo": "Dipirona",
                  "categoria": "Analgésico",
                  "dosagem": "500 mg",
                  "fabricante": "EMS",
                  "lote": "L-2026",
                  "dataValidade": "2028-01-01",
                  "quantidadeAtual": 80,
                  "estoqueMinimo": 20,
                  "localizacao": "P2",
                  "controlado": false,
                  "usuarioId": "usr-1"
                }
                """;
        HttpResponse<String> medCreated = post("/api/medicamentos", medJson);
        assertEquals(201, medCreated.statusCode());
        Map<String, Object> medMap = (Map<String, Object>) JsonUtil.parseObject(medCreated.body()).get("medicamento");
        String medId = String.valueOf(medMap.get("id"));
        assertEquals(200, get("/api/medicamentos").statusCode());

        // Movimentar estoque e validar erro de saldo insuficiente
        HttpResponse<String> movOk = post("/api/movimentacoes",
                "{\"medicamentoId\":\"" + medId + "\",\"tipo\":\"ENTRADA\",\"quantidade\":20,\"observacao\":\"NF-1\",\"usuarioId\":\"usr-1\"}");
        assertEquals(201, movOk.statusCode());
        assertEquals(200, get("/api/movimentacoes").statusCode());

        HttpResponse<String> movFail = post("/api/movimentacoes",
                "{\"medicamentoId\":\"" + medId + "\",\"tipo\":\"SAIDA\",\"quantidade\":999,\"observacao\":\"Excesso\",\"usuarioId\":\"usr-1\"}");
        assertEquals(400, movFail.statusCode());

        // Emitir e dispensar receita
        HttpResponse<String> recCreated = post("/api/receitas",
                "{\"medicoId\":\"usr-2\",\"pacienteId\":\"usr-3\",\"medicamentoId\":\"" + medId + "\",\"quantidadePrescrita\":10,\"posologia\":\"8/8h\",\"diasValidade\":10}");
        assertEquals(201, recCreated.statusCode());
        Map<String, Object> recMap = (Map<String, Object>) JsonUtil.parseObject(recCreated.body()).get("receita");
        String recId = String.valueOf(recMap.get("id"));
        assertEquals(200, get("/api/receitas").statusCode());

        HttpResponse<String> recDisp = post("/api/receitas/" + recId + "/dispensar", "{\"usuarioId\":\"usr-1\"}");
        assertEquals(200, recDisp.statusCode());
        assertTrue(recDisp.body().contains("DISPENSADA"));

        // Criar, alternar e remover alarme
        HttpResponse<String> almCreated = post("/api/alarmes",
                "{\"pacienteId\":\"usr-3\",\"medicamentoId\":\"" + medId + "\",\"horario\":\"08:00\",\"dosagemInstrucao\":\"1 comp\"}");
        assertEquals(201, almCreated.statusCode());
        Map<String, Object> almMap = (Map<String, Object>) JsonUtil.parseObject(almCreated.body()).get("alarme");
        String almId = String.valueOf(almMap.get("id"));
        assertEquals(200, get("/api/alarmes").statusCode());

        HttpResponse<String> almToggle = post("/api/alarmes/" + almId + "/toggle", "{}");
        assertEquals(200, almToggle.statusCode());
        assertTrue(almToggle.body().contains("true"));

        assertEquals(200, delete("/api/alarmes/" + almId).statusCode());
        assertEquals(200, delete("/api/medicamentos/" + medId).statusCode());
    }

    @Test
    void deveServirArquivosEstaticosETratarRotasInvalidas() throws Exception {
        HttpResponse<String> index = get("/");
        assertEquals(200, index.statusCode());
        assertTrue(index.body().contains("MedStock"));

        assertEquals(200, get("/css/styles.css").statusCode());
        assertEquals(404, get("/arquivo-inexistente.html").statusCode());
        assertEquals(404, get("/api/desconhecida").statusCode());

        HttpRequest optionsReq = HttpRequest.newBuilder(URI.create(baseUrl + "/api/dashboard"))
                .method("OPTIONS", HttpRequest.BodyPublishers.noBody())
                .build();
        assertEquals(204, client.send(optionsReq, HttpResponse.BodyHandlers.ofString()).statusCode());
    }

    private HttpResponse<String> get(String path) throws Exception {
        HttpRequest req = HttpRequest.newBuilder(URI.create(baseUrl + path)).GET().build();
        return client.send(req, HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> post(String path, String json) throws Exception {
        HttpRequest req = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        return client.send(req, HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> delete(String path) throws Exception {
        HttpRequest req = HttpRequest.newBuilder(URI.create(baseUrl + path)).DELETE().build();
        return client.send(req, HttpResponse.BodyHandlers.ofString());
    }
}

