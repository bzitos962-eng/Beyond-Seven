package setealem;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.saveddata.SavedData;

/** O que fica salvo da historia. */
class Dados extends SavedData {
	int versao, feitos, fotos, pegas, mensagens, finais;
	float pilha = 100;
	boolean lanterna;
	Etapa etapa = Etapa.BRIGA;
	/** documentos lidos, na ordem */
	final List<String> docs = new ArrayList<>();

	static Dados ler(CompoundTag t, HolderLookup.Provider p) {
		Dados d = new Dados();
		d.versao = t.getInt("versao");
		d.feitos = t.getInt("feitos");
		d.fotos = t.getInt("fotos");
		d.pegas = t.getInt("pegas");
		d.mensagens = t.getInt("mensagens");
		d.finais = t.getInt("finais");
		d.pilha = t.getFloat("pilha");
		d.lanterna = t.getBoolean("lanterna");
		for (String s : t.getString("docs").split(","))
			if (!s.isEmpty())
				d.docs.add(s);
		for (Etapa e : Etapa.values())
			if (e.nome().equals(t.getString("etapa")))
				d.etapa = e;
		return d;
	}

	@Override
	public CompoundTag save(CompoundTag t, HolderLookup.Provider p) {
		t.putInt("versao", versao);
		t.putInt("feitos", feitos);
		t.putInt("fotos", fotos);
		t.putInt("pegas", pegas);
		t.putInt("mensagens", mensagens);
		t.putInt("finais", finais);
		t.putFloat("pilha", pilha);
		t.putBoolean("lanterna", lanterna);
		t.putString("docs", String.join(",", docs));
		t.putString("etapa", etapa.nome());
		return t;
	}

	boolean fez(int i) {
		return (feitos >> i & 1) != 0;
	}

	/** para a tela: o celular e a lanterna */
	String texto() {
		return "dados:" + (int) pilha + ";" + fotos + ";" + mensagens + ";" + (lanterna ? 1 : 0) + ";" + finais + ";" + String.join(",", docs);
	}
}
