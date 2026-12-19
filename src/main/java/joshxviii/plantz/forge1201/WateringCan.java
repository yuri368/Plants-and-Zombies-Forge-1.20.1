// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import java.util.List;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.tags.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.*;

final class WateringCan extends Item {
 static final int CAPACITY=32;
 WateringCan(){super(new Properties().stacksTo(1));}
 static int water(ItemStack stack){return stack.getTag()==null?0:Math.max(0,Math.min(CAPACITY,stack.getTag().getInt("StoredWater")));}
 static void change(ItemStack stack,int delta){stack.getOrCreateTag().putInt("StoredWater",Math.max(0,Math.min(CAPACITY,water(stack)+delta)));}
 @Override public void appendHoverText(ItemStack stack,Level level,List<Component> tips,TooltipFlag flag){tips.add(Component.translatable("tooltip.plantz.stored_water",water(stack),CAPACITY));}
 @Override public InteractionResultHolder<ItemStack> use(Level l,Player p,InteractionHand hand){
  var stack=p.getItemInHand(hand);var hit=getPlayerPOVHitResult(l,p,ClipContext.Fluid.SOURCE_ONLY);
  if(hit.getType()==HitResult.Type.MISS)return InteractionResultHolder.pass(stack);
  BlockPos pos=hit.getBlockPos();
  if(l.getFluidState(pos).is(FluidTags.WATER)&&water(stack)<CAPACITY&&l.mayInteract(p,pos)){
   if(!l.isClientSide){change(stack,4);l.playSound(null,pos,SoundEvents.BOTTLE_FILL,SoundSource.PLAYERS,.9f,.9f);}
   return InteractionResultHolder.sidedSuccess(stack,l.isClientSide);
  }
  return InteractionResultHolder.pass(stack);
 }
 @Override public InteractionResult useOn(UseOnContext c){
  var l=c.getLevel();var p=c.getPlayer();var pos=c.getClickedPos();var state=l.getBlockState(pos);var stack=c.getItemInHand();
  if(p==null||!l.mayInteract(p,pos))return InteractionResult.PASS;
  if(state.is(Blocks.WATER_CAULDRON)&&p.isShiftKeyDown()&&water(stack)<CAPACITY){
   int lvl=state.getValue(LayeredCauldronBlock.LEVEL);
   if(!l.isClientSide){l.setBlockAndUpdate(pos,lvl>1?state.setValue(LayeredCauldronBlock.LEVEL,lvl-1):Blocks.CAULDRON.defaultBlockState());change(stack,2);l.playSound(null,pos,SoundEvents.BOTTLE_FILL,SoundSource.PLAYERS,.9f,.9f);}
   return InteractionResult.sidedSuccess(l.isClientSide);
  }
  if(p.isShiftKeyDown()||water(stack)<2||c.getClickedFace()==Direction.DOWN)return InteractionResult.PASS;
  var newState=state;
  if(state.is(BlockTags.FIRE))newState=Blocks.AIR.defaultBlockState();
  else if(state.is(BlockTags.CONVERTABLE_TO_MUD))newState=Blocks.MUD.defaultBlockState();
  else if(state.hasProperty(BlockStateProperties.MOISTURE)&&state.getValue(BlockStateProperties.MOISTURE)<7)newState=state.setValue(BlockStateProperties.MOISTURE,7);
  else if(state.is(Blocks.CAULDRON))newState=Blocks.WATER_CAULDRON.defaultBlockState();
  else if(state.is(Blocks.WATER_CAULDRON)&&state.getValue(LayeredCauldronBlock.LEVEL)<3)newState=state.cycle(LayeredCauldronBlock.LEVEL);
  if(newState==state)return InteractionResult.PASS;
  if(!l.isClientSide&&l.setBlockAndUpdate(pos,newState)){if(!p.getAbilities().instabuild)change(stack,-2);l.playSound(null,pos,SoundEvents.BOTTLE_EMPTY,SoundSource.PLAYERS,.8f,1);}
  return InteractionResult.sidedSuccess(l.isClientSide);
 }
}