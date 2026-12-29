const fs = require("fs");

console.log("=== Poly Execute Node.js Sample ===");
const raw = fs.readFileSync(0, "utf8").trim() || "12 45 7 89 23";
const nums = raw.split(/\s+/).map(Number).filter(n => !Number.isNaN(n));
const sum = nums.reduce((acc, val) => acc + val, 0);

console.log(JSON.stringify({
    count: nums.length,
    min: Math.min(...nums),
    max: Math.max(...nums),
    sum,
    average: Number((sum / nums.length).toFixed(2))
}, null, 2));
