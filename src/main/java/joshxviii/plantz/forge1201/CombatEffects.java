// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import java.lang.ref.WeakReference;
import java.util.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="plantz")
final class CombatEffects {
 private static final Map<Mob,WeakReference<Goal>> TURNED=new WeakHashMap<>();
 static DamageSource source(ServerLevel l,ResourceKey<DamageType> type,Entity direct,Entity owner){
  return new DamageSource(l.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE).getHolderOrThrow(type),direct,owner);
 }
 static boolean hypnotized(LivingEntity e){return e.hasEffect(Plantz.HYPNOTIZED.get());}
 static boolean canHypnotize(LivingEntity e){
  return e instanceof Mob&&!(e instanceof Plantz.Plant)&&!(e instanceof LateZombie.Giant)&&!(e instanceof NavalMobs.Baron)&&!(e instanceof LateZombie.Slide)&&!(e instanceof AllStar a&&a.giga());
 }
 static boolean turn(LivingEntity e,int duration){
  return canHypnotize(e)&&e.addEffect(new MobEffectInstance(Plantz.HYPNOTIZED.get(),duration,0));
 }
 static final class Hypnotized extends MobEffect {
  Hypnotized(){super(MobEffectCategory.HARMFUL,0xc47bfa);}
  @Override public boolean isDurationEffectTick(int ticks,int amp){return ticks%10==0;}
  @Override public void applyEffectTick(LivingEntity e,int amp){if(e instanceof Mob m&&canHypnotize(e)&&!e.level().isClientSide)install(m);}
 }
 static void install(Mob mob){
  var old=TURNED.get(mob);if(old!=null&&old.get()!=null)return;
  Goal goal=new NearestAttackableTargetGoal<>(mob,LivingEntity.class,4,true,false,
     e->e!=mob&&!hypnotized(e)&&((mob instanceof Enemy&&e instanceof Enemy)||mob.getType()==e.getType()));
  mob.targetSelector.addGoal(0,goal);TURNED.put(mob,new WeakReference<>(goal));
  var oldTarget=mob.getTarget();
  if(oldTarget!=null&&(oldTarget instanceof Player||oldTarget instanceof Plantz.Plant||hypnotized(oldTarget)))mob.setTarget(null);
 }
 @SubscribeEvent public static void tick(LivingEvent.LivingTickEvent e){
  if(!(e.getEntity() instanceof Mob mob)||mob.level().isClientSide||mob.tickCount%10!=0)return;
  if(hypnotized(mob)){if(canHypnotize(mob))install(mob);else mob.removeEffect(Plantz.HYPNOTIZED.get());return;}
  var old=TURNED.remove(mob);if(old!=null){var goal=old.get();if(goal!=null)mob.targetSelector.removeGoal(goal);if(mob.getTarget() instanceof Enemy)mob.setTarget(null);}
 }
 @SubscribeEvent public static void forbidHypnosis(MobEffectEvent.Applicable e){
  if(e.getEffectInstance().getEffect()==Plantz.HYPNOTIZED.get()&&!canHypnotize(e.getEntity()))e.setResult(net.minecraftforge.eventbus.api.Event.Result.DENY);
 }
 @SubscribeEvent public static void keepTarget(LivingChangeTargetEvent e){
  if(!hypnotized(e.getEntity()))return;
  var target=e.getNewTarget();
  if(target!=null&&(target instanceof Player||target instanceof Plantz.Plant||hypnotized(target)))e.setNewTarget(null);
 }
 @SubscribeEvent public static void allies(LivingAttackEvent e){
  if(e.getSource().getEntity() instanceof Mob mob&&hypnotized(mob)&&(e.getEntity() instanceof Player||e.getEntity() instanceof Plantz.Plant||hypnotized(e.getEntity())))e.setCanceled(true);
 }
 static final class Electrified extends MobEffect {
  Electrified(){super(MobEffectCategory.HARMFUL,0xBDFDF5);}
  @Override public boolean isDurationEffectTick(int time,int amp){return time%12==0;}
  @Override public void applyEffectTick(LivingEntity living,int amp){
   if(living.isInWater()&&living.level() instanceof ServerLevel l)living.hurt(source(l,Plantz.ZAP_DAMAGE,null,null),1.25f);
  }
 }
 @SubscribeEvent public static void chain(LivingHurtEvent e){
  if(!(e.getEntity().level() instanceof ServerLevel l)||e.getAmount()<.25f||!e.getEntity().hasEffect(Plantz.ELECTRIFIED.get())
     ||!(e.getSource().is(Plantz.ElectricType.PLANT.damageKey)||e.getSource().is(Plantz.ElectricType.ZOMBIE.damageKey)))return;
  var target=e.getEntity();var owner=e.getSource().getEntity();
  var nearby=l.getEntitiesOfClass(LivingEntity.class,target.getBoundingBox().inflate(3),v->v.isAlive()&&v!=target&&v!=owner&&v.distanceToSqr(target)<=9
    &&v.invulnerableTime<=0&&((v instanceof Enemy)==(target instanceof Enemy))
    &&(owner instanceof Plantz.Plant? v instanceof Enemy&&!hypnotized(v):!(owner instanceof LivingEntity a)||!hypnotized(a)||v instanceof Enemy&&!hypnotized(v)));
  if(nearby.isEmpty())return;
  var other=nearby.get(l.random.nextInt(nearby.size()));
  var effect=target.getEffect(Plantz.ELECTRIFIED.get());
  if(effect!=null&&effect.getAmplifier()>0)other.addEffect(new MobEffectInstance(Plantz.ELECTRIFIED.get(),Math.min(300,Math.max(1,effect.getDuration()/4)),effect.getAmplifier()-1));
  other.hurt(source(l,Plantz.ZAP_DAMAGE,owner,owner),e.getAmount()*.5f);arc(l,target.getEyePosition(),other.getEyePosition());
 }
 static void arc(ServerLevel level,Vec3 from,Vec3 to){
  var vector=to.subtract(from);int points=Math.max(1,Math.min(24,(int)(vector.length()*3)));
  for(int i=0;i<=points;i++){var at=from.add(vector.scale(i/(double)points));level.sendParticles(ParticleTypes.ELECTRIC_SPARK,at.x,at.y,at.z,1,.035,.035,.035,.018);}
 }
 static void hypnosisCloud(Plantz.Plant p){
  if(!(p.level() instanceof ServerLevel l)||!ExtraPlants.awake(p))return;
  var cloud=new AreaEffectCloud(l,p.getX(),p.getY()+.12,p.getZ());cloud.setRadius(2.5f);cloud.setRadiusOnUse(-.5f);cloud.setWaitTime(10);cloud.setDuration(300);
  cloud.setRadiusPerTick(-2.5f/300);cloud.setParticle(ParticleTypes.SPORE_BLOSSOM_AIR);
  cloud.addEffect(new MobEffectInstance(Plantz.HYPNOTIZED.get(),200,0));l.addFreshEntity(cloud);
 }
}