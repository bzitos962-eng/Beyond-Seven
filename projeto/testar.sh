#!/bin/bash
# joga as partes pedidas ao mesmo tempo (3 ou 4 por vez): ./testar.sh 1 2 3   (roteiros em roteiros/N.txt)
cd "$(dirname "$0")"
# .gradle_teste: sem isso o Gradle apaga a pasta build do jogo que a pessoa esta jogando (27/12: o jogo caiu no menu)
gr() { timeout ${T:-150} powershell -NoProfile -ExecutionPolicy Bypass -Command ".\\gradle.ps1 $1,-Ppasta=build_teste,--project-cache-dir,.gradle_teste" > "$2" 2>&1 < /dev/null; }
[ -n "$PRONTO" ] || gr classes,fotosClasses saida.log; grep -E 'error:|FAILED' saida.log && { grep -A6 "went wrong" saida.log; exit 1; }
parte() {
  mkdir -p run_fotos/$1; rm -rf run_fotos/$1/fotos; cp roteiros/$1.txt run_fotos/$1/roteiro.txt; [ -f run_fotos/$1/options.txt ] || cp roteiros/options.txt run_fotos/$1/; gr runFotos,-Pparte=$1 run_fotos/$1.log
}
for n in "$@"; do parte $n & sleep 3; done; wait
[ -n "$MUDO" ] || for n in "$@"; do echo "== parte $n: $(ls run_fotos/$n/fotos 2>/dev/null | wc -l) fotos"; grep -hE 'FALHOU|Exception|CHEGOU|PRESO|PERTO|Caused|FAILED|went wrong|EU \(' run_fotos/$n.log | cut -c1-200 | tail -${L:-12}; done
