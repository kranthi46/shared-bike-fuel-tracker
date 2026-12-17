package com.fueltracker;

import static com.fueltracker.Rules.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.*;
import org.junit.jupiter.api.Test;

class RulesTest {
  @Test
  void solo() {
    assertThrows(IllegalArgumentException.class, () -> reviewers(List.of("a"), "a"));
  }

  @Test
  void snapshot() {
    var users = new ArrayList<>(List.of("a", "b"));
    var required = reviewers(users, "a");
    users.add("c");
    assertEquals(List.of("b"), required);
    assertThrows(
        IllegalArgumentException.class,
        () -> decide("a", required, "c", "PENDING", "PENDING", 0, true, ""));
    assertEquals("APPROVED", decide("a", required, "b", "PENDING", "PENDING", 0, true, ""));
  }

  @Test
  void unanimous() {
    var r = List.of("b", "c");
    assertEquals("PENDING", decide("a", r, "b", "PENDING", "PENDING", 0, true, ""));
    assertEquals("APPROVED", decide("a", r, "c", "PENDING", "PENDING", 1, true, ""));
    assertThrows(
        IllegalArgumentException.class,
        () -> decide("a", r, "b", "PENDING", "APPROVED", 1, true, ""));
    assertThrows(
        IllegalArgumentException.class,
        () -> decide("a", r, "a", "PENDING", "PENDING", 0, true, ""));
  }

  @Test
  void rejection() {
    var r = List.of("b", "c");
    assertThrows(
        IllegalArgumentException.class,
        () -> decide("a", r, "b", "PENDING", "PENDING", 0, false, " "));
    assertEquals("REJECTED", decide("a", r, "b", "PENDING", "PENDING", 0, false, "wrong"));
    assertThrows(
        IllegalArgumentException.class,
        () -> decide("a", r, "c", "REJECTED", "PENDING", 0, true, ""));
  }

  @Test
  void totals() {
    assertEquals(
        100,
        confirmed(
            List.of(
                Map.of("status", "APPROVED", "paise", 100),
                Map.of("status", "REJECTED", "paise", 200),
                Map.of("status", "PENDING", "paise", 300))));
  }
}
