// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

final class SunOrb extends Entity implements ItemSupplier {
 private static final EntityDataAccessor<Integer> AMOUNT=SynchedEntityData.defineId(SunOrb.class,EntityDataSerializers.INT);
 private static final int MAX_LIFE=750;
 private int age;
 private LivingEntity target;
 SunOrb(EntityType<? extends SunOrb> t,Level l){super(t,l);setNoGravity(true);}
 @Override protected void defineSynchedData(){entityData.define(AMOUNT,1);}
 @Override protected void readAdditionalSaveData(CompoundTag n){entityData.set(AMOUNT,Math.max(1,Math.min(64,n.getInt("Value"))));age=Math.max(0,n.getInt("Age"));}
 @Override protected void addAdditionalSaveData(CompoundTag n){n.putInt("Value",amount());n.putInt("Age",age);}
 @Override public ItemStack getItem(){return Plantz.SUN.get().getDefaultInstance();}
 @Override public Packet<ClientGamePacketListener> getAddEntityPacket(){return NetworkHooks.getEntitySpawningPacket(this);}
 int amount(){return entityData.get(AMOUNT);}
 static void award(ServerLevel level,Vec3 at,int value){
  while(value>0){int chunk=Math.min(value,3);value-=chunk;var orb=new SunOrb(Plantz.SUN_ORB.get(),level);orb.setPos(at);orb.entityData.set(AMOUNT,chunk);
   orb.setDeltaMovement((level.random.nextDouble()-.5)*.20,.13+level.random.nextDouble()*.20,(level.random.nextDouble()-.5)*.20);level.addFreshEntity(orb);}
 }
 @Override public void tick(){
  super.tick();
  if(!(level() instanceof ServerLevel l))return;
  if(++age>=MAX_LIFE){discard();return;}
  if(age%20==0){
   target=null;
   double nearest=64;
   for(var v:l.getEntitiesOfClass(LivingEntity.class,getBoundingBox().inflate(8),e->e.isAlive()&&((e instanceof Player p&&!p.isSpectator()&&(p.getInventory().getFreeSlot()!=-1||p.getInventory().getSlotWithRemainingSpace(getItem())!=-1))||(e instanceof Plantz.Plant a&&a.getHealth()<a.getMaxHealth())))){
    double dist=v.distanceToSqr(this);if(dist<nearest&&l.clip(new net.minecraft.world.level.ClipContext(position(),v.getEyePosition(),net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,this)).getType()==net.minecraft.world.phys.HitResult.Type.MISS){target=v;nearest=dist;}
   }
   for(var orb:l.getEntitiesOfClass(SunOrb.class,getBoundingBox().inflate(.6),o->o!=this&&o.isAlive()&&o.getId()<getId()&&o.amount()+amount()<=64)){orb.entityData.set(AMOUNT,orb.amount()+amount());orb.age=0;discard();return;}
  }
  Vec3 vel=getDeltaMovement();
  if(age>12&&target!=null&&target.isAlive()){
   Vec3 offset=target.position().add(0,target.getBbHeight()*.5,0).subtract(position());
   if(offset.lengthSqr()<.42){if(target instanceof Player p)collect(p);else if(target instanceof Plantz.Plant plant){plant.heal(2);deduct(1);} if(isRemoved())return;}
   vel=vel.scale(.86).add(offset.normalize().scale(.065));
  }else vel=vel.add(0,-.015,0);
  setDeltaMovement(vel);move(MoverType.SELF,vel);
  setDeltaMovement(vel.multiply(onGround()?.65:.97,onGround()?-.35:.96,onGround()?.65:.97));
 }
 @Override public void playerTouch(Player p){if(!level().isClientSide&&age>10)collect(p);}
 private void collect(Player p){
  if(p.isSpectator()||isRemoved())return;
  int before=amount();int took=0;
  for(int i=0;i<before;i++)if(p.getInventory().add(getItem()))took++;else break;
  if(took>0){deduct(took);p.playNotifySound(SoundEvents.EXPERIENCE_ORB_PICKUP,SoundSource.PLAYERS,.23f,1.45f);}
 }
 private void deduct(int count){if(count>=amount())discard();else entityData.set(AMOUNT,amount()-count);}
}