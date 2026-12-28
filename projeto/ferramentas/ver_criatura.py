"""python ver_criatura.py saida.png nome [abre]"""
import sys; from escultura import *
n = sys.argv[2]; h = dict(passageiro_a=1.84, passageiro_b=1.7, passageiro_c=1.76, passageiro_d=1.36, afogado=2.15, motorista=1.92, sem_rosto=1.7, motorista_vivo=1.86, mae=1.7, lia=1.56, observador=4.6)[n]; c = h * .925; g = {"queixo": (-float(sys.argv[3]), 0, 0)} if len(sys.argv) > 3 else {}
ver(n, sys.argv[1], [(20, 4, (0, h / 2, 0), h * 1.08), (0, 0, (0, c - .02, 0), .42 * h / 1.8), (50, 5, (0, c - .02, 0), .42 * h / 1.8)], 560, g)
