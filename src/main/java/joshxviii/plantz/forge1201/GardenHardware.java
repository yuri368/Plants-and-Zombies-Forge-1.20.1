// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.material.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.*;

final class GardenHardware {
 static final int CAP=512;
 static final String CHARGE="StoredSun";
 static final DeferredRegister<BlockEntityType<?>> ENTITIES=DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES,"plantz");
 static final RegistryObject<Block> ZEN=Plantz.BLOCKS.register("zen_plant_pot",ZenPot::new);
 static final RegistryObject<Block> BATTERY=Plantz.BLOCKS.register("sun_battery",BatteryBlock::new);
 static final RegistryObject<BlockEntityType<Cell>> CELL=ENTITIES.register("sun_battery",()->BlockEntityType.Builder.of(Cell::new,BATTERY.get()).build(null));
 static final RegistryObject<Item> ZEN_ITEM=blockItem("zen_plant_pot",ZEN);
 static final RegistryObject<Item> BATTERY_ITEM=Plantz.ITEMS.register("sun_battery",BatteryItem::new);
 static final RegistryObject<Item> ALLOY=Plantz.ITEMS.register("brainz_alloy",()->new Item(new Item.Properties()));
 static final RegistryObject<Item> ZOMBURGER=Plantz.ITEMS.register("zomburger",()->new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(7).saturationMod(.8f).build())));
 static final RegistryObject<Block> ALLOY_BLOCK=metal("brainz_alloy_block",4f,8f),STRONG_ALLOY=metal("reinforced_brainz_alloy_block",6f,24f),
   TREAD_ALLOY=metal("treaded_brainz_alloy_block",4f,8f),SMOOTH_ALLOY=metal("smooth_brainz_alloy_block",4f,8f);
 static final RegistryObject<Item> ALLOY_BLOCK_ITEM=blockItem("brainz_alloy_block",ALLOY_BLOCK), STRONG_ALLOY_ITEM=blockItem("reinforced_brainz_alloy_block",STRONG_ALLOY),
   TREAD_ALLOY_ITEM=blockItem("treaded_brainz_alloy_block",TREAD_ALLOY), SMOOTH_ALLOY_ITEM=blockItem("smooth_brainz_alloy_block",SMOOTH_ALLOY);
 private GardenHardware(){}
 static void init(IEventBus bus){ENTITIES.register(bus);}
 static RegistryObject<Block> metal(String id,float hardness,float resistance){return Plantz.BLOCKS.register(id,()->new Block(BlockBehaviour.Properties.of().strength(hardness,resistance).sound(SoundType.METAL).requiresCorrectToolForDrops()));}
 static RegistryObject<Item> blockItem(String id,RegistryObject<Block> b){return Plantz.ITEMS.register(id,()->new BlockItem(b.get(),new Item.Properties()));}
 static int stored(ItemStack item){return Mth.clamp(item.getTag()==null?0:item.getTag().getInt(CHARGE),0,CAP);}
 static void set(ItemStack item,int count){int n=Mth.clamp(count,0,CAP);if(n==0)item.removeTagKey(CHARGE);else item.getOrCreateTag().putInt(CHARGE,n);}
 static int signal(int n){return n<=0?0:Math.max(1,(15*Mth.clamp(n,0,CAP))/CAP);}
 static int sunAvailable(Player p){
  int total=0;var inventory=p.getInventory();for(int i=0;i<inventory.getContainerSize();i++){var item=inventory.getItem(i);if(item.is(Plantz.SUN.get()))total+=item.getCount();else if(item.is(BATTERY_ITEM.get()))total+=stored(item);}return total;
 }
 static boolean spend(Player p,int n){
  if(n<0||sunAvailable(p)<n)return false;
  var inventory=p.getInventory();
  for(int i=0;i<inventory.getContainerSize()&&n>0;i++){var item=inventory.getItem(i);if(item.is(BATTERY_ITEM.get())){int have=stored(item), used=Math.min(have,n);set(item,have-used);n-=used;}}
  for(int i=0;i<inventory.getContainerSize()&&n>0;i++){var item=inventory.getItem(i);if(item.is(Plantz.SUN.get())){int used=Math.min(item.getCount(),n);item.shrink(used);n-=used;}}
  inventory.setChanged();return true;
 }
 static final class ZenPot extends PlantPot {
  private static final VoxelShape FLOOR=Shapes.or(box(0,0,0,16,3,16),box(2,3,2,14,7,14));
  private static final VoxelShape INSIDE=box(2,7,2,14,9,14);
  private static final VoxelShape OUTLINE=Shapes.or(FLOOR,Shapes.join(box(1,7,1,15,9,15),box(3,7,3,13,9,13),BooleanOp.ONLY_FIRST));
  @Override public VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return OUTLINE;}
  @Override public VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return FLOOR;}
  @Override public VoxelShape getInteractionShape(BlockState s,BlockGetter l,BlockPos p){return INSIDE;}
 }
 static final class BatteryItem extends BlockItem {
  BatteryItem(){super(BATTERY.get(),new Item.Properties().stacksTo(1));}
  @Override public InteractionResult useOn(UseOnContext c){return c.getPlayer()==null||c.getPlayer().isShiftKeyDown()?super.useOn(c):InteractionResult.PASS;}
  @Override public boolean isBarVisible(ItemStack s){return stored(s)>0;}
  @Override public int getBarColor(ItemStack s){return stored(s)>=CAP?0xDB4230:0xFFDF66;}
  @Override public int getBarWidth(ItemStack s){return Mth.ceil((13f*stored(s))/CAP);}
  @Override public void appendHoverText(ItemStack s,Level l,List<Component> lines,TooltipFlag flag){
   lines.add(Component.translatable("component.plantz.stored_sun.description").withStyle(ChatFormatting.DARK_GRAY,ChatFormatting.ITALIC));
   lines.add(Component.translatable("component.plantz.stored_sun",stored(s),CAP).withStyle(ChatFormatting.YELLOW));
  }
  private boolean transfer(ItemStack cell,ItemStack outside,Slot slot,ClickAction click,Player p,java.util.function.Predicate<ItemStack> out){
   if(cell.getCount()!=1||!slot.allowModification(p))return false;
   if(click==ClickAction.PRIMARY&&outside.is(Plantz.SUN.get())){
    int n=Math.min(CAP-stored(cell),outside.getCount());set(cell,stored(cell)+n);outside.shrink(n);slot.setChanged();return true;
   }
   if(click==ClickAction.SECONDARY&&outside.isEmpty()){
    int n=Math.min(Plantz.SUN.get().getMaxStackSize(),stored(cell));
    if(n>0&&out.test(new ItemStack(Plantz.SUN.get(),n))){set(cell,stored(cell)-n);slot.setChanged();}return true;
   }
   return false;
  }
  @Override public boolean overrideOtherStackedOnMe(ItemStack cell,ItemStack outside,Slot slot,ClickAction click,Player p,SlotAccess cursor){return transfer(cell,outside,slot,click,p,cursor::set);}
  @Override public boolean overrideStackedOnOther(ItemStack cell,Slot slot,ClickAction click,Player p){return transfer(cell,slot.getItem(),slot,click,p,s->{if(!slot.mayPlace(s)||slot.getMaxStackSize(s)<s.getCount())return false;slot.set(s);return true;});}
 }
 static final class BatteryBlock extends FaceAttachedHorizontalDirectionalBlock implements EntityBlock,SimpleWaterloggedBlock {
  private static final BooleanProperty WATER=BlockStateProperties.WATERLOGGED;
  private static final IntegerProperty LEVEL=BlockStateProperties.LEVEL;
  BatteryBlock(){super(BlockBehaviour.Properties.of().strength(1.2f,6f).sound(SoundType.COPPER).noOcclusion().lightLevel(s->s.getValue(LEVEL)));registerDefaultState(stateDefinition.any().setValue(FACE,AttachFace.FLOOR).setValue(FACING,Direction.NORTH).setValue(WATER,false).setValue(LEVEL,0));}
  @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACE,FACING,WATER,LEVEL);}
  @Override public BlockState getStateForPlacement(BlockPlaceContext c){var s=super.getStateForPlacement(c);return s==null?null:s.setValue(WATER,c.getLevel().getFluidState(c.getClickedPos()).getType()==Fluids.WATER).setValue(LEVEL,signal(stored(c.getItemInHand())));}
  @Override public void setPlacedBy(Level l,BlockPos p,BlockState s,LivingEntity e,ItemStack item){if(!l.isClientSide&&l.getBlockEntity(p) instanceof Cell b)b.set(stored(item));}
  @Override public VoxelShape getShape(BlockState s,BlockGetter w,BlockPos p,CollisionContext c){
   if(s.getValue(FACE)==AttachFace.FLOOR)return box(4,0,4,12,11,12);
   if(s.getValue(FACE)==AttachFace.CEILING)return box(4,5,4,12,16,12);
   return switch(s.getValue(FACING)){case NORTH->box(4,4,5,12,12,16);case SOUTH->box(4,4,0,12,12,11);case EAST->box(0,4,4,11,12,12);default->box(5,4,4,16,12,12);};
  }
  @Override public FluidState getFluidState(BlockState s){return s.getValue(WATER)?Fluids.WATER.getSource(false):super.getFluidState(s);}
  @Override public BlockState updateShape(BlockState s,Direction d,BlockState n,LevelAccessor l,BlockPos p,BlockPos q){if(s.getValue(WATER))l.scheduleTick(p,Fluids.WATER,Fluids.WATER.getTickDelay(l));return super.updateShape(s,d,n,l,p,q);}
  @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new Cell(p,s);}
  @Override public InteractionResult use(BlockState s,Level l,BlockPos p,Player player,InteractionHand h,BlockHitResult hit){
   var item=player.getItemInHand(h);if(!item.is(Plantz.SUN.get()))return InteractionResult.PASS;
   if(!(l.getBlockEntity(p) instanceof Cell c)||c.charge>=CAP)return InteractionResult.FAIL;
   if(!l.isClientSide){c.set(c.charge+1);if(!player.getAbilities().instabuild)item.shrink(1);}
   return InteractionResult.sidedSuccess(l.isClientSide);
  }
  @Override public int getAnalogOutputSignal(BlockState s,Level l,BlockPos p){return s.getValue(LEVEL);}
  @Override public boolean hasAnalogOutputSignal(BlockState s){return true;}
 }
 static final class Cell extends BlockEntity {
  int charge;
  Cell(BlockPos p,BlockState s){super(CELL.get(),p,s);}
  void set(int n){
   n=Mth.clamp(n,0,CAP);if(n==charge)return;charge=n;setChanged();
   if(level!=null&&!level.isClientSide){var s=getBlockState();int output=signal(charge);if(s.getValue(BatteryBlock.LEVEL)!=output)level.setBlock(worldPosition,s.setValue(BatteryBlock.LEVEL,output),Block.UPDATE_ALL);level.updateNeighbourForOutputSignal(worldPosition,s.getBlock());}
  }
  @Override protected void saveAdditional(CompoundTag tag){super.saveAdditional(tag);tag.putInt(CHARGE,charge);}
  @Override public void load(CompoundTag tag){super.load(tag);charge=Mth.clamp(tag.getInt(CHARGE),0,CAP);}
  @Override public CompoundTag getUpdateTag(){return saveWithoutMetadata();}
  @Override public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket(){return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);}
 }
}

