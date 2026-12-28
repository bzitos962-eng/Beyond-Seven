#!/bin/bash
# todas as partes, quatro por vez
cd "$(dirname "$0")"
for g in "15 2 3 4" "5 6 7 8" "9 10 11 12" "17 1 18 13"; do PRONTO=1 MUDO=1 T=${T:-300} ./testar.sh $g; done
grep -hE 'FALHOU|Exception|FAILED' run_fotos/[0-9]*.log | cut -c1-220 | sort | uniq -c | head -40; for n in $(seq 1 13) 15 17 18; do echo "$n: $(ls run_fotos/$n/fotos | wc -l) fotos, $(grep -c CHEGOU run_fotos/$n.log) chegadas"; done
