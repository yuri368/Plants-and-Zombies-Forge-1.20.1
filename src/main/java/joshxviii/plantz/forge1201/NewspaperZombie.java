// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;

final class NewspaperZombie extends Zombie {
 private static final UUID RAGE_SPEED=UUID.fromString("43a8ca7e-cad3-4e2b-a0b3-0a7650230630"), RAGE_DAMAGE=UUID.fromString("350a06df-4e50-459b-8f0c-afe0934382c1");
 NewspaperZombie(EntityType<? extends NewspaperZombie> type,Level level){super(type,level);}
 static boolean spawnRule(EntityType<NewspaperZombie> type,ServerLevelAccessor l,MobSpawnType why,BlockPos p,RandomSource r){
  return l.getDifficulty()!=Difficulty.PEACEFUL&&net.minecraft.world.entity.monster.Monster.checkMonsterSpawnRules(type,l,why,p,r);
 }
 @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor l,DifficultyInstance d,MobSpawnType t,SpawnGroupData group,CompoundTag n){
  var data=super.finalizeSpawn(l,d,t,group,n);setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(Plantz.NEWSPAPER.get()));setDropChance(EquipmentSlot.OFFHAND,0);updateRage();return data;
 }
 boolean angry(){return !getOffhandItem().is(Plantz.NEWSPAPER.get());}
 void updateRage(){
  boolean rage=angry();apply(Attributes.MOVEMENT_SPEED,RAGE_SPEED,.11,rage);apply(Attributes.ATTACK_DAMAGE,RAGE_DAMAGE,2,rage);
  if(canBreakDoors()!=rage)setCanBreakDoors(rage);
 }
 private void apply(Attribute key,UUID id,double addition,boolean use){
  var value=getAttribute(key);if(value==null)return;
  if(use&&value.getModifier(id)==null)value.addTransientModifier(new AttributeModifier(id,"plantz newspaper rage",addition,AttributeModifier.Operation.ADDITION));
  if(!use)value.removeModifier(id);
 }
 @Override public void aiStep(){super.aiStep();if(!level().isClientSide&&tickCount%4==0)updateRage();}
 @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);if(!level().isClientSide)updateRage();}
 @Override protected boolean convertsInWater(){return false;}
 @Override public boolean hurt(DamageSource source,float amount){
  var from=source.getSourcePosition();
  if(!level().isClientSide&&!angry()&&from!=null&&!source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_SHIELD)){
   Vec3 rel=from.subtract(position()).multiply(1,0,1).normalize();
   if(getViewVector(1).multiply(1,0,1).dot(rel)>0){
    amount*=.5f;playSound(net.minecraft.sounds.SoundEvents.BOOK_PAGE_TURN,.75f,.75f);
    if(random.nextFloat()<.08f){setItemSlot(EquipmentSlot.OFFHAND,ItemStack.EMPTY);playSound(net.minecraft.sounds.SoundEvents.SHIELD_BREAK,1,.9f);updateRage();}
   }
  }
  return super.hurt(source,amount);
 }
}