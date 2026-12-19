// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;

abstract class LateZombie extends Zombie {
 private static final EntityDataAccessor<Integer> ACTION=SynchedEntityData.defineId(LateZombie.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Integer> AGE=SynchedEntityData.defineId(LateZombie.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Boolean> BOSS=SynchedEntityData.defineId(LateZombie.class,EntityDataSerializers.BOOLEAN);
 private final ServerBossEvent bar=new ServerBossEvent(Component.translatable("entity.plantz.gargantuar"),BossEvent.BossBarColor.PURPLE,BossEvent.BossBarOverlay.PROGRESS);
 LateZombie(EntityType<? extends LateZombie> type,Level level){super(type,level);}
 @Override protected void defineSynchedData(){super.defineSynchedData();entityData.define(ACTION,0);entityData.define(AGE,0);entityData.define(BOSS,false);}
 int action(){return entityData.get(ACTION);}
 int age(){return entityData.get(AGE);}
 void action(int id,int age){entityData.set(ACTION,id);entityData.set(AGE,age);}
 void age(int ticks){entityData.set(AGE,ticks);}
 boolean boss(){return entityData.get(BOSS);}
 void markBoss(){entityData.set(BOSS,true);setPersistenceRequired();bar.setName(getTypeName());}
 @Override protected boolean convertsInWater(){return false;}
 @Override public boolean canPickUpLoot(){return false;}
 @Override protected boolean isSunSensitive(){return false;}
 @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);if(boss()){bar.setName(getTypeName());bar.addPlayer(p);}}
 @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);}
 @Override public void die(DamageSource source){super.die(source);bar.removeAllPlayers();}
 @Override public void aiStep(){super.aiStep();if(!level().isClientSide&&boss())bar.setProgress(getHealth()/Math.max(1,getMaxHealth()));}
 @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);n.putInt("PlantzAction",action());n.putInt("PlantzActionAge",age());n.putBoolean("PlantzBoss",boss());}
 @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);action(n.getInt("PlantzAction"),n.getInt("PlantzActionAge"));if(n.getBoolean("PlantzBoss"))markBoss();}
 boolean legalTarget(LivingEntity e){
  return e!=this&&e.isAlive()&&CombatEffects.hypnotized(this)==(e instanceof Enemy)&&!CombatEffects.hypnotized(e);
 }
 static AttributeSupplier.Builder stats(double hp,double armor,double hit,double speed){
  return Zombie.createAttributes().add(Attributes.MAX_HEALTH,hp).add(Attributes.ARMOR,armor).add(Attributes.ATTACK_DAMAGE,hit).add(Attributes.MOVEMENT_SPEED,speed).add(Attributes.SPAWN_REINFORCEMENTS_CHANCE,0);
 }
 static boolean natural(EntityType<? extends LateZombie> type,ServerLevelAccessor l,MobSpawnType why,BlockPos at,RandomSource r){
  return Monster.checkMonsterSpawnRules(type,l,why,at,r);
 }
 static final class Dancer extends LateZombie {
  UUID caller;
  @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);if(caller!=null)n.putUUID("DiscoCaller",caller);}
  @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);if(n.hasUUID("DiscoCaller"))caller=n.getUUID("DiscoCaller");}
  @Override public void die(DamageSource s){if(caller!=null&&level() instanceof ServerLevel l&&l.getEntity(caller) instanceof Disco d)d.dancers.remove(getUUID());super.die(s);}
  Dancer(EntityType<? extends Dancer> t,Level l){super(t,l);xpReward=4;}
  static AttributeSupplier.Builder attributes(){return stats(12,2,3.5,.285).add(Attributes.FOLLOW_RANGE,24);}
 }
 static final class Disco extends LateZombie {
  private static final int CAST=1;
  private Set<UUID> dancers=new HashSet<>();
  int delay=20+random.nextInt(40);
  Disco(EntityType<? extends Disco> t,Level l){super(t,l);xpReward=12;}
  @Override protected SoundEvent getAmbientSound(){return Plantz.DISCO_VOICE.get();}
  static AttributeSupplier.Builder attributes(){return stats(60,2,6,.235).add(Attributes.SPAWN_REINFORCEMENTS_CHANCE,.001);}
  @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);var ids=new ListTag();for(var id:dancers)ids.add(NbtUtils.createUUID(id));n.put("BackupDancers",ids);n.putInt("DiscoDelay",delay);}
  @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);dancers.clear();for(var id:n.getList("BackupDancers",Tag.TAG_INT_ARRAY))dancers.add(NbtUtils.loadUUID(id));if(n.contains("DiscoDelay"))delay=n.getInt("DiscoDelay");}
  @Override public void aiStep(){
   super.aiStep();if(!(level() instanceof ServerLevel l)||!isAlive())return;
   if(action()==CAST){
    getNavigation().stop();setDeltaMovement(0,getDeltaMovement().y,0);age(age()+1);
    if(age()==10)playSound(Plantz.DISCO_BOOGIE.get(),1,1);
    if(age()==20){playSound(Plantz.DISCO_SUMMON.get(),1,1);summon(l);}
    if(age()>40){action(0,0);delay=255+random.nextInt(50);}return;
   }
   var target=getTarget();if(target==null||!legalTarget(target))return;
   if(tickCount%20==0)dancers.removeIf(id->{var e=l.getEntity(id);return e!=null&&!e.isAlive();});
   // Keep active dancers in a local cap in addition to a per-summoner limit.
   if(dancers.size()<3&&l.getEntitiesOfClass(Dancer.class,getBoundingBox().inflate(16)).size()<7&&--delay<=0)action(CAST,0);
  }
  void summon(ServerLevel l){
   var target=getTarget();if(target==null||!legalTarget(target))return;
   int max=Math.min(3-dancers.size(),7-l.getEntitiesOfClass(Dancer.class,getBoundingBox().inflate(16)).size());
   for(int i=0;i<max;i++)for(int j=0;j<6;j++){
    double a=(i/(double)Math.max(1,max))*Math.PI*2+getYRot()*Math.PI/180+j*.48;
    var column=BlockPos.containing(getX()+Math.cos(a)*2,getY()+2,getZ()+Math.sin(a)*2);if(!l.hasChunkAt(column))continue;
    for(int drop=0;drop<6;drop++){
     var p=column.below(drop);if(!l.getFluidState(p).isEmpty()||!l.getBlockState(p.below()).isFaceSturdy(l,p.below(),Direction.UP))continue;
     var z=Plantz.BACKUP_DANCER.get().create(l);if(z==null)break;
     z.moveTo(p.getX()+.5,p.getY(),p.getZ()+.5,getYRot(),0);
     if(!l.noCollision(z)||!l.getEntitiesOfClass(Zombie.class,z.getBoundingBox().inflate(.15)).isEmpty())break;
     z.caller=getUUID();z.setTarget(target);if(CombatEffects.hypnotized(this)){var effect=getEffect(Plantz.HYPNOTIZED.get());if(effect!=null)z.addEffect(new MobEffectInstance(effect));}
     if(l.addFreshEntity(z)){dancers.add(z.getUUID());l.sendParticles(ParticleTypes.NOTE,z.getX(),z.getY()+1.75,z.getZ(),8,.3,.2,.3,.3);j=6;}
     break;
    }
   }
  }
 }
 static final class Slide extends LateZombie {
  private static final int BEAM=2, VORTEX=3;
  int beam=150,vortex=380;
  private static final UUID HEALTH=UUID.fromString("3d48c488-b2de-4635-8dfd-95385941b16f"), DAMAGE=UUID.fromString("122cd3d1-8c9b-4188-8458-a19f7ee06f4c");
  Slide(EntityType<? extends Slide> t,Level l){super(t,l);xpReward=90;}
  static AttributeSupplier.Builder attributes(){return stats(120,8,5,.31).add(Attributes.KNOCKBACK_RESISTANCE,.3);}
  static boolean thunder(EntityType<Slide> t,ServerLevelAccessor l,MobSpawnType why,BlockPos p,RandomSource r){return l.getLevel().isThundering()&&p.getY()>l.getSeaLevel()&&LateZombie.natural(t,l,why,p,r);}
  @Override public Component getTypeName(){return boss()?Component.translatable("entity.plantz.electric_boogaloo"):super.getTypeName();}
  void promote(){
   markBoss();var hp=getAttribute(Attributes.MAX_HEALTH);var d=getAttribute(Attributes.ATTACK_DAMAGE);
   if(hp.getModifier(HEALTH)==null)hp.addPermanentModifier(new AttributeModifier(HEALTH,"boogaloo hp",2.25,AttributeModifier.Operation.MULTIPLY_TOTAL));
   if(d.getModifier(DAMAGE)==null)d.addPermanentModifier(new AttributeModifier(DAMAGE,"boogaloo damage",2,AttributeModifier.Operation.MULTIPLY_BASE));
   setHealth(getMaxHealth());
  }
  @Override public void onSyncedDataUpdated(EntityDataAccessor<?> a){super.onSyncedDataUpdated(a);if(BOSS.equals(a))refreshDimensions();}
  @Override public EntityDimensions getDimensions(Pose pose){return super.getDimensions(pose).scale(boss()?1.33f:1);}
  @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor l,DifficultyInstance d,MobSpawnType t,SpawnGroupData g,CompoundTag n){var out=super.finalizeSpawn(l,d,t,g,n);var skates=new net.minecraft.world.item.ItemStack(Plantz.ROLLER_SKATES.get());skates.getOrCreateTag().putBoolean("Unbreakable",true);setItemSlot(EquipmentSlot.FEET,skates);setDropChance(EquipmentSlot.FEET,0);return out;}
  @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);n.putInt("BeamCooldown",beam);n.putInt("VortexCooldown",vortex);}
  @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);if(n.contains("BeamCooldown"))beam=n.getInt("BeamCooldown");if(n.contains("VortexCooldown"))vortex=n.getInt("VortexCooldown");}
  @Override public boolean doHurtTarget(Entity e){if(action()!=0)return false;boolean hit=super.doHurtTarget(e);if(hit&&e instanceof LivingEntity target&&!level().isClientSide)target.addEffect(new MobEffectInstance(Plantz.ELECTRIFIED.get(),140,1));return hit;}
  @Override public void aiStep(){
   super.aiStep();if(!(level() instanceof ServerLevel l)||!isAlive())return;
   if(beam>0)beam--;if(vortex>0)vortex--;
   var target=getTarget();
   if(action()==VORTEX){
    getNavigation().stop();setDeltaMovement(0,getDeltaMovement().y,0);age(age()+1);
    if(age()>=11&&age()<=60&&age()%4==0){
     var pool=l.getEntitiesOfClass(LivingEntity.class,getBoundingBox().inflate(8),e->legalTarget(e)&&distanceToSqr(e)<64);
     if(!pool.isEmpty())shock(l,pool.get(random.nextInt(pool.size())),.50f,260);
    }
    if(age()<=60&&age()%3==0)l.sendParticles(ParticleTypes.ELECTRIC_SPARK,getX(),getY()+1,getZ(),6,.6,.8,.6,.08);
    if(age()>=80){action(0,0);vortex=380+random.nextInt(20);}return;
   }
   if(action()==BEAM){
    age(age()+1);
    if(age()==5&&target!=null&&legalTarget(target)&&distanceToSqr(target)<=144&&hasLineOfSight(target)){
     Vec3 from=getEyePosition(),to=target.getEyePosition(),axis=to.subtract(from);
     double len=axis.lengthSqr();
     if(len>.001)for(var e:l.getEntitiesOfClass(LivingEntity.class,new AABB(from,to).inflate(1),e->legalTarget(e)&&hasLineOfSight(e))){
      var center=e.position().add(0,e.getBbHeight()*.5,0);
      double t=Math.max(0,Math.min(1,center.subtract(from).dot(axis)/len));
      if(center.distanceToSqr(from.add(axis.scale(t)))<=1.2||e==target)shock(l,e,.75f,100);
     }
    }
    if(age()>8){action(0,0);beam=150+random.nextInt(20);}return;
   }
   if(target==null||!legalTarget(target)||!hasLineOfSight(target))return;
   if(vortex==0&&distanceToSqr(target)<=64){action(VORTEX,0);playSound(Plantz.DISCO_BOOGIE.get(),1,1.15f);}
   else if(beam==0&&distanceToSqr(target)<=144)action(BEAM,0);
  }
  void shock(ServerLevel level,LivingEntity target,float scale,int duration){
   CombatEffects.arc(level,getEyePosition(),target.getEyePosition());
   target.addEffect(new MobEffectInstance(Plantz.ELECTRIFIED.get(),duration,0),this);
   target.hurt(CombatEffects.source(level,Plantz.ElectricType.ZOMBIE.damageKey,this,this),(float)getAttributeValue(Attributes.ATTACK_DAMAGE)*scale);
   playSound(Plantz.ZAP_SOUND.get(),.7f,1);
  }
 }
 static final class Giant extends LateZombie {
  static final int SMASH=4, THROW=5;
  int smashDelay=190, throwDelay=85;
  boolean carrying=true;
  private static final EntityDataAccessor<Boolean> PIRATE=SynchedEntityData.defineId(Giant.class,EntityDataSerializers.BOOLEAN);
  void pirate(){entityData.set(PIRATE,true);}
  boolean isPirate(){return entityData.get(PIRATE);}
  @Override public Component getTypeName(){return isPirate()?Component.translatable("entity.plantz.gargantuar.pirate"):super.getTypeName();}
 
  private static final EntityDataAccessor<Boolean> CARRY=SynchedEntityData.defineId(Giant.class,EntityDataSerializers.BOOLEAN);
  Giant(EntityType<? extends Giant> t,Level l){super(t,l);xpReward=120;setMaxUpStep(1);}
  static AttributeSupplier.Builder attributes(){return stats(600,10,7,.21).add(Attributes.ARMOR_TOUGHNESS,2).add(Attributes.KNOCKBACK_RESISTANCE,1);}
  @Override protected void defineSynchedData(){super.defineSynchedData();entityData.define(CARRY,true);entityData.define(PIRATE,false);}
  boolean isCarrying(){return entityData.get(CARRY);}
  @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);n.putBoolean("CarriedImp",carrying);n.putBoolean("PirateGargantuar",isPirate());n.putInt("ThrowDelay",throwDelay);n.putInt("SmashDelay",smashDelay);}
  @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);entityData.set(PIRATE,n.getBoolean("PirateGargantuar"));carrying=!n.contains("CarriedImp")||n.getBoolean("CarriedImp");entityData.set(CARRY,carrying);if(n.contains("ThrowDelay"))throwDelay=n.getInt("ThrowDelay");if(n.contains("SmashDelay"))smashDelay=n.getInt("SmashDelay");}
  @Override public boolean doHurtTarget(Entity e){return action()==0&&super.doHurtTarget(e);}
  @Override public void aiStep(){
   super.aiStep();if(!(level() instanceof ServerLevel l)||!isAlive())return;
   var target=getTarget();if(smashDelay>0)smashDelay--;
   if(action()!=0){
    getNavigation().stop();setDeltaMovement(0,getDeltaMovement().y,0);age(age()+1);
    if(action()==SMASH&&age()==16)smash(l);
    if(action()==THROW&&age()==18&&carrying)throwImp(l,target);
    if(age()>(action()==THROW?60:40)){if(action()==SMASH)smashDelay=190+random.nextInt(10);action(0,0);}
    return;
   }
   if(target==null||!legalTarget(target)||!hasLineOfSight(target))return;
   double distance=distanceToSqr(target);
   if(carrying&&getHealth()<=getMaxHealth()*.75f&&distance>20.25&&distance<576&&--throwDelay<=0){lookAt(target,180,0);action(THROW,0);return;}
   if(smashDelay<=0&&distance<36){lookAt(target,180,0);action(SMASH,0);playSound(SoundEvents.RAVAGER_ROAR,1,.65f);}
  }
  void throwImp(ServerLevel level,LivingEntity opponent){
   if(!carrying)return;
   Vec3 aim=opponent==null?getLookAngle():opponent.position().subtract(position());
   var direction=aim.multiply(1,0,1).normalize();if(direction.lengthSqr()<.01)direction=getLookAngle().multiply(1,0,1).normalize();
   var imp=Plantz.IMP.get().create(level);if(imp==null)return;
   if(isPirate())imp.pirate();
   imp.moveTo(getX()+direction.x*1.15,getY()+2.75,getZ()+direction.z*1.15,getYRot(),0);
   imp.setDeltaMovement(direction.x*.95,.38,direction.z*.95);imp.hasImpulse=true;if(opponent!=null)imp.setTarget(opponent);
   if(!level.addFreshEntity(imp))return;
   RaidBook.attachThrown(level,this,imp);carrying=false;entityData.set(CARRY,false);
  }
  void smash(ServerLevel level){
   Vec3 center=position().add(getLookAngle().multiply(1,0,1).normalize().scale(3.5));
   level.sendParticles(ParticleTypes.EXPLOSION,center.x,center.y+.3,center.z,7,.65,.2,.65,0);
   playSound(SoundEvents.GENERIC_EXPLODE,1,.62f);
   for(var e:level.getEntitiesOfClass(LivingEntity.class,AABB.ofSize(center.add(0,1,0),6,4,6),v->legalTarget(v))){
    double dist=e.position().distanceTo(center);if(dist>3.2)continue;
    if(e.hurt(damageSources().mobAttack(this),(float)(8+8*(1-dist/3.2))))e.knockback(1.1,center.x-e.getX(),center.z-e.getZ());
   }
  }
 }
}