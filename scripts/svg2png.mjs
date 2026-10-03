import { readdirSync, readFileSync, writeFileSync } from "node:fs";
import { Resvg } from "@resvg/resvg-js";

const dir = "docs/fase-1/assets/wireframes";
const files = readdirSync(dir).filter((f) => f.endsWith(".svg"));
let ok = 0;
for (const f of files) {
  const svg = readFileSync(`${dir}/${f}`);
  const resvg = new Resvg(svg, { fitTo: { mode: "zoom", value: 2 } });
  writeFileSync(`${dir}/${f.replace(/\.svg$/, ".png")}`, resvg.render().asPng());
  ok++;
}
console.log(`Convertidos ${ok} SVG a PNG (2x) en ${dir}`);
