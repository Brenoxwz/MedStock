package br.edu.unifan.medstock;

import br.edu.unifan.medstock.repository.MedStockRepository;
import br.edu.unifan.medstock.server.ApiController;
import com.sun.net.httpserver.HttpServer;

import java.awt.Desktop;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Executors;

/**
 * Classe principal do MedStock UNIFAN.
 *
 * <p>Inicializa o repositório JSON, configura os controladores REST e sobe
 * o servidor HTTP nativo na porta {@code 8080}.</p>
 */
public class Main {
    private static final int PORT = 8080;

    /**
     * Ponto de entrada da aplicação Java.
     *
     * @param args argumentos de linha de comando (não utilizados)
     * @throws IOException caso ocorra falha ao vincular a porta HTTP ou ler recursos
     */
    public static void main(String[] args) throws IOException {
        Path dbPath = Path.of("data", "medstock-db.json");
        Path webRoot = Path.of("src", "main", "resources", "web");
        if (!Files.exists(webRoot)) {
            webRoot = null;
        }

        MedStockRepository repository = new MedStockRepository(dbPath);
        ApiController controller = new ApiController(repository, webRoot);

        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        controller.registerRoutes(server);
        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();

        String url = "http://localhost:" + PORT;
        System.out.println("============================================================");
        System.out.println("  MedStock UNIFAN iniciado com sucesso!");
        System.out.println("  Acesse no navegador: " + url);
        System.out.println("  Banco de dados JSON: " + dbPath.toAbsolutePath());
        System.out.println("============================================================");

        if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
            try {
                Desktop.getDesktop().browse(URI.create(url));
            } catch (Exception ignored) {
                // Ambiente headless: usuário pode abrir manualmente a URL exibida acima
            }
        }
    }
}
