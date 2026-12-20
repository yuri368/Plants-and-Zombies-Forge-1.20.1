// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import java.util.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.*;

/** Forge 47 backport of the original held-glove enchantment and Wall-nut attack motion. */
final class PlantLaunch {
 static final DeferredRegister<Enchantment> ENCHANTMENTS=DeferredRegister.create(ForgeRegistries.ENCHANTMENTS,"plantz");
 static final RegistryObject<Enchantment> LOBBING=ENCHANTMENTS.register("lobbing",Lob::new);
 static final EnchantmentCategory GLOVE=EnchantmentCategory.create("PLANTZ_GARDENING_GLOVE",i->i instanceof GardeningGlove);
 static final ResourceKey<DamageType> DAMAGE=ResourceKey.create(Registries.DAMAGE_TYPE,new ResourceLocation("plantz","wallnut_bowling"));
 static void init(IEventBus bus){
  ENCHANTMENTS.register(bus);net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(PlantLaunch::attack);
 }
 static final class Lob extends Enchantment {
  Lob(){super(Rarity.UNCOMMON,GLOVE,new EquipmentSlot[]{EquipmentSlot.MAINHAND});}
  @Override public int getMaxLevel(){return 2;}
  @Override public int getMinCost(int level){return 15+16*(level-1);}
  @Override public int getMaxCost(int level){return 45+14*(level-1);}
 }
 static int strength(ItemStack glove){return Math.min(2,glove.getEnchantmentLevel(LOBBING.get()));}
 static boolean nut(Plantz.Plant p){return p.getType()==Plantz.WALL.get()||p.getType()==GardenRoster.NUT.get();}
 static void attack(AttackEntityEvent event){
  var player=event.getEntity();var hand=InteractionHand.MAIN_HAND;var glove=player.getItemInHand(hand);
  if(!(event.getTarget() instanceof Plantz.Plant p)||!glove.is(Plantz.GLOVE.get())||!nut(p)||p.wearer!=null)return;
  if(p.owner!=null&&!p.owner.equals(player.getUUID())&&!player.getAbilities().instabuild)return;
  event.setCanceled(true);
  if(player.level().isClientSide)return;
  startRoll(p,player.getLookAngle().multiply(1,0,1).normalize(),.35);GardeningGlove.wear(glove,player,hand);
 }
 static boolean toss(ServerLevel level,Player player,InteractionHand hand,ItemStack glove){
  var seed=GardeningGlove.packed(glove);var type=Progression.variant(seed);int power=strength(glove);
  if(type==null||power<1||player.getItemInHand(hand)!=glove)return false;
  var plant=type.create(level);if(plant==null)return false;
  var look=player.getLookAngle();var at=player.getEyePosition().add(look);var data=seed.getOrCreateTag();
  plant.moveTo(at.x,at.y,at.z,player.getYRot(),0);plant.yHeadRot=plant.getYRot();plant.yBodyRot=plant.getYRot();
  GardeningGlove.restore(plant,seed,player);
  if(!level.noCollision(plant)||!level.addFreshEntity(plant))return false;
  if(nut(plant))startRoll(plant,look,.7*power);
  else {plant.setNoGravity(false);plant.setDeltaMovement(look.scale(.65+.5*power));plant.hasImpulse=true;}
  plant.playSound(SoundEvents.SNOWBALL_THROW,.4f,.6f);
  removePlant(glove,player,hand);
  return true;
 }
 static void removePlant(ItemStack glove,Player player,InteractionHand hand){
  glove.removeTagKey(GardeningGlove.CARRY);GardeningGlove.wear(glove,player,hand);
 }
 static void startRoll(Plantz.Plant p,Vec3 dir,double force){
  if(dir.lengthSqr()<.04)return;
  p.rollTicks=100;p.syncRoll(true);p.rolledOver.clear();p.setNoGravity(false);p.setDeltaMovement(dir.scale(force));p.hasImpulse=true;
 }
 static Vec3 before(Plantz.Plant p){
  if(p.rollTicks<=0)return null;
  return p.getDeltaMovement();
 }
 static boolean after(Plantz.Plant p,ServerLevel level,Vec3 former){
  if(former==null||p.rollTicks<=0)return false;
  double speed=former.horizontalDistance();
  if(--p.rollTicks<=0||speed<.075&&p.onGround()){
   p.rollTicks=0;p.syncRoll(false);p.rolledOver.clear();var at=p.position();
   var aligned=new Vec3(Math.floor(at.x)+.5,at.y,Math.floor(at.z)+.5);
   if(level.noCollision(p,p.getBoundingBox().move(aligned.subtract(at))))p.setPos(aligned);
   return false;
  }
  var sweep=p.getBoundingBox().expandTowards(former.scale(-.9)).inflate(.12);
  var owner=p.owner==null?null:level.getPlayerByUUID(p.owner);
  var src=new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DAMAGE),p,owner!=null?owner:p);
  for(var target:level.getEntitiesOfClass(LivingEntity.class,sweep,e->e.isAlive()&&e!=p&&!(e instanceof Plantz.Plant)&&e!=owner)){
   if(target instanceof Player other&&owner!=null&&!owner.canHarmPlayer(other))continue;
   if(p.rolledOver.contains(target.getUUID()))continue;
   if(p.getType()==GardenRoster.NUT.get()&&RosterPlants.target(p,target)){
    GardenRoster.explode(p,level);return true;
   }
   if(target.hurt(src,(float)(speed*7*1.25*(1+GardenTiers.bonus(p,GardenTiers.Stat.STRENGTH))))){
    p.rolledOver.add(target.getUUID());
    var v=target.position().subtract(p.position()).normalize().scale(1.25);
    target.setDeltaMovement(target.getDeltaMovement().add(v));target.hasImpulse=true;
   }
  }
  double x=former.x*.96,z=former.z*.96;
  var v=p.getDeltaMovement();
  if(p.horizontalCollision){if(Math.abs(v.x)<.005)x=-x*.55;if(Math.abs(v.z)<.005)z=-z*.55;}
  p.setDeltaMovement(x,v.y,z);p.hasImpulse=true;
  return true;
 }
}
