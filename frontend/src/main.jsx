import MonthlyInsights from "./MonthlyInsights";
import UpiReceipt from "./UpiReceipt";
import FuelChat from "./FuelChat";
import React, { useState, useEffect } from "react";
import { createRoot } from "react-dom/client";
import { initializeApp } from "firebase/app";
import {
  getAuth,
  onAuthStateChanged,
  signInWithEmailAndPassword,
  createUserWithEmailAndPassword,
  sendEmailVerification,
  signOut,
} from "firebase/auth";
import "./style.css";
const env = import.meta.env;
const auth = getAuth(
  initializeApp({
    apiKey: env.VITE_FIREBASE_KEY || "missing",
    authDomain: env.VITE_FIREBASE_DOMAIN,
    projectId: env.VITE_FIREBASE_PROJECT,
  }),
);
async function api(path, method = "GET", body, signal) {
  const headers = {
    Authorization: "Bearer " + (await auth.currentUser.getIdToken()),
  };
  if (body && !(body instanceof FormData)) {
    headers["Content-Type"] = "application/json";
    body = JSON.stringify(body);
  }
  const res = await fetch(env.VITE_API + path, {
    method,
    headers,
    body,
    cache: "no-store",
    signal,
  });
  if (!res.ok)
    throw Error(
      (await res.json().catch(() => null))?.error ||
        "Request failed (" + res.status + "). Refresh and try again.",
    );
  if (path.endsWith("/receipt")) return URL.createObjectURL(await res.blob());
  const text = await res.text();
  return text ? JSON.parse(text) : null;
}
const money = (p) =>
  "₹" + ((p || 0) / 100).toLocaleString("en-IN", { minimumFractionDigits: 2 });
const values = (e) => Object.fromEntries(new FormData(e.currentTarget));
function App() {
  const [user, setUser] = useState(),
    [me, setMe] = useState(),
    [data, setData] = useState(),
    [msg, message] = useState(""),
    [busy, lock] = useState(false),
    [join, toggle] = useState(false);
  async function run(fn) {
    lock(true);
    message("");
    try {
      await fn();
    } catch (e) {
      message(e.message);
    } finally {
      lock(false);
    }
  }
  async function refresh() {
    await auth.currentUser.reload();
    if (!auth.currentUser.emailVerified) {
      setMe({ status: "VERIFY" });
      return;
    }
    await auth.currentUser.getIdToken(true);
    const profile = await api("/auth/me");
    setMe(profile);
    if (profile.status === "ACTIVE") setData(await api("/dashboard/summary"));
  }
  useEffect(
    () =>
      onAuthStateChanged(auth, (u) => {
        setUser(u);
        setMe(null);
        setData(null);
        message("");
        if (u) run(refresh);
      }),
    [],
  );
  function login(e) {
    e.preventDefault();
    const { email, password } = values(e);
    run(async () => {
      if (join) {
        const cred = await createUserWithEmailAndPassword(
          auth,
          email,
          password,
        );
        await sendEmailVerification(cred.user);
      } else await signInWithEmailAndPassword(auth, email, password);
    });
  }
  return (
    <main>
      <header>
        <strong>
          <i>↗</i> Shared Bike Fuel Tracker
        </strong>
        {user && (
          <div>
            <button disabled={busy} onClick={() => run(refresh)}>
              Refresh
            </button>
            <button disabled={busy} onClick={() => signOut(auth)}>
              Log out
            </button>
          </div>
        )}
      </header>
      {msg && <aside role="alert">{msg}</aside>}
      {busy && <small>Working…</small>}
      <fieldset disabled={busy}>
        {user === undefined ? null : !user ? (
          <section className="login">
            <small>YOUR SHARED BIKE</small>
            <h1>{join ? "Create account" : "Welcome back"}</h1>
            <form onSubmit={login}>
              <label>
                Email
                <input name="email" type="email" required />
              </label>
              <label>
                Password
                <input name="password" type="password" minLength="8" required />
              </label>
              <button className="primary">
                {join ? "Create account" : "Log in"}
              </button>
            </form>
            <button onClick={() => toggle(!join)}>
              {join ? "Back to login" : "Request membership"}
            </button>
          </section>
        ) : me?.status === "VERIFY" ? (
          <section>
            <h2>Check your inbox</h2>
            <p>Verify {user.email} using the email link, then click Refresh.</p>
            <button
              onClick={() =>
                run(async () => {
                  await sendEmailVerification(user);
                  message("Verification sent");
                })
              }
            >
              Resend link
            </button>
          </section>
        ) : me?.status === "NEW" ? (
          <section>
            <form
              onSubmit={(e) => {
                e.preventDefault();
                const b = values(e);
                run(async () => {
                  await api("/auth/register", "POST", b);
                  await refresh();
                });
              }}
            >
              <label>
                Your name
                <input required name="name" maxLength="60" />
              </label>
              <button className="primary">Submit membership request</button>
            </form>
          </section>
        ) : me?.status === "ACTIVE" && data ? (
          <Dashboard {...{ data, me, run, refresh, message }} />
        ) : (
          me && <section>Membership · {me.status}</section>
        )}
      </fieldset>
      {user && me?.status === "ACTIVE" && data && <FuelChat key={user.uid} api={api} />}
    </main>
  );
}
function Dashboard({ data, me, run, refresh, message }) {
  const { people, rows, paid, months, notes, votes } = data,
    bike = data.bike || {};
  const [page, go] = useState("Overview"),
    [q, search] = useState(""),
    [status, filter] = useState(""),
    [month, period] = useState(""),
    [image, show] = useState("");
  useEffect(
    () => () => {
      if (image) URL.revokeObjectURL(image);
    },
    [image],
  );
  const active = people.filter((p) => p.status === "ACTIVE");
  const next = [...active].sort(
    (a, b) =>
      (paid[a.userId] || 0) - (paid[b.userId] || 0) ||
      a.createdAt.localeCompare(b.createdAt),
  )[0];
  const name = (id) => people.find((p) => p.userId === id)?.name || id;
  const admin = me.role === "ADMIN",
    states = ["PENDING", "APPROVED", "REJECTED"];
  function change(url, method, body, after) {
    run(async () => {
      await api(url, method, body);
      if (after) after();
      await refresh();
      message("Saved");
    });
  }
  function review(e, yes) {
    const reason = yes ? "" : prompt("Why are you rejecting this expense?");
    if (reason !== null)
      change(
        "/expenses/" + e.expenseId + (yes ? "/approve" : "/reject"),
        "POST",
        { reason },
      );
  }
  function clearDashboard() {
    const confirmation = window.prompt(
      "Clear the dashboard for everyone? All " +
        rows.length +
        " expenses will move to Archive, including pending and rejected entries. Pending reviews will close. Members, bike settings and receipts stay saved. Type CLEAR to confirm.",
    );
    if (confirmation !== "CLEAR") return;
    const expected = Object.fromEntries(
      rows.map((e) => [e.expenseId, e.status + "-" + e.approvedCount]),
    );
    change("/admin/dashboard/clear", "POST", { confirmation, expected }, () => {
      search("");
      period("");
      filter("");
      go("Overview");
    });
  }
  function card(e) {
    const url = "/expenses/" + e.expenseId,
      decisions = votes.filter((v) => v.expenseId === e.expenseId);
    return (
      <article key={e.expenseId}>
        <div className="line">
          <b>
            {name(e.submittedBy)} · {money(e.paise)}
          </b>
          <small className={e.status}>
            {e.archivedAt && e.status === "PENDING"
              ? "CLOSED · WAS PENDING"
              : e.status}
          </small>
        </div>
        <p>
          {e.date} · {e.station || "Fuel purchase"}{" "}
          {e.litres > 0 && " · " + e.litres + " L"}{" "}
          {e.pricePaise > 0 && " · " + money(e.pricePaise) + "/L"}
        </p>
        {e.description}
        <p>
          {e.approvedCount}/{e.requiredApproverIds.length} approved ·{" "}
          {decisions
            .map(
              (v) => name(v.approverId) + " (" + v.status.toLowerCase() + ")",
            )
            .join(", ")}
        </p>
        {e.rejectionReason && <aside>{e.rejectionReason}</aside>}
        <button
          onClick={() => run(async () => show(await api(url + "/receipt")))}
        >
          View receipt
        </button>
        {!e.archivedAt &&
          e.status === "PENDING" &&
          decisions.some(
            (v) => v.approverId === me.userId && v.status === "PENDING",
          ) && (
            <>
              <button className="primary" onClick={() => review(e, true)}>
                Approve
              </button>
              <button onClick={() => review(e, false)}>Reject</button>
            </>
          )}
      </article>
    );
  }
  const filtered = rows.filter(
    (e) =>
      (!status || e.status === status) &&
      e.date.startsWith(month) &&
      [name(e.submittedBy), e.station, e.description, e.paise / 100]
        .join(" ")
        .toLowerCase()
        .includes(q.toLowerCase()),
  );
  return (
    <>
      <div className="line">
        <h1>{bike.name || "Our bike"}</h1>
        <span>
          {me.name} · {bike.number} {bike.fuel}
        </span>
      </div>
      <nav>
        {[
          "Overview",
          "History",
          "Add fuel",
          "Inbox",
          ...(data.archived?.length ? ["Archive"] : []),
          ...(admin ? ["Admin"] : []),
        ].map((p) => (
          <button
            key={p}
            className={page === p ? "primary" : ""}
            onClick={() => go(p)}
          >
            {p}
          </button>
        ))}
      </nav>
      {["Overview", "Admin"].includes(page) && (
        <>
          <div className="grid">
            <section className="dark">
              <small>CONFIRMED TOTAL</small>
              <h1>{money(data.total)}</h1>
              {data.litres.toFixed(2)} L recorded
            </section>
            <section>
              <small>YOUR CONTRIBUTION</small>
              <h2>{money(paid[me.userId])}</h2>Next turn ·{" "}
              {bike.rule === "LOWEST"
                ? data.total
                  ? next?.name
                  : "No confirmed expenses"
                : "Off"}
            </section>
          </div>
          <nav>
            {states.map((s) => (
              <button
                key={s}
                onClick={() => {
                  filter(s);
                  search("");
                  period("");
                  go("History");
                }}
              >
                {s.toLowerCase()} · {rows.filter((e) => e.status === s).length}
              </button>
            ))}
          </nav>
          <div className="grid">
            <section>
              <h3>Contributions</h3>
              {people
                .filter((p) => p.status === "ACTIVE" || paid[p.userId])
                .map((p) => (
                  <div key={p.userId}>
                    <div className="line">
                      {p.name}
                      <b>{money(paid[p.userId])}</b>
                    </div>
                    <progress
                      max={data.total || 1}
                      value={paid[p.userId] || 0}
                    />
                  </div>
                ))}
            </section>
            <section>
              <h3>Monthly spending</h3>
              {!data.total && "No confirmed expenses yet."}
              {Object.entries(months)
                .reverse()
                .map(([m, p]) => (
                  <p className="line" key={m}>
                    {m}
                    <b>{money(p)}</b>
                  </p>
                ))}
            </section>
          </div>
          {page === "Overview" && (
            <MonthlyInsights {...{api, rows, people, next, bike}} />
          )}
        </>
      )}
      {page === "Archive" && (
        <section>
          <h2>Archived expenses</h2>
          <p>Read only · Excluded from current totals</p>
          {data.archived.map((e) => (
            <div key={e.expenseId}>
              <small>Archived {new Date(e.archivedAt).toLocaleString()}</small>
              {card(e)}
            </div>
          ))}
        </section>
      )}
      {page === "Admin" && admin && (
        <>
          {Array.isArray(data.archived) && (
            <section>
              <h2>Clear dashboard</h2>
              <p>
                Move all {rows.length} expenses ({money(data.total)} confirmed)
                to the shared archive. Everyone starts at ₹0 and pending reviews
                close. Members, bike settings and receipts stay saved.
              </p>
              <button
                disabled={!rows.length}
                style={{ background: "#932e24", color: "white" }}
                onClick={clearDashboard}
              >
                Clear Dashboard
              </button>
            </section>
          )}
          <section>
            <h2>Membership</h2>
            {people.length} accounts · {active.length} active ·{" "}
            {people.filter((p) => p.status === "PENDING").length} pending ·{" "}
            {people.filter((p) => p.status === "REJECTED").length} rejected
            {people.map((p) => (
              <article key={p.userId}>
                {p.name} · {p.email} · {p.status}{" "}
                {p.userId !== me.userId &&
                  (
                    {
                      ACTIVE: ["suspend"],
                      PENDING: ["approve", "reject"],
                      SUSPENDED: ["restore"],
                    }[p.status] || []
                  ).map((a) => (
                    <button
                      key={a}
                      onClick={() =>
                        change(
                          "/admin/membership-requests/" + p.userId + "/" + a,
                          "PUT",
                        )
                      }
                    >
                      {a}
                    </button>
                  ))}
              </article>
            ))}
          </section>
          <section>
            <h2>Bike settings</h2>
            <form
              onSubmit={(e) => {
                e.preventDefault();
                change("/admin/bike", "PUT", values(e));
              }}
            >
              {["name", "number", "fuel"].map((k) => (
                <label key={k}>
                  Bike {k}
                  <input name={k} defaultValue={bike[k]} />
                </label>
              ))}
              <label>
                Next turn
                <select name="rule" defaultValue={bike.rule}>
                  <option value="OFF">Off</option>
                  <option value="LOWEST">Lowest confirmed contribution</option>
                </select>
              </label>
              <button className="primary">Save settings</button>
            </form>
          </section>
        </>
      )}
      {page === "Add fuel" && (
        <section>
          <h2>Record a fill-up</h2>
          <form
            onSubmit={(e) => {
              e.preventDefault();
              change("/expenses", "POST", new FormData(e.currentTarget), () => {
                filter("");
                period("");
                search("");
                go("History");
              });
            }}
          >
            <label>
              Amount (₹) *
              <input
                type="number"
                name="amount"
                step=".01"
                min=".01"
                required
              />
            </label>
            <UpiReceipt />
            <label>
              Litres
              <input name="litres" type="number" step=".001" min=".001" />
            </label>
            <label>
              Price per litre (₹)
              <input name="price" type="number" step=".01" min=".01" />
            </label>
            <label>
              Station
              <input name="station" />
            </label>
            <label>
              Purchase date
              <input name="date" type="date" />
            </label>
            <label>
              Description
              <input name="description" />
            </label>
            <button className="primary">Submit for approval</button>
          </form>
        </section>
      )}
      {page === "Inbox" && (
        <section>
          <h2>Notifications</h2>
          {!notes.length && "No notifications yet."}
          {[...notes]
            .sort((a, b) => b.createdAt.localeCompare(a.createdAt))
            .map((n, i) => (
              <article key={i}>
                {n.message}
                <p>{new Date(n.createdAt).toLocaleString()}</p>
              </article>
            ))}
        </section>
      )}
      {["History", "Overview", "Admin"].includes(page) && (
        <section>
          <h2>{page === "Overview" ? "Recent fill-ups" : "Expense history"}</h2>
          {page === "History" && (
            <div className="grid">
              <input
                aria-label="Search"
                placeholder="Search member, station or amount"
                value={q}
                onChange={(e) => search(e.target.value)}
              />
              <select
                aria-label="Status"
                value={status}
                onChange={(e) => filter(e.target.value)}
              >
                <option value="">All statuses</option>
                {states.map((s) => (
                  <option key={s}>{s}</option>
                ))}
              </select>
              <input
                aria-label="Month"
                type="month"
                value={month}
                onChange={(e) => period(e.target.value)}
              />
            </div>
          )}
          {(page === "History"
            ? filtered
            : page === "Overview"
              ? rows.slice(0, 5)
              : rows
          ).map(card)}
          {!(page === "History" ? filtered : rows).length &&
            "No expenses to show."}
        </section>
      )}
      {image && (
        <div className="overlay">
          <button onClick={() => show("")}>Close receipt</button>
          <img src={image} alt="Payment receipt" />
        </div>
      )}
    </>
  );
}
createRoot(document.getElementById("root")).render(<App />);
