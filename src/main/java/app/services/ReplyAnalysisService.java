package app.services;

import app.entities.ReplyStatus;

import java.util.List;

public class ReplyAnalysisService implements ReplyAnalyser {

    private static final List<String> NEGATION_PATTERNS = List.of(
            "ikke ja", "siger ikke", "ikke interesseret",
            "nej", "nej tak", "ellers tak",
            "afstår", "ønsker ikke", "desværre ikke",
            "ikke relevant", "ikke på nuværende tidspunkt"
    );

    private static final List<String> JA_PATTERNS = List.of(
            "ja tak", "ja,", "ja.", "ja!", "ja\n", " ja ",
            "gerne", "ja det vil jeg", "det vil jeg gerne",
            "lyder fint", "lyder godt", "lyder interessant",
            "vi er interesserede", "interesseret",
            "selvfølgelig", "javel", "absolut",
            "ok", "okay"
    );

    public ReplyStatus analyse(String subject, String body) {
        String combined = normalise(subject + " " + body);

        for (String negation : NEGATION_PATTERNS) {
            if (combined.contains(negation)) {
                return ReplyStatus.NEJ;
            }
        }

        for (String ja : JA_PATTERNS) {
            if (combined.contains(normalise(ja))) {
                return ReplyStatus.JA;
            }
        }

        return ReplyStatus.UKENDT;
    }

    private String normalise(String text) {
        if (text == null) return "";
        return text.toLowerCase().trim();
    }
}
