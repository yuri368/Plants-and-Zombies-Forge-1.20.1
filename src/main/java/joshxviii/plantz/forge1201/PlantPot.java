// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import net.minecraft.core.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.*;
import net.minecraft.world.phys.shapes.*;

class PlantPot extends HorizontalDirectionalBlock implements SimpleWaterloggedBlock {
 private static final VoxelShape BASE=box(2,0,2,14,6,14);
 private static final VoxelShape RIM=Shapes.join(box(1,6,1,15,8,15),box(3,6,3,13,8,13),BooleanOp.ONLY_FIRST);
 private static final VoxelShape OUTLINE=Shapes.or(BASE,RIM);
 PlantPot(){super(Properties.of().strength(.7f).sound(SoundType.DECORATED_POT).noOcclusion());registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(BlockStateProperties.WATERLOGGED,false));}
 @Override public VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return OUTLINE;}
 @Override public VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return BASE;}
 @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,BlockStateProperties.WATERLOGGED);}
 @Override public BlockState getStateForPlacement(BlockPlaceContext c){return defaultBlockState().setValue(FACING,c.getHorizontalDirection().getOpposite()).setValue(BlockStateProperties.WATERLOGGED,c.getLevel().getFluidState(c.getClickedPos()).getType()==Fluids.WATER);}
 @Override public BlockState rotate(BlockState s,Rotation r){return s.setValue(FACING,r.rotate(s.getValue(FACING)));}
 @Override public BlockState mirror(BlockState s,Mirror m){return rotate(s,m.getRotation(s.getValue(FACING)));}
 @Override public FluidState getFluidState(BlockState s){return s.getValue(BlockStateProperties.WATERLOGGED)?Fluids.WATER.getSource(false):super.getFluidState(s);}
 @Override public BlockState updateShape(BlockState s,Direction d,BlockState neighbour,LevelAccessor l,BlockPos p,BlockPos other){
  if(s.getValue(BlockStateProperties.WATERLOGGED))l.scheduleTick(p,Fluids.WATER,Fluids.WATER.getTickDelay(l));return super.updateShape(s,d,neighbour,l,p,other);
 }
}