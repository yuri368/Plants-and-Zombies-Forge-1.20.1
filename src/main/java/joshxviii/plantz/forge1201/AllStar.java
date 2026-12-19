// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import java.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.Vec3;

final class AllStar extends Zombie {
 private static final UUID HEALTH=UUID.fromString("42d2c9ec-46e1-4ca4-8bae-aee3e24ba7ae");
 private static final UUID IMPACT=UUID.fromString("6b610a28-6072-4d24-90d6-f5568e39a82f");
 private static final UUID ARMOR=UUID.fromString("54284342-5e8f-4d69-a151-90cff73660ec");
 private static final EntityDataAccessor<Boolean> GIGA=SynchedEntityData.defineId(AllStar.class,EntityDataSerializers.BOOLEAN);
 private static final EntityDataAccessor<Integer> CHARGING=SynchedEntityData.defineId(AllStar.class,EntityDataSerializers.INT);
 private final Set<UUID> hitThisCharge=new HashSet<>();
 private final ServerBossEvent bar=new ServerBossEvent(Component.translatable("entity.plantz.all_star_giga"),BossEvent.BossBarColor.RED,BossEvent.BossBarOverlay.PROGRESS);
 private int windup=45;
 private Vec3 heading=Vec3.ZERO;
 AllStar(EntityType<? extends AllStar> type,Level l){super(type,l);xpReward=12;setMaxUpStep(1);}
 static AttributeSupplier.Builder attributes(){return Zombie.createAttributes().add(Attributes.MAX_HEALTH,55).add(Attributes.ARMOR,8)
    .add(Attributes.MOVEMENT_SPEED,.23).add(Attributes.ATTACK_DAMAGE,7).add(Attributes.SPAWN_REINFORCEMENTS_CHANCE,.015);}
 static boolean canSpawn(EntityType<AllStar> type,ServerLevelAccessor l,MobSpawnType why,BlockPos p,RandomSource r){return Monster.checkMonsterSpawnRules(type,l,why,p,r);}
 @Override protected void defineSynchedData(){super.defineSynchedData();entityData.define(GIGA,false);entityData.define(CHARGING,0);}
 boolean giga(){return entityData.get(GIGA);}
 int charging(){return entityData.get(CHARGING);}
 @Override public void onSyncedDataUpdated(EntityDataAccessor<?> accessor){super.onSyncedDataUpdated(accessor);if(GIGA.equals(accessor))refreshDimensions();}
 @Override public EntityDimensions getDimensions(Pose pose){return super.getDimensions(pose).scale(giga()?1.33f:1);}
 @Override public Component getTypeName(){return giga()?Component.translatable("entity.plantz.all_star_giga"):super.getTypeName();}
 @Override protected boolean convertsInWater(){return false;}
 @Override public boolean canPickUpLoot(){return false;}
 void makeGiga(){
  if(giga())return;
  entityData.set(GIGA,true);setPersistenceRequired();setMaxUpStep(1.5f);applyBossStats();setHealth(getMaxHealth());
 }
 private void applyBossStats(){
  boss(Attributes.MAX_HEALTH,HEALTH,2.25,AttributeModifier.Operation.MULTIPLY_TOTAL);
  boss(Attributes.ATTACK_DAMAGE,IMPACT,2,AttributeModifier.Operation.MULTIPLY_BASE);
  boss(Attributes.ARMOR,ARMOR,4,AttributeModifier.Operation.ADDITION);
 }
 private void boss(Attribute attr,UUID id,double n,AttributeModifier.Operation op){var a=getAttribute(attr);if(a!=null&&a.getModifier(id)==null)a.addPermanentModifier(new AttributeModifier(id,"plantz giga",n,op));}
 @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);if(giga())bar.addPlayer(p);}
 @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);}
 @Override public void die(DamageSource source){super.die(source);bar.removeAllPlayers();}
 @Override public void addAdditionalSaveData(CompoundTag n){
  super.addAdditionalSaveData(n);n.putBoolean("Giga",giga());n.putInt("Windup",windup);n.putInt("Charge",charging());n.putDouble("ChargeX",heading.x);n.putDouble("ChargeZ",heading.z);
 }
 @Override public void readAdditionalSaveData(CompoundTag n){
  super.readAdditionalSaveData(n);entityData.set(GIGA,n.getBoolean("Giga"));if(giga()){applyBossStats();setMaxUpStep(1.5f);}
  windup=n.contains("Windup")?n.getInt("Windup"):45;entityData.set(CHARGING,Math.max(0,n.getInt("Charge")));
  heading=new Vec3(n.getDouble("ChargeX"),0,n.getDouble("ChargeZ"));hitThisCharge.clear();
 }
 boolean prime(Vec3 towards){
  Vec3 direction=towards.multiply(1,0,1);
  if(direction.lengthSqr()<.01||hasEffect(MobEffects.MOVEMENT_SLOWDOWN))return false;
  heading=direction.normalize();hitThisCharge.clear();entityData.set(CHARGING,40);getNavigation().stop();
  playSound(SoundEvents.RAVAGER_ROAR,.8f,1.2f);
  return true;
 }
 @Override public void aiStep(){
  super.aiStep();if(!(level() instanceof ServerLevel l)||!isAlive())return;
  if(giga())bar.setProgress(getHealth()/Math.max(1,getMaxHealth()));
  if(charging()>0){
   if(hasEffect(MobEffects.MOVEMENT_SLOWDOWN)||heading.lengthSqr()<.01||(horizontalCollision&&charging()<38)){
    entityData.set(CHARGING,0);hitThisCharge.clear();windup=125+random.nextInt(50);return;
   }
   getNavigation().stop();
   setDeltaMovement(heading.x*.40,getDeltaMovement().y,heading.z*.40);
   for(var e:l.getEntitiesOfClass(LivingEntity.class,getBoundingBox().inflate(.35,.14,.35),x->x!=this&&x.isAlive())){
    if(!hitThisCharge.add(e.getUUID()))continue;
    double dx=getX()-e.getX(),dz=getZ()-e.getZ();
    if(e instanceof Zombie)e.knockback(.7,dx,dz);
    else if(e.hurt(damageSources().mobAttack(this),1.5f))e.knockback(2,dx,dz);
   }
   entityData.set(CHARGING,charging()-1);if(charging()==0)windup=125+random.nextInt(50);
  }else{
   var target=getTarget();if(target==null||!target.isAlive()||distanceToSqr(target)<2.25||distanceToSqr(target)>144||!hasLineOfSight(target))return;
   if(--windup<=0&&!prime(target.position().subtract(position())))windup=20;
  }
 }
}
