// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.particles.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.resources.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.*;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.RegistryObject;

final class ArmyMobs {
 static final RegistryObject<EntityType<Engineer>> ENGINEER=mob("engineer_zombie",Engineer::new,.63f,1.95f,MobCategory.MONSTER);
 static final RegistryObject<EntityType<Soldier>> SOLDIER=mob("soldier_zombie",Soldier::new,.60f,1.95f,MobCategory.MONSTER);
 static final RegistryObject<EntityType<Robo>> ROBO=mob("robo_zombie",Robo::new,1.3964844f,1.95f,MobCategory.MONSTER);
 static final RegistryObject<EntityType<Brainz>> BRAINZ=mob("super_brainz",Brainz::new,1.3f,2.4f,MobCategory.MONSTER);
 static final RegistryObject<EntityType<Drone>> DRONE=mob("zombie_drone",Drone::new,.8f,1,MobCategory.MISC);
 static final RegistryObject<EntityType<Turret>> TURRET=mob("zombie_turret",Turret::new,.8f,1,MobCategory.MISC);
 static final RegistryObject<EntityType<Turret>> ELECTRO_TURRET=mob("electro_turret",Turret::new,.8f,1,MobCategory.MISC);
 static final RegistryObject<EntityType<Shot>> SHOT=Plantz.MOBS.register("army_projectile",()->EntityType.Builder.<Shot>of(Shot::new,MobCategory.MISC).sized(.30f,.30f).clientTrackingRange(6).updateInterval(2).build("plantz:army_projectile"));
 static final RegistryObject<Item> MISSILE_DISPLAY=Plantz.ITEMS.register("army_missile_model",()->new Item(new Item.Properties()));
 static final RegistryObject<Item> PAINT_DISPLAY=Plantz.ITEMS.register("army_paintball_model",()->new Item(new Item.Properties()));
 static final RegistryObject<SoundEvent> BUILD=sound("engineer_build"), MISSILE=sound("robo_shoot"), ROBO_AMBIENT=sound("robo_ambient"), ROBO_HURT=sound("robo_hurt"), ROBO_DEATH=sound("robo_death"), DYE=sound("dye_shoot"),
   BRAINZ_AMBIENT=sound("brainz_ambient"), BRAINZ_HURT=sound("brainz_hurt"), BRAINZ_DEATH=sound("brainz_death"), BEAM=sound("brainz_laser"), PUNCH=sound("brainz_punch");
 private static RegistryObject<SoundEvent> sound(String key){return Plantz.SOUNDS.register(key,()->SoundEvent.createVariableRangeEvent(new ResourceLocation("plantz",key)));}
 private static <T extends LateZombie> RegistryObject<EntityType<T>> mob(String n,EntityType.EntityFactory<T> factory,float w,float h,MobCategory c){
  return Plantz.MOBS.register(n,()->EntityType.Builder.of(factory,c).sized(w,h).clientTrackingRange(8).build("plantz:"+n));
 }
 static void attributes(EntityAttributeCreationEvent e){
  e.put(ENGINEER.get(),LateZombie.stats(35,2,3,.24).add(Attributes.FOLLOW_RANGE,32).build());
  e.put(SOLDIER.get(),LateZombie.stats(35,6,4,.237).build());
  e.put(ROBO.get(),LateZombie.stats(128,22,11,.215).add(Attributes.ARMOR_TOUGHNESS,9).add(Attributes.KNOCKBACK_RESISTANCE,.85).add(Attributes.FOLLOW_RANGE,32).build());
  e.put(BRAINZ.get(),LateZombie.stats(160,20,12,.25).add(Attributes.ARMOR_TOUGHNESS,6).add(Attributes.KNOCKBACK_RESISTANCE,.8).add(Attributes.FOLLOW_RANGE,24).build());
  e.put(DRONE.get(),LateZombie.stats(8,7,3,.22).add(Attributes.FOLLOW_RANGE,28).build());
  e.put(TURRET.get(),LateZombie.stats(8,7,2,0).add(Attributes.FOLLOW_RANGE,20).build());
  e.put(ELECTRO_TURRET.get(),LateZombie.stats(8,7,2,0).add(Attributes.FOLLOW_RANGE,8.5).build());
 }
 static void initialize(){}
 static final int BUILDING=10, FIRE_DYE=11, MISSILING=12, BASHING=13, BEAMING=14, PUNCHING=15, BOT_SHOOTING=16;
 private static LivingEntity target(Unit u,double range){
  LivingEntity t=u.getTarget();if(t!=null&&u.canAttackUnit(t)&&u.distanceToSqr(t)<=range*range)return t;
  if(!(u.level() instanceof ServerLevel l)||u.tickCount%12!=0)return null;
  t=l.getEntitiesOfClass(LivingEntity.class,u.getBoundingBox().inflate(range),v->u.canAttackUnit(v)&&u.distanceToSqr(v)<=range*range&&u.hasLineOfSight(v)).stream()
   .min(Comparator.comparingDouble(u::distanceToSqr)).orElse(null);
  if(t!=null)u.setTarget(t);return t;
 }
 private static void shoot(ServerLevel l,Unit owner,LivingEntity target,int kind,int color,float speed){
  var shot=new Shot(SHOT.get(),l);shot.setOwner(owner);shot.configure(kind,color);Vec3 start=owner.getEyePosition().add(0,-.15,0);
  shot.setPos(start.x,start.y,start.z);Vec3 d=target.position().add(0,target.getBbHeight()*.6,0).subtract(start);if(kind==Shot.PAINT)d=d.add(0,d.horizontalDistance()*.09,0);
  shot.shoot(d.x,d.y,d.z,speed,0);l.addFreshEntity(shot);
 }
 abstract static class Unit extends LateZombie{
  Unit(EntityType<? extends Unit> t,Level l){super(t,l);}
  @Override public boolean isBaby(){return false;}
  @Override public boolean doHurtTarget(Entity entity){return false;} // Wind-up attacks are performed by the native ticks below.
  boolean canAttackUnit(LivingEntity t){
   if(!legalTarget(t))return false;
   if(CombatEffects.hypnotized(this))return t instanceof net.minecraft.world.entity.monster.Enemy;
   return t instanceof Player p&&!p.isCreative()&&!p.isSpectator() || t instanceof Plantz.Plant || t instanceof net.minecraft.world.entity.npc.AbstractVillager;
  }
  void face(LivingEntity t){getLookControl().setLookAt(t,45,35);}
  void stop(){getNavigation().stop();setDeltaMovement(0,getDeltaMovement().y,0);}
  boolean canFire(LivingEntity t){return t!=null&&hasLineOfSight(t);}
  int nextAge(){int n=age()+1;age(n);return n;}
  float attack(){return (float)getAttributeValue(Attributes.ATTACK_DAMAGE);}
  @Override protected void populateDefaultEquipmentSlots(net.minecraft.util.RandomSource r,DifficultyInstance d){} 
 }
 static final class Engineer extends Unit{
  private int delay=20+random.nextInt(40);
  Engineer(EntityType<? extends Engineer> t,Level l){super(t,l);xpReward=10;}
  @Override protected void registerGoals(){super.registerGoals();goalSelector.addGoal(1,new AvoidEntityGoal<>(this,LivingEntity.class,2,.8,1.0,v->v instanceof Player||v instanceof Plantz.Plant));}
  @Override public void aiStep(){
   super.aiStep();if(!(level() instanceof ServerLevel l)||isNoAi()||!isAlive())return;
   LivingEntity t=target(this,32);
   if(action()==BUILDING){stop();int n=nextAge();if(n<30&&n%4==0)l.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,getX(),getY()+.4,getZ(),1,.45,.15,.45,.01);
    if(n>=29&&n<=56&&n%3==2&&delay<=0&&build(l,t))delay=75+random.nextInt(40);
    if(n>=60){action(0,0);if(delay<=0)delay=20;}return;
   }
   if(t!=null&&nearby(l)<2&&--delay<=0){action(BUILDING,0);playSound(BUILD.get(),1,1);}
  }
  private int nearby(ServerLevel l){return l.getEntitiesOfClass(Bot.class,getBoundingBox().inflate(16),LivingEntity::isAlive).size();}
  boolean build(ServerLevel l,LivingEntity t){
   if(nearby(l)>=2)return false;
   EntityType<? extends Bot> type=switch(random.nextInt(3)){case 0->TURRET.get();case 1->ELECTRO_TURRET.get();default->DRONE.get();};
   var bot=type.create(l);if(bot==null)return false;
   var d=getLookAngle().multiply(1,0,1).normalize();var pos=BlockPos.containing(position().add(d.scale(1.2)));
   if(!l.hasChunkAt(pos)||!l.getFluidState(pos).isEmpty())return false;
   bot.moveTo(pos.getX()+.5,pos.getY(),pos.getZ()+.5,getYRot(),0);
   if(!l.noCollision(bot)||!l.getEntitiesOfClass(Bot.class,bot.getBoundingBox()).isEmpty())return false;
   bot.owner=getUUID();bot.setTarget(t);if(CombatEffects.hypnotized(this))CombatEffects.turn(bot,getEffect(Plantz.HYPNOTIZED.get()).getDuration());
   return l.addFreshEntity(bot);
  }
  @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);n.putInt("ArmyBuildDelay",delay);}
  @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);if(n.contains("ArmyBuildDelay"))delay=n.getInt("ArmyBuildDelay");}
 }
 static final class Soldier extends Unit{
  private static final EntityDataAccessor<Integer> DYE_COLOR=SynchedEntityData.defineId(Soldier.class,EntityDataSerializers.INT);
  private int alignedTicks;
  int color(){return entityData.get(DYE_COLOR);}
  Soldier(EntityType<? extends Soldier> t,Level l){super(t,l);xpReward=10;}
  @Override protected void defineSynchedData(){super.defineSynchedData();entityData.define(DYE_COLOR,0x7da03b);}
  @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor l,DifficultyInstance d,MobSpawnType why,SpawnGroupData g,CompoundTag n){
   var out=super.finalizeSpawn(l,d,why,g,n);var hues=new DyeColor[]{DyeColor.WHITE,DyeColor.GREEN,DyeColor.BROWN,DyeColor.LIME};
   entityData.set(DYE_COLOR,hues[random.nextInt(hues.length)].getFireworkColor());return out;
  }
  @Override public void aiStep(){
   super.aiStep();if(!(level() instanceof ServerLevel l)||isNoAi()||!isAlive())return;
   var t=target(this,18);if(t==null){alignedTicks=0;action(0,0);return;}
   face(t);double d=distanceTo(t);boolean visible=canFire(t);
   if(d<6.5){
    // Like upstream alwaysFaceTarget: retreat with negative forward input, not a path facing away.
    getNavigation().stop();getMoveControl().strafe(-.7f,0);
   }else if(!visible||d>14)getNavigation().moveTo(t,1);else stop();
   Vec3 offset=t.position().subtract(position());
   float aim=offset.horizontalDistanceSqr()<1e-8?getYRot():(float)(Mth.atan2(-offset.x,offset.z)*Mth.RAD_TO_DEG);
   if(d<6.5||visible){
    float yaw=Mth.approachDegrees(yBodyRot,aim,30f);
    setYRot(yaw);setYBodyRot(yaw);setYHeadRot(yaw);
   }
   if(!visible){alignedTicks=0;action(0,0);return;}
   // Let the client interpolate a sharp turn before releasing a fully charged shot.
   // Stable targets meet this condition during the existing 40-tick wind-up.
   alignedTicks=Math.abs(Mth.wrapDegrees(yBodyRot-aim))<=20f?Math.min(alignedTicks+1,5):0;
   if(action()==0)action(FIRE_DYE,0);
   if(age()<40)nextAge();
   if(age()>=40&&alignedTicks==5){
    shoot(l,this,t,Shot.PAINT,color(),1.1f);playSound(DYE.get(),.8f,1f);action(0,0);
   }
  }
  @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);n.putInt("ArmySoldierDye",color());}
  @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);if(n.contains("ArmySoldierDye"))entityData.set(DYE_COLOR,n.getInt("ArmySoldierDye"));}
 }
 static final class Robo extends Unit{
  private static final EntityDataAccessor<Boolean> TANK=SynchedEntityData.defineId(Robo.class,EntityDataSerializers.BOOLEAN);
  private static final UUID SPEED=UUID.fromString("30773688-67b8-4cc6-b1ed-55a98271164d"), HEALTH=UUID.fromString("67a49d5a-bf3b-4ea1-b4d1-a4256f18f34f"), HIT=UUID.fromString("78ced2ff-5314-4d8f-acba-3d55cb6cfb58");
  int missileCooldown=320;
  Robo(EntityType<? extends Robo> t,Level l){super(t,l);xpReward=30;setMaxUpStep(1);}
  @Override protected void defineSynchedData(){super.defineSynchedData();entityData.define(TANK,false);}
  @Override protected SoundEvent getAmbientSound(){return ROBO_AMBIENT.get();}
  @Override protected SoundEvent getHurtSound(DamageSource s){return ROBO_HURT.get();}
  @Override protected SoundEvent getDeathSound(){return ROBO_DEATH.get();}
  boolean tank(){return entityData.get(TANK);}
  void tank(boolean v){entityData.set(TANK,v);var a=getAttribute(Attributes.MOVEMENT_SPEED);if(a!=null){a.removeModifier(SPEED);if(v)a.addTransientModifier(new AttributeModifier(SPEED,"tank treads",.15,AttributeModifier.Operation.ADDITION));}}
  void promote(){markBoss();tank(true);promoteAttribute(Attributes.MAX_HEALTH,HEALTH,2.25,AttributeModifier.Operation.MULTIPLY_TOTAL);promoteAttribute(Attributes.ATTACK_DAMAGE,HIT,2,AttributeModifier.Operation.MULTIPLY_BASE);setHealth(getMaxHealth());}
  private void promoteAttribute(Attribute key,UUID id,double value,AttributeModifier.Operation op){var a=getAttribute(key);if(a!=null&&a.getModifier(id)==null)a.addPermanentModifier(new AttributeModifier(id,"Robo General",value,op));}
  @Override public Component getTypeName(){return boss()?Component.translatable("entity.plantz.robo_zombie.variant.general"):super.getTypeName();}
  @Override public void onSyncedDataUpdated(EntityDataAccessor<?> a){super.onSyncedDataUpdated(a);refreshDimensions();}
  @Override public EntityDimensions getDimensions(Pose pose){return super.getDimensions(pose).scale(boss()?1.33f:1);}
  void armyJockey(ServerLevel l){
   if(random.nextFloat()>=.33f)return;
   var soldier=SOLDIER.get().create(l);if(soldier==null)return;
   soldier.moveTo(getX(),getY(),getZ(),getYRot(),0);soldier.finalizeSpawn(l,l.getCurrentDifficultyAt(blockPosition()),MobSpawnType.JOCKEY,null,null);
   soldier.setTarget(getTarget());if(soldier.startRiding(this,false)&&l.addFreshEntity(soldier))tank(true);
  }
  @Override public void aiStep(){
   super.aiStep();if(!(level() instanceof ServerLevel l)||isNoAi()||!isAlive())return;
   if(getHealth()<=getMaxHealth()*.5f&&!tank())tank(true);
   if(missileCooldown>0)missileCooldown--;
   var t=target(this,32);if(t!=null)face(t);
   if(action()==MISSILING){
    stop();int n=nextAge();if(n==19&&canFire(t)){shoot(l,this,t,Shot.MISSILE,0,.9f);playSound(MISSILE.get(),1,1);missileCooldown=330+random.nextInt(41);}
    if(n>=60)action(0,0);return;
   }
   if(action()==BASHING){stop();int n=nextAge();if(n==10&&canFire(t)&&distanceToSqr(t)<12)t.hurt(damageSources().mobAttack(this),attack());if(n>=20)action(0,0);return;}
   if(!canFire(t))return;double d=distanceTo(t);
   if(missileCooldown<=0&&d<=30){action(MISSILING,0);return;}
   if(d<2.9){if(!tank()||d<2){action(BASHING,0);}else stop();}
  }
  @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);n.putBoolean("ArmyTank",tank());n.putInt("ArmyMissileCooldown",missileCooldown);}
  @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);tank(n.getBoolean("ArmyTank")||boss());if(n.contains("ArmyMissileCooldown"))missileCooldown=n.getInt("ArmyMissileCooldown");}
 }
 static final class Brainz extends Unit{
  private static final EntityDataAccessor<Integer> VARIANT=SynchedEntityData.defineId(Brainz.class,EntityDataSerializers.INT);
  int beamCooldown=280;boolean left;
  Brainz(EntityType<? extends Brainz> t,Level l){super(t,l);xpReward=40;setMaxUpStep(1);}
  @Override protected void defineSynchedData(){super.defineSynchedData();entityData.define(VARIANT,0);}
  void variant(int v){entityData.set(VARIANT,Mth.clamp(v,0,2));}
  int variant(){return entityData.get(VARIANT);}
  boolean left(){return left;}
  @Override protected SoundEvent getAmbientSound(){return BRAINZ_AMBIENT.get();}
  @Override protected SoundEvent getHurtSound(DamageSource s){return BRAINZ_HURT.get();}
  @Override protected SoundEvent getDeathSound(){return BRAINZ_DEATH.get();}
  @Override public Component getTypeName(){return variant()==0?super.getTypeName():Component.translatable("entity.plantz.super_brainz.variant."+(variant()==1?"toxic":"electro"));}
  @Override public void aiStep(){
   super.aiStep();if(!(level() instanceof ServerLevel l)||isNoAi()||!isAlive())return;
   var t=target(this,24);if(t!=null)face(t);if(beamCooldown>0)beamCooldown--;
   if(action()==PUNCHING){
    stop();int n=nextAge();if(n==8&&canFire(t)&&distanceToSqr(t)<13){playSound(PUNCH.get(),1,1);if(t.hurt(damageSources().mobAttack(this),attack()))afflict(t,45,30);}
    if(n>=14){left=!left;action(0,0);}return;
   }
   if(action()==BEAMING){
    setDeltaMovement(getDeltaMovement().multiply(.7,1,.7));int n=nextAge();
    if((n==25||n==50||n==75)&&canFire(t)&&distanceToSqr(t)<=144)beam(l,t);
    if(n>=80){action(0,0);beamCooldown=280+random.nextInt(20);}return;
   }
   if(t!=null&&t.getY()>getY()+3.5&&canFire(t))setNoGravity(true);
   if(isNoGravity()){
    if(t!=null&&t.getY()>getY()-1){setDeltaMovement(getDeltaMovement().scale(.8).add(t.getEyePosition().subtract(getEyePosition()).normalize().scale(.065)));
     if(tickCount%2==0)l.sendParticles(ParticleTypes.POOF,getX(),getY()+1,getZ(),1,.1,.1,.1,.01);
    }else setNoGravity(false);
   }
   if(!canFire(t))return;double d=distanceTo(t);
   if(beamCooldown<=0&&!isNoGravity()&&d<=12){action(BEAMING,0);return;}
   if(d<=3.25)action(PUNCHING,0);
  }
  void afflict(LivingEntity t,int poison,int electric){
   if(variant()==1)t.addEffect(new MobEffectInstance(MobEffects.POISON,poison));
   if(variant()==2)t.addEffect(new MobEffectInstance(Plantz.ELECTRIFIED.get(),electric,0));
  }
  void beam(ServerLevel l,LivingEntity t){
   Vec3 start=getEyePosition(),end=t.getEyePosition(),axis=end.subtract(start);double len=axis.lengthSqr();if(len<.001)return;
   var color=org.joml.Vector3f.class;int rgb=variant()==1?0x9CD62E:variant()==2?0xBDFDF5:0xFF79E1;
   var dust=new DustParticleOptions(new org.joml.Vector3f((rgb>>16&255)/255f,(rgb>>8&255)/255f,(rgb&255)/255f),1.25f);
   for(int i=0;i<=20;i++){var p=start.add(axis.scale(i/20d));l.sendParticles(dust,p.x,p.y,p.z,1,.04,.04,.04,0);}
   playSound(variant()==2?Plantz.ZAP_SOUND.get():BEAM.get(),1,1);
   for(var v:l.getEntitiesOfClass(LivingEntity.class,new AABB(start,end).inflate(1),this::canAttackUnit)){
    if(!hasLineOfSight(v))continue;var middle=v.position().add(0,v.getBbHeight()*.65,0);
    double k=Mth.clamp(middle.subtract(start).dot(axis)/len,0,1);
    if((v==t||middle.distanceToSqr(start.add(axis.scale(k)))<1)&&v.hurt(damageSources().mobAttack(this),attack()*.25f))afflict(v,100,100);
   }
  }
  @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);n.putInt("ArmyBrainzVariant",variant());n.putInt("ArmyBeamCooldown",beamCooldown);n.putBoolean("ArmyLeft",left);}
  @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);variant(n.getInt("ArmyBrainzVariant"));if(n.contains("ArmyBeamCooldown"))beamCooldown=n.getInt("ArmyBeamCooldown");left=n.getBoolean("ArmyLeft");}
 }
 abstract static class Bot extends Unit{
  UUID owner;
  Bot(EntityType<? extends Bot> t,Level l){super(t,l);xpReward=2;}
  @Override protected SoundEvent getAmbientSound(){return ROBO_AMBIENT.get();}
  @Override protected SoundEvent getHurtSound(DamageSource s){return ROBO_HURT.get();}
  @Override protected SoundEvent getDeathSound(){return ROBO_DEATH.get();}
  @Override public boolean hurt(DamageSource s,float n){
   if(s.getEntity() instanceof net.minecraft.world.entity.monster.Zombie z&&!CombatEffects.hypnotized(z)&&!CombatEffects.hypnotized(this))return false;
   return super.hurt(s,n);
  }
  @Override protected void tickDeath(){super.tickDeath();if(deathTime==19&&level() instanceof ServerLevel l){l.sendParticles(ParticleTypes.EXPLOSION,getX(),getY()+.5,getZ(),1,0,0,0,0);playSound(SoundEvents.GENERIC_EXPLODE,.55f,1.4f);}}
  @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);if(owner!=null)n.putUUID("ArmyBotOwner",owner);}
  @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);if(n.hasUUID("ArmyBotOwner"))owner=n.getUUID("ArmyBotOwner");}
 }
 static final class Drone extends Bot{
  Drone(EntityType<? extends Drone> t,Level l){super(t,l);setNoGravity(true);}
  @Override public void aiStep(){
   super.aiStep();if(!(level() instanceof ServerLevel l)||isNoAi()||!isAlive())return;
   var t=target(this,28);getNavigation().stop();
   if(t!=null){face(t);Vec3 to=t.position().add(0,t.getBbHeight()*.65,0).subtract(position());
    if(canFire(t)&&to.lengthSqr()<2.8){setDeltaMovement(getDeltaMovement().scale(.56));if(action()==0)action(BASHING,0);}
    else {var velocity=getDeltaMovement().scale(.76).add(to.normalize().scale(.105));if(horizontalCollision)velocity=velocity.add(0,.14,0);setDeltaMovement(velocity);}
    if(action()==BASHING){int n=nextAge();if(n==10&&canFire(t)&&to.lengthSqr()<3)t.hurt(damageSources().mobAttack(this),attack());if(n>=20)action(0,0);}
   }else{
    double floor=l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,blockPosition().getX(),blockPosition().getZ());
    setDeltaMovement(getDeltaMovement().multiply(.8,.65,.8).add(0,Mth.clamp((floor+2.5-getY())*.08,-.12,.12),0));action(0,0);
   }
  }
 }
 static final class Turret extends Bot{
  Turret(EntityType<? extends Turret> t,Level l){super(t,l);}
  boolean electro(){return getType()==ELECTRO_TURRET.get();}
  @Override public boolean isPushable(){return false;}
  @Override public void aiStep(){
   super.aiStep();if(!(level() instanceof ServerLevel l)||isNoAi()||!isAlive())return;stop();
   var t=target(this,electro()?7.75:20);
   if(!canFire(t)){action(0,0);return;}
   face(t);if(action()==0)action(BOT_SHOOTING,0);
   int n=nextAge();if(n==(electro()?25:16)){
    if(electro()){CombatEffects.arc(l,getEyePosition(),t.getEyePosition());t.addEffect(new MobEffectInstance(Plantz.ELECTRIFIED.get(),60));t.hurt(CombatEffects.source(l,Plantz.ElectricType.ZOMBIE.damageKey,this,this),attack());playSound(Plantz.ZAP_SOUND.get(),.65f,1);}
    else {shoot(l,this,t,Shot.BOLT,0,1.25f);playSound(MISSILE.get(),.4f,1.45f);}action(0,0);
   }
  }
 }
 static final class Shot extends ThrowableItemProjectile{
  static final int PAINT=0, MISSILE=1, BOLT=2;
  private static final EntityDataAccessor<Integer> KIND=SynchedEntityData.defineId(Shot.class,EntityDataSerializers.INT);
  private static final EntityDataAccessor<Integer> COLOR=SynchedEntityData.defineId(Shot.class,EntityDataSerializers.INT);
  Shot(EntityType<? extends Shot> t,Level l){super(t,l);}
  @Override protected void defineSynchedData(){super.defineSynchedData();entityData.define(KIND,0);entityData.define(COLOR,0xffffff);}
  void configure(int kind,int color){entityData.set(KIND,kind);entityData.set(COLOR,color);setItem(new ItemStack(kind==MISSILE?MISSILE_DISPLAY.get():kind==PAINT?PAINT_DISPLAY.get():Items.GLOWSTONE_DUST));}
  int kind(){return entityData.get(KIND);}
  @Override protected Item getDefaultItem(){return PAINT_DISPLAY.get();}
  @Override protected float getGravity(){return kind()==MISSILE?.01f:kind()==PAINT?.04f:0;}
  @Override public void tick(){super.tick();if(level().isClientSide&&kind()==MISSILE)level().addParticle(ParticleTypes.SMOKE,getX(),getY(),getZ(),0,0,0);if(!level().isClientSide&&tickCount>90)discard();}
  @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);n.putInt("ArmyShotKind",kind());n.putInt("ArmyShotColor",entityData.get(COLOR));}
  @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);entityData.set(KIND,n.getInt("ArmyShotKind"));entityData.set(COLOR,n.getInt("ArmyShotColor"));}
  @Override protected boolean canHitEntity(Entity e){return super.canHitEntity(e)&&(!(getOwner() instanceof Unit u)||e instanceof LivingEntity v&&u.canAttackUnit(v));}
  @Override protected void onHitEntity(EntityHitResult hit){
   super.onHitEntity(hit);if(level().isClientSide||!(hit.getEntity() instanceof LivingEntity t))return;
   if(kind()==PAINT){
    if(t.hurt(damageSources().thrown(this,getOwner()),1)){t.getPersistentData().putInt("PlantzPaintColor",entityData.get(COLOR));t.getPersistentData().putLong("PlantzPaintUntil",level().getGameTime()+220);t.addEffect(new MobEffectInstance(MobEffects.GLOWING,220,0,false,false));}
   }else if(kind()==BOLT)t.hurt(damageSources().thrown(this,getOwner()),2);
  }
  @Override protected void onHit(HitResult hit){
   super.onHit(hit);if(!(level() instanceof ServerLevel l))return;
   if(kind()==MISSILE&&getOwner() instanceof Unit source){
    var pos=hit.getLocation();l.sendParticles(ParticleTypes.EXPLOSION,pos.x,pos.y,pos.z,1,0,0,0,0);playSound(SoundEvents.GENERIC_EXPLODE,1,1.15f);
    for(var t:l.getEntitiesOfClass(LivingEntity.class,new AABB(pos,pos).inflate(3),source::canAttackUnit))
     if(t.position().distanceToSqr(pos)<10)t.hurt(damageSources().thrown(this,source),source.attack());
   }else if(kind()==PAINT){
    int c=entityData.get(COLOR);var dust=new DustParticleOptions(new org.joml.Vector3f((c>>16&255)/255f,(c>>8&255)/255f,(c&255)/255f),1);
    l.sendParticles(dust,getX(),getY(),getZ(),16,.2,.2,.2,.02);
   }discard();
  }
 }
}
