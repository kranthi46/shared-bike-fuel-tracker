package com.fueltracker;

import static com.fueltracker.Rules.*;

import com.google.cloud.firestore.*;
import com.google.firebase.*;
import com.google.firebase.auth.*;
import com.google.firebase.cloud.FirestoreClient;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.*;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@SpringBootApplication
@EnableScheduling
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "${FRONTEND_URL:http://localhost:5173}")
public class Fuel {
  public static void main(String[] args) {
    FirebaseApp.initializeApp(FirebaseOptions.builder().setCredentials(credentials()).build());
    SpringApplication.run(Fuel.class, args);
  }

  static com.google.auth.oauth2.GoogleCredentials credentials() {
    try {
      return com.google.auth.oauth2.GoogleCredentials.getApplicationDefault();
    } catch (Exception e) {
      throw new IllegalStateException("Check GOOGLE_APPLICATION_CREDENTIALS", e);
    }
  }

  final Firestore db = FirestoreClient.getFirestore();
  final String admin = Objects.requireNonNull(System.getenv("ADMIN_UID"));
  final Services services = new Services();

  DocumentReference ref(String path) {
    return db.document(path);
  }

  static Map<String, Object> fields(Object... values) {
    var m = new HashMap<String, Object>();
    for (int i = 0; i < values.length; i += 2) m.put((String) values[i], values[i + 1]);
    return m;
  }

  static String now() {
    return Instant.now().toString();
  }

  static String clean(String s, int limit) {
    String v = Objects.toString(s, "").strip();
    check(v.length() <= limit, "Field too long");
    return v;
  }

  static String id(String v) {
    check(v.matches("[a-zA-Z0-9_-]{1,128}"), "Invalid ID");
    return v;
  }

  FirebaseToken token(String header) {
    try {
      if (header.startsWith("Bearer ")) {
        var t = FirebaseAuth.getInstance().verifyIdToken(header.substring(7), true);
        if (t.isEmailVerified()) return t;
      }
    } catch (FirebaseAuthException ignored) {
    }
    throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
  }

  DocumentSnapshot read(Transaction tx, String path) throws Exception {
    return (tx == null ? ref(path).get() : tx.get(ref(path))).get();
  }

  String active(Transaction tx, String uid, boolean owner) throws Exception {
    var user = read(tx, "users/" + uid);
    if (!"ACTIVE".equals(user.getString("status")) || (owner && !uid.equals(admin)))
      throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    return uid;
  }

  void audit(Transaction tx, String uid, String event, String target) {
    tx.create(
        db.collection("audit_logs").document(),
        fields("actor", uid, "action", event, "target", target, "createdAt", now()));
  }

  void notifyUser(Transaction tx, String uid, String message, String target) {
    tx.create(
        db.collection("notifications").document(),
        fields(
            "userId",
            uid,
            "message",
            message,
            "target",
            target,
            "createdAt",
            now(),
            "mail",
            "WAITING",
            "attempts",
            0));
  }

  @ExceptionHandler({IllegalArgumentException.class, ExecutionException.class})
  ResponseEntity<?> error(Exception e) {
    Throwable cause = e;
    while (cause != null) {
      if (cause instanceof IllegalArgumentException)
        return ResponseEntity.badRequest().body(Map.of("error", cause.getMessage()));
      if (cause instanceof ResponseStatusException r)
        return ResponseEntity.status(r.getStatusCode()).build();
      cause = cause.getCause();
    }
    e.printStackTrace();
    return ResponseEntity.internalServerError().build();
  }

  @PostMapping("/auth/register")
  Object register(@RequestHeader("Authorization") String h, @RequestBody Map<String, String> b)
      throws Exception {
    var t = token(h);
    String uid = id(t.getUid()), name = clean(b.get("name"), 60);
    check(!name.isBlank(), "Name required");
    return db.runTransaction(
            tx -> {
              var user = read(tx, "users/" + uid);
              if (user.exists()) return user.getData();
              boolean owner = uid.equals(admin);
              if (!owner) active(tx, admin, true);
              var data =
                  fields(
                      "userId",
                      uid,
                      "name",
                      name,
                      "email",
                      t.getEmail(),
                      "role",
                      owner ? "ADMIN" : "MEMBER",
                      "status",
                      owner ? "ACTIVE" : "PENDING",
                      "createdAt",
                      now());
              tx.create(user.getReference(), data);
              if (!owner) {
                tx.create(ref("membership_requests/" + uid), data);
                notifyUser(tx, admin, "New membership request from " + name, uid);
              }
              audit(tx, uid, "REGISTER", uid);
              return data;
            })
        .get();
  }

  @GetMapping("/auth/me")
  Object me(@RequestHeader("Authorization") String h) throws Exception {
    var u = read(null, "users/" + token(h).getUid());
    return u.exists() ? u.getData() : Map.of("status", "NEW");
  }

  @PutMapping("/admin/membership-requests/{uid}/{action}")
  void manage(
      @RequestHeader("Authorization") String h,
      @PathVariable String uid,
      @PathVariable String action)
      throws Exception {
    String actor = token(h).getUid();
    check(!id(uid).equals(admin), "Cannot change owner");
    db.runTransaction(
            tx -> {
              active(tx, actor, true);
              var u = read(tx, "users/" + uid);
              var expected =
                  Map.of(
                      "approve",
                      "PENDING",
                      "reject",
                      "PENDING",
                      "suspend",
                      "ACTIVE",
                      "restore",
                      "SUSPENDED");
              check(
                  u.exists() && Objects.equals(expected.get(action), u.getString("status")),
                  "Invalid membership change");
              String state =
                  Map.of(
                          "approve",
                          "ACTIVE",
                          "reject",
                          "REJECTED",
                          "suspend",
                          "SUSPENDED",
                          "restore",
                          "ACTIVE")
                      .get(action);
              tx.update(u.getReference(), "status", state, "updatedAt", now());
              if ("PENDING".equals(expected.get(action)))
                tx.update(
                    ref("membership_requests/" + uid),
                    "status",
                    action.equals("approve") ? "APPROVED" : "REJECTED",
                    "reviewedBy",
                    actor,
                    "reviewedAt",
                    now());
              audit(tx, actor, action, uid);
              notifyUser(tx, uid, "Membership status changed to " + state, uid);
              return true;
            })
        .get();
  }

  @PutMapping("/admin/bike")
  void bike(@RequestHeader("Authorization") String h, @RequestBody Map<String, String> b)
      throws Exception {
    String uid = token(h).getUid();
    String rule = b.get("rule");
    check(Set.of("OFF", "LOWEST").contains(rule), "Invalid rule");
    db.runTransaction(
            tx -> {
              active(tx, uid, true);
              tx.set(
                  ref("bikes/main"),
                  fields(
                      "name",
                      clean(b.get("name"), 60),
                      "number",
                      clean(b.get("number"), 20),
                      "fuel",
                      clean(b.get("fuel"), 20),
                      "rule",
                      rule));
              audit(tx, uid, "SETTINGS", "main");
              return true;
            })
        .get();
  }

  static long money(String value) {
    try {
      long p = new BigDecimal(value).movePointRight(2).longValueExact();
      check(p > 0 && p <= 100000000, "Invalid amount");
      return p;
    } catch (RuntimeException e) {
      throw new IllegalArgumentException("Use ₹0.01 to ₹10,00,000 with up to two decimals");
    }
  }

  @PostMapping("/expenses")
  Object submit(
      @RequestHeader("Authorization") String h,
      @RequestParam Map<String, String> b,
      @RequestParam MultipartFile receipt)
      throws Exception {
    String uid = active(null, token(h).getUid(), false);
    String date = clean(b.get("date"), 10);
    var today = LocalDate.now(ZoneId.of("Asia/Kolkata"));
    if (date.isBlank()) date = today.toString();
    try {
      check(!LocalDate.parse(date).isAfter(today), "Future date");
    } catch (java.time.DateTimeException e) {
      throw new IllegalArgumentException("Invalid date");
    }
    String litres = clean(b.get("litres"), 10), price = clean(b.get("price"), 10);
    check(
        litres.isEmpty()
            || litres.matches("[0-9]{1,4}([.][0-9]{1,3})?") && Double.parseDouble(litres) > 0,
        "Invalid litres");
    var doc = db.collection("expenses").document();
    String key = doc.getId();
    var row =
        fields(
            "expenseId",
            key,
            "submittedBy",
            uid,
            "date",
            date,
            "paise",
            money(b.get("amount")),
            "litres",
            litres.isEmpty() ? 0 : Double.parseDouble(litres),
            "pricePaise",
            price.isEmpty() ? 0 : money(price),
            "station",
            clean(b.get("station"), 100),
            "description",
            clean(b.get("description"), 400),
            "status",
            "PENDING",
            "approvedCount",
            0,
            "createdAt",
            now());
    check(
        db.collection("users").whereEqualTo("status", "ACTIVE").limit(2).get().get().size() > 1,
        "Add another active member first");
    var print = ReceiptService.fingerprint(Services.normalize(receipt));
    var index = ref("receiptFingerprints/" + print.digest());
    // Reserve before uploading. An interrupted request cannot lock an image permanently.
    db.runTransaction(tx -> {
      var previous = tx.get(index).get();
      if (previous.exists()) {
        String oldId = previous.getString("expenseId");
        var old = read(tx, "expenses/" + id(oldId));
        if (old.exists()) {
          check(ReceiptService.reusable(old.getString("status"), !current(old.getData())),
              "This receipt is already pending or approved. Check History or Archive.");
        } else {
          Long until = previous.getLong("leaseUntil");
          check(until != null && until < System.currentTimeMillis(),
              "This receipt is being submitted. Check History or retry in a few minutes.");
        }
      }
      tx.set(index, fields("expenseId", key, "leaseUntil", System.currentTimeMillis()+300000L));
      return true;
    }).get();

    // Same amount and date narrow the comparison. Similarity is never proof of reuse.
    boolean possibleDuplicate = false;
    var candidates = db.collection("receiptFingerprints")
        .whereEqualTo("paise", row.get("paise")).get().get().getDocuments();
    for (var candidate : candidates) {
      Long visual = candidate.getLong("visual");
      if (visual == null || !row.get("date").equals(candidate.getString("date"))
          || !ReceiptService.similar(print.visual(), visual)) continue;
      var original = read(null, "expenses/" + id(candidate.getString("expenseId")));
      if (original.exists() && !ReceiptService.reusable(original.getString("status"), !current(original.getData()))) {
        possibleDuplicate = true;
        break;
      }
    }
    final String reviewNotice = possibleDuplicate
        ? "Possible duplicate fuel receipt. Compare the UPI transaction reference with earlier entries for "
            + row.get("date") + " before approving."
        : "New fuel receipt awaiting your approval";
    row.put("possibleDuplicate", possibleDuplicate);
    row.put("image", services.upload(receipt, key));
    return db.runTransaction(
            tx -> {
              var users =
                  tx.get(db.collection("users").whereEqualTo("status", "ACTIVE"))
                      .get()
                      .getDocuments();
              var required = reviewers(users.stream().map(u -> u.getId()).toList(), uid);
              row.put("requiredApproverIds", required);
              check(key.equals(tx.get(index).get().getString("expenseId")),
                  "Receipt submission expired. Refresh and check History.");
              tx.set(index, fields("expenseId", key, "paise", row.get("paise"),
                  "date", row.get("date"), "visual", print.visual()));
              tx.create(doc, row);
              for (String reviewer : required) {
                tx.create(
                    ref("expense_approvals/" + key + "_" + reviewer),
                    fields("expenseId", key, "approverId", reviewer, "status", "PENDING"));
                notifyUser(tx, reviewer, reviewNotice, key);
              }
              notifyUser(tx, uid, "Fuel expense submitted", key);
              audit(tx, uid, "SUBMIT", key);
              return Map.of("expenseId", key);
            })
        .get();
  }

  @PostMapping("/expenses/{key}/{action:approve|reject}")
  void vote(
      @RequestHeader("Authorization") String h,
      @PathVariable String key,
      @PathVariable String action,
      @RequestBody(required = false) Map<String, String> b)
      throws Exception {
    String uid = token(h).getUid(), reason = clean(b == null ? "" : b.get("reason"), 300);
    boolean yes = action.equals("approve");
    db.runTransaction(
            tx -> {
              active(tx, uid, false);
              var e = read(tx, "expenses/" + id(key));
              var v = read(tx, "expense_approvals/" + key + "_" + uid);
              check(e.exists() && v.exists(), "No review assigned");
              check(current(e.getData()), "Archived expense. Refresh your dashboard.");
              String payer = e.getString("submittedBy");
              int count = e.getLong("approvedCount").intValue();
              String state =
                  decide(
                      payer,
                      (List<?>) e.get("requiredApproverIds"),
                      uid,
                      e.getString("status"),
                      v.getString("status"),
                      count,
                      yes,
                      reason);
              tx.update(
                  v.getReference(),
                  "status",
                  yes ? "APPROVED" : "REJECTED",
                  "reason",
                  reason,
                  "decidedAt",
                  now());
              var patch =
                  fields(
                      "status",
                      state,
                      "updatedAt",
                      now(),
                      "approvedCount",
                      yes ? count + 1 : count);
              if (!yes) {
                patch.put("rejectedBy", uid);
                patch.put("rejectionReason", reason);
              }
              tx.update(e.getReference(), patch);
              audit(tx, uid, action, key);
              notifyUser(
                  tx,
                  payer,
                  yes
                      ? (state.equals("APPROVED")
                          ? "Final vote received. Expense fully approved"
                          : "One member approved your expense")
                      : "Expense rejected. Open the app to see why.",
                  key);
              return true;
            })
        .get();
  }

  @GetMapping("/expenses/{key}/receipt")
  ResponseEntity<byte[]> receipt(@RequestHeader("Authorization") String h, @PathVariable String key)
      throws Exception {
    active(null, token(h).getUid(), false);
    var e = read(null, "expenses/" + id(key));
    check(e.exists(), "Unknown receipt");
    return ResponseEntity.ok()
        .cacheControl(CacheControl.noStore())
        .contentType(MediaType.IMAGE_JPEG)
        .body(services.download(e.getString("image")));
  }

  List<Map<String, Object>> list(Query query) throws Exception {
    return query.get().get().getDocuments().stream()
        .<Map<String, Object>>map(d -> new HashMap<>(d.getData()))
        .toList();
  }

  record ClearRequest(String confirmation, Map<String, String> expected) {}

  @PostMapping("/admin/dashboard/clear")
  void clearDashboard(
      @RequestHeader("Authorization") String header, @RequestBody ClearRequest request)
      throws Exception {
    String uid = token(header).getUid();
    db.runTransaction(
            tx -> {
              active(tx, uid, true);
              var docs =
                  tx.get(db.collection("expenses")).get().getDocuments().stream()
                      .filter(d -> current(d.getData()))
                      .toList();
              validateClear(
                  request.confirmation(),
                  request.expected(),
                  docs.stream().map(d -> d.getData()).toList());
              String stamp = now();
              for (var doc : docs)
                tx.update(doc.getReference(), "archivedAt", stamp, "archivedBy", uid);
              audit(tx, uid, "CLEAR_DASHBOARD", stamp);
              return true;
            })
        .get();
  }

  List<Map<String, Object>> expenses() throws Exception {
    var rows = list(db.collection("expenses").orderBy("createdAt", Query.Direction.DESCENDING));
    rows.forEach(r -> r.remove("image"));
    return rows;
  }

  @GetMapping({
    "/dashboard/summary",
    "/admin/reports",
    "/expenses",
    "/expenses/pending",
    "/expenses/{key}",
    "/members",
    "/admin/membership-requests",
    "/dashboard/contributions",
    "/notifications"
  })
  Object dashboard(
      @RequestHeader("Authorization") String h,
      jakarta.servlet.http.HttpServletRequest req,
      @PathVariable(required = false) String key)
      throws Exception {
    String path =
        (String)
            req.getAttribute("org.springframework.web.servlet.HandlerMapping.bestMatchingPattern");
    String uid = active(null, token(h).getUid(), path.startsWith("/api/admin/"));
    if (path.endsWith("/membership-requests")) return list(db.collection("membership_requests"));
    var people = list(db.collection("users"));
    if (!uid.equals(admin)) people.forEach(p -> p.remove("email"));
    if (path.endsWith("/members"))
      return people.stream().filter(p -> "ACTIVE".equals(p.get("status"))).toList();
    var allRows = expenses();
    var archived = allRows.stream().filter(r -> !current(r)).toList();
    var archivedIds = new HashSet<Object>();
    archived.forEach(r -> archivedIds.add(r.get("expenseId")));
    var rows = allRows.stream().filter(Rules::current).toList();
    if (path.endsWith("/pending"))
      return rows.stream().filter(r -> "PENDING".equals(r.get("status"))).toList();
    if (key != null)
      return rows.stream()
          .filter(r -> key.equals(r.get("expenseId")))
          .findFirst()
          .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    if (path.endsWith("/expenses")) return rows;
    var paid = new HashMap<String, Long>();
    var months = new TreeMap<String, Long>();
    double litres = 0;
    for (var r : rows)
      if ("APPROVED".equals(r.get("status"))) {
        long p = ((Number) r.get("paise")).longValue();
        paid.merge((String) r.get("submittedBy"), p, Long::sum);
        months.merge(r.get("date").toString().substring(0, 7), p, Long::sum);
        litres += ((Number) r.get("litres")).doubleValue();
      }
    if (path.endsWith("/contributions")) return paid;
    var notes =
        list(db.collection("notifications").whereEqualTo("userId", uid)).stream()
            .filter(n -> !archivedIds.contains(n.get("target")))
            .toList();
    if (path.endsWith("/notifications")) return notes;
    return fields(
        "people",
        people,
        "rows",
        rows,
        "paid",
        paid,
        "months",
        months,
        "total",
        confirmed(rows),
        "litres",
        litres,
        "archived",
        archived,
        "votes",
        list(db.collection("expense_approvals")),
        "notes",
        notes,
        "bike",
        read(null, "bikes/main").getData());
  }

  @Scheduled(fixedDelay = 60000)
  public void sendEmails() throws Exception {
    for (var n :
        db.collection("notifications")
            .whereEqualTo("mail", "WAITING")
            .limit(20)
            .get()
            .get()
            .getDocuments()) {
      long tries = n.getLong("attempts") + 1;
      try {
        var target = read(null, "expenses/" + n.getString("target"));
        if (target.exists() && !current(target.getData())) {
          n.getReference().update("mail", "CANCELLED").get();
          continue;
        }
        services.send(
            read(null, "users/" + n.getString("userId")).getString("email"),
            n.getString("message"));
        n.getReference().update("mail", "SENT", "attempts", tries).get();
      } catch (Exception e) {
        n.getReference().update("mail", tries >= 5 ? "FAILED" : "WAITING", "attempts", tries).get();
      }
    }
  }
}
