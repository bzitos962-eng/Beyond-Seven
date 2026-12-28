package setealem;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Quem mora em Sete Alem: o Observador, os passageiros, o Afogado, o Motorista... e gente de verdade nos finais. Quem manda neles e Historia. */
public class Vulto extends Entity {
	public static final int PARADO = 0, SENTADO = 1, DIRIGE = 2, ANDA = 3, CORRE = 4, RASTEJA = 5, ABERTO = 6, ENCARA = 7, ACENA = 8, CABISBAIXO = 9, ABRACA = 10;
	private static final EntityDataAccessor<String> QUEM = SynchedEntityData.defineId(Vulto.class, EntityDataSerializers.STRING);
	private static final EntityDataAccessor<Integer> POSE = SynchedEntityData.defineId(Vulto.class, EntityDataSerializers.INT), LUGAR = SynchedEntityData.defineId(Vulto.class, EntityDataSerializers.INT), SUMINDO = SynchedEntityData.defineId(Vulto.class, EntityDataSerializers.INT);
	/** olha = vira a cabeca para quem joga */
	private static final EntityDataAccessor<Boolean> OLHA = SynchedEntityData.defineId(Vulto.class, EntityDataSerializers.BOOLEAN);
	/** na tela: quanto esta em cada pose, o passo e a cabeca */
	public final float[] jeito = new float[11], jeitoAntes = new float[11];
	public float passo, passoAntes, cabecaY, cabecaYAntes, cabecaX, cabecaXAntes, some, someAntes;
	private boolean nasceu;
	private int passos;
	private double ix, iy, iz;
	private float iyaw;
	/** no servidor: o que este vulto faz sozinho a cada tique */
	Runnable vida;
	int idade, visto;

	public Vulto(EntityType<?> t, Level m) {
		super(t, m);
		noPhysics = true;
	}

	static Vulto novo(Level m, String quem, int pose, Vec3 p, float yaw) {
		Vulto v = new Vulto(Coisas.VULTO, m);
		v.entityData.set(QUEM, quem);
		v.entityData.set(POSE, pose);
		v.moveTo(p.x, p.y, p.z, yaw, 0);
		m.addFreshEntity(v);
		return v;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder b) {
		b.define(QUEM, "observador").define(POSE, 0).define(LUGAR, 3).define(SUMINDO, 0).define(OLHA, false);
	}

	public String quem() {
		return entityData.get(QUEM);
	}

	public int pose() {
		return entityData.get(POSE);
	}

	public Vulto pose(int p) {
		entityData.set(POSE, p);
		return this;
	}

	public int lugar() {
		return entityData.get(LUGAR);
	}

	Vulto lugar(Onibus o, int l) {
		entityData.set(LUGAR, l);
		startRiding(o, true);
		o.arrumar(this);                                                                    // ja vai para o banco: onde ele nasceu pode nem estar carregado
		return this;
	}

	public boolean olha() {
		return entityData.get(OLHA);
	}

	Vulto olha(boolean o) {
		entityData.set(OLHA, o);
		return this;
	}

	/** some aos poucos, em n tiques */
	void sumir(int n) {
		if (entityData.get(SUMINDO) == 0)
			entityData.set(SUMINDO, Math.max(1, n));
	}

	boolean sumindo() {
		return entityData.get(SUMINDO) > 0;
	}

	public float altura() {
		return quem().equals("observador") ? 4.6F : quem().equals("afogado") ? 2.1F : 1.8F;
	}

	void virar(Vec3 para) {
		setYRot((float) Math.toDegrees(Math.atan2(para.z - getZ(), para.x - getX())) - 90);
	}

	@Override
	public void tick() {
		super.tick();
		idade++;
		if (!level().isClientSide) {
			if (sumindo() && ++visto > entityData.get(SUMINDO))
				discard();
			else if (vida != null && !sumindo())
				vida.run();
			return;
		}
		for (int i = 0; i < jeito.length; i++) {
			jeitoAntes[i] = jeito[i];
			float quer = pose() == i ? 1 : 0;
			jeito[i] = nasceu ? Mth.approach(jeito[i], quer, 0.14F) : quer;
			if (!nasceu)
				jeitoAntes[i] = quer;
		}
		someAntes = some;
		if (sumindo())
			some = Math.min(1, some + 1F / entityData.get(SUMINDO));
		double x0 = getX(), z0 = getZ();
		if (passos > 0) {
			setPos(getX() + (ix - getX()) / passos, getY() + (iy - getY()) / passos, getZ() + (iz - getZ()) / passos);
			setYRot(getYRot() + Mth.wrapDegrees(iyaw - getYRot()) / passos);
			passos--;
		}
		passoAntes = passo;
		if (!isPassenger())
			passo += (float) Math.hypot(getX() - x0, getZ() - z0);
		cabecaYAntes = cabecaY;
		cabecaXAntes = cabecaX;
		float qy = 0, qx = 0;
		Player j = level().getNearestPlayer(this, 40);
		if (olha() && j != null) {
			Vec3 o = j.getEyePosition(), e = position().add(0, altura() * 0.9, 0);
			qy = Mth.clamp(Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(o.z - e.z, o.x - e.x)) - 90 - getYRot()), pose() == ENCARA && isPassenger() ? -178 : -115, pose() == ENCARA && isPassenger() ? 178 : 115);
			qx = Mth.clamp((float) -Math.toDegrees(Math.atan2(o.y - e.y, Math.hypot(o.x - e.x, o.z - e.z))), -40, 60);
		}
		cabecaY = nasceu ? Mth.lerp(0.22F, cabecaY, qy) : qy;
		cabecaX = nasceu ? Mth.lerp(0.22F, cabecaX, qx) : qx;
		nasceu = true;
	}

	/** quando so a posicao chega, o Minecraft pergunta para onde o corpo ia virar: sem isto ele parava no meio da volta e andava de costas */
	@Override
	public float lerpTargetYRot() {
		return passos > 0 ? iyaw : getYRot();
	}

	@Override
	public void lerpTo(double x, double y, double z, float a, float b, int n) {
		if (distanceToSqr(x, y, z) > 64) {
			passos = 0;
			moveTo(x, y, z, a, 0);
			return;
		}
		ix = x;
		iy = y;
		iz = z;
		iyaw = a;
		passos = 3;
	}

	@Override
	public InteractionResult interact(Player j, InteractionHand h) {
		if (h == InteractionHand.MAIN_HAND && j instanceof ServerPlayer s)
			Historia.tocar(s, quem());
		return InteractionResult.sidedSuccess(level().isClientSide);
	}

	@Override
	public boolean isPickable() {
		return !isPassenger();
	}

	@Override
	public boolean hurt(DamageSource d, float q) {
		return false;
	}

	@Override
	protected void readAdditionalSaveData(CompoundTag t) {
	}

	@Override
	protected void addAdditionalSaveData(CompoundTag t) {
	}

	@Override
	public boolean shouldRenderAtSqrDistance(double d) {
		return d < 80 * 80;
	}
}
