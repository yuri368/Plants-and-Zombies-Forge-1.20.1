// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;

final class FootballImp extends Zombie {
 private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> DISCO=net.minecraft.network.syncher.SynchedEntityData.defineId(FootballImp.class,net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);
 private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> PRIMED=net.minecraft.network.syncher.SynchedEntityData.defineId(FootballImp.class,net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);
 private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> VARIANT=net.minecraft.network.syncher.SynchedEntityData.defineId(FootballImp.class,net.minecraft.network.syncher.EntityDataSerializers.INT);
 int variant(){return entityData.get(VARIANT);}
 void pirate(){entityData.set(VARIANT,1);entityData.set(DISCO,false);entityData.set(PRIMED,true);}
 void yeti(){entityData.set(VARIANT,2);entityData.set(DISCO,false);entityData.set(PRIMED,false);}
 @Override public boolean canFreeze(){return variant()!=2&&super.canFreeze();}
 @Override public boolean doHurtTarget(Entity e){boolean hit=super.doHurtTarget(e);if(hit&&variant()==2&&e instanceof LivingEntity a&&random.nextBoolean())NavalMobs.chill(a,45);return hit;}
 @Override protected void defineSynchedData(){super.defineSynchedData();entityData.define(DISCO,false);entityData.define(PRIMED,false);entityData.define(VARIANT,0);}
 boolean disco(){return entityData.get(DISCO);}
 boolean primed(){return entityData.get(PRIMED);}
 void discoBall(){entityData.set(VARIANT,0);entityData.set(DISCO,true);entityData.set(PRIMED,true);}
 @Override public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag n){super.addAdditionalSaveData(n);n.putBoolean("DiscoBall",disco());n.putBoolean("DiscoPrimed",primed());n.putInt("ImpVariant",variant());}
 @Override public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag n){super.readAdditionalSaveData(n);entityData.set(DISCO,n.getBoolean("DiscoBall"));entityData.set(PRIMED,n.getBoolean("DiscoPrimed"));entityData.set(VARIANT,n.getInt("ImpVariant"));}
 @Override public void aiStep(){super.aiStep();var target=getTarget();if(primed()&&target!=null&&distanceToSqr(target)<1&&!level().isClientSide)explode();}
 @Override public void die(net.minecraft.world.damagesource.DamageSource s){if(primed()&&s.getDirectEntity()!=null&&!level().isClientSide)explode();super.die(s);}
 private void explode(){
  if(!primed()||!(level() instanceof net.minecraft.server.level.ServerLevel l))return;
  entityData.set(PRIMED,false);
  l.explode(this,getX(),getY()+.5,getZ(),variant()==1?2f:1.5f,Level.ExplosionInteraction.NONE);
  if(disco()){l.sendParticles(net.minecraft.core.particles.ParticleTypes.NOTE,getX(),getY()+.7,getZ(),15,.25,.2,.25,.16);playSound(Plantz.DISCO_SUMMON.get(),.9f,.8f);}
 }
 FootballImp(EntityType<? extends FootballImp> t,Level l){super(t,l);xpReward=3;}
 static AttributeSupplier.Builder attributes(){return Zombie.createAttributes().add(Attributes.MAX_HEALTH,20).add(Attributes.MOVEMENT_SPEED,.30)
    .add(Attributes.ATTACK_DAMAGE,1.5).add(Attributes.SPAWN_REINFORCEMENTS_CHANCE,.003);}
 static boolean canSpawn(EntityType<FootballImp> type,ServerLevelAccessor l,MobSpawnType why,BlockPos p,RandomSource r){return Monster.checkMonsterSpawnRules(type,l,why,p,r);}
 @Override public boolean isBaby(){return false;}
 @Override public boolean canPickUpLoot(){return false;}
 @Override protected boolean convertsInWater(){return false;}
 void helmet(){setItemSlot(EquipmentSlot.HEAD,new ItemStack(Plantz.FOOTBALL_HELMET.get()));setDropChance(EquipmentSlot.HEAD,0);}
}