// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.player.Player;

final class Cherry {
 private Cherry(){}
 static boolean target(Plantz.Plant p,LivingEntity e){
  return e.isAlive()&&!(e instanceof Plantz.Plant)&&(e instanceof Zombie||(p.owner!=null&&e instanceof Enemy)||(p.owner==null&&e instanceof Player player&&!player.isCreative()&&!player.isSpectator()));
 }
 static void tick(Plantz.Plant p,ServerLevel level){
  if(p.actionTicks>0){p.actionTicks--;return;}
  int fuse=p.getExtraStage();
  boolean armed=!level.getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(3),
    e->target(p,e)&&p.distanceToSqr(e)<9&&p.hasLineOfSight(e)).isEmpty();
  int next=armed?Math.min(fuse+1,30):Math.max(fuse-1,0);p.setExtraStage(next);
  if(next==1&&fuse==0)p.playSound(SoundEvents.CREEPER_PRIMED,1,1.1f);
  if(next<30)return;
  for(var e:level.getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(2.5),
    v->target(p,v)&&p.distanceToSqr(v)<6.25&&p.hasLineOfSight(v))){
   double factor=1-Math.sqrt(p.distanceToSqr(e))/2.5;
   e.hurt(level.damageSources().mobAttack(p),(float)(36*factor));
  }
  level.sendParticles(net.minecraft.core.particles.ParticleTypes.EXPLOSION_EMITTER,p.getX(),p.getY()+.25,p.getZ(),1,0,0,0,0);
  p.playSound(SoundEvents.GENERIC_EXPLODE,1,1);p.discard();
 }
}