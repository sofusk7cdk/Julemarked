# Xmas — Julemarkeds-mailsystem med lokal AI

## Overblik

Java-system der automatiserer kommunikation med leverandører til et julemarsked.
Systemet læser leverandørdata fra Excel, genererer personlige mails, håndterer indkomne svar
og klassificerer dem som JA, NEJ eller UKENDT — med enten regelbaseret analyse eller en lokal LLM.

---

## Spec

### Krav

- Læs leverandørdata fra et Excel-ark (navn, email, website)
- Generer individuelle mailfiler (.txt) ud fra en tekstskabelon med placeholders
- Skriv status og filsti tilbage til Excel efter generering
- Læs indkomne svar — fra lokale filer eller via IMAP
- Klassificér svar som JA, NEJ eller UKENDT
- Opdatér Excel med svarstatus, dato, afsender og uddrag
- Understøt både regelbaseret og LLM-baseret analyse — udskifteligt

### Ikke i scope (MVP)

- Reel mailsending
- Database
- Brugergrænseflade

---

## Arkitektur

```
Main  (menu: 0–4)
 ├─ ExcelHeaderService          opret/formatér kolonneoverskrifter
 ├─ VendorService               læs leverandører fra Excel
 ├─ MailGeneratorService        generer mailfiler + opdatér Excel
 │   ├─ MailTemplate            render skabelon med placeholders
 │   ├─ MailFileService         skriv .txt-filer til disk
 │   └─ ExcelUpdateService      skriv MailStatus + MailFil til Excel
 └─ ProcessIncomingRepliesService  behandl indkomne svar
     ├─ IncomingMailProvider    (interface)
     │   ├─ LocalIncomingMailService   læs fra input/mails/*.txt
     │   └─ IncomingMailService        hent via IMAP
     ├─ CustomerMatcherService   match mail → leverandør (rowNumber el. email)
     ├─ ReplyAnalyser            (interface)
     │   ├─ ReplyAnalysisService       regelbaseret keyword-match
     │   └─ LlmReplyAnalysisService    Ollama llama3.2 via HTTP
     │       └─ OllamaClient           POST localhost:11434/api/generate
     └─ ExcelReplyUpdateService  skriv SvarStatus, SvarDato m.fl. til Excel
```

### Entities

| Klasse | Felter |
|--------|--------|
| `Vendor` | rowNumber, name, description, websiteUrl, email |
| `IncomingMail` | messageId, fromEmail, subject, body, receivedAt, vendorRowNumber |
| `ReplyStatus` | enum: JA, NEJ, UKENDT |

### Excel-kolonner

| Kolonne | Navn | Beskrivelse |
|---------|------|-------------|
| A | Navn | Leverandørens navn |
| B | Beskrivelse | Kort beskrivelse |
| C | Website | URL |
| D | Email | Emailadresse til matching |
| E | MailStatus | `MAIL_OPRETTET` eller `FEJL` |
| F | MailFil | Sti til genereret .txt-fil |
| G | SvarStatus | `JA`, `NEJ` eller `UKENDT` |
| H | SvarDato | Tidspunkt for svar |
| I | SvarFraEmail | Afsenders emailadresse |
| J | SvarEmne | Mailens emne |
| K | SvarUddrag | Op til 200 tegn af svarteksten |
| L | MailMessageId | Bruges til at undgå dubletter |

---

## Plan og iterationer

### Iteration 1 — Mailgenerering
1. Udvid `Vendor` med `rowNumber` og `email`
2. Opdater `VendorService` til at læse begge felter
3. Opret skabelonfil (`mail_template.txt`)
4. Opret `MailTemplate` med `render()`
5. Opret `MailFileService` med filnavnssanitisering
6. Opret `ExcelUpdateService`
7. Opret `MailGeneratorService` (orkestrering)
8. Opdater `Main`

### Iteration 2 — Svarbehandling
1. Opret `IncomingMail` og `ReplyStatus`
2. Opret `ReplyAnalysisService` (regelbaseret, med negationscheck)
3. Opret `CustomerMatcherService` (match på email, fald tilbage til rowNumber)
4. Opret `ExcelReplyUpdateService` (kolonner G–L, dubletcheck på MessageId)
5. Opret `IncomingMailService` (IMAP via angus-mail)
6. Opret `LocalIncomingMailService` (læs simulerede svarfiler fra `input/mails/`)
7. Opret `ProcessIncomingRepliesService` (orkestrering)
8. Generer testfiler for alle leverandører

### Iteration 3 — LLM-integration
1. Udtræk `ReplyAnalyser`-interface
2. Opret `OllamaClient` (HTTP-kald til `localhost:11434`)
3. Opret `LlmReplyAnalysisService` med automatisk fallback
4. Opdater `Main` med valg mellem regelbaseret og LLM

### Iteration 4 — Excel-formatering
1. Opret `ExcelHeaderService`
2. Overskrifter, farver, kolonnebredder og frossen øverste række

---

## Teknologier

| Teknologi | Brug |
|-----------|------|
| Java 24 | Primært sprog |
| Apache POI 5.3 | Læsning og skrivning af Excel |
| angus-mail 2.0 | IMAP-integration |
| Ollama + llama3.2 | Lokal LLM-analyse |
| JUnit 5 | Unit tests |
| Maven | Byggeværktøj |

---

## Brug af AI-assisteret udvikling (Claude Code)

Dette projekt blev bygget med Claude Code som udviklingsassistent. Arbejdsprocessen fulgte et fast mønster:

### 1. Plan først
Hver iteration startede med `/plan` — en struktureret dialog om arkitektur, dataflow,
klasseansvar og fejlhåndtering **inden** der blev skrevet en linje kode.
Planen blev gemt og godkendt før implementation begyndte.

### 2. Opgavestyring
Ud fra planen blev der oprettet konkrete opgaver med `TaskCreate`.
Hver opgave blev markeret `in_progress` ved start og `completed` ved afslutning —
så det altid var synligt hvad der manglede.

### 3. Iterativ implementation
Koden blev implementeret én klasse ad gangen i den planlagte rækkefølge.
Fejl (fx "0 matchet") blev debugget ved at læse den relevante kode og
identificere rodårsagen — her: at `fromEmail` var tom fordi vendors manglede
email i Excel, og matcheren ikke kendte til rowNumber-strategien.

### 4. Udvidelse uden omskrivning
Nye krav (LLM-integration, lokal filhåndtering) blev løst ved at tilføje
interfaces (`ReplyAnalyser`, `IncomingMailProvider`) frem for at omskrive
eksisterende kode. Det betød at ny funktionalitet kunne plugges ind uden
at påvirke det der allerede virkede.

---

## Hvad man lærer

**Teknisk**
- Apache POI: læsning, skrivning, formatering af Excel med Apache POI
- Interface-baseret design: udskiftelige implementationer uden kodeændringer
- HTTP i Java: kalde en REST API med `java.net.http.HttpClient` uden eksterne libraries
- IMAP i Java: forbinde til en mailbox og parse beskeder med Jakarta Mail
- Lokal LLM: integrere Ollama i en Java-applikation

**Arkitektur**
- Separation of concerns: hver klasse har ét ansvar
- Robusthed: fejl i én leverandør stopper ikke behandlingen af de andre
- Fallback-strategier: LLM → regelbaseret; rowNumber-match → email-match
- MVP-tænkning: levér det der virker, byg til at udvide

**Proces**
- Plan-drevet udvikling: spec og arkitektur før kode
- Opgavenedbrydning: store mål → konkrete trin
- AI-assisteret debugging: beskrive symptom → finde rodårsag → minimalt fix
