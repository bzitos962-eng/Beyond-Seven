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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** O onibus 007. Anda so em linha reta, para o norte (yaw 180) ou para o sul (yaw 0). Frente do modelo = para onde ele aponta. */
public class Onibus extends Entity {
	private static final EntityDataAccessor<Integer> LUZ = SynchedEntityData.defineId(Onibus.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> FAROL = SynchedEntityData.defineId(Onibus.class, EntityDataSerializers.BOOLEAN), PORTA = SynchedEntityData.defineId(Onibus.class, EntityDataSerializers.BOOLEAN), MORTO = SynchedEntityData.defineId(Onibus.class, EntityDataSerializers.BOOLEAN), NOME = SynchedEntityData.defineId(Onibus.class, EntityDataSerializers.BOOLEAN);
	/** onde quem joga esta no banco do fundo: -1 perto da janela esquerda, 0 no meio, 1 perto da direita */
	private static final EntityDataAccessor<Integer> ASSENTO = SynchedEntityData.defineId(Onibus.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Float> VEL = SynchedEntityData.defineId(Onibus.class, EntityDataSerializers.FLOAT);
	/** luz de dentro: apagada, acesa, piscando, quente (o final verdadeiro) */
	public static final int APAGADA = 0, ACESA = 1, PISCA = 2, QUENTE = 3;
	/** os lugares: x, z (0 = motorista; 1 = quem joga, no meio do banco do fundo; 2 = o lugar vazio ao lado; de 3 em diante os passageiros, todos na beira do corredor, as criancas na frente) */
	public static final double[][] LUGARES = { { -0.85, -3.62 }, { 0, 4.39 }, { 0.6, 4.39 }, { -0.66, -0.16 }, { 0.66, 0.99 }, { -0.66, 2.14 }, { -0.66, -1.31 }, { 0.66, 2.14 }, { -0.66, 0.99 }, { 0.66, -0.16 } };
	private float lado;
	/** so na tela: rodas e porta */
	public float roda, rodaAntes, abre, abreAntes;
	private float querVel;
	private int passos;
	private double ix, iy, iz;

	public Onibus(EntityType<?> t, Level m) {
		super(t, m);
		noPhysics = true;
	}

	public static Onibus novo(Level m, double x, double z, float yaw, int luz, boolean farol, boolean morto) {
		Onibus o = new Onibus(Coisas.ONIBUS, m);
		o.moveTo(x, Cidade.G, z, yaw, 0);
		o.entityData.set(LUZ, luz);
		o.entityData.set(FAROL, farol);
		o.entityData.set(MORTO, morto);
		m.addFreshEntity(o);
		return o;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder b) {
		b.define(LUZ, 1).define(FAROL, true).define(PORTA, false).define(MORTO, false).define(VEL, 0F).define(NOME, false).define(ASSENTO, 0);
	}

	public int luz() {
		return entityData.get(LUZ);
	}

	public void luz(int l) {
		entityData.set(LUZ, l);
	}

	public boolean farol() {
		return entityData.get(FAROL);
	}

	public void farol(boolean f) {
		entityData.set(FAROL, f);
	}

	public boolean porta() {
		return entityData.get(PORTA);
	}

	public void porta(boolean p) {
		entityData.set(PORTA, p);
	}

	public boolean morto() {
		return entityData.get(MORTO);
	}

	/** ja esta escrito nele de onde ele e? */
	public boolean nome() {
		return entityData.get(NOME);
	}

	public Onibus nome(boolean n) {
		entityData.set(NOME, n);
		return this;
	}

	public int assento() {
		return entityData.get(ASSENTO);
	}

	public void assento(int a) {
		entityData.set(ASSENTO, Mth.clamp(a, -1, 1));
	}

	/** muda de lugar na hora (no escuro) */
	void sentarJa(int a) {
		assento(a);
		lado = assento();
	}

	public float vel() {
		return entityData.get(VEL);
	}

	/** a velocidade muda aos poucos, como um onibus de verdade */
	public void vel(float v) {
		querVel = v;
	}

	public void velJa(float v) {
		querVel = v;
		entityData.set(VEL, v);
	}

	@Override
	public void tick() {
		super.tick();
		lado = Mth.approach(lado, assento(), 0.09F);
		if (level().isClientSide) {
			rodaAntes = roda;
			roda += vel() / 0.5F;
			abreAntes = abre;
			abre = Mth.approach(abre, porta() ? 1 : 0, 0.06F);
			if (passos > 0) {
				setPos(getX() + (ix - getX()) / passos, getY() + (iy - getY()) / passos, getZ() + (iz - getZ()) / passos);
				passos--;
			}
			return;
		}
		float v = Mth.approach(vel(), querVel, 0.0075F);
		if (v != vel())
			entityData.set(VEL, v);
		if (v > 0)
			setPos(getX(), getY(), getZ() + (getYRot() == 0 ? v : -v));
	}

	@Override
	public void lerpTo(double x, double y, double z, float a, float b, int n) {
		if (distanceToSqr(x, y, z) > 100) {                                                 // o salto na escuridao
			passos = 0;
			moveTo(x, y, z, a, 0);
			return;
		}
		ix = x;
		iy = y;
		iz = z;
		passos = 3;
		setYRot(a);
	}

	@Override
	protected AABB makeBoundingBox() {
		return new AABB(getX() - 1.6, getY() + 0.3, getZ() - 5, getX() + 1.6, getY() + 3.4, getZ() + 5);
	}

	/** o ponto do mundo que fica em x (direita) e z (tras) do modelo */
	public Vec3 ponto(double x, double y, double z) {
		double s = getYRot() == 0 ? -1 : 1;
		return new Vec3(getX() + s * x, getY() + y, getZ() + s * z);
	}

	@Override
	protected void positionRider(Entity e, MoveFunction f) {
		double[] l = LUGARES[e instanceof Vulto v ? Math.min(v.lugar(), LUGARES.length - 1) : 1];
		Vec3 p = ponto(e instanceof Player ? lado * 1.2 : l[0], e instanceof Player ? 0.42 : 0.40, l[1]);
		f.accept(e, p.x, p.y, p.z);
		if (e instanceof Vulto v) {
			v.setYRot(getYRot());
			v.yRotO = getYRot();
		}
	}

	void arrumar(Entity e) {
		positionRider(e);
	}

	/** pula para outro trecho da estrada levando todo mundo junto */
	void pular(double x, double z) {
		setPos(x, getY(), z);
		getPassengers().forEach(this::arrumar);
	}

	@Override
	protected boolean canAddPassenger(Entity e) {
		return getPassengers().size() < 14;
	}

	@Override
	public InteractionResult interact(Player j, InteractionHand h) {
		if (h == InteractionHand.MAIN_HAND && j instanceof ServerPlayer s)
			Historia.tocar(s, "onibus");
		return InteractionResult.sidedSuccess(level().isClientSide);
	}

	@Override
	public boolean canBeCollidedWith() {
		return vel() == 0;
	}

	@Override
	public boolean isPickable() {
		return true;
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
}
