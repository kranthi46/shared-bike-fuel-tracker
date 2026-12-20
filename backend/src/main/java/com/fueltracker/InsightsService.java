package com.fueltracker;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "${FRONTEND_URL:http://localhost:5173}")
public class InsightsService {
  private final Fuel fuel;
  private final AiService ai;
  public InsightsService(Fuel fuel, AiService ai) {
    this.fuel = fuel;
    this.ai = ai;
  }

  @PostMapping("/insights")
  public Map<String,String> generate(@RequestHeader("Authorization") String header,
      @RequestBody Map<String,String> body) throws Exception {
    String uid = fuel.token(header).getUid();
    fuel.active(null,uid,false);
    LocalDate today = LocalDate.now(ZoneId.of("Asia/Kolkata"));
    YearMonth month;
    try {
      month = YearMonth.parse(Objects.toString(body.get("month"),""));
      if (month.getYear()<1 || month.isAfter(YearMonth.from(today))) throw new DateTimeException("Invalid month");
    } catch (DateTimeException ex) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Select a valid month");
    }
    Map<String,Object> stats = totals(fuel.expenses(),month);
    if (stats.get("refills").equals(0))
      return Map.of("answer","No approved refills for this month. Refresh the dashboard.");
    stats.put("asOf",today.toString());
    stats.put("partialMonth",month.equals(YearMonth.from(today)));
    try {
      String answer = ai.ask("""
        Write a monthly fuel report in plain English in at most 80 words, without markdown.
        Give one observation and one practical fuel-saving tip. Compare only the supplied totals.
        For a partial month say month to date versus the full prior month. If previous spend
        is zero do not calculate a percentage. Missing litres are unknown. Never infer mileage,
        efficiency, trip patterns, causes or personal details. Do not recommend a next payer.
        """, stats);
      return Map.of("answer",answer);
    } catch (InterruptedException ex) {
      Thread.currentThread().interrupt();
      throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
    } catch (Exception ex) {
      throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Insights unavailable");
    }
  }

  static Map<String,Object> totals(List<Map<String,Object>> rows,YearMonth month) {
    long total=0, previous=0;
    int count=0, recorded=0;
    BigDecimal litres=BigDecimal.ZERO;
    for (var r:rows) {
      if (!Rules.current(r) || !"APPROVED".equals(r.get("status"))) continue;
      String date=Objects.toString(r.get("date"),"");
      long amount=((Number)r.get("paise")).longValue();
      if (date.startsWith(month.minusMonths(1)+"-")) previous+=amount;
      if (!date.startsWith(month+"-")) continue;
      total+=amount;
      count++;
      if (r.get("litres") instanceof Number n && n.doubleValue()>0) {
        litres=litres.add(new BigDecimal(n.toString()));
        recorded++;
      }
    }
    return new LinkedHashMap<>(Map.of("month",month.toString(),"approvedINR",BigDecimal.valueOf(total,2),
        "previousMonthINR",BigDecimal.valueOf(previous,2),"refills",count,
        "recordedLitres",litres,"refillsWithLitres",recorded));
  }
}
