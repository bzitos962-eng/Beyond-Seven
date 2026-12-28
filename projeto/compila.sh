#!/bin/bash
cd "$(dirname "$0")"; timeout 115 powershell -NoProfile -ExecutionPolicy Bypass -Command ".\\gradle.ps1 classes,fotosClasses,-Ppasta=build_teste,--project-cache-dir,.gradle_teste" > saida.log 2>&1 </dev/null; grep -A2 -E "error:|BUILD|what went" saida.log | head -40
