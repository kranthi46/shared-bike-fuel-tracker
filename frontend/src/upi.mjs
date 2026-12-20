export function parseUpi(text) {
  const lines = text.replace(/[\t ]+/g," ").split(/\r?\n/).map(s=>s.trim());
  if (/\b(failed|pending|declined|refunded|reversed|processing|cancelled|unsuccessful)\b/i.test(text))
    return {warning:"Check the payment status. This screenshot may show an incomplete or reversed payment."};
  const amounts = new Set(), dates = new Set();
  const months = "jan feb mar apr may jun jul aug sep oct nov dec".split(" ");
  for (const line of lines) {
    if (!/balance|cashback|reward|fee|discount|saved|limit|refund/i.test(line)) {
      const m = line.match(/^(?:(?:total )?(?:amount(?: paid)?|paid|sent|payment successful)\s*[:=-]?\s*)?(?:₹|rs\.?|inr|[?$T¥])?\s*(\d[\d,]*(?:\.\d{1,2})?)\s*(?:INR|\/-)?$/i);
      if (m && !/^\d{4}$/.test(line)) {
        const n = Number(m[1].replaceAll(",",""));
        if (n>0 && n<1000000 && !/^[0-9]{7,}/.test(m[1])) amounts.add(n.toFixed(2));
      }
    }
    const d = line.match(/\b(\d{1,2})[ ./,-]+([a-z]{3,9}|\d{1,2})[ ./,-]+(20\d\d)\b/i);
    if (d) {
      const month = Number(d[2]) || months.indexOf(d[2].slice(0,3).toLowerCase())+1;
      const iso = [d[3],String(month).padStart(2,"0"),d[1].padStart(2,"0")].join("-");
      const date = new Date(iso);
      if (!isNaN(date) && date.toISOString().startsWith(iso)) dates.add(iso);
    }
  }
  const amount = amounts.size===1 ? [...amounts][0] : "";
  const date = dates.size===1 ? [...dates][0] : "";
  return {amount,date,...(amount && /[?$T¥]\s*\d/.test(text) ? {uncertain:true} : {})};
}
