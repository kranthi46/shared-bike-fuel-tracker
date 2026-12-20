import { jsPDF } from "jspdf";

// Render using browser fonts for rupees and member names in local scripts.
export function saveReport({month,title,scope,today,metrics,contributions,turn,answer}){
  const pdf=new jsPDF({unit:"pt",format:"a4"});
  const page=document.createElement("canvas");
  page.width=1240; page.height=1754;
  const c=page.getContext("2d");
  const green="#103d39";
  let y,number=0;
  function text(value,x,top,size=27,weight=400,color=green){
    c.fillStyle=color;c.font=weight+" "+size+"px sans-serif";
    c.fillText(value,x,top);
  }
  function start(){
    number++;
    c.fillStyle="white"; c.fillRect(0,0,1240,1754);
    c.fillStyle=green;c.fillRect(0,0,1240,225);
    text("SHARED BIKE FUEL TRACKER",72,76,24,700,"#cbfa63");
    text(title,72,164,60,700,"white");
    text("Generated "+today+"   ·   Page "+number,72,1700,22,400,"#516b67");
    y=285;
  }
  function finish(){
    pdf.addImage(page.toDataURL("image/jpeg",0.95),"JPEG",0,0,595.28,841.89);
  }
  function space(height){
    if(y+height>1645){finish();pdf.addPage();start();}
  }
  function paragraph(value,width=1080){
    c.font="400 27px sans-serif";
    const lines=[];
    for(const para of value.split("\n")){
      let line="";
      for(const word of para.split(/\s+/)){
        if(c.measureText(line+" "+word).width>width && line){lines.push(line);line="";}
        if(line)line+=" ";
        for(const ch of word){
          if(c.measureText(line+ch).width>width){lines.push(line);line="";}
          line+=ch;
        }
      }
      lines.push(line);
    }
    return lines;
  }
  function heading(name){
    space(125);c.fillStyle="#eaf4eb";c.fillRect(65,y-30,1110,62);
    text(name,85,y+11,30,700);y+=82;
  }
  function row([key,value]){
    const lines=paragraph(key,520);
    space(lines.length*38+20);
    c.textAlign="right";text(value,1160,y,26,700);c.textAlign="left";
    for(const line of lines){text(line,80,y);y+=38;}
    y+=18;
  }
  start();
  for(const line of paragraph(scope)){text(line,80,y,25);y+=38;}
  y+=28;heading("Spending and fuel");metrics.forEach(row);
  heading("Member contributions");contributions.forEach(row);
  for(const line of paragraph("Current next refill · "+turn)){space(44);text(line,80,y);y+=44;}
  if(answer){
    y+=28; heading("AI insights");
    for(const line of paragraph(answer)){space(40);text(line,80,y);y+=40;}
  }
  finish();pdf.save("Fuel-"+month+".pdf");
}
