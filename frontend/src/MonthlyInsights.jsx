import React, { useState, useEffect, useRef } from "react";

const inr = p => "₹" + (p/100).toLocaleString("en-IN",{minimumFractionDigits:2,maximumFractionDigits:2});
const label = m => new Date(m+"-01T12:00:00Z").toLocaleDateString("en-IN",{month:"long",year:"numeric",timeZone:"UTC"});
function previous(m) {
  const date = new Date(m+"-01T12:00:00Z");
  date.setUTCMonth(date.getUTCMonth()-1);
  return date.toISOString().slice(0,7);
}

export default function MonthlyInsights({api, rows, people, next, bike}) {
  const today = new Date(Date.now()+19800000).toISOString().slice(0,10);
  const current = today.slice(0,7);
  const [month,select] = useState(current);
  const [answer,setAnswer] = useState("");
  const [error,setError] = useState("");
  const [loading,setLoading] = useState(false);
  const [saving,setSaving] = useState(false);
  const pending = useRef(null);
  const approved = rows.filter(r=>r.status==="APPROVED" && !("archivedAt" in r));
  const signature = JSON.stringify(approved.map(r=>[r.expenseId,r.date,r.paise,r.litres]));
  useEffect(()=>{
    setAnswer(""); setError(""); setLoading(false);
    return ()=>pending.current?.abort();
  },[month,signature]);
  const entries = m=>approved.filter(r=>r.date.startsWith(m+"-"));
  const sum = list=>list.reduce((s,r)=>s+r.paise,0);
  const list=entries(month), total=sum(list), last=previous(month), prior=sum(entries(last));
  const recorded=list.filter(r=>r.litres>0);
  const litres=recorded.reduce((s,r)=>s+Math.round(r.litres*1000),0)/1000;
  const members=people.map(p=>[p.name,sum(list.filter(r=>r.submittedBy===p.userId)),p.status])
    .filter(([,p,status])=>p || status==="ACTIVE").sort((a,b)=>b[1]-a[1]);
  const diff=total-prior;
  const comparison=prior ? (diff===0?"Unchanged":(diff>0?"Up ":"Down ")+
    (Math.abs(diff)*100/prior).toFixed(1)+"% ("+inr(Math.abs(diff))+")") : "No prior spending to compare";
  const turn=bike.rule!=="LOWEST"?"Refill rule is off":
    approved.length && next ? next.name : "No current recommendation";
  const metrics=[
    ["Approved spending",inr(total)],["Refills",String(list.length)],
    ["Average per refill",list.length?inr(Math.round(total/list.length)):"—"],
    ["Recorded fuel",recorded.length?litres+" L ("+recorded.length+"/"+list.length+" refills)":"No litres recorded"],
    [label(last),inr(prior)],["Change",comparison]
  ];
  const contributions=members.map(([name,p])=>{
    const rank=!total || members.length<2?"":members[0][1]===members.at(-1)[1]?" · Equal":
      p===members[0][1]?" · Highest":p===members.at(-1)[1]?" · Lowest":"";
    return [name+rank,inr(p)];
  });
  const scope="Approved, unarchived entries only. "+(month===current?"Month to date vs the full previous month.":"");
  async function generate(){
    const ctl=new AbortController();
    pending.current=ctl; setLoading(true); setError("");
    try{
      const result=await api("/ai/insights","POST",{month},ctl.signal);
      if (!result?.answer) throw Error();
      if(!ctl.signal.aborted)setAnswer(result.answer);
    }catch{
      if(!ctl.signal.aborted)setError("AI insights unavailable. You can still download the totals.");
    }finally{if(!ctl.signal.aborted)setLoading(false);}
  }
  async function download(){
    setSaving(true);
    try {
      const {saveReport}=await import("./saveReport");
      await saveReport({month,title:label(month),scope,today,metrics,contributions,turn,answer});
    }catch{setError("PDF download failed. Please retry.");}
    finally{setSaving(false);}
  }
  return <section>
    <div className="line">
      <h2>Monthly insights</h2>
      <label>Report month
        <select value={month} onChange={e=>select(e.target.value)}>
          {[...new Set([current,last,month,...Array.from({length:12},(_,i)=>new Date(Date.UTC(+current.slice(0,4),+current.slice(5)-1-i,1)).toISOString().slice(0,7)),...approved.map(r=>r.date.slice(0,7))])].sort().reverse().map(m=><option key={m} value={m}>{label(m)}</option>)}
        </select>
      </label>
    </div>
    <p>{scope}</p>
    {!list.length && <p>No approved refills for {label(month)}.</p>}
    <div className="grid">
      <div>{metrics.map(([k,v])=><p className="line" key={k}>{k}<b>{v}</b></p>)}</div>
      <div><strong>Member contributions</strong>
        {contributions.map(([k,v],i)=><p key={i} className="line">{k}<b>{v}</b></p>)}
        <p>Next refill today · {turn}</p>
      </div>
    </div>
    <div aria-live="polite">
      {answer && <div style={{background:"#edf6e6",padding:16,borderRadius:14,whiteSpace:"pre-wrap"}}><strong>AI insights</strong>{"\n"}{answer}</div>}
      {error && <p>{error}</p>}
    </div>
    <button className="primary" disabled={loading || !list.length} onClick={generate}>
      {loading?"Generating…":answer?"Regenerate AI insights":"Generate AI insights"}</button>
    <button disabled={saving || loading} onClick={download}>{saving?"Preparing…":"Download PDF"}</button>
    <p>Generate insights to include Gemini’s suggestions in the PDF. Only monthly statistics go to Gemini.</p>
  </section>;
}
