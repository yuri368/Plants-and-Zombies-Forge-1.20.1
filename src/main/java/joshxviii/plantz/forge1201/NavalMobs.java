// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.*;

@Mod.EventBusSubscriber(modid="plantz",bus=Mod.EventBusSubscriber.Bus.MOD)
final class NavalMobs {
 static final RegistryObject<EntityType<Yeti>> YETI=z("zombie_yeti",Yeti::new,1.5625f,3.25f);
 static final RegistryObject<EntityType<Digger>> GRAVE_DIGGER=z("grave_digger",Digger::new,.63f,1.95f);
 static final RegistryObject<EntityType<Bat>> ZOMBAT=z("zombat",Bat::new,.5f,.9f);
 static final RegistryObject<EntityType<Baron>> BARON=z("baron_von_bats",Baron::new,.6f,1.95f);
 static final RegistryObject<EntityType<Pirate>> PIRATE=z("pirate_captain",Pirate::new,.6f,1.95f);
 static final RegistryObject<EntityType<Ghost>> PIRATE_GHOST=z("pirate_captain_ghost",Ghost::new,.6f,1.95f);
 static final RegistryObject<EntityType<Powder>> POWDER=Plantz.MOBS.register("powder_snow_chunk",()->EntityType.Builder.<Powder>of(Powder::new,MobCategory.MISC).sized(.25f,.25f).clientTrackingRange(6).updateInterval(5).build("plantz:powder_snow_chunk"));
 static final RegistryObject<Item> BARON_STAFF=Plantz.ITEMS.register("baron_staff",()->new Staff(new Item.Properties().durability(420)));
 static final RegistryObject<SoundEvent> YETI_SOUND=sound("entity.zombie_yeti.ambient"), PIRATE_SOUND=sound("entity.pirate_captain.ambient"), GHOST_SOUND=sound("entity.pirate_captain_ghost.ambient");
 static <T extends LateZombie> RegistryObject<EntityType<T>> z(String id,EntityType.EntityFactory<T> ctor,float width,float height){
  return Plantz.MOBS.register(id,()->EntityType.Builder.<T>of(ctor,MobCategory.MONSTER).sized(width,height).clientTrackingRange(8).build("plantz:"+id));
 }
 static RegistryObject<SoundEvent> sound(String id){return Plantz.SOUNDS.register(id,()->SoundEvent.createVariableRangeEvent(new ResourceLocation("plantz",id)));}
 static void bootstrap() {}
 @SubscribeEvent static void attributes(EntityAttributeCreationEvent e){
  e.put(YETI.get(),LateZombie.stats(120,2,13,.27).add(Attributes.KNOCKBACK_RESISTANCE,.5).build());
  e.put(GRAVE_DIGGER.get(),LateZombie.stats(30,2,2.5,.22).add(Attributes.FOLLOW_RANGE,32).build());
  e.put(ZOMBAT.get(),LateZombie.stats(20,2,2,.25).add(Attributes.FOLLOW_RANGE,24).add(Attributes.FLYING_SPEED,.39).build());
  e.put(BARON.get(),LateZombie.stats(450,10,7,.21).add(Attributes.KNOCKBACK_RESISTANCE,.3).build());
  e.put(PIRATE.get(),LateZombie.stats(80,4,6,.21).build());
  e.put(PIRATE_GHOST.get(),LateZombie.stats(50,2,6,.25).add(Attributes.FOLLOW_RANGE,100).build());
 }
 @SubscribeEvent static void creative(net.minecraftforge.event.BuildCreativeModeTabContentsEvent e){if(e.getTabKey()==CreativeModeTabs.COMBAT)e.accept(BARON_STAFF.get());}
 static void freezeMotion(Mob mob) { mob.getNavigation().stop(); var v=mob.getDeltaMovement();mob.setDeltaMovement(0,v.y,0); }
 static void chill(LivingEntity e,int t){e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,t,1));e.setTicksFrozen(Math.max(e.getTicksFrozen(),t));}
 static void beam(ServerLevel l,LivingEntity caster,Vec3 desired){
  var start=caster.getEyePosition().add(caster.getLookAngle().scale(.1));
  var end=start.add(desired.subtract(start).normalize().scale(14));
  end=l.clip(new ClipContext(start,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,caster)).getLocation();
  Vec3 finalEnd=end;
  for(var v:l.getEntitiesOfClass(LivingEntity.class,new AABB(start,end).inflate(.5),e->e!=caster&&e.isAlive()&&e.getBoundingBox().inflate(.2).clip(start,finalEnd).isPresent()))
   if(!(caster instanceof Baron b)||b.legalTarget(v))v.hurt(l.damageSources().indirectMagic(caster,caster),7);
  CombatEffects.arc(l,start,end);caster.playSound(Plantz.ZAP_SOUND.get(),.85f,1.15f);
 }
 static class Staff extends Item {
  Staff(Properties p){super(p);}
  @Override public UseAnim getUseAnimation(ItemStack s){return UseAnim.BOW;}
  @Override public int getUseDuration(ItemStack s){return 8;}
  @Override public InteractionResultHolder<ItemStack> use(Level l,net.minecraft.world.entity.player.Player p,InteractionHand h){p.startUsingItem(h);return InteractionResultHolder.consume(p.getItemInHand(h));}
  @Override public ItemStack finishUsingItem(ItemStack s,Level l,LivingEntity e){
   if(l instanceof ServerLevel sl){beam(sl,e,e.getEyePosition().add(e.getLookAngle().scale(14)));s.hurtAndBreak(1,e,b->b.broadcastBreakEvent(b.getUsedItemHand()));}
   return s;
  }
 }
 static final class Powder extends ThrowableItemProjectile {
  Powder(EntityType<? extends Powder> t,Level l){super(t,l);}
  @Override protected Item getDefaultItem(){return Items.POWDER_SNOW_BUCKET;}
  @Override protected void onHitEntity(EntityHitResult e){
   if(level() instanceof ServerLevel l&&e.getEntity() instanceof LivingEntity v){v.hurt(l.damageSources().thrown(this,getOwner()),5);chill(v,80);}
  }
  @Override protected void onHit(HitResult hit){
   super.onHit(hit);if(!(level() instanceof ServerLevel l))return;
   l.sendParticles(ParticleTypes.SNOWFLAKE,getX(),getY(),getZ(),60,.22,.2,.22,.12);
   l.playSound(null,blockPosition(),SoundEvents.POWDER_SNOW_BREAK,SoundSource.HOSTILE,1.2f,.8f);
   l.explode(this,getX(),getY(),getZ(),1f,Level.ExplosionInteraction.NONE);discard();
  }
  @Override public void tick(){super.tick();if(!level().isClientSide&&tickCount>100)discard();}
 }
 static final class Yeti extends LateZombie {
  int snowDelay=35;
  Yeti(EntityType<? extends Yeti> t,Level l){super(t,l);xpReward=25;setMaxUpStep(1);}
  static boolean coldHabitat(EntityType<Yeti> type,ServerLevelAccessor l,MobSpawnType why,BlockPos p,RandomSource random){
   if(l.getDifficulty()==Difficulty.PEACEFUL)return false;
   var b=l.getBlockState(p.below());return (p.getY()>l.getSeaLevel()&&(b.is(Blocks.SNOW_BLOCK)||b.is(Blocks.POWDER_SNOW)||b.is(Blocks.SNOW)))||LateZombie.natural(type,l,why,p,random);
  }
  @Override protected SoundEvent getAmbientSound(){return YETI_SOUND.get();}
  @Override public boolean doHurtTarget(Entity e){boolean hit=super.doHurtTarget(e);if(hit&&e instanceof LivingEntity a&&random.nextBoolean())chill(a,80);return hit;}
  @Override public void aiStep(){
   super.aiStep();if(!(level() instanceof ServerLevel l)||!isAlive()||isNoAi())return;
   if(action()==7&&age()<20)age(age()+1);else if(action()==7)action(0,0);
   if(--snowDelay>0)return;var x=getTarget();
   if(x==null||!legalTarget(x)||distanceToSqr(x)<=42.25||distanceToSqr(x)>256||!hasLineOfSight(x))return;
   var path=getNavigation().getPath();
   if(path!=null&&path.canReach()||random.nextFloat()>=.25f)return;
   throwSnow(l,x);snowDelay=35;
  }
  void throwSnow(ServerLevel l,LivingEntity target){
   var p=POWDER.get().create(l);if(p==null)return;
   p.setOwner(this);var origin=getEyePosition().add(0,-.25,0);p.setPos(origin);var aim=target.getEyePosition().subtract(origin);
   p.shoot(aim.x,aim.y+aim.horizontalDistance()*.13,aim.z,1f,1.2f);
   l.addFreshEntity(p);swing(InteractionHand.MAIN_HAND);action(7,1);
  }
  @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor l,DifficultyInstance d,MobSpawnType why,SpawnGroupData g,CompoundTag n){
   var result=super.finalizeSpawn(l,d,why,g,n);if(why==MobSpawnType.CONVERSION)return result;
   if(random.nextFloat()<.06f&&getItemBySlot(EquipmentSlot.HEAD).isEmpty())setItemSlot(EquipmentSlot.HEAD,new ItemStack(Items.BUCKET));
   if(random.nextFloat()<.005f&&l instanceof ServerLevel sl){
    var bear=EntityType.POLAR_BEAR.create(sl);if(bear!=null){bear.moveTo(getX(),getY(),getZ(),getYRot(),0);bear.finalizeSpawn(l,d,MobSpawnType.JOCKEY,null,null);if(l.addFreshEntity(bear))startRiding(bear,true);}
   }
   return result;
  }
 }
 static final class Digger extends LateZombie {
  int dug,limit=2,wait=40+random.nextInt(60),flee;
  Digger(EntityType<? extends Digger> t,Level l){super(t,l);}
  @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor l,DifficultyInstance d,MobSpawnType why,SpawnGroupData g,CompoundTag n){
   var result=super.finalizeSpawn(l,d,why,g,n);setCanBreakDoors(true);setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.STONE_SHOVEL));setDropChance(EquipmentSlot.MAINHAND,0);limit=2+random.nextInt(4);return result;
  }
  @Override public void aiStep(){
   super.aiStep();if(!(level() instanceof ServerLevel l)||!isAlive()||isNoAi())return;var x=getTarget();
   if(action()==8){freezeMotion(this);age(age()+1);if(age()==33)plantStone(l,x);if(age()==28||age()==42)playSound(SoundEvents.ROOTED_DIRT_BREAK,1,.9f);if(age()>=80){action(0,0);wait=260+random.nextInt(160);}return;}
   if(x==null||!legalTarget(x))return;
   if(dug>=limit){if(++flee>60&&flee%10==1){var away=position().subtract(x.position()).multiply(1,0,1).normalize().scale(7);getNavigation().moveTo(getX()+away.x,getY(),getZ()+away.z,1.18);}return;}
   if(distanceToSqr(x)<196&&l.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)&&getMainHandItem().is(net.minecraft.tags.ItemTags.SHOVELS)&&--wait<=0){lookAt(x,180,180);action(8,0);}
  }
  boolean plantStone(ServerLevel l,LivingEntity target){
   var block=ForgeRegistries.BLOCKS.getValue(new ResourceLocation("plantz","gravestone"));
   if(block==null||block==Blocks.AIR||!l.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING))return false;
   var direction=(target!=null?target.position().subtract(position()):getLookAngle()).multiply(1,0,1).normalize();
   var p=BlockPos.containing(position().add(direction));
   if(!l.hasChunkAt(p)||!l.getBlockState(p).isAir()||!l.getBlockState(p.below()).isFaceSturdy(l,p.below(),Direction.UP))return false;
   var state=block.defaultBlockState();
   if(state.hasProperty(HorizontalDirectionalBlock.FACING))state=state.setValue(HorizontalDirectionalBlock.FACING,Direction.getNearest(direction.x,0,direction.z));
   if(!l.setBlockAndUpdate(p,state))return false;
   var stone=FallingBlockEntity.fall(l,p,state);stone.setHurtsEntities(2.5f,10);stone.setDeltaMovement(direction.x*.25,.55,direction.z*.25);stone.hasImpulse=true;
   dug++;playSound(SoundEvents.MUDDY_MANGROVE_ROOTS_BREAK,1.4f,.9f);return true;
  }
  @Override public boolean doHurtTarget(Entity e){return action()!=8&&super.doHurtTarget(e);}
  @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);n.putInt("DugGraves",dug);n.putInt("MaxGraves",limit);n.putInt("GraveWait",wait);}
  @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);dug=n.getInt("DugGraves");if(n.contains("MaxGraves"))limit=n.getInt("MaxGraves");if(n.contains("GraveWait"))wait=n.getInt("GraveWait");}
 }

 abstract static class Flight extends LateZombie {
  private int bite;
  Flight(EntityType<? extends Flight> t,Level l){super(t,l);setNoGravity(true);}
  @Override public boolean causeFallDamage(float f,float m,DamageSource src){return false;}
  @Override public void aiStep(){
   super.aiStep();if(!(level() instanceof ServerLevel)||!isAlive()||isNoAi())return;
   setNoGravity(true);getNavigation().stop();if(bite>0)bite--;
   var target=getTarget();if(target==null||!legalTarget(target)){if(tickCount%20==0)setDeltaMovement(getDeltaMovement().scale(.2));return;}
   Vec3 aim=target.getEyePosition().subtract(getEyePosition()).add(0,this instanceof Bat?.35:0,0);
   double size=aim.length();if(size>.2){
    var d=aim.normalize();double speed=this instanceof Bat?.24:.20;
    if(horizontalCollision&&!(this instanceof Ghost))d=d.add(0,.65,0).normalize();
    setDeltaMovement(getDeltaMovement().scale(.4).add(d.scale(speed)));lookAt(target,50,30);
    if(size<1.55&&bite==0){doHurtTarget(target);bite=20;}
   }
  }
 }
 static final class Bat extends Flight {
  static final EntityDataAccessor<Boolean> PRIME=SynchedEntityData.defineId(Bat.class,EntityDataSerializers.BOOLEAN);
  UUID batOwner;
  Bat(EntityType<? extends Bat> t,Level l){super(t,l);xpReward=0;}
  @Override protected void defineSynchedData(){super.defineSynchedData();entityData.define(PRIME,false);}
  boolean prime(){return entityData.get(PRIME);}
  void bind(Baron b,boolean main){batOwner=b.getUUID();entityData.set(PRIME,main);setPersistenceRequired();if(main)setCustomName(b.getCustomName());}
  Baron owner(){return batOwner!=null&&level() instanceof ServerLevel l&&l.getEntity(batOwner) instanceof Baron b?b:null;}
  @Override public Component getTypeName(){return prime()?Component.translatable("entity.plantz.baron_von_bats"):super.getTypeName();}
  @Override public boolean hurt(DamageSource src,float amount){var b=owner();return prime()&&b!=null?b.swarmHurt(src,amount):super.hurt(src,amount);}
  @Override public void heal(float amount){super.heal(amount);var b=owner();if(b!=null)b.heal(amount);}
  @Override public boolean doHurtTarget(Entity e){boolean hit=super.doHurtTarget(e);if(hit)heal(getMaxHealth()*.1f);return hit;}
  @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);if(batOwner!=null)n.putUUID("BaronOwner",batOwner);n.putBoolean("BaronLead",prime());}
  @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);batOwner=n.hasUUID("BaronOwner")?n.getUUID("BaronOwner"):null;entityData.set(PRIME,n.getBoolean("BaronLead"));}
 }
 static final class Ghost extends Flight {
  Ghost(EntityType<? extends Ghost> t,Level l){super(t,l);xpReward=90;noPhysics=true;}
  @Override public boolean hasLineOfSight(Entity other){return true;}
  @Override public void tick(){noPhysics=true;super.tick();}
  @Override protected SoundEvent getAmbientSound(){return GHOST_SOUND.get();}
  @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor l,DifficultyInstance d,MobSpawnType why,SpawnGroupData g,CompoundTag n){
   var result=super.finalizeSpawn(l,d,why,g,n);setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.IRON_SWORD));setDropChance(EquipmentSlot.MAINHAND,0);return result;
  }
 }
 static final class Pirate extends LateZombie {
  int reload=60;boolean converted;
  Pirate(EntityType<? extends Pirate> t,Level l){super(t,l);xpReward=0;}
  @Override protected SoundEvent getAmbientSound(){return PIRATE_SOUND.get();}
  @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor l,DifficultyInstance d,MobSpawnType why,SpawnGroupData g,CompoundTag n){
   var result=super.finalizeSpawn(l,d,why,g,n);setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.CROSSBOW));setDropChance(EquipmentSlot.MAINHAND,0);return result;
  }
  @Override public void aiStep(){
   super.aiStep();if(!(level() instanceof ServerLevel l)||!isAlive()||isNoAi())return;var t=getTarget();
   if(reload>0)reload--;
   if(action()==9){freezeMotion(this);age(age()+1);if(age()==20&&t!=null&&legalTarget(t)&&hasLineOfSight(t))shoot(l,t);if(age()>=26){stopUsingItem();action(0,0);reload=180;}return;}
   if(t==null||!legalTarget(t))return;
   double dist=distanceToSqr(t);if(dist<36&&tickCount%10==0){var back=position().subtract(t.position()).multiply(1,0,1).normalize().scale(5);getNavigation().moveTo(getX()+back.x,getY(),getZ()+back.z,1.06);}
   if(reload==0&&dist<196&&hasLineOfSight(t)&&getMainHandItem().is(Items.CROSSBOW)){lookAt(t,90,90);startUsingItem(InteractionHand.MAIN_HAND);action(9,0);}
  }
  void shoot(ServerLevel l,LivingEntity t){
   ItemStack ammo=new ItemStack(Items.FIREWORK_ROCKET);
   var fireworks=ammo.getOrCreateTagElement("Fireworks");fireworks.putByte("Flight",(byte)2);
   int[][] colors={{0xff8c00,0xff5f17,0xffffff,0xff8e00},{0xff9adb,0xff00d5,0xb228ff,0xff9adb},{0x1cff68,0xd8ff7e,0xffffff,0x1cff68}};
   var explosions=new ListTag();int color=random.nextInt(3);
   for(int c:colors[color]){var n=new CompoundTag();n.putByte("Type",(byte)(color==2?4:color==1?2:1));n.putIntArray("Colors",new int[]{c});n.putBoolean("Trail",true);explosions.add(n);}fireworks.put("Explosions",explosions);
   var r=new FireworkRocketEntity(l,ammo,this,getX(),getEyeY(),getZ(),true);
   var d=t.getEyePosition().subtract(r.position());r.shoot(d.x,d.y,d.z,.60f,1.1f);l.addFreshEntity(r);playSound(SoundEvents.CROSSBOW_SHOOT,1,.82f);
  }
  void turnGhost(ServerLevel l){
   if(converted)return;var g=PIRATE_GHOST.get().create(l);if(g==null)return;
   g.moveTo(getX(),getY(),getZ(),getYRot(),0);
   g.finalizeSpawn(l,l.getCurrentDifficultyAt(blockPosition()),MobSpawnType.CONVERSION,null,null);
   if(getTarget()!=null)g.setTarget(getTarget());if(hasCustomName())g.setCustomName(getCustomName());
   if(l.addFreshEntity(g)){converted=true;RaidBook.attachThrown(l,this,g);g.playSound(SoundEvents.ZOMBIE_VILLAGER_CONVERTED,1,.8f);}
  }
  @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);n.putInt("RocketReload",reload);n.putBoolean("GhostReleased",converted);}
  @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);if(n.contains("RocketReload"))reload=n.getInt("RocketReload");converted=n.getBoolean("GhostReleased");}
 }
 @Mod.EventBusSubscriber(modid="plantz")
 static final class Death {
  @SubscribeEvent(priority=EventPriority.HIGH) public static void captain(LivingDeathEvent e){
   if(e.getEntity() instanceof Pirate p&&p.level() instanceof ServerLevel l&&!e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY))p.turnGhost(l);
  }
 }
 static final class Baron extends LateZombie {
  final Set<UUID> flock=new HashSet<>(), guards=new HashSet<>();
  int transform=600,beamWait=220,blinkWait=190,summonWait=100,swarmTime;
  Vec3 escape;
  Baron(EntityType<? extends Baron> t,Level l){super(t,l);setMaxUpStep(1);}
  boolean swarm(){return action()==11;}
  @Override public boolean isPickable(){return !swarm()&&super.isPickable();}
  @Override public boolean isPushable(){return !swarm()&&super.isPushable();}
  @Override public boolean hurt(DamageSource d,float damage){return !swarm()&&super.hurt(d,damage);}
  boolean swarmHurt(DamageSource src,float damage){return super.hurt(src,damage);}
  @Override public boolean doHurtTarget(Entity t){return false;}
  @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor l,DifficultyInstance d,MobSpawnType why,SpawnGroupData g,CompoundTag n){
   var result=super.finalizeSpawn(l,d,why,g,n);setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(BARON_STAFF.get()));setDropChance(EquipmentSlot.MAINHAND,0);markBoss();return result;
  }
  @Override public void aiStep(){
   super.aiStep();if(!(level() instanceof ServerLevel l)||!isAlive()||isNoAi())return;
   var t=getTarget();
   if(swarm()){
    if(--swarmTime<=0||flock.stream().noneMatch(id->l.getEntity(id) instanceof Bat b&&b.isAlive()))restore(l);
    return;
   }
   if(action()!=0){
    freezeMotion(this);age(age()+1);
    if(action()==10&&age()==15){change(l,t);return;}
    if(action()==12&&age()==20&&escape!=null){var old=position();teleportTo(escape.x,escape.y,escape.z);l.sendParticles(ParticleTypes.PORTAL,old.x,old.y+1,old.z,24,.4,.8,.4,.1);playSound(SoundEvents.ENDERMAN_TELEPORT,1,1);}
    if(action()==13&&age()==8&&t!=null&&legalTarget(t)&&distanceToSqr(t)<=196)beam(l,this,t.getEyePosition());
    if(action()==14&&age()==20)summon(l,t);
    if(age()>=(action()==12?40:action()==13?20:42))action(0,0);
    return;
   }
   transform=Math.max(0,transform-1);beamWait=Math.max(0,beamWait-1);blinkWait=Math.max(0,blinkWait-1);summonWait=Math.max(0,summonWait-1);
   if(t==null||!legalTarget(t))return;
   double dist=distanceToSqr(t);lookAt(t,80,60);
   if(transform==0){action(10,0);return;}
   if(blinkWait==0&&dist<=100&&(escape=findEscape(l,t))!=null){blinkWait=190+random.nextInt(100);action(12,0);return;}
   if(beamWait==0&&dist<=196){beamWait=220;action(13,0);return;}
   if(summonWait==0&&dist<256){summonWait=255+random.nextInt(50);action(14,0);}
  }
  Vec3 findEscape(ServerLevel l,LivingEntity t){
   double a=Math.atan2(getZ()-t.getZ(),getX()-t.getX());
   for(int i=0;i<16;i++){double dist=16+random.nextDouble()*8,yaw=a+(random.nextDouble()-.5)*Math.PI*.5;
    var base=BlockPos.containing(t.getX()+Math.cos(yaw)*dist,getY()+3,t.getZ()+Math.sin(yaw)*dist);
    if(!l.hasChunkAt(base))continue;
    for(int j=0;j<8;j++){var p=base.below(j);var v=Vec3.atBottomCenterOf(p);if(l.getBlockState(p.below()).isFaceSturdy(l,p.below(),Direction.UP)&&l.getFluidState(p).isEmpty()&&l.noCollision(this,getBoundingBox().move(v.subtract(position()))))return v;}
   }
   return null;
  }
  void summon(ServerLevel l,LivingEntity t){
   if(t==null||!legalTarget(t))return;
   guards.removeIf(id->l.getEntity(id)==null||!l.getEntity(id).isAlive());
   for(int i=guards.size();i<3;i++){
    var b=Plantz.BROWNCOAT.get().create(l);if(b==null)break;
    var theta=random.nextDouble()*Math.PI*2;var p=BlockPos.containing(getX()+Math.cos(theta)*2,getY(),getZ()+Math.sin(theta)*2);
    b.moveTo(p.getX()+.5,p.getY(),p.getZ()+.5,getYRot(),0);
    if(!l.getBlockState(p.below()).isFaceSturdy(l,p.below(),Direction.UP)||!l.noCollision(b))continue;
    b.vampire();b.setTarget(t);
    if(l.addFreshEntity(b))guards.add(b.getUUID());
   }
  }
  void change(ServerLevel l,LivingEntity t){
   action(0,0);if(t==null||!legalTarget(t)){transform=20;return;}
   var spawned=new ArrayList<Bat>();int count=6+random.nextInt(2);
   for(int i=0;i<count;i++){
    var b=ZOMBAT.get().create(l);if(b==null)continue;
    double a=(i+random.nextDouble())*Math.PI*2/count;
    b.moveTo(getX()+Math.cos(a)*1.5,getY()+.55,getZ()+Math.sin(a)*1.5,0,0);
    if(!l.noCollision(b))continue;
    b.bind(this,spawned.isEmpty());b.setTarget(t);
    if(l.addFreshEntity(b))spawned.add(b);
   }
   if(spawned.isEmpty()){transform=20;return;}
   float share=getHealth()/spawned.size(),maximum=getMaxHealth()/spawned.size();flock.clear();
   for(var b:spawned){b.getAttribute(Attributes.MAX_HEALTH).setBaseValue(maximum);b.setHealth(share);flock.add(b.getUUID());}
   startRiding(spawned.get(0),true);action(11,0);swarmTime=200;transform=600+random.nextInt(401);
   visibility();l.sendParticles(ParticleTypes.LARGE_SMOKE,getX(),getY()+1,getZ(),18,.5,.5,.5,.04);playSound(SoundEvents.ENDERMAN_TELEPORT,1,1.2f);
  }
  void visibility(){setInvisible(swarm());setNoGravity(swarm());setSilent(swarm());}
  void restore(ServerLevel l){
   stopRiding();for(var id:flock)if(l.getEntity(id) instanceof Bat b)b.discard();
   flock.clear();action(0,0);swarmTime=0;visibility();playSound(SoundEvents.ENDERMAN_TELEPORT,1,.8f);
  }
  @Override public void die(DamageSource d){if(swarm()&&level() instanceof ServerLevel l)restore(l);super.die(d);}
  @Override public void addAdditionalSaveData(CompoundTag n){
   super.addAdditionalSaveData(n);n.putInt("BaronTransform",transform);n.putInt("BaronBeam",beamWait);n.putInt("BaronBlink",blinkWait);n.putInt("BaronSummon",summonWait);n.putInt("BaronSwarm",swarmTime);
   var a=new ListTag();flock.forEach(id->a.add(NbtUtils.createUUID(id)));n.put("BaronFlock",a);
   var b=new ListTag();guards.forEach(id->b.add(NbtUtils.createUUID(id)));n.put("BaronGuards",b);
  }
  @Override public void readAdditionalSaveData(CompoundTag n){
   super.readAdditionalSaveData(n);if(n.contains("BaronTransform"))transform=n.getInt("BaronTransform");if(n.contains("BaronBeam"))beamWait=n.getInt("BaronBeam");if(n.contains("BaronBlink"))blinkWait=n.getInt("BaronBlink");if(n.contains("BaronSummon"))summonWait=n.getInt("BaronSummon");swarmTime=n.getInt("BaronSwarm");
   flock.clear();for(var tag:n.getList("BaronFlock",Tag.TAG_INT_ARRAY))flock.add(NbtUtils.loadUUID(tag));
   guards.clear();for(var tag:n.getList("BaronGuards",Tag.TAG_INT_ARRAY))guards.add(NbtUtils.loadUUID(tag));
   if(action()==12)action(0,0);visibility();
  }
 }
}
