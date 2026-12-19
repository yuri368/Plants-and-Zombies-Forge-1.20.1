// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import net.minecraft.network.syncher.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Difficulty;

final class Browncoat extends Zombie {
 private float protection;
 private static final EntityDataAccessor<Integer> COAT=SynchedEntityData.defineId(Browncoat.class,EntityDataSerializers.INT);
 int coat(){return entityData.get(COAT);}
 void buccaneer(){entityData.set(COAT,1);}
 void snowcoat(){
  entityData.set(COAT,2);
  var boots=new ItemStack(Items.LEATHER_BOOTS);boots.getOrCreateTagElement("display").putInt("color",0xffffff);
  if(random.nextFloat()<.65f)boots.enchant(net.minecraft.world.item.enchantment.Enchantments.FROST_WALKER,2);
  setItemSlot(EquipmentSlot.FEET,boots);setDropChance(EquipmentSlot.FEET,0);
  if(random.nextFloat()<.4f){setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.IRON_SHOVEL));setDropChance(EquipmentSlot.MAINHAND,0);}
 }
 void vampire(){entityData.set(COAT,3);}
 @Override public boolean doHurtTarget(Entity e){boolean hit=super.doHurtTarget(e);if(hit&&coat()==3)heal(getMaxHealth()*.1f);return hit;}
 @Override public boolean canFreeze(){return coat()!=2&&super.canFreeze();}
 
 private static final EntityDataAccessor<Integer> HEADGEAR=SynchedEntityData.defineId(Browncoat.class,EntityDataSerializers.INT);
 Browncoat(EntityType<? extends Browncoat> t,Level l){super(t,l);xpReward=3;}
 static AttributeSupplier.Builder attributes(){return Zombie.createAttributes().add(Attributes.SPAWN_REINFORCEMENTS_CHANCE,0);}
 public static boolean spawnRule(EntityType<Browncoat> type,ServerLevelAccessor l,MobSpawnType why,BlockPos p,RandomSource r){
  return l.getDifficulty()!=Difficulty.PEACEFUL&&net.minecraft.world.entity.monster.Monster.checkMonsterSpawnRules(type,l,why,p,r);
 }
 @Override protected boolean convertsInWater(){return false;}
 @Override protected void defineSynchedData(){super.defineSynchedData();entityData.define(HEADGEAR,0);entityData.define(COAT,0);}
 int headgear(){return entityData.get(HEADGEAR);}
 void headgear(int id){entityData.set(HEADGEAR,id);protection=id==2?12:id==1?6:0;if(id>0){setItemSlot(EquipmentSlot.HEAD,new ItemStack(id==2?Items.BUCKET:Plantz.CONE_HAT.get()));setDropChance(EquipmentSlot.HEAD,0);}}
 @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);n.putInt("PlantzHeadgear",headgear());n.putInt("PlantzCoat",coat());n.putFloat("PlantzHeadgearHP",protection);}
 @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);entityData.set(HEADGEAR,n.getInt("PlantzHeadgear"));entityData.set(COAT,n.getInt("PlantzCoat"));protection=n.getFloat("PlantzHeadgearHP");}
 @Override public boolean hurt(net.minecraft.world.damagesource.DamageSource source,float amount){
  if(!level().isClientSide&&protection>0&&headgear()>0&&source.getEntity()!=null){
   float absorbed=Math.min(amount,protection);protection-=absorbed;if(protection<=0){setItemSlot(EquipmentSlot.HEAD,ItemStack.EMPTY);entityData.set(HEADGEAR,0);playSound(net.minecraft.sounds.SoundEvents.ITEM_BREAK,1,.8f);}
   amount-=absorbed;
   if(amount<=0)return true;
  }
  return super.hurt(source,amount);
 }
 @Override public void aiStep(){super.aiStep();if(!level().isClientSide&&headgear()!=0&&getItemBySlot(EquipmentSlot.HEAD).isEmpty())entityData.set(HEADGEAR,0);}
}