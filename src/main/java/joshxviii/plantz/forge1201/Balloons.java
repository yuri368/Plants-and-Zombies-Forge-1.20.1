// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.RegistryObject;

final class Balloons {
 static final RegistryObject<EntityType<Balloon>> ENTITY=Plantz.MOBS.register("balloon",()->EntityType.Builder.<Balloon>of(Balloon::new,MobCategory.MISC).sized(.6f,.7f).clientTrackingRange(8).updateInterval(2).build("plantz:balloon"));
 static final RegistryObject<SoundEvent> POP=NavalMobs.sound("item.balloon.pop");
 static final RegistryObject<SoundEvent> INFLATE=NavalMobs.sound("item.balloon.inflate");
 static final EnumMap<DyeColor,RegistryObject<Item>> ITEMS=new EnumMap<>(DyeColor.class);
 static void init(){
  for(DyeColor d:DyeColor.values())ITEMS.put(d,Plantz.ITEMS.register(d.getName()+"_balloon",()->new ItemBalloon(d)));
 }
 static ItemStack item(DyeColor d){return new ItemStack(ITEMS.get(d).get());}
 static AttributeSupplier.Builder attributes(){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,1).add(Attributes.FOLLOW_RANGE,0).add(Attributes.MOVEMENT_SPEED,0);}
 static final class ItemBalloon extends Item {
  final DyeColor color;
  ItemBalloon(DyeColor d){super(new Properties());color=d;}
  @Override public InteractionResult useOn(UseOnContext ctx){
   var p=ctx.getPlayer();if(p==null)return InteractionResult.PASS;
   var l=ctx.getLevel();var hit=ctx.getClickedPos();var block=l.getBlockState(hit);
   var at=block.getCollisionShape(l,hit).isEmpty()?hit:hit.relative(ctx.getClickedFace());
   if(!l.mayInteract(p,hit)||!p.mayUseItemAt(at,ctx.getClickedFace(),ctx.getItemInHand()))return InteractionResult.FAIL;
   if(!(l instanceof ServerLevel sl))return InteractionResult.SUCCESS;
   var balloon=ENTITY.get().create(sl);if(balloon==null)return InteractionResult.FAIL;
   balloon.color(color);balloon.moveTo(at.getX()+.5,at.getY()+.1,at.getZ()+.5,0,0);
   if(!sl.noCollision(balloon)||!sl.addFreshEntity(balloon))return InteractionResult.FAIL;
   balloon.setLeashedTo(p,true);balloon.playSound(INFLATE.get(),1,1);
   if(!p.getAbilities().instabuild)ctx.getItemInHand().shrink(1);
   if(block.is(BlockTags.FENCES))LeadItem.bindPlayerMobs(p,l,hit);
   return InteractionResult.CONSUME;
  }
 }
 static final class Balloon extends PathfinderMob {
  private static final EntityDataAccessor<Integer> COLOR=SynchedEntityData.defineId(Balloon.class,EntityDataSerializers.INT);
  int unbound;
  Balloon(EntityType<? extends Balloon> t,Level l){super(t,l);setNoGravity(true);setPersistenceRequired();}
  @Override protected void defineSynchedData(){super.defineSynchedData();entityData.define(COLOR,DyeColor.WHITE.getId());}
  void color(DyeColor c){entityData.set(COLOR,c.getId());}
  DyeColor color(){return DyeColor.byId(entityData.get(COLOR));}
  @Override public ItemStack getPickResult(){return item(color());}
  @Override public boolean canBeLeashed(Player p){return !isLeashed();}
  @Override public boolean removeWhenFarAway(double d){return false;}
  @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);n.putInt("BalloonColor",color().getId());n.putInt("UnleashTicks",unbound);}
  @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);color(DyeColor.byId(n.getInt("BalloonColor")));unbound=Math.max(0,n.getInt("UnleashTicks"));}
  void pop(ServerLevel l){
   if(isRemoved())return;dropLeash(true,false);playSound(POP.get(),1,1);
   l.sendParticles(ParticleTypes.POOF,getX(),getY(.45),getZ(),6,.14,.12,.14,.04);
   discard();
  }
  @Override public boolean hurt(DamageSource s,float n){
   if(!(level() instanceof ServerLevel l)||isInvulnerableTo(s))return false;
   pop(l);return true;
  }
  @Override public void aiStep(){
   super.aiStep();if(!(level() instanceof ServerLevel l)||isRemoved())return;
   var leash=getLeashHolder();
   if(leash==null)unbound++;else unbound=0;
   var v=getDeltaMovement();setDeltaMovement(v.x*.98,Math.min(.13,v.y+.005),v.z*.98);
   double floor=getY()-l.getHeight(Heightmap.Types.WORLD_SURFACE,getBlockX(),getBlockZ());
   if(unbound>2400||tickCount>200&&floor>(leash==null?48:96)){pop(l);return;}
   if(!(leash instanceof LivingEntity holder)||holder instanceof Player p&&p.getAbilities().flying)return;
   double stretch=getY()-holder.getY()-2;
   if(stretch<=0)return;
   boolean flying=holder instanceof Mob m&&m.getNavigation() instanceof FlyingPathNavigation;
   double height=Math.max(0,holder.getY()-l.getHeight(Heightmap.Types.WORLD_SURFACE,holder.getBlockX(),holder.getBlockZ())),limit=flying?1:32;
   Vec3 speed=holder.getDeltaMovement();
   if(holder.isShiftKeyDown()){holder.setDeltaMovement(speed.multiply(1,.9,1));holder.hurtMarked=true;return;}
   double lift=Math.min(.08,(.02+stretch*.004)*Math.max(0,1-height/limit)), applied=Math.min(lift,Math.max(0,.08-speed.y))*(flying?.15:1);
   if(applied>0){holder.setDeltaMovement(speed.add(0,applied,0));holder.hurtMarked=true;}
   else if(height>=limit&&speed.y>.02){holder.setDeltaMovement(speed.multiply(1,.75,1));holder.hurtMarked=true;}
  }
 }
}

