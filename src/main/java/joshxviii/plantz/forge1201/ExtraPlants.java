// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.*;
import net.minecraft.world.level.storage.loot.entries.*;
import net.minecraft.world.level.storage.loot.functions.*;
import net.minecraft.world.level.storage.loot.predicates.*;
import net.minecraft.world.level.storage.loot.providers.number.*;
import net.minecraftforge.event.LootTableLoadEvent;

final class ExtraPlants {
 static final TagKey<net.minecraft.world.level.block.Block> CAVE=TagKey.create(Registries.BLOCK,new ResourceLocation("plantz","can_survive_on/cave"));
 static boolean caveSurface(BlockState soil){return soil.is(CAVE);}
 static boolean naturalCave( net.minecraft.world.entity.EntityType<Plantz.Plant> t,ServerLevelAccessor level,MobSpawnType reason,BlockPos at,net.minecraft.util.RandomSource rng) {
  return caveSurface(level.getBlockState(at.below()))&&level.getFluidState(at).isEmpty()&&level.getBlockState(at).getCollisionShape(level,at).isEmpty()
      && level.getEntitiesOfClass(Plantz.Plant.class,new net.minecraft.world.phys.AABB(at).inflate(42),v->v.tickCount>0).isEmpty();
 }
 static void addVillageLoot(LootTableLoadEvent e){
  String name=e.getName().getPath();
  if(!e.getName().getNamespace().equals("minecraft")||!name.matches("chests/village/village_(plains|desert|savanna|snowy|taiga)_house"))return;
  var data=Progression.seed(Plantz.POTATO.get(),null).getTag();
  e.getTable().addPool(LootPool.lootPool().name("plantz:potatomine_found").setRolls(ConstantValue.exactly(1f))
    .when(LootItemRandomChanceCondition.randomChance(.4f*(8f/24f)))
    .add(LootItem.lootTableItem(Plantz.SEED.get()).apply(SetNbtFunction.setTag(data))).build());
 }
 static boolean runSpecial(Plantz.Plant p,ServerLevel l){
  if(p.getType()==Plantz.MUSHROOM.get()){
   if(p.getExtraStage()<3400)p.setExtraStage(p.getExtraStage()+1);
   if(!awake(p))return true;
   if(p.actionTicks==11)p.motion.begin(p,PlantMotion.NORMAL);
   if(--p.actionTicks<=0){SunOrb.award(l,p.position().add(0,.45,0),p.getExtraStage()<3400?1:2);p.actionTicks=1290+l.random.nextInt(31);}
   return true;
  }
  if(p.getType()!=Plantz.POTATO.get())return false;
  if(p.actionTicks>0){
   p.buried(true);
   if(--p.actionTicks==0){p.buried(false);p.motion.begin(p,PlantMotion.RISE);}
   return true;
  }
  p.buried(false);
  var near=l.getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(.15),v->v.isAlive()&&!(v instanceof Plantz.Plant)&&(v instanceof Enemy||v instanceof Player&&p.owner==null));
  if(near.isEmpty())return true;
  // Radius/damage follow the source. Avoid block destruction and protect owned plants and players.
  for(var target:l.getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(1),v->v.isAlive()&&!(v instanceof Plantz.Plant)&&(v instanceof Enemy||v instanceof Player&&p.owner==null))){
   double dist=Math.sqrt(target.distanceToSqr(p));
   if(near.contains(target)||dist<1){float damage=(float)(15d*Math.max(.18,1d-dist));target.hurt(l.damageSources().mobAttack(p),damage);}
  }
  l.sendParticles(net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE,p.getX(),p.getY()+.25,p.getZ(),10,.2,.15,.2,.04);
  p.playSound(net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE,1,1.2f);p.discard();return true;
 }
 static boolean awake(Plantz.Plant p){
  if(p.level().isClientSide)return !p.asleep();
  return p.caffeinated()||!p.level().isDay()||p.level().getBrightness(LightLayer.SKY,BlockPos.containing(p.getX(),p.getEyeY(),p.getZ()))<7;
 }
}