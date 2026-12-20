// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.*;
import net.minecraftforge.event.entity.*;
import net.minecraftforge.registries.*;

final class GardenRoster {
 static final RegistryObject<EntityType<Plantz.Plant>> MARIGOLD=plant("marigold",.7f,.94f,MobCategory.AMBIENT);
 static final RegistryObject<EntityType<Plantz.Plant>> NUT=plant("explode_o_nut",1,1.125f,MobCategory.AMBIENT);
 static final RegistryObject<EntityType<Plantz.Plant>> SEA=plant("seashroom",.5f,.5f,MobCategory.WATER_AMBIENT);
 static final RegistryObject<EntityType<Plantz.Plant>> KELP=plant("tanglekelp",1,.4f,MobCategory.WATER_AMBIENT);
 static final RegistryObject<EntityType<WaterSpore>> SPORE=Plantz.MOBS.register("water_spore",()->EntityType.Builder.<WaterSpore>of(WaterSpore::new,MobCategory.MISC).sized(.2f,.2f).clientTrackingRange(6).updateInterval(2).build("plantz:water_spore"));
 static final RegistryObject<Item> SPORE_MODEL=Plantz.ITEMS.register("water_spore",()->new Item(new Item.Properties()));
 static final RegistryObject<Block> GNOME=Plantz.BLOCKS.register("golden_garden_gnome",()->new Block(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().strength(.7f).noOcclusion()){
  @Override public net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState s,BlockGetter l,BlockPos p,net.minecraft.world.phys.shapes.CollisionContext c){return box(4,0,4,12,12,12);}
 });
 static final RegistryObject<Item> GNOME_ITEM=Plantz.ITEMS.register("golden_garden_gnome",()->new BlockItem(GNOME.get(),new Item.Properties()));
 static final String[] COLORS={"none","orange","magenta","light_blue","yellow","lime","pink","gray","light_gray","cyan","purple","blue","brown","green","red","black","rainbow","flowey","white"};
 static final RegistryObject<MobEffect> TANGLED=Plantz.EFFECTS.register("tangled",()->new MobEffect(MobEffectCategory.HARMFUL,0x354023){}
  .addAttributeModifier(Attributes.MOVEMENT_SPEED,"bf549851-c30b-4cb0-a77e-ef9b34e4f0a0",-1,AttributeModifier.Operation.MULTIPLY_BASE)
  .addAttributeModifier(Attributes.FLYING_SPEED,"bf549851-c30b-4cb0-a77e-ef9b34e4f0a0",-1,AttributeModifier.Operation.MULTIPLY_BASE)
  .addAttributeModifier(Attributes.ATTACK_DAMAGE,"08d6acf0-4acd-4ced-8cf5-b0dbc7335e9e",-1,AttributeModifier.Operation.MULTIPLY_BASE)
  .addAttributeModifier(Attributes.FOLLOW_RANGE,"08d6acf0-4acd-4ced-8cf5-b0dbc7335e9e",-1,AttributeModifier.Operation.MULTIPLY_BASE));
 private static final int KELP_PULL_BASE=130, KELP_PULL_VARIATION=30, KELP_RESOLVE_WINDOW=20;
 private static final String KELP_PULL_TICKS="KelpPullTicks", KELP_PULL_TARGET="KelpPullTarget";
 private GardenRoster(){}
 static void init(){}
 private static RegistryObject<EntityType<Plantz.Plant>> plant(String id,float w,float h,MobCategory cat){return Plantz.MOBS.register(id,()->EntityType.Builder.<Plantz.Plant>of(Plantz.Plant::new,cat).sized(w,h).clientTrackingRange(8).build("plantz:"+id));}
 static boolean water(EntityType<?> t){return t==SEA.get()||t==KELP.get();}
 static boolean inWater(BlockGetter l,BlockPos p){return l.getFluidState(p).is(FluidTags.WATER);}
 static boolean aquaticRoot(Plantz.Plant p){return water(p.getType())&&(inWater(p.level(),p.blockPosition())||Progression.onFarm(p));}
 static int cost(EntityType<?> t){return t==SEA.get()?0:t==KELP.get()?2:t==MARIGOLD.get()||t==NUT.get()?5:-1;}
 static int color(String n){for(int i=0;i<COLORS.length;i++)if(COLORS[i].equals(n))return i;return 0;}
 static String color(Plantz.Plant p){return COLORS[Mth.clamp(p.getExtraStage(),0,COLORS.length-1)];}
 static ItemStack retain(Plantz.Plant p,ItemStack s){if(p.getType()==MARIGOLD.get())s.getOrCreateTag().putString("PlantColor",color(p));return s;}
 static void attributes(EntityAttributeCreationEvent e){
  e.put(MARIGOLD.get(),attrs(16,0,0,0,0).build());e.put(NUT.get(),attrs(50,57,0,8,5).build());
  e.put(SEA.get(),attrs(12,.5,10,0,0).build());e.put(KELP.get(),attrs(25,.75,5.75,0,0).build());
 }
 static AttributeSupplier.Builder attrs(double hp,double damage,double range,double armor,double toughness){
  return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,hp).add(Attributes.ATTACK_DAMAGE,damage).add(Attributes.FOLLOW_RANGE,range)
   .add(Attributes.ARMOR,armor).add(Attributes.ARMOR_TOUGHNESS,toughness).add(Attributes.MOVEMENT_SPEED,0).add(Attributes.KNOCKBACK_RESISTANCE,1);
 }
 static void placements(SpawnPlacementRegisterEvent e){
  for(var entry:List.of(SEA,KELP)){
   e.register(entry.get(),SpawnPlacements.Type.IN_WATER,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,(t,l,reason,p,r)->{
    if(!inWater(l,p))return false;
    var surface=p.atY(l.getHeight(Heightmap.Types.WORLD_SURFACE,p.getX(),p.getZ()));
    boolean spaced=l.getEntitiesOfClass(Plantz.Plant.class,new AABB(surface).inflate(42),q->q.tickCount>0).isEmpty();
    return (spaced||reason==MobSpawnType.SPAWNER&&r.nextFloat()<.6f)&&r.nextFloat()<(entry==SEA?.25f:.1f)*(l.getLevel().isRaining()?2.25f:1f);
   },SpawnPlacementRegisterEvent.Operation.REPLACE);
  }
 }
 static void floatPlant(Plantz.Plant p){
  if(!water(p.getType())||p.isPassenger())return;
  var wet=inWater(p.level(),p.blockPosition());
  if(p.isNoGravity()!=wet)p.setNoGravity(wet);
  if(wet)p.setDeltaMovement(p.getDeltaMovement().multiply(.65,0,.65));
 }
 static void saveKelpPull(Plantz.Plant p,CompoundTag n){
  if(p.getExtraStage()>0&&p.kelpPullTarget!=null){
   n.putInt(KELP_PULL_TICKS,p.getExtraStage());
   n.putUUID(KELP_PULL_TARGET,p.kelpPullTarget);
  }
 }
 static void loadKelpPull(Plantz.Plant p,CompoundTag n){
  int left=Mth.clamp(n.getInt(KELP_PULL_TICKS),0,KELP_PULL_BASE+KELP_PULL_VARIATION-1);
  p.kelpPullTarget=left>0&&n.hasUUID(KELP_PULL_TARGET)?n.getUUID(KELP_PULL_TARGET):null;
  p.kelpTargetMissingTicks=0;
  p.setExtraStage(p.kelpPullTarget==null?0:left);
 }
 private static void endKelpPull(Plantz.Plant p){
  p.kelpPullTarget=null;
  p.kelpTargetMissingTicks=0;
  p.setExtraStage(0);
  if(p.getTarget()!=null)p.setTarget(null);
 }
 static boolean tick(Plantz.Plant p,ServerLevel l){
  var type=p.getType();if(type==MARIGOLD.get()||type==NUT.get())return true;
  if(!water(type))return false;
  if(type==SEA.get()){
   if(!ExtraPlants.awake(p))return true;
   if(!p.motion.search(p,3))return true;
   var target=RosterPlants.hostile(l,p,10,true).stream().min(Comparator.comparingDouble(a->p.motion.locked(a)?-1:p.distanceToSqr(a))).orElse(null);
   if(!p.motion.ready(p,target,3))return true;
   var spore=SPORE.get().create(l);if(spore==null)return true;
   spore.setOwner(p);spore.setPos(PlantMotion.origin(p,target,.31,.15));
   spore.shoot(target.getX()-spore.getX(),target.getY(.4)-spore.getY(),target.getZ()-spore.getZ(),.72f,0);
   l.addFreshEntity(spore);p.actionTicks=GardenTiers.delay(p,20);return true;
  }
  int left=p.getExtraStage();
  if(left>0){
   // Resolve by UUID in this level, not by the transient vanilla AI target.
   var linked=p.kelpPullTarget==null?null:l.getEntity(p.kelpPullTarget);
   if(linked==null){
    // Neighboring entity chunks may join a few ticks after the kelp does.
    if(left<=1||p.kelpPullTarget==null||++p.kelpTargetMissingTicks>=KELP_RESOLVE_WINDOW)endKelpPull(p);
    else p.setExtraStage(left-1);
    return true;
   }
   if(!(linked instanceof LivingEntity target)||!kelpTarget(p,target)){endKelpPull(p);return true;}
   p.kelpTargetMissingTicks=0;
   if(left<=1)endKelpPull(p);else p.setExtraStage(left-1);
   if(p.hurtTime>0)return true;
   p.motion.aim(p,target);
   Vec3 pull=p.position().add(0,p.getBbHeight()*.5,0).subtract(target.position().add(0,target.getBbHeight()*.5,0));
   double d=pull.lengthSqr();if(d<=1||d>5.75*5.75)return true;
   var v=pull.normalize().scale(Mth.clamp(.35/d,.005,.03));target.setDeltaMovement(target.getDeltaMovement().add(v));target.hurtMarked=true;
   if(p.tickCount%4==0)l.sendParticles(ParticleTypes.HAPPY_VILLAGER,target.getX(),target.getY(.4),target.getZ(),1,.16,.14,.16,.006);
   return true;
  }
  if(p.actionTicks>0){p.actionTicks--;return true;}
  var target=l.getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(4.5),a->kelpTarget(p,a)&&p.hasLineOfSight(a)&&p.distanceToSqr(a)<=20.25&&!hasOtherKelpPull(l,p,a)).stream().min(Comparator.comparingDouble(a->p.distanceToSqr(a))).orElse(null);
  if(target==null)return true;
  p.setTarget(target);p.motion.aim(p,target);
  if(target.hurt(damage(l,p,p),.75f)){
   p.kelpPullTarget=target.getUUID();p.kelpTargetMissingTicks=0;
   p.setExtraStage(KELP_PULL_BASE+p.getRandom().nextInt(KELP_PULL_VARIATION));target.addEffect(new MobEffectInstance(TANGLED.get(),GardenTiers.special(p,80)),p);p.playSound(SoundEvents.GLOW_SQUID_SQUIRT,1,1);}
  p.actionTicks=10;return true;
 }
 private static boolean hasOtherKelpPull(ServerLevel l,Plantz.Plant p,LivingEntity target){
  // Vanilla's last attacker does not survive restart; a nearby saved pull still claims this target.
  return !l.getEntitiesOfClass(Plantz.Plant.class,target.getBoundingBox().inflate(5.75),
   q->q!=p&&q.isAlive()&&q.kelpPullTarget!=null&&q.kelpPullTarget.equals(target.getUUID())&&q.getExtraStage()>0
    &&q.distanceToSqr(target)<=5.75*5.75).isEmpty();
 }
 static boolean kelpTarget(Plantz.Plant p,LivingEntity a){
  if(!a.isAlive()||a instanceof Plantz.Plant||CombatEffects.hypnotized(a))return false;
  if(a instanceof Player player)return p.owner==null&&!player.isSpectator()&&!player.getAbilities().instabuild;
  var last=a.getLastHurtByMob();
  return !(last!=null&&last!=p&&last.getType()==KELP.get())&&(a instanceof Zombie||p.owner!=null&&a instanceof Enemy);
 }
 static DamageSource damage(ServerLevel l,Entity direct,Plantz.Plant p){return new DamageSource(l.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(Plantz.PLANT_DAMAGE),direct,p);}
 static boolean onDeath(Plantz.Plant p,DamageSource cause){
  if(p.getType()!=NUT.get()||cause.getDirectEntity()==null||!(p.level() instanceof ServerLevel l))return false;
  explode(p,l);
  return true;
 }
 static void explode(Plantz.Plant p,ServerLevel l){
  if(p.isRemoved())return;
  for(var a:RosterPlants.hostile(l,p,4,false))a.hurt(damage(l,p,p),(float)p.getAttributeValue(Attributes.ATTACK_DAMAGE));
  l.sendParticles(ParticleTypes.EXPLOSION_EMITTER,p.getX(),p.getY(.5),p.getZ(),2,.2,.15,.2,.02);
  p.playSound(SoundEvents.GENERIC_EXPLODE,4,.7f);p.discard();
 }
 static final class WaterSpore extends ThrowableItemProjectile {
  WaterSpore(EntityType<? extends WaterSpore> t,Level l){super(t,l);}
  @Override protected Item getDefaultItem(){return SPORE_MODEL.get();}
  @Override protected float getGravity(){return .03f;}
  @Override protected boolean canHitEntity(Entity a){return !(a instanceof Plantz.Plant)&&!(a instanceof LivingEntity l&&CombatEffects.hypnotized(l))&&super.canHitEntity(a);}
  @Override protected void onHitEntity(EntityHitResult hit){
   if(level() instanceof ServerLevel l&&getOwner() instanceof Plantz.Plant p&&hit.getEntity() instanceof LivingEntity a&&RosterPlants.target(p,a))a.hurt(damage(l,this,p),.5f);
  }
  @Override protected void onHit(HitResult hit){
   super.onHit(hit);if(level() instanceof ServerLevel l){l.sendParticles(ParticleTypes.SPLASH,getX(),getY(),getZ(),4,.1,.1,.1,.1);playSound(SoundEvents.AXOLOTL_SPLASH,1,1);discard();}
  }
  @Override public void tick(){
   super.tick();if(isInWater())setDeltaMovement(getDeltaMovement().multiply(1.25,1.25,1.25));
   if(level().isClientSide)level().addParticle(ParticleTypes.BUBBLE_POP,getX(),getY(),getZ(),0,0,0);
   else if(tickCount>110)discard();
  }
 }
}

