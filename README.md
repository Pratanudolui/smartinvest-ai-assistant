# SmartInvest AI Assistant
A small app that helps an investor understand and compare 3 sample opportunities (OPP-101, 102, 103). Sample data only — not financial advice.

## Run (Windows; Java 17)
- Without Docker (H2): `mvn spring-boot:run "-Dspring-boot.run.profiles=h2"`
  *(PowerShell tip: keep the quotes around `"-Dspring-boot.run.profiles=h2"` so it doesn't split the flag.)*
- With PostgreSQL: `docker compose up -d`, then `mvn spring-boot:run`
- Tests: `mvn test`. Once running, open http://localhost:8080
- The commands above also work with the included Maven wrapper: use `.\mvnw` in place of `mvn`. On macOS/Linux, use `./mvnw`.
- Optional LLM: set `OPENAI_API_KEY` or `GEMINI_API_KEY` in your terminal (`OPENAI_MODEL`/`GEMINI_MODEL` to override). `.env` files are not loaded automatically.

## Architecture
Static UI -> `ApiController` -> Flyway-seeded DB, `Calculator`/`Advisor` (plain Java), `LlmClient`.

## Guardrails
- Money math stays strictly in Java. Questions with a number directly before "unit(s)" never go to the LLM; other phrasings (e.g. "four units") are not treated as quotes.
- The prompt limits the model to database facts and forbids financial advice or calculations.
- Any answer containing a number not in the facts, or phrases like "risk-free", gets replaced by the deterministic fallback.
- Java appends liquidity and capital-loss warnings to every investment answer.
- Known limit: the number check can't catch a valid figure attributed to the wrong opportunity, or a misleading claim made in plain words.

## Trade-offs
- Static HTML instead of Nuxt 3: one process and no Node setup, at the cost of less frontend structure. Tailwind loads from a CDN, so styling needs an internet connection.
- JdbcTemplate instead of JPA: overkill avoided for a single read-only table.
- The fallback matches keywords, so unusual phrasing can return a summary or "I don't have that information".
- The source data doesn't specify whether returns are annual or for the full term, so gains are not annualised.
- Read-only: quotes don't reserve units, and there's no authentication (binds to localhost).

## API and sample queries
- `GET /api/opportunities`
- `GET /api/quote?id=OPP-102&units=4` (rejected: only 3 left)
- `POST /api/ask` with `{"question":"Compare all three"}`
- Also try: "Can I exit the whisky cask early?", "Cost of 4 units of OPP-101?", "Can I lose money on the film slate?", "Which is best?"

## Verification status
Tested locally on Windows 11 using Maven 3.9.9 (IntelliJ IDEA bundled) compiling with release 17 (runtime JDK 21.0.6):
- **Unit tests:** `mvn test` passed (`Tests run: 7, Failures: 0, Errors: 0`, `BUILD SUCCESS`).
- **H2 & UI:** App started cleanly with Flyway migrations (`V1__schema.sql`, `V2__seed.sql`) on `http://localhost:8080`. Verified all 3 opportunity cards render, `OPP-102` with 4 and 999 units correctly report only 3 units left, `OPP-102` with 2 units returns Rs 100000 (gain Rs 12000 to Rs 16000), and "Can I exit the whisky cask early?" returns the `[deterministic]` 60-month lock-in answer with the risk warning.
- **PostgreSQL:** The app started on PostgreSQL 16 via Docker Compose, with Flyway migrations validated.
- **Gemini:** Received a live `[llm]` answer using `gemini-3.5-flash-lite`.
- **Not tested locally:** OpenAI API calls.
- **Maven wrapper:** The original download script failed with a 404 and was replaced by the official Maven Wrapper, which passed `.\mvnw test`.