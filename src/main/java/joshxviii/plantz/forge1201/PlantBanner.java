// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.*;

final class PlantBanner extends HorizontalDirectionalBlock {
 static final String CENTER="plantz:omen_flag_center", DIMENSION="plantz:omen_flag_dimension";
 PlantBanner(){super(Properties.of().strength(1).sound(SoundType.WOOD).noOcclusion());registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH));}
 @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING);}
 @Override public BlockState getStateForPlacement(BlockPlaceContext c){return defaultBlockState().setValue(FACING,c.getHorizontalDirection().getOpposite());}
 @Override public BlockState rotate(BlockState s,Rotation r){return s.setValue(FACING,r.rotate(s.getValue(FACING)));}
 @Override public BlockState mirror(BlockState s,Mirror m){return rotate(s,m.getRotation(s.getValue(FACING)));}
 @Override public VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return box(7,0,7,9,24,9);}
 @Override public VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return box(7,0,7,9,16,9);}
 @Override public void onPlace(BlockState state,Level l,BlockPos pos,BlockState old,boolean moving){
  super.onPlace(state,l,pos,old,moving);if(l instanceof ServerLevel at&&old.getBlock()!=this){var book=RaidBook.get(at);if(book.flags.add(pos.immutable()))book.setDirty();}
 }
 @Override public void onRemove(BlockState state,Level l,BlockPos pos,BlockState next,boolean moving){
  super.onRemove(state,l,pos,next,moving);if(l instanceof ServerLevel at&&next.getBlock()!=this){var book=RaidBook.get(at);if(book.flags.remove(pos))book.setDirty();}
 }
 static void pulse(ServerLevel level,BlockPos at){
  var box=new AABB(at);
  for(var plant:level.getEntitiesOfClass(Plantz.Plant.class,box.inflate(5),v->v.isAlive()&&v.owner!=null))plant.powered=25;
  if(level.getDifficulty()==Difficulty.PEACEFUL)return;
  for(var p:level.getPlayers(player->!player.isSpectator()&&box.inflate(24).contains(player.position())&&player.hasEffect(MobEffects.BAD_OMEN))){
   var bad=p.getEffect(MobEffects.BAD_OMEN);
   if(bad==null)continue;
   p.removeEffect(MobEffects.BAD_OMEN);
   var data=p.getPersistentData();data.putLong(CENTER,at.asLong());data.putString(DIMENSION,level.dimension().location().toString());
   p.addEffect(new MobEffectInstance(Plantz.ZOMBIE_OMEN.get(),600,bad.getAmplifier(),false,true,true));
   p.displayClientMessage(Component.translatable("message.plantz.omen_warning",bad.getAmplifier()+1),false);
  }
 }
 static final class Omen extends MobEffect {
  Omen(){super(MobEffectCategory.NEUTRAL,0x13CCAC);}
  @Override public boolean isDurationEffectTick(int duration,int amp){return duration==1;}
  @Override public void applyEffectTick(LivingEntity target,int amp){
   if(!(target instanceof ServerPlayer p)||p.isSpectator())return;
   var l=p.serverLevel();var n=p.getPersistentData();
   if(!n.getString(DIMENSION).equals(l.dimension().location().toString())||l.getDifficulty()==Difficulty.PEACEFUL)return;
   var center=BlockPos.of(n.getLong(CENTER));
   if(!l.hasChunkAt(center)||!l.getBlockState(center).is(Plantz.PLANT_FLAG_BLOCK.get())||p.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(center))>64*64)return;
   if(RaidBook.startWithOmen(l,center.above(),p,amp+1))p.displayClientMessage(Component.translatable("message.plantz.omen_raid"),false);
   n.remove(CENTER);n.remove(DIMENSION);
  }
 }
}