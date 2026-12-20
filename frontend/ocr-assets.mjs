import { mkdirSync, copyFileSync } from "node:fs";
mkdirSync("public/upi-ocr",{recursive:true});
for (const source of [
  "tesseract.js/dist/worker.min.js",
  "tesseract.js/dist/worker.min.js.LICENSE.txt",
  "tesseract.js-core/tesseract-core-lstm.wasm.js",
  "tesseract.js-core/tesseract-core-simd-lstm.wasm.js",
  "tesseract.js-core/LICENSE",
  "@tesseract.js-data/eng/4.0.0_best_int/eng.traineddata.gz",
]) copyFileSync("node_modules/"+source, "public/upi-ocr/"+source.split("/").pop());
