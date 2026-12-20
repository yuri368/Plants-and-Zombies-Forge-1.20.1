// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.*;
import net.minecraft.world.phys.*;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.*;

@Mod.EventBusSubscriber(modid="plantz")
final class RosterPlants {
 enum Kind{
  ICE("iceshroom",.6f,1,15,2,6,600,5,true),
  DOOM("doomshroom",.7f,.92f,28,90,7,48,14,true),
  PUFF("puffshroom",.5f,.65f,12,.5,10,20,0,true),
  SCAREDY("scaredyshroom",.5f,.9f,18,1,22,20,3,true),
  FUME("fumeshroom",.8f,.8f,20,1.75,8,35,6,true),
  REED("lightning_reed",.4f,1,18,1.25,6.5,20,8,false),
  CACTUS("cactus",.8f,1.25f,20,1.5,34,40,6,false),
  CABBAGE("cabbagepult",.9f,.8f,20,1.5,22,30,5,false),
  KERNEL("kernelpult",.9f,.8f,20,1.25,26,26,6,false),
  MELON("melonpult",.9f,.8f,35,4.5,38,65,10,false),
  WINTER("winter_melon",.9f,.8f,35,3,38,80,12,false),
  CHOY("bonkchoy",.8f,.8f,20,3.5,2.5,16,4,false),
  CHOMPER("chomper",.8f,1.5f,25,10,2.25,60,7,false),
  BEAN("coffeebean",.4f,.5f,4,0,1,9,2,false),
  GRAVE("grave_buster",1,1,6,0,1,37,3,false),
  PUMPKIN("pumpkin",.85f,.5f,35,0,0,0,6,false);
  final String id; final float width,height,damage; final double hp,range; final int interval,cost; final boolean night;
  RegistryObject<EntityType<Plantz.Plant>> entry;
  Kind(String id,float width,float height,double hp,double damage,double range,int interval,int cost,boolean night){
   this.id=id;this.width=width;this.height=height;this.hp=hp;this.damage=(float)damage;this.range=range;this.interval=interval;this.cost=cost;this.night=night;
  }
  EntityType<Plantz.Plant> type(){return entry.get();}
 }
 static final Map<EntityType<?>,Kind> byType=new IdentityHashMap<>();
 static final Map<String,Kind> byId=new HashMap<>();
 static RegistryObject<EntityType<Shot>> projectiles;
 static RegistryObject<MobEffect> frozen,buttered;
 static void register(){
  for(var k:Kind.values()){
   byId.put("plantz:"+k.id,k);
   k.entry=Plantz.MOBS.register(k.id,()->{var t=EntityType.Builder.<Plantz.Plant>of(Plantz.Plant::new,MobCategory.AMBIENT).sized(k.width,k.height).clientTrackingRange(8).build("plantz:"+k.id);byType.put(t,k);return t;});
  }
  projectiles=Plantz.MOBS.register("garden_projectile",()->EntityType.Builder.<Shot>of(Shot::new,MobCategory.MISC).sized(.24f,.24f).clientTrackingRange(6).updateInterval(3).build("plantz:garden_projectile"));
  frozen=Plantz.EFFECTS.register("frozen",()->new Stun(0x9edcff,"7d28d566-9483-419a-9f47-84a216ab5425"));
  buttered=Plantz.EFFECTS.register("buttered",()->new Stun(0xf8db72,"655500f9-ed66-4396-8112-b02ca44dffc0"));
 }
 static void attributes(EntityAttributeCreationEvent e){for(var k:Kind.values())e.put(k.type(),Mob.createMobAttributes().add(Attributes.MAX_HEALTH,k.hp).add(Attributes.ATTACK_DAMAGE,k.damage).add(Attributes.ARMOR,k==Kind.CHOY?2:0).add(Attributes.MOVEMENT_SPEED,0).add(Attributes.KNOCKBACK_RESISTANCE,1).add(Attributes.FOLLOW_RANGE,k.range).build());}
 static void placements(net.minecraftforge.event.entity.SpawnPlacementRegisterEvent e){
  for(var k:Kind.values()){
   if(k==Kind.WINTER||k==Kind.PUMPKIN)continue;
   e.register(k.type(),SpawnPlacements.Type.ON_GROUND,net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,(type,l,reason,p,rand)->{
    if(!l.getFluidState(p).isEmpty()||!l.getBlockState(p).getCollisionShape(l,p).isEmpty())return false;
    var floor=l.getBlockState(p.below());
    if(!canRoot(type,floor)&&!(k.night&&ExtraPlants.caveSurface(floor))&&!(k==Kind.BEAN&&!floor.isAir()))return false;
    if(k==Kind.REED&&(!l.getLevel().isThundering()||p.getY()<=l.getSeaLevel()-8))return false;
    if(k!=Kind.DOOM&&!k.night&&p.getY()<=l.getSeaLevel()-8)return false;
    return l.getEntitiesOfClass(Plantz.Plant.class,new AABB(p).inflate(42),a->a.tickCount>0).isEmpty();
   },net.minecraftforge.event.entity.SpawnPlacementRegisterEvent.Operation.REPLACE);
  }
 }
 static class Stun extends MobEffect{
  Stun(int color,String uuid){super(MobEffectCategory.HARMFUL,color);addAttributeModifier(Attributes.MOVEMENT_SPEED,uuid,-1,AttributeModifier.Operation.MULTIPLY_TOTAL);}
 }
 @SubscribeEvent public static void stopAttack(LivingAttackEvent e){if(e.getSource().getDirectEntity() instanceof LivingEntity source&&(source.hasEffect(frozen.get())||source.hasEffect(buttered.get())))e.setCanceled(true);}
 static boolean night(Plantz.Plant p){var k=byType.get(p.getType());return k!=null&&k.night||p.getType()==Plantz.MUSHROOM.get()||p.getType()==Plantz.HYPNO.get();}
 static boolean shell(EntityType<?> t){return byType.get(t)==Kind.PUMPKIN;}
 static boolean utility(EntityType<?> t){var k=byType.get(t);return k==Kind.BEAN||k==Kind.PUMPKIN;}
 static boolean grave(BlockState b){var key=ForgeRegistries.BLOCKS.getKey(b.getBlock());return key!=null&&key.equals(new ResourceLocation("plantz","gravestone"));}
 static boolean canRoot(EntityType<?> t,BlockState soil){
  var k=byType.get(t);
  return soil.is(Progression.PLANTABLE)||(k==Kind.CACTUS&&(soil.is(BlockTags.SAND)||soil.is(Blocks.CACTUS)||soil.is(Blocks.SOUL_SAND)))||(k==Kind.ICE&&soil.is(BlockTags.SNOW))
    ||(k==Kind.DOOM&&(soil.is(Blocks.GRAVEL)||soil.is(Blocks.BASALT)||soil.is(Blocks.NETHERRACK)))||(k==Kind.GRAVE&&grave(soil));
 }
 static boolean target(Plantz.Plant p,LivingEntity e){
  return e.isAlive()&&!CombatEffects.hypnotized(e)&&!(e instanceof Plantz.Plant)&&!(e instanceof Creeper)&&(e instanceof Zombie||p.owner!=null&&e instanceof Enemy);
 }
 static List<LivingEntity> hostile(ServerLevel l,Plantz.Plant p,double radius,boolean visible){
  return l.getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(radius),e->target(p,e)&&p.distanceToSqr(e)<=radius*radius&&(!visible||p.hasLineOfSight(e)));
 }
 static boolean armored(Plantz.Plant p, DamageSource s,float damage){
  if(shell(p.getType())||p.owner==null||s.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY))return false;
  var armor=p.level().getEntitiesOfClass(Plantz.Plant.class,p.getBoundingBox().inflate(.12),a->a!=p&&a.isAlive()&&shell(a.getType())&&p.getUUID().equals(a.attachment));
  return !armor.isEmpty()&&armor.get(0).hurt(s,damage);
 }
 static boolean tick(Plantz.Plant p,ServerLevel l){
  var k=byType.get(p.getType());if(k==null)return false;
  if(k==Kind.PUMPKIN){
   if(p.attachment!=null&&l.getEntity(p.attachment) instanceof Plantz.Plant protectedPlant&&protectedPlant.isAlive())p.setPos(protectedPlant.position());
   return true;
  }
  if(k==Kind.BEAN){
   
   var sleeping=l.getEntitiesOfClass(Plantz.Plant.class,p.getBoundingBox().inflate(1,2,1),a->night(a)&&!ExtraPlants.awake(a)&&Objects.equals(p.owner,a.owner));
   if(sleeping.isEmpty()){p.actionTicks=0;p.animation(0,-1);return true;}
   if(p.action()!=PlantMotion.NORMAL){p.actionTicks=0;p.motion.begin(p,PlantMotion.NORMAL);}
   if(p.actionTicks++<9)return true;
   sleeping.stream().min(Comparator.comparingDouble(p::distanceToSqr)).ifPresent(a->{a.applyCoffee(24000);l.sendParticles(ParticleTypes.HAPPY_VILLAGER,a.getX(),a.getY(0.5),a.getZ(),12,.2,.3,.2,.02);p.discard();});
   return true;
  }
  if(k==Kind.GRAVE){
   var at=Progression.plantGround(p);
   if(p.owner!=null&&grave(l.getBlockState(at))){
    if(p.action()!=PlantMotion.DIG)p.animation(PlantMotion.DIG,l.getGameTime()-Math.min(p.actionTicks,37));
    if(++p.actionTicks<37)return true;
    l.destroyBlock(at,false,p);
    var params=new LootParams.Builder(l).withParameter(LootContextParams.ORIGIN,p.position()).create(LootContextParamSets.CHEST);
    l.getServer().getLootData().getLootTable(new ResourceLocation("plantz","chests/gravestone_treasure")).getRandomItems(params).forEach(p::spawnAtLocation);p.discard();
   }return true;
  }
  if(k.night&&!ExtraPlants.awake(p))return true;
  if(k==Kind.SCAREDY){
   if(!hostile(l,p,3.5,false).isEmpty()){
    p.motion.cancel(p);
    if(p.getExtraStage()!=1||p.action()!=PlantMotion.HIDE)p.motion.begin(p,PlantMotion.HIDE);
    p.setExtraStage(1);
    if(p.actionTicks>0)p.actionTicks--;
    return true;
   }
   if(p.getExtraStage()!=0){p.setExtraStage(0);p.motion.begin(p,PlantMotion.RISE);p.actionTicks=Math.max(12,p.actionTicks);}
  }
  int delay=switch(k){
   case KERNEL,MELON,WINTER,CABBAGE,FUME->12;
   case ICE->10;
   case DOOM->18;
   case CHOMPER->8;
   case REED,SCAREDY->6;
   case CHOY->4;
   case CACTUS->5;
   default->3;
  };
  if(!p.motion.search(p,delay))return true;
  var candidates=hostile(l,p,k==Kind.ICE||k==Kind.DOOM?4:k.range,true);if(candidates.isEmpty()){p.motion.cancel(p);return true;}
  var order=Comparator.<LivingEntity>comparingDouble(p::distanceToSqr);
  var mark=candidates.stream().filter(p.motion::locked).findFirst().orElseGet(()->
      (k==Kind.CACTUS?candidates.stream().max(order):candidates.stream().min(order)).orElseThrow());
  if(!p.motion.ready(p,mark,delay))return true;
  p.actionTicks=k.interval;
  switch(k){
   case ICE,DOOM -> {
    for(var z:hostile(l,p,k.range,k==Kind.DOOM)){
     float power=k==Kind.ICE?2:(float)(90*Math.max(.2,1-Math.sqrt(p.distanceToSqr(z))/7));
     if(z.hurt(l.damageSources().mobAttack(p),power)&&k==Kind.ICE)z.addEffect(new MobEffectInstance(frozen.get(),260));
    }
    l.sendParticles(k==Kind.ICE?ParticleTypes.SNOWFLAKE:ParticleTypes.EXPLOSION_EMITTER,p.getX(),p.getY(.6),p.getZ(),k==Kind.ICE?65:3,2,.4,2,.08);
    p.playSound(k==Kind.ICE?SoundEvents.PLAYER_HURT_FREEZE:SoundEvents.DRAGON_FIREBALL_EXPLODE,1,.8f);
    if(k==Kind.DOOM)p.discard();
   }
   case REED -> {
    mark.addEffect(new MobEffectInstance(Plantz.ELECTRIFIED.get(),100,1),p);
    mark.hurt(CombatEffects.source(l,Plantz.ElectricType.PLANT.damageKey,p,p),k.damage);
    CombatEffects.arc(l,p.getEyePosition(),mark.getEyePosition());p.playSound(Plantz.ZAP_SOUND.get(),1,1);
   }
   case FUME -> {
    var from=p.getEyePosition();var axis=mark.getEyePosition().subtract(from).normalize();
    for(var z:candidates){var rel=z.getEyePosition().subtract(from);double along=rel.dot(axis);
     if(along>=0&&along<=8&&rel.subtract(axis.scale(along)).lengthSqr()<=1.25){
      z.hurt(l.damageSources().mobAttack(p),k.damage);z.addEffect(new MobEffectInstance(MobEffects.POISON,100,1));}
    }
    for(int i=1;i<=8;i++){var at=from.add(axis.scale(i));l.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR,at.x,at.y,at.z,6,.22,.22,.22,.025);}
   }
   case CHOMPER -> {
    boolean swallow=mark.getBbWidth()<=1&&mark.getBbHeight()<=2.05&&!(mark instanceof LateZombie z&&z.boss())&&!(mark instanceof AllStar a&&a.giga());
    if(mark.hurt(l.damageSources().mobAttack(p),swallow?Math.max(160,mark.getHealth()*8):k.damage)&&swallow&&!mark.isAlive()){p.actionTicks=700;p.animation(PlantMotion.CHEW,p.started());}
   }
   case CHOY -> {
    mark.hurt(l.damageSources().mobAttack(p),k.damage);
    if(p.action()==PlantMotion.UPPERCUT){for(var z:hostile(l,p,2.5,true))if(z!=mark)z.hurt(l.damageSources().mobAttack(p),7);p.actionTicks=50;}
   }
   default -> shoot(p,l,k,mark);
  }
  return true;
 }
 enum Ammo{
  CAB(Items.BEETROOT,1.5f,true),KERNEL(Items.WHEAT_SEEDS,1.25f,true),BUTTER(Items.HONEYCOMB,3.5f,true),MELON(Items.MELON,4.5f,true),
  WINTER(Items.PACKED_ICE,3,true),NEEDLE(Items.POINTED_DRIPSTONE,1.5f,false),SPORE(Items.BROWN_MUSHROOM,.5f,false),SCARED(Items.BROWN_MUSHROOM,1,false);
  final Item icon;final float damage;final boolean lob;
  Ammo(Item icon,float damage,boolean lob){this.icon=icon;this.damage=damage;this.lob=lob;}
 }
 private static void shoot(Plantz.Plant p,ServerLevel l,Kind k,LivingEntity mark){
  var a=switch(k){case CABBAGE->Ammo.CAB;case KERNEL->p.action()==PlantMotion.BUTTER?Ammo.BUTTER:Ammo.KERNEL;
   case MELON->Ammo.MELON;case WINTER->Ammo.WINTER;case CACTUS->Ammo.NEEDLE;case SCAREDY->Ammo.SCARED;default->Ammo.SPORE;};
  var s=projectiles.get().create(l);if(s==null)return;
  s.setup(a,p);
  double height=switch(a){
   case CAB->1.68;case KERNEL,BUTTER->1.41;case MELON,WINTER->1.27;
   case SPORE->.16;case SCARED->.35;case NEEDLE->.8;
  };
  // Distances match the model payload or the end of the barrel at release.
  double reach=switch(a){
   case CAB->1.33;case KERNEL,BUTTER->1.65;case MELON,WINTER->1.12;
   case SPORE,SCARED->.30;case NEEDLE->.77;
  };
  s.setPos(PlantMotion.origin(p,mark,reach,height));
  var diff=mark.position().add(0,mark.getBbHeight()*.55,0).subtract(s.position());
  if(a.lob){double time=Math.max(14,Math.ceil(diff.horizontalDistance()/.65));
   // Vanilla integrates horizontal drag before the next tick, then subtracts gravity.
   double travel=(1-Math.pow(.99,time))/.01;
   s.setDeltaMovement(diff.x/travel,(diff.y+3*(time-travel))/travel,diff.z/travel);}
  else s.shoot(diff.x,diff.y,diff.z,1.5f,0);
  l.addFreshEntity(s);p.playSound(SoundEvents.SNOWBALL_THROW,.65f,1.05f);
 }
 public static final class Shot extends ThrowableItemProjectile{
  private static final EntityDataAccessor<Integer> AMMO=SynchedEntityData.defineId(Shot.class,EntityDataSerializers.INT);
  private final Set<UUID> seen=new HashSet<>();
  Shot(EntityType<? extends Shot> t,Level l){super(t,l);}
  @Override protected void defineSynchedData(){super.defineSynchedData();entityData.define(AMMO,0);}
  Ammo ammo(){return Ammo.values()[Math.max(0,Math.min(entityData.get(AMMO),Ammo.values().length-1))];}
  void setup(Ammo a,Plantz.Plant p){entityData.set(AMMO,a.ordinal());setNoGravity(!a.lob);setItem(new ItemStack(a.icon));setOwner(p);}
  @Override protected Item getDefaultItem(){return Items.BEETROOT;}
  @Override protected float getGravity(){return .03f;}
  @Override protected boolean canHitEntity(Entity e){return !(e instanceof Plantz.Plant)&&!(e instanceof LivingEntity a&&CombatEffects.hypnotized(a))&&!seen.contains(e.getUUID())&&super.canHitEntity(e);}
  @Override protected void onHitEntity(EntityHitResult hit){
   if(!(level() instanceof ServerLevel l)||!(hit.getEntity() instanceof LivingEntity victim)||!(getOwner() instanceof Plantz.Plant p)||!target(p,victim))return;
   var a=ammo();
   seen.add(victim.getUUID());victim.hurt(l.damageSources().thrown(this,p),a.damage);
   if(a==Ammo.SPORE||a==Ammo.SCARED)victim.addEffect(new MobEffectInstance(MobEffects.POISON,50));
   if(a==Ammo.BUTTER)victim.addEffect(new MobEffectInstance(buttered.get(),100));
   if(a==Ammo.MELON||a==Ammo.WINTER||a==Ammo.BUTTER)for(var e:l.getEntitiesOfClass(LivingEntity.class,victim.getBoundingBox().inflate(2.5),z->z!=victim&&z.distanceToSqr(victim)<=6.25&&target(p,z))){
    e.hurt(l.damageSources().thrown(this,p),a==Ammo.BUTTER?1:a.damage*.5f);
    if(a==Ammo.WINTER)e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,150,1));
   }
   if(a==Ammo.WINTER)victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,150,1));
  }
  @Override protected void onHit(HitResult hit){super.onHit(hit);if(!level().isClientSide&&(!(hit instanceof EntityHitResult)||ammo()!=Ammo.NEEDLE||seen.size()>=5))discard();}
  @Override public void tick(){super.tick();if(!level().isClientSide&&tickCount>125)discard();}
  @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);n.putInt("GardenAmmo",entityData.get(AMMO));var list=new net.minecraft.nbt.ListTag();for(var id:seen)list.add(net.minecraft.nbt.NbtUtils.createUUID(id));n.put("GardenHits",list);}
  @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);entityData.set(AMMO,n.getInt("GardenAmmo"));seen.clear();for(var tag:n.getList("GardenHits",net.minecraft.nbt.Tag.TAG_INT_ARRAY))seen.add(net.minecraft.nbt.NbtUtils.loadUUID(tag));}
 }
}
