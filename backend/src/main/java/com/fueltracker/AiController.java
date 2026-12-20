package com.fueltracker;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "${FRONTEND_URL:http://localhost:5173}")
public class AiController {

    private final Fuel fuel;
    private final AiService aiService;

    public AiController(Fuel fuel, AiService aiService) {
        this.fuel = fuel;
        this.aiService = aiService;
    }

    @PostMapping("/chat")
    public Map<String, Object> chat(
            @RequestHeader("Authorization") String header,
            @RequestBody Map<String, String> body
    ) throws Exception {

        // Verify Firebase authentication
        String uid = fuel.token(header).getUid();

        // Allow only active members
        fuel.active(null, uid, false);

        String question = Objects.toString(
                body.get("question"), "").strip();

        if (question.isBlank() || question.length() > 500) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Enter a question between 1 and 500 characters"
            );
        }

        Map<String, Object> context = buildContext(uid);

        try {
            String answer = aiService.ask(question, context);

            return Map.of(
                    "question", question,
                    "answer", answer
            );

        } catch (IllegalStateException e) {

    System.err.println("Gemini AI Error: " + e.getMessage());

    throw new ResponseStatusException(
            HttpStatus.SERVICE_UNAVAILABLE,
            e.getMessage()
    );
}
    }

    private Map<String, Object> buildContext(String uid)
            throws Exception {

        var people = fuel.list(
                fuel.db.collection("users")
        );

        var rows = fuel.expenses()
                .stream()
                .filter(Rules::current)
                .toList();

        Map<String, String> names = new HashMap<>();

        List<String> activeIds = new ArrayList<>();

        for (var person : people) {

            String userId = Objects.toString(
                    person.get("userId"), "");

            String name = Objects.toString(
                    person.get("name"), "Member");

            names.put(userId, name);

            if ("ACTIVE".equals(person.get("status"))) {
                activeIds.add(userId);
            }
        }

        Map<String, Long> paid = new HashMap<>();
        Map<String, Long> monthly = new TreeMap<>();

        long total = 0;
        long pendingAmount = 0;
        long currentMonthTotal = 0;
        long previousMonthTotal = 0;

        int approved = 0;
        int pending = 0;
        int rejected = 0;

        double litres = 0;

        LocalDate today = LocalDate.now(
                ZoneId.of("Asia/Kolkata"));

        String currentMonth =
                today.toString().substring(0, 7);

        String previousMonth =
                today.minusMonths(1).toString().substring(0, 7);

        for (var row : rows) {

            String status = Objects.toString(
                    row.get("status"), "");

            String payer = Objects.toString(
                    row.get("submittedBy"), "");

            String date = Objects.toString(
                    row.get("date"), "");

            long amount = ((Number)
                    row.getOrDefault("paise", 0)).longValue();

            if ("APPROVED".equals(status)) {

                approved++;
                total += amount;

                paid.merge(payer, amount, Long::sum);

                litres += ((Number)
                        row.getOrDefault("litres", 0))
                        .doubleValue();

                if (date.length() >= 7) {

                    String month = date.substring(0, 7);

                    monthly.merge(month, amount, Long::sum);

                    if (month.equals(currentMonth)) {
                        currentMonthTotal += amount;
                    }

                    if (month.equals(previousMonth)) {
                        previousMonthTotal += amount;
                    }
                }

            } else if ("PENDING".equals(status)) {

                pending++;
                pendingAmount += amount;

            } else if ("REJECTED".equals(status)) {

                rejected++;
            }
        }

        List<Map<String, Object>> contributions =
                new ArrayList<>();

        Set<String> contributors = new HashSet<>(activeIds);
        contributors.addAll(paid.keySet());

        for (String memberId : contributors) {

            contributions.add(Map.of(
                    "name", names.getOrDefault(
                            memberId, "Member"),
                    "amount", rupees(
                            paid.getOrDefault(memberId, 0L)),
                    "isCurrentUser", memberId.equals(uid),
                    "active", activeIds.contains(memberId)
            ));
        }

        Map<String, BigDecimal> monthlyExpenses =
                new TreeMap<>();

        monthly.forEach((month, amount) ->
                monthlyExpenses.put(month, rupees(amount))
        );

        Map<String, Object> context = new LinkedHashMap<>();

        context.put("currentUser",
                names.getOrDefault(uid, "Member"));

        context.put("today", today.toString());
        context.put("currency", "INR");
        context.put("activeMembers", activeIds.size());

        context.put("totalApprovedExpenses", rupees(total));
        context.put("myContribution",
                rupees(paid.getOrDefault(uid, 0L)));

        context.put("approvedCount", approved);
        context.put("pendingCount", pending);
        context.put("rejectedCount", rejected);

        context.put("pendingAmount", rupees(pendingAmount));
        context.put("totalFuelLitres", litres);

        context.put("currentMonth", currentMonth);
        context.put("currentMonthTotal",
                rupees(currentMonthTotal));

        context.put("previousMonth", previousMonth);
        context.put("previousMonthTotal",
                rupees(previousMonthTotal));

        context.put("memberContributions", contributions);
        context.put("monthlyExpenses", monthlyExpenses);

        context.put("archivedExpensesIncluded", false);

        // Existing bike refill rule
        var bike = fuel.read(null, "bikes/main");

        String rule = Objects.toString(
                bike.getString("rule"), "OFF");

        context.put("refillRule", rule);

        if ("LOWEST".equals(rule) && !activeIds.isEmpty()) {

            long lowest = activeIds.stream()
                    .mapToLong(memberId ->
                            paid.getOrDefault(memberId, 0L))
                    .min()
                    .orElse(0);

            var nextMembers = activeIds.stream()
                    .filter(memberId ->
                            paid.getOrDefault(memberId, 0L)
                                    == lowest)
                    .map(memberId ->
                            names.getOrDefault(memberId, "Member"))
                    .toList();

            context.put("suggestedNextRefillMembers",
                    nextMembers);
        }

        return context;
    }

    private BigDecimal rupees(long paise) {
        return BigDecimal.valueOf(paise, 2);
    }
}