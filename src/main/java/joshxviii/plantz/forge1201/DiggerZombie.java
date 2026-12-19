// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import net.minecraft.core.*;
import net.minecraft.core.particles.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.tags.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.RegistryObject;

final class DiggerZombie extends LateZombie {
 static final RegistryObject<EntityType<DiggerZombie>> TYPE=Plantz.MOBS.register("digger_zombie",()->EntityType.Builder.<DiggerZombie>of(DiggerZombie::new,MobCategory.MONSTER).sized(.63f,1.95f).clientTrackingRange(8).build("plantz:digger_zombie"));
 static final RegistryObject<SoundEvent> IDLE=NavalMobs.sound("entity.digger_zombie.ambient"),HURT=NavalMobs.sound("entity.digger_zombie.hurt"),DEATH=NavalMobs.sound("entity.digger_zombie.death");
 private static final EntityDataAccessor<Boolean> EXPLORER=SynchedEntityData.defineId(DiggerZombie.class,EntityDataSerializers.BOOLEAN);
 static final int TUNNEL=11,DURATION=82,RECHARGE=300;
 int rest=RECHARGE;
 BlockPos exit;
 DiggerZombie(EntityType<? extends DiggerZombie> t,Level l){super(t,l);xpReward=10;}
 static void init(){}
 static AttributeSupplier.Builder attributes(){return stats(35,0,2,.225).add(Attributes.FOLLOW_RANGE,36);}
 static boolean maySpawn(EntityType<DiggerZombie> t,ServerLevelAccessor l,MobSpawnType reason,BlockPos p,RandomSource r){
  return l.getDifficulty()!=Difficulty.PEACEFUL&&(l.getLevel().structureManager().getStructureWithPieceAt(p,StructureTags.MINESHAFT).isValid()||p.getY()<10&&LateZombie.natural(t,l,reason,p,r));
 }
 @Override protected void defineSynchedData(){super.defineSynchedData();entityData.define(EXPLORER,false);}
 boolean explorer(){return entityData.get(EXPLORER);}
 @Override protected SoundEvent getAmbientSound(){return IDLE.get();}
 @Override protected SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource s){return HURT.get();}
 @Override protected SoundEvent getDeathSound(){return DEATH.get();}
 @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor l,DifficultyInstance difficulty,MobSpawnType reason,SpawnGroupData group,CompoundTag tag){
  var data=super.finalizeSpawn(l,difficulty,reason,group,tag);rest=RECHARGE+20+random.nextInt(80);
  entityData.set(EXPLORER,l.getBiome(blockPosition()).is(TagKey.create(Registries.BIOME,new ResourceLocation("plantz","zombie/has_browncoat_desert"))));
  setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.IRON_PICKAXE));setDropChance(EquipmentSlot.MAINHAND,0);setCanBreakDoors(true);
  return data;
 }
 @Override public void addAdditionalSaveData(CompoundTag n){
  super.addAdditionalSaveData(n);n.putInt("DiggerRest",rest);n.putBoolean("DiggerExplorer",explorer());
  if(exit!=null)n.putLong("DiggerExit",exit.asLong());
 }
 @Override public void readAdditionalSaveData(CompoundTag n){
  super.readAdditionalSaveData(n);rest=n.contains("DiggerRest")?Math.max(0,n.getInt("DiggerRest")):RECHARGE;
  entityData.set(EXPLORER,n.getBoolean("DiggerExplorer"));
  exit=n.contains("DiggerExit")?BlockPos.of(n.getLong("DiggerExit")):null;
  if(action()==TUNNEL&&exit==null)action(0,0);
 }
 boolean validExit(ServerLevel l,BlockPos p){
  if(!l.hasChunkAt(p)||!l.getWorldBorder().isWithinBounds(p)||p.getY()<=l.getMinBuildHeight()||p.getY()>=l.getMaxBuildHeight()-1)return false;
  return l.getBlockState(p.below()).isFaceSturdy(l,p.below(),Direction.UP)&&l.getFluidState(p).isEmpty()&&l.getFluidState(p.above()).isEmpty()
   &&l.getBlockState(p).getCollisionShape(l,p).isEmpty()&&l.getBlockState(p.above()).getCollisionShape(l,p.above()).isEmpty();
 }
 boolean tryTunnel(ServerLevel l,BlockPos near){
  var from=blockPosition();double dist=from.distSqr(near);
  if(action()==TUNNEL||rest>0||isInWater()||isPassenger()||dist<=256||dist>=1600)return false;
  for(int attempt=0;attempt<10;attempt++){
   double t=.78+random.nextDouble()*.15;
   var p=BlockPos.containing(from.getX()+(near.getX()-from.getX())*t+random.nextInt(5)-2,
     from.getY()+(near.getY()-from.getY())*t+random.nextInt(3)-1,
     from.getZ()+(near.getZ()-from.getZ())*t+random.nextInt(5)-2);
   if(!validExit(l,p))p=p.below();if(!validExit(l,p))continue;
   exit=p.immutable();action(TUNNEL,1);getNavigation().stop();return true;
  }
  return false;
 }
 @Override public void aiStep(){
  super.aiStep();
  if(!(level() instanceof ServerLevel l)||!isAlive()||isNoAi())return;
  if(rest>0)rest--;
  if(action()==TUNNEL){
   getNavigation().stop();setDeltaMovement(0,getDeltaMovement().y,0);
   if(age()%6==0)playSound(SoundEvents.ROOTED_DIRT_HIT,.7f,.35f);
   if(age()%3==0)l.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,l.getBlockState(blockPosition().below())),getX(),getY()+.05,getZ(),8,.25,.02,.25,.24);
   if(age()==DURATION/2){
    if(exit!=null&&validExit(l,exit)){
     var at=Vec3.atBottomCenterOf(exit);var old=position();var shape=getBoundingBox().move(at.subtract(old));
     if(l.noCollision(this,shape))teleportTo(at.x,at.y,at.z);
    }
    rest=RECHARGE+20+random.nextInt(80);
   }
   if(age()>=DURATION){action(0,0);exit=null;}else age(age()+1);
   return;
  }
  if(rest>0||tickCount%5!=0)return;
  var target=getTarget();BlockPos near=target!=null&&legalTarget(target)?target.blockPosition():null;
  if(near==null){
   var wave=RaidBook.get(l).waves.values().stream().filter(w->w.center.closerThan(blockPosition(),40)).min(java.util.Comparator.comparingDouble(w->w.center.distSqr(blockPosition()))).orElse(null);
   if(wave!=null)near=wave.center;
  }
  if(near!=null){if(!tryTunnel(l,near))rest=25;}
 }
}

