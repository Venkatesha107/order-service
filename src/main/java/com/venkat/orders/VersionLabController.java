package com.venkat.orders;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

/**
 *   GET /ver/race/{id}    two users load, both edit, both save
 *   GET /ver/retry/{id}   the same race, handled properly
 *   GET /ver/pess/{id}    pessimistic locking
 *
 * Use a fresh id each run (1..20). Watch the console: every UPDATE now ends in
 * `where id=? and version=?`.
 */
@RestController
@RequestMapping("/ver")
public class VersionLabController {

    private final VersionLabService service;
    private final OrderJpaRepository repository;

    public VersionLabController(VersionLabService service, OrderJpaRepository repository) {
        this.service = service;
        this.repository = repository;
    }

    @GetMapping("/race/{id}")
    public String race(@PathVariable Long id) {
        StringBuilder out = new StringBuilder("RACE on order " + id + "\n");

        Order userA = service.loadAsUser(id);
        Order userB = service.loadAsUser(id);
        out.append("  user A loaded, version = ").append(userA.getVersion()).append("\n");
        out.append("  user B loaded, version = ").append(userB.getVersion()).append("\n");

        try {
            service.saveAsUser(userA, new BigDecimal("111.00"));
            out.append("  user A saves 111.00  -> OK\n");
        } catch (Exception e) {
            out.append("  user A saves 111.00  -> ").append(e.getClass().getSimpleName()).append("\n");
        }

        try {
            service.saveAsUser(userB, new BigDecimal("222.00"));
            out.append("  user B saves 222.00  -> OK   <-- A's change was LOST\n");
        } catch (Exception e) {
            out.append("  user B saves 222.00  -> ").append(e.getClass().getSimpleName())
               .append("   <-- A's change was PROTECTED\n");
        }

        Order fresh = service.loadAsUser(id);
        out.append("  final total = ").append(fresh.getTotal())
           .append(", version = ").append(fresh.getVersion());
        return out.toString();
    }

    /**
     * The same race, handled. B reloads and reapplies instead of giving up.
     * This is the CAS retry loop, one layer up.
     */
    @GetMapping("/retry/{id}")
    public String retry(@PathVariable Long id) {
        StringBuilder out = new StringBuilder("RETRY on order " + id + "\n");
        Order userA = service.loadAsUser(id);
        Order userB = service.loadAsUser(id);

        service.saveAsUser(userA, new BigDecimal("111.00"));
        out.append("  user A saved 111.00\n");

        int attempts = 0;
        while (true) {
            attempts++;
            try {
                service.saveAsUser(userB, new BigDecimal("222.00"));
                out.append("  user B saved 222.00 on attempt ").append(attempts).append("\n");
                break;
            } catch (Exception e) {
                out.append("  attempt ").append(attempts).append(" -> ")
                   .append(e.getClass().getSimpleName()).append(", reloading\n");
                if (attempts >= 3) { out.append("  gave up\n"); break; }
                userB = service.loadAsUser(id);       // <-- re-read. The CAS loop.
            }
        }
        Order fresh = service.loadAsUser(id);
        return out + "  final total = " + fresh.getTotal() + ", version = " + fresh.getVersion();
    }

    @GetMapping("/pess/{id}")
    public String pessimistic(@PathVariable Long id) {
        String note = service.bumpPessimistic(id, new BigDecimal("777.00"));
        Order fresh = service.loadAsUser(id);
        return "PESSIMISTIC on order " + id
                + "\n  " + note
                + "\n  final total = " + fresh.getTotal() + ", version = " + fresh.getVersion()
                + "\n  (check the console: the SELECT ends in `for update`)";
    }
}
