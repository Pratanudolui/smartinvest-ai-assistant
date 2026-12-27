package in.smartinvest;

import in.smartinvest.core.*;
import java.util.*;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ApiController {
    record Question(String question) {}
    record Answer(String answer, String mode) {}

    private final JdbcTemplate db;
    private final LlmClient llm;

    public ApiController(JdbcTemplate db, LlmClient llm) { this.db = db; this.llm = llm; }

    @GetMapping("/opportunities")
    public List<Opportunity> all() {
        return db.query("select * from opportunity order by id", (r, i) -> new Opportunity(r.getString("id"),
                r.getString("name"), r.getLong("unit_price"), r.getInt("units_left"), r.getInt("min_return"),
                r.getInt("max_return"), r.getString("risk"), r.getInt("lock_in_months"),
                r.getString("exit_rule"), r.getString("risk_warning")));
    }

    @GetMapping("/quote")
    public ResponseEntity<?> quote(@RequestParam String id, @RequestParam int units) {
        var found = all().stream().filter(o -> o.id().equalsIgnoreCase(id)).findFirst();
        if (found.isEmpty()) return ResponseEntity.status(404).body(Map.of("error", "Unknown opportunity"));
        try {
            return ResponseEntity.ok(Calculator.quote(found.get(), units));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/ask")
    public ResponseEntity<?> ask(@RequestBody Question q) {
        String text = q.question();
        if (text == null || text.isBlank() || text.length() > 500)
            return ResponseEntity.badRequest().body(Map.of("error", "Ask a question of 1 to 500 characters."));
        var all = all();
        if (!Advisor.asksForQuote(text)) {
            var list = Advisor.mentioned(text, all);
            String facts = Advisor.facts(list);
            var reply = llm.ask(text, facts).filter(a -> Advisor.isGrounded(a, facts));
            if (reply.isPresent())
                return ResponseEntity.ok(new Answer(reply.get() + "\n" + Advisor.warnings(list), "llm"));
        }
        return ResponseEntity.ok(new Answer(Advisor.answer(text, all), "deterministic"));
    }
}
