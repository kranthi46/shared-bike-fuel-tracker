import React, { useEffect, useRef, useState } from "react";
import "./chat.css";

const suggestions = [
  "How much did we spend this month?",
  "How much have I contributed overall?",
  "How many fuel entries are pending?",
];

export default function FuelChat({ api }) {
  const [open, show] = useState(false);
  const [draft, edit] = useState("");
  const [messages, update] = useState([]);
  const [waiting, wait] = useState(false);
  const request = useRef(null), log = useRef(null), launch = useRef(null);
  useEffect(() => () => request.current?.abort(), []);
  useEffect(() => {
    if (log.current) log.current.scrollTop = log.current.scrollHeight;
  }, [open, messages, waiting]);

  function clear() {
    request.current?.abort();
    request.current = null;
    update([]);
    edit("");
    wait(false);
  }
  function close() {
    show(false);
    launch.current.focus();
  }
  async function ask(text) {
    const question = text.trim();
    if (!question || request.current) return;
    const controller = new AbortController();
    request.current = controller;
    const timer = setTimeout(() => controller.abort(), 110000);
    edit("");
    wait(true);
    update(old => [...old, { question }]);
    try {
      const result = await api("/ai/chat", "POST", { question }, controller.signal);
      if (!result?.answer?.trim()) throw Error();
      if (request.current === controller)
        update(old => [...old, { answer: result.answer }]);
    } catch {
      if (request.current === controller)
        update(old => [...old, { retry: question }]);
    } finally {
      clearTimeout(timer);
      if (request.current === controller) {
        request.current = null;
        wait(false);
      }
    }
  }

  return <div className="fuelchat">
    <button ref={launch} className="fc-launch" aria-expanded={open}
      onClick={() => open ? close() : show(true)}>
      <svg width="21" height="21" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" aria-hidden="true">
        <path d="M5 18H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h16a2 2 0 0 1 2 2v11a2 2 0 0 1-2 2h-9l-6 4zM7 9h10M7 13h6"/>
      </svg> Fuel AI
    </button>
    {open && <div className="fc-panel" role="dialog" aria-label="Fuel AI"
      onKeyDown={e => { if (e.key === "Escape") close(); }}>
      <div className="fc-top">
        <strong>Fuel AI</strong>
        <button onClick={clear}>Clear chat</button>
        <button aria-label="Minimize chat" onClick={close}>−</button>
      </div>
      <div className="fc-log" role="log" ref={log}>
        {!messages.length && <>
          <h2>What would you like to know?</h2>
          <p>Ask about your current dashboard. Archived entries are excluded.</p>
          {suggestions.map(q => <button key={q} onClick={() => ask(q)}>{q}</button>)}
          <p>Gemini receives your question, member names and expense summaries. Leave out private details.</p>
        </>}
        {messages.map((m,i) => <div key={i} className={m.question ? "fc-you" : "fc-ai"}>
          {m.question || m.answer || <>Couldn’t get a reply. Check your connection and sign-in.
            <button disabled={waiting} onClick={() => ask(m.retry)}>Retry</button></>}
        </div>)}
        {waiting && <div className="fc-thinking">Checking your fuel data…</div>}
      </div>
      <form onSubmit={e => { e.preventDefault(); ask(draft); }}>
        <input autoFocus aria-label="Fuel question" placeholder="Ask about fuel…" maxLength={500}
          value={draft} onChange={e => edit(e.target.value)} />
        <button className="primary" disabled={waiting || !draft.trim()}>Send</button>
      </form>
    </div>}
  </div>;
}
