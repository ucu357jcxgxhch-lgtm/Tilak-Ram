const fs = require("node:fs");
const path = require("node:path");
const out = path.join(__dirname, "dist");
fs.mkdirSync(out, { recursive: true });
fs.copyFileSync(path.join(__dirname, "index.html"), path.join(out, "index.html"));
console.log("Build complete: dist/index.html");
