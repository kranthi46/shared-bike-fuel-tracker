import React, {useRef, useState, useEffect} from "react";
import {parseUpi} from "./upi.mjs";

// White text on a coloured payment banner can vanish in full-page OCR.
async function readHeader(worker, file) {
  const image = await createImageBitmap(file);
  const canvas = document.createElement("canvas");
  try {
    const height = Math.min(image.height, Math.ceil(image.height * 0.25), image.width * 0.55);
    canvas.width = Math.min(1620, image.width * 2);
    canvas.height = Math.ceil(height * canvas.width / image.width);
    const ctx = canvas.getContext("2d");
    ctx.drawImage(image, 0, 0, image.width, height, 0, 0, canvas.width, canvas.height);
    const pixels = ctx.getImageData(0, 0, canvas.width, canvas.height);
    const bytes = pixels.data;
    for (let i = 0; i < bytes.length; i += 4) {
      const bright = bytes[i]*0.299 + bytes[i+1]*0.587 + bytes[i+2]*0.114;
      bytes[i] = bytes[i+1] = bytes[i+2] = bright > 166 ? 0 : 255;
    }
    ctx.putImageData(pixels, 0, 0);
  } finally {
    image.close();
  }
  await worker.setParameters({tessedit_pageseg_mode:"6"});
  return (await worker.recognize(canvas)).data.text;
}

// PhonePe dark theme repeats the payment at the right of two rows.
// Isolate digits after the rupee glyph so OCR cannot turn ₹ into a leading 3.
async function phonePeAmount(worker,file) {
  const image = await createImageBitmap(file);
  const canvas = document.createElement("canvas");
  const w = canvas.width = Math.min(image.width,1080);
  const h = canvas.height = Math.round(image.height*w/image.width);
  const ctx = canvas.getContext("2d");
  try { ctx.drawImage(image,0,0,w,h); } finally { image.close(); }
  const pixels = ctx.getImageData(0,0,w,h).data;
  const ink = (x,y) => pixels[(y*w+x)*4+1]>160 && pixels[(y*w+x)*4]>160;
  function spans(start,end,test) {
    const out=[];
    for(let i=start;i<end;) {
      if(!test(i)){i++;continue;}
      const a=i++;
      while(i<end && test(i)) i++;
      out.push([a,i]);
    }
    return out;
  }
  const left=Math.floor(.74*w), right=Math.floor(.96*w);
  const rows=spans(Math.floor(h*.12),Math.floor(h*.72),y=>{
    for(let x=left;x<right;x++) if(ink(x,y)) return true;
  });
  const candidates=[];
  for(const [top,bottom] of rows) {
    if(bottom-top<w*.021 || bottom-top>w*.05) continue;
    const cols=spans(left,right,x=>{
      for(let y=top;y<bottom;y++) if(ink(x,y)) return true;
    });
    if(cols.length<3 || cols.at(-1)[1]<w*.92 || cols[0][0]<=left) continue;
    const [a,b]=cols[0];
    if(b-a<w*.012 || b-a>w*.028) continue;
    let bars=0;
    for(let y=top;y<top+(bottom-top)*.48;y++){
      let count=0;
      for(let x=a;x<b;x++) if(ink(x,y)) count++;
      if(count>=(b-a)*.78) bars++;
    }
    if(bars<2) continue;
    const strip=document.createElement("canvas");
    const x=cols[1][0], width=cols.at(-1)[1]-x;
    strip.width=width*3+40;
    strip.height=(bottom-top)*3+40;
    const c=strip.getContext("2d");
    c.fillStyle="white";
    c.fillRect(0,0,strip.width,strip.height);
    c.filter="invert(1) grayscale(1) contrast(1.5)";
    c.drawImage(canvas,x,top,width,bottom-top,20,20,width*3,(bottom-top)*3);
    candidates.push({top,strip});
  }
  if(candidates.length!==2 || candidates[0].top>h*.35 || candidates[1].top<h*.38) return;
  await worker.setParameters({tessedit_pageseg_mode:"7",tessedit_char_whitelist:"0123456789,."});
  const amounts=[];
  for(const {strip} of candidates){
    const value=(await worker.recognize(strip)).data.text.trim();
    if(!/^(?:\d+|\d{1,3}(?:,\d{2})*,\d{3})(?:\.\d{1,2})?$/.test(value)) return;
    amounts.push(parseUpi("INR "+value).amount);
  }
  if(amounts[0] && amounts[0]===amounts[1]) return amounts[0];
}

export default function UpiReceipt() {
  const input = useRef(null), job = useRef(null), applied = useRef({});
  const [result,set] = useState(null);
  function cancel() {
    const old = job.current;
    job.current = null;
    clearTimeout(old?.timer);
    old?.worker?.terminate();
  }
  useEffect(()=>cancel,[]);
  function apply(key) {
    const field = input.current.form.elements.namedItem(key);
    field.value = result[key];
    applied.current[key] = field.value;
    field.focus();
  }
  async function scan() {
    cancel();
    const el = input.current;
    for (const [key,value] of Object.entries(applied.current)) {
      const field = el.form.elements.namedItem(key);
      if (field.value === value) field.value = "";
    }
    applied.current = {};
    const file = el.files[0];
    if (!file) return set(null);
    if (!["image/jpeg","image/png"].includes(file.type) || file.size>5242880) {
      el.value="";
      return set({warning:"Choose a JPEG or PNG up to 5 MB."});
    }
    const current = {};
    job.current = current;
    set({busy:true});
    const fallback = {warning:"Scan unavailable. Enter the details manually."};
    current.timer = setTimeout(()=>{if(job.current===current){cancel();set(fallback);}},60000);
    try {
      const {createWorker} = await import("tesseract.js");
      if (current !== job.current) return;
      const root = location.origin + import.meta.env.BASE_URL + "upi-ocr";
      const worker = await createWorker("eng",1,{
        workerPath:root+"/worker.min.js",workerBlobURL:false,
        corePath:root,langPath:root,errorHandler:()=>{}
      });
      if (current !== job.current) return worker.terminate();
      current.worker = worker;
      await worker.setParameters({tessedit_pageseg_mode:"11"});
      const {data} = await worker.recognize(file);
      const result = parseUpi(data.text);
      if (current !== job.current) return;
      if (!result.warning && !result.date) {
        try {
          const header = await readHeader(worker, file);
          const combined = parseUpi(data.text + "\n" + header);
          if (combined.warning) result.warning = combined.warning;
          else result.date = combined.date;
        } catch {
          // Keep first-pass results when the browser cannot rescan the header.
        }
      }
      if (current === job.current && !result.warning && /phonepe|debited from/i.test(data.text)) {
        try {
          const amount = await phonePeAmount(worker,file);
          if (amount) {
            result.amount = amount;
            result.uncertain = false;
          }
        } catch { /* Keep the original scan if the layout is unsupported. */ }
      }
      if (current === job.current) set(result);
    } catch {
      if (current === job.current) set(fallback);
    } finally {
      if (current === job.current) cancel();
    }
  }
  return <div>
    <label>UPI screenshot * · JPEG or PNG, up to 5 MB
      <input ref={input} type="file" accept="image/jpeg,image/png" name="receipt" required onChange={scan}/>
    </label>
    <div role="status" style={{background:"#eff6f1",padding:14,borderRadius:12,marginTop:8,fontSize:14}}>
      {!result ? "Scanned on your device. The screenshot is uploaded when you submit." :
       result.busy ? <>Reading screenshot… <button type="button" onClick={()=>{cancel();set({warning:"Scan stopped. Enter details manually."});}}>Skip scan</button></> :
       result.warning || <>
        <strong>Check against your screenshot</strong>
        {result.uncertain && <div>Currency unclear. Only apply if the payment is in rupees.</div>}
        <div>{result.amount ? <button type="button" onClick={()=>apply("amount")}>Use ₹{result.amount}</button> : "Enter amount manually."}</div>
        <div>{result.date ? <button type="button" onClick={()=>apply("date")}>Use {result.date}</button> : "Enter purchase date manually."}</div>
        <small>Applying a value replaces that field. You can edit it before submitting.</small>
      </>}
    </div>
  </div>;
}
