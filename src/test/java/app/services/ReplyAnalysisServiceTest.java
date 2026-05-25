package app.services;

import app.entities.ReplyStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReplyAnalysisServiceTest {

    private ReplyAnalysisService service;

    @BeforeEach
    void setUp() {
        service = new ReplyAnalysisService();
    }

    @Test
    void ja_simpeltJa() {
        assertEquals(ReplyStatus.JA, service.analyse("Re: Julehilsen", "Ja"));
    }

    @Test
    void ja_gerne() {
        assertEquals(ReplyStatus.JA, service.analyse("", "Ja, det lyder fint"));
    }

    @Test
    void ja_lunderFint() {
        assertEquals(ReplyStatus.JA, service.analyse("", "Lyder fint, vi er med!"));
    }

    @Test
    void nej_simpeltNej() {
        assertEquals(ReplyStatus.NEJ, service.analyse("Re: Julehilsen", "Nej tak"));
    }

    @Test
    void nej_ellersTak() {
        assertEquals(ReplyStatus.NEJ, service.analyse("", "Ellers tak, det er ikke relevant"));
    }

    @Test
    void nej_ikkeJa_falskPositiv() {
        // "jeg siger ikke ja" må IKKE klassificeres som JA
        assertEquals(ReplyStatus.NEJ, service.analyse("", "Jeg siger ikke ja til dette"));
    }

    @Test
    void ukendt_tomBody() {
        assertEquals(ReplyStatus.UKENDT, service.analyse("", ""));
    }

    @Test
    void ukendt_irrelevantTekst() {
        assertEquals(ReplyStatus.UKENDT, service.analyse("Hej", "Hvornår mødes vi?"));
    }

    @Test
    void caseInsensitiv_storBogstav() {
        assertEquals(ReplyStatus.JA, service.analyse("", "JA TAK"));
    }

    @Test
    void caseInsensitiv_nejStorBogstav() {
        assertEquals(ReplyStatus.NEJ, service.analyse("", "NEJ, ikke interessant"));
    }
}
