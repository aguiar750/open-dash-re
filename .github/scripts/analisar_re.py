# Procura, no app oficial descompilado, como ele monta os pacotes de midia para o Tripper.
# So imprime trechos curtos; nada do app e salvo no repositorio.
import os, re, sys, pathlib
root = pathlib.Path(sys.argv[1]); outdir = pathlib.Path(sys.argv[2]); outdir.mkdir(exist_ok=True)
files = [p for p in root.rglob("*.java")]
hdr = re.compile(r"4b314720", re.I)
hexlit = re.compile(r'"([0-9A-Fa-f]{6,})"')
media = re.compile(r"MediaMetadata|PlaybackState|MediaController|MediaSession|METADATA_KEY|NotificationListenerService|onMetadataChanged|isMusicActive|AudioManager", re.I)
report = []
proto_files = []
for p in files:
    try: t = p.read_text(errors="ignore")
    except Exception: continue
    if hdr.search(t): proto_files.append(p)
report.append(f"== Arquivos com cabecalho K1G (4B314720): {len(proto_files)}")
for p in proto_files: report.append("  " + str(p.relative_to(root)))
# hex literais 05xx com contexto (metodo)
for p in proto_files:
    lines = p.read_text(errors="ignore").splitlines()
    report.append(f"\n== {p.relative_to(root)} : literais hex e assinaturas")
    for i, l in enumerate(lines):
        s = l.strip()
        if re.match(r"(public|private|protected|static|final).*\(.*\).*\{", s) or hexlit.search(s):
            report.append(f"{i+1}: {s[:300]}")
# quem usa APIs de midia e chama classes de protocolo
proto_names = {p.stem for p in proto_files}
report.append("\n== Arquivos que usam APIs de midia")
for p in files:
    try: t = p.read_text(errors="ignore")
    except Exception: continue
    if media.search(t):
        hits = [ (i+1, l.strip()) for i,l in enumerate(t.splitlines()) if media.search(l) or any(re.search(r"\b"+re.escape(n)+r"\b\.", l) for n in proto_names) or hexlit.search(l)]
        if any(any(re.search(r"\b"+re.escape(n)+r"\b", h[1]) for n in proto_names) for h in hits) or len(hits) < 60:
            report.append(f"\n-- {p.relative_to(root)} ({len(hits)} linhas)")
            for i,h in hits[:80]: report.append(f"{i}: {h[:300]}")
text = "\n".join(report)
(outdir/"full.txt").write_text(text)
CH = 30000
chunks = [text[i:i+CH] for i in range(0, len(text), CH)]
for n, c in enumerate(chunks[:50]):
    (outdir/f"c{n:02d}.txt").write_text(c)
print(f"{len(text)} chars, {len(chunks)} chunks")
