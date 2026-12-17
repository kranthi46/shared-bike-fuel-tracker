package com.fueltracker;

import java.util.*;

class Rules {
  static void check(boolean ok, String message) {
    if (!ok) throw new IllegalArgumentException(message);
  }

  static List<String> reviewers(List<String> active, String payer) {
    check(active.contains(payer), "Inactive payer");
    var ids = active.stream().filter(id -> !id.equals(payer)).distinct().toList();
    check(!ids.isEmpty(), "Another active member is required");
    return ids;
  }

  static String decide(
      String payer,
      List<?> required,
      String uid,
      String status,
      String previous,
      int count,
      boolean yes,
      String reason) {
    check(
        "PENDING".equals(status) && "PENDING".equals(previous),
        "Decision already recorded or expense closed");
    check(!payer.equals(uid) && required.contains(uid), "You cannot review this expense");
    check(yes || !reason.isBlank(), "Enter a rejection reason");
    return !yes ? "REJECTED" : count + 1 == required.size() ? "APPROVED" : "PENDING";
  }

  static long confirmed(List<Map<String, Object>> rows) {
    return rows.stream()
        .filter(r -> "APPROVED".equals(r.get("status")))
        .mapToLong(r -> ((Number) r.get("paise")).longValue())
        .sum();
  }

  static boolean current(Map<String, Object> row) {
    return row != null && !row.containsKey("archivedAt");
  }

  static void validateClear(
      String confirmation, Map<String, String> expected, List<Map<String, Object>> rows) {
    check("CLEAR".equals(confirmation), "Type CLEAR to confirm");
    check(!rows.isEmpty(), "Dashboard is already empty");
    check(
        expected != null
            && expected.size() == rows.size()
            && rows.stream()
                .allMatch(
                    r ->
                        (r.get("status") + "-" + r.get("approvedCount"))
                            .equals(expected.get(r.get("expenseId")))),
        "Expenses changed. Refresh and review before clearing.");
  }
}
