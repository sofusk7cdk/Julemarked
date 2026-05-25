package app.services;

import app.entities.ReplyStatus;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LlmReplyAnalysisService implements ReplyAnalyser {

    private static final Logger log = LogManager.getLogger(LlmReplyAnalysisService.class);

    private static final String SYSTEM_PROMPT = """
            Du er et klassifikationssystem der analyserer korte mailsvar på dansk.
            Du svarer KUN med ét enkelt ord — intet andet:

              JA     → afsenderen accepterer, er positiv eller interesseret
              NEJ    → afsenderen afviser, er negativ eller ikke interesseret
              UKENDT → svaret er uklart, stiller et spørgsmål eller kræver opfølgning

            Eksempler:
              "Ja tak"                          → JA
              "Gerne, vi er med!"               → JA
              "Lyder fint"                      → JA
              "Vi er interesserede"             → JA
              "Nej, ellers tak"                 → NEJ
              "Ikke interesseret"               → NEJ
              "Desværre ikke i år"              → NEJ
              "Jeg siger ikke ja til dette"     → NEJ
              "Hvornår er det?"                 → UKENDT
              "Vi vender tilbage"               → UKENDT
              "Kan I sende mere info?"          → UKENDT

            Svar KUN med ét ord: JA, NEJ eller UKENDT.
            """;

    private final OllamaClient client;
    private final ReplyAnalysisService fallback;

    public LlmReplyAnalysisService(OllamaClient client) {
        this.client = client;
        this.fallback = new ReplyAnalysisService();
    }

    @Override
    public ReplyStatus analyse(String subject, String body) throws Exception {
        String userPrompt = buildUserPrompt(subject, body);

        try {
            String raw = client.generate(SYSTEM_PROMPT, userPrompt).trim().toUpperCase();
            log.debug("Ollama svarede: '{}'", raw);

            if (raw.startsWith("JA"))      return ReplyStatus.JA;
            if (raw.startsWith("NEJ"))     return ReplyStatus.NEJ;
            if (raw.startsWith("UKENDT")) return ReplyStatus.UKENDT;

            // Fallback til regelbaseret hvis LLM-svaret er uforventet
            log.warn("Uventet LLM-svar '{}' — bruger regelbaseret fallback", raw);
            return fallback.analyse(subject, body);

        } catch (Exception e) {
            log.warn("Ollama utilgængelig ({}), bruger regelbaseret fallback", e.getMessage());
            return fallback.analyse(subject, body);
        }
    }

    private String buildUserPrompt(String subject, String body) {
        String truncatedBody = body != null && body.length() > 500
                ? body.substring(0, 500) + "..."
                : (body != null ? body : "");

        return "Mailens emne: \"" + subject + "\"\n"
                + "Mailens indhold:\n" + truncatedBody;
    }
}
