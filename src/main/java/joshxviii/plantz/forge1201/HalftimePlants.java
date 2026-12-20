// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

final class HalftimePlants {
 private HalftimePlants(){}
 static void squashTick(Plantz.Plant p,ServerLevel l){
  int phase=p.getExtraStage();
  if(phase>0){
   p.setExtraStage(phase+1);
   if(phase>7&&p.onGround()){
    p.setExtraStage(0);p.actionTicks=p.powered>0?60:75;
    for(var v:l.getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(3),x->target(p,x)&&p.distanceToSqr(x)<9)){
     float damage=(float)(10*(1-p.distanceToSqr(v)/9));
     if(v.hurt(l.damageSources().mobAttack(p),damage))v.knockback(.5,p.getX()-v.getX(),p.getZ()-v.getZ());
    }
    var below=l.getBlockState(p.blockPosition().below());
    l.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK,below),p.getX(),p.getY()+.1,p.getZ(),30,.9,.25,.9,.1);
    p.playSound(SoundEvents.SLIME_BLOCK_BREAK,1,.75f);
   }else if(phase>80){p.setExtraStage(0);p.actionTicks=75;}
   return;
  }
  if(p.actionTicks>0){p.actionTicks--;return;}
  if(!p.onGround()||p.tickCount%4!=0)return;
  var target=l.getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(7.25,2,7.25),x->target(p,x)&&p.distanceToSqr(x)<54&&p.hasLineOfSight(x)).stream()
    .min(java.util.Comparator.comparingDouble(p::distanceToSqr)).orElse(null);
  if(target==null)return;
  var delta=target.position().subtract(p.position());
  var horiz=new Vec3(delta.x,0,delta.z);
  var vel=horiz.normalize().scale(Math.min(.64,horiz.length()*.085));
  p.motion.begin(p,PlantMotion.NORMAL);p.lookAt(target,180,45);p.setDeltaMovement(vel.x,.50,vel.z);p.hasImpulse=true;p.setExtraStage(1);
  p.playSound(SoundEvents.SLIME_JUMP,1,.8f);
 }
 private static boolean target(Plantz.Plant p,LivingEntity e){
  return e.isAlive()&&!(e instanceof Plantz.Plant)&&(e instanceof Zombie||(p.owner!=null&&e instanceof Enemy)||(p.owner==null&&e instanceof Player player&&!player.isCreative()&&!player.isSpectator()));
 }
}