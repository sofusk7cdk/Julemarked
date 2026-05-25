package app.services;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class OllamaClient {

    private static final Logger log = LogManager.getLogger(OllamaClient.class);
    private static final Pattern RESPONSE_PATTERN = Pattern.compile("\"response\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"");

    private final String baseUrl;
    private final String model;
    private final HttpClient http;

    public OllamaClient(String baseUrl, String model) {
        this.baseUrl = baseUrl;
        this.model = model;
        this.http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public OllamaClient() {
        this("http://localhost:11434", "llama3.2");
    }

    public String generate(String systemPrompt, String userPrompt) throws Exception {
        String body = buildJson(systemPrompt, userPrompt);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/generate"))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(120))
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        log.debug("Sender anmodning til Ollama (model: {})", model);

        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Ollama svarede med HTTP " + response.statusCode() + ": " + response.body());
        }

        return extractResponse(response.body());
    }

    private String buildJson(String systemPrompt, String userPrompt) {
        return "{"
                + "\"model\":" + jsonString(model) + ","
                + "\"system\":" + jsonString(systemPrompt) + ","
                + "\"prompt\":" + jsonString(userPrompt) + ","
                + "\"stream\":false"
                + "}";
    }

    private String extractResponse(String json) {
        Matcher m = RESPONSE_PATTERN.matcher(json);
        if (m.find()) {
            return m.group(1)
                    .replace("\\n", "\n")
                    .replace("\\\"", "\"")
                    .replace("\\\\", "\\");
        }
        throw new RuntimeException("Kunne ikke finde 'response'-felt i Ollama-svar: " + json);
    }

    private String jsonString(String value) {
        if (value == null) return "\"\"";
        return "\"" + value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t")
                + "\"";
    }
}
