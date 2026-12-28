package setealem;

import java.util.Locale;

import net.minecraft.world.phys.Vec3;

/** As etapas da historia, na ordem, com o lugar de onde se recomeca e para onde se olha. O numero e o capitulo (0 = prologo). */
enum Etapa {
	BRIGA(0, 606.5, 46.5, 90), RUA(0, 606.5, 46.5, 180), ESPERAR(0, 606.5, 9.5, 90), EMBARCAR(0, 606.5, 9.5, 90), VIAGEM(0, 606.5, 9.5, 180), DESCER(0, 6.5, 149.5, 90),
	HORARIO(1, 6.5, 149.5, 0), PILHAS(1, 6.5, 146.5, 180), TELEFONE(1, 6, 142.5, 90), ALICATE(1, -4, 146.5, 180), PORTAO(1, -7, 138.5, -90),
	VILA(2, 0.5, 128.5, 180), CASAS(2, -10.5, 84.5, 90), PAREDE(2, -56.5, 82.5, 180), PIER(2, -60, 84.5, 90), CORRER(2, -103.5, 84.5, -90),
	POSTO(3, -30, 84.5, -90), GALAO(3, 24.5, 104.5, -90), BOMBA(3, 24.5, 104.5, 90), GERADOR(3, 15.5, 106.5, -90), RADIO(3, 26.5, 114, 180), VIDRO(3, 28.5, 104.5, 180),
	CIDADE(4, 0.5, 60.5, 180), HOSPITAL(4, 0.5, 12.5, -90), FICHAS(4, 74.5, 0.5, -90), ARQUIVO(4, 78.5, 0.5, -90), ESTACAO(4, 102.5, 0.5, 90),
	MAPA(5, 0.5, -55.5, 180), FLORESTA(5, 0.5, -74.5, 180), FUGIR(5, -4, -152, -120),
	TUNEL(6, 0.5, -262.5, 180), GARAGEM(6, 0.5, -300.5, 180), PORTA(6, 0.5, -322.5, 180), CASA(6, 0.5, -333.5, 180), ATENDER(6, 3.5, -341.5, 0), SAIR(6, 0.5, -337.5, 0),
	ONIBUS(7, 6.5, 147.5, 0), ANDAR(7, 600.5, -170, 0), FIM(7, 606.5, 46.5, 0);

	final int capitulo;
	final Vec3 onde;
	final float olha;

	Etapa(int capitulo, double x, double z, float olha) {
		this.capitulo = capitulo;
		this.onde = new Vec3(x, Cidade.G, z);
		this.olha = olha;
	}

	String nome() {
		return name().toLowerCase(Locale.ROOT);
	}

	boolean desde(Etapa e) {
		return ordinal() >= e.ordinal();
	}

	boolean depoisDe(Etapa e) {
		return ordinal() > e.ordinal();
	}
}
