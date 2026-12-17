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
}
