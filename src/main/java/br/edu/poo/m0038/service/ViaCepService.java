package br.edu.poo.m0038.service;

import br.edu.poo.m0038.model.Jogador;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.cdimascio.dotenv.Dotenv;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Consome a API pública ViaCEP para preencher o endereço do jogador a partir do CEP.
 */
public class ViaCepService {

    private final String baseUrl;
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    public ViaCepService() {
        this.baseUrl = Dotenv.load().get("VIACEP_URL", "https://viacep.com.br/ws");
    }

    /**
     * Preenche logradouro, bairro, cidade e UF do jogador.
     * Retorna false (e explica o motivo no console) se não conseguir.
     */
    public boolean preencherEndereco(Jogador jogador) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/" + jogador.getCep() + "/json/"))
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                System.out.println("ViaCEP respondeu com status " + response.statusCode() + ".");
                return false;
            }

            JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
            if (json.has("erro")) {
                System.out.println("CEP não encontrado no ViaCEP.");
                return false;
            }

            jogador.setLogradouro(texto(json, "logradouro"));
            jogador.setBairro(texto(json, "bairro"));
            jogador.setCidade(texto(json, "localidade"));
            jogador.setUf(texto(json, "uf"));
            return true;

        } catch (IOException e) {
            System.out.println("Falha de conexão com o ViaCEP: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Consulta ao ViaCEP interrompida.");
        } catch (RuntimeException e) {
            System.out.println("Resposta inesperada do ViaCEP.");
        }
        return false;
    }

    private String texto(JsonObject json, String campo) {
        JsonElement valor = json.get(campo);
        return (valor == null || valor.isJsonNull()) ? null : valor.getAsString();
    }
}
