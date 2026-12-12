(()=>{const s=document.createElement('style');s.textContent=`
html, body { background: #0a1020 !important; color: #eef2ff !important;
  font-family: "Segoe UI", Roboto, system-ui, sans-serif !important; }
body :is(div,section,article,header,nav,main,aside,footer,ul,li,table,tr,td):not([class*=player i]):not([class*=modal i]):not([class*=dropdown i]) {
  background-color: transparent !important; border-color: #1d2942 !important; }
h1,h2,h3,h4,p,span,li,td { color: #eef2ff !important; }
a { color: #cdd8ff !important; text-decoration: none !important; }
img { border-radius: 10px !important; }
a img { transition: transform .2s; }
a:hover img { transform: scale(1.04); }
input, select, textarea { background: #17213a !important; color: #fff !important;
  border: 1px solid #34456e !important; border-radius: 999px !important; padding: 8px 16px !important; }
button, input[type=submit] { background: #3d6bff !important; color: #fff !important;
  border: 0 !important; border-radius: 999px !important; }
video, iframe { border-radius: 14px !important; box-shadow: 0 20px 60px #0009 !important; }
/* nasconde loghi, firma e footer del sito, mai i blocchi con un campo di ricerca */
:is([class*=logo i],[id*=logo i],[class*=brand i],footer):not(:has(input)):not(body):not(html) {
  display: none !important; }
::-webkit-scrollbar { width: 8px; } ::-webkit-scrollbar-thumb { background: #34456e; border-radius: 9px; }
`;document.documentElement.appendChild(s);})();