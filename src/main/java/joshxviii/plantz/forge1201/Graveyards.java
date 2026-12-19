// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import java.util.UUID;
import java.util.LinkedHashSet;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.*;
import net.minecraft.world.phys.*;
import net.minecraft.world.phys.shapes.*;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.*;

final class Graveyards {
 private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES=DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES,"plantz");
 static final RegistryObject<Block> STONE=Plantz.BLOCKS.register("gravestone",Gravestone::new);
 static final RegistryObject<Item> STONE_ITEM=Plantz.ITEMS.register("gravestone",()->new BlockItem(STONE.get(),new Item.Properties()));
 static final RegistryObject<Item> OMEN_BOTTLE=Plantz.ITEMS.register("ominous_bottle",OmenBottle::new);
 static final RegistryObject<BlockEntityType<Grave>> GRAVE=BLOCK_ENTITIES.register("gravestone",()->BlockEntityType.Builder.of(Grave::new,STONE.get()).build(null));
 private static final TagKey<net.minecraft.world.level.biome.Biome> DAY_GRAVES=TagKey.create(Registries.BIOME,new ResourceLocation("plantz","gravestone_ignore_brightness"));

 static void init(IEventBus bus){BLOCK_ENTITIES.register(bus);bus.addListener(Graveyards::optionalBiome);}
 private static void optionalBiome(FMLCommonSetupEvent e){
  if(ModList.get().isLoaded("terrablender")) e.enqueueWork(GraveBlender::register);
 }

 static final class Gravestone extends BaseEntityBlock implements SimpleWaterloggedBlock {
  private static final VoxelShape NS=Shapes.or(box(0,0,5,16,2,11),box(2,2,6,14,16,10));
  private static final VoxelShape EW=Shapes.or(box(5,0,0,11,2,16),box(6,2,2,10,16,14));
  Gravestone(){super(BlockBehaviour.Properties.copy(Blocks.DEEPSLATE).strength(2.5f,5).noOcclusion());registerDefaultState(stateDefinition.any().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH).setValue(BlockStateProperties.WATERLOGGED,false));}
  @Override public RenderShape getRenderShape(BlockState state){return RenderShape.MODEL;}
  @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(BlockStateProperties.HORIZONTAL_FACING,BlockStateProperties.WATERLOGGED);}
  @Override public BlockState getStateForPlacement(BlockPlaceContext c){return defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,c.getHorizontalDirection().getOpposite()).setValue(BlockStateProperties.WATERLOGGED,c.getLevel().getFluidState(c.getClickedPos()).is(Fluids.WATER));}
  @Override public BlockState rotate(BlockState state,Rotation rotation){return state.setValue(BlockStateProperties.HORIZONTAL_FACING,rotation.rotate(state.getValue(BlockStateProperties.HORIZONTAL_FACING)));}
  @Override public BlockState mirror(BlockState state,Mirror mirror){return rotate(state,mirror.getRotation(state.getValue(BlockStateProperties.HORIZONTAL_FACING)));}
  @Override public VoxelShape getShape(BlockState state,BlockGetter l,BlockPos p,CollisionContext ctx){return state.getValue(BlockStateProperties.HORIZONTAL_FACING).getAxis()==Direction.Axis.X?EW:NS;}
  @Override public FluidState getFluidState(BlockState state){return state.getValue(BlockStateProperties.WATERLOGGED)?Fluids.WATER.getSource(false):super.getFluidState(state);}
  @Override public BlockState updateShape(BlockState state,Direction d,BlockState adjacent,LevelAccessor l,BlockPos p,BlockPos n){if(state.getValue(BlockStateProperties.WATERLOGGED))l.scheduleTick(p,Fluids.WATER,Fluids.WATER.getTickDelay(l));return super.updateShape(state,d,adjacent,l,p,n);}
  @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new Grave(p,s);}
  @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l,BlockState s,BlockEntityType<T> t){return l.isClientSide?null:createTickerHelper(t,GRAVE.get(),Grave::tick);}
  @Override public void playerDestroy(Level l,Player player,BlockPos p,BlockState s,BlockEntity be,ItemStack tool){
   super.playerDestroy(l,player,p,s,be,tool);
   if(l instanceof ServerLevel sl&&!player.isCreative()&&net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(net.minecraft.world.item.enchantment.Enchantments.SILK_TOUCH,tool)==0){
    var ctx=new net.minecraft.world.level.storage.loot.LootParams.Builder(sl)
      .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN,Vec3.atCenterOf(p))
      .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST);
    for(var item:sl.getServer().getLootData().getLootTable(new ResourceLocation("plantz","chests/gravestone_treasure")).getRandomItems(ctx))popResource(sl,p,item);
   }
  }
 }

 static final class Grave extends BlockEntity {
  int wait=400;
  private final LinkedHashSet<UUID> zombies=new LinkedHashSet<>();
  Grave(BlockPos p,BlockState s){super(GRAVE.get(),p,s);}
  @Override protected void saveAdditional(CompoundTag n){super.saveAdditional(n);n.putInt("SpawnWait",wait);var list=new ListTag();for(var id:zombies)list.add(NbtUtils.createUUID(id));n.put("tracked_zombies",list);}
  @Override public void load(CompoundTag n){super.load(n);wait=n.contains("SpawnWait")?Math.max(n.getInt("SpawnWait"),0):400;zombies.clear();for(var id:n.getList("tracked_zombies",Tag.TAG_INT_ARRAY))zombies.add(NbtUtils.loadUUID(id));}
  int tracked(){return zombies.size();}
  static void tick(Level l,BlockPos p,BlockState s,Grave g){
   if(!(l instanceof ServerLevel sl)||l.getDifficulty()==Difficulty.PEACEFUL||!l.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING))return;
   if(g.wait>0){g.wait--;return;}
   g.wait=40;
   if(!sl.getBiome(p).is(DAY_GRAVES)&&sl.isDay()&&sl.getBrightness(LightLayer.SKY,p)>=7)return;
   var center=Vec3.atCenterOf(p);
   if(sl.getNearestPlayer(center.x,center.y,center.z,24,true)==null)return;
   // Activation requires fully loaded nearby space. Forget unloaded, gone or dead raiders; the local cap still counts all live zombies.
   var nearby=sl.getEntitiesOfClass(Zombie.class,AABB.ofSize(center,32,16,32),Zombie::isAlive);
   if(g.zombies.removeIf(id->nearby.stream().noneMatch(z->z.getUUID().equals(id))))g.setChanged();
   if(nearby.size()>=3||g.zombies.size()>=2)return;
   var here=pickPosition(sl,p);if(here==null)return;
   var zombie=pickZombie(sl.random).create(sl);if(zombie==null)return;
   zombie.moveTo(here.getX()+.5,here.getY(),here.getZ()+.5,sl.random.nextFloat()*360,0);
   if(!sl.noCollision(zombie))return;
   zombie.finalizeSpawn(sl,sl.getCurrentDifficultyAt(here),MobSpawnType.REINFORCEMENT,null,null);
   if(!sl.addFreshEntity(zombie))return;
   g.zombies.add(zombie.getUUID());g.wait=400+sl.random.nextInt(201);g.setChanged();
   sl.sendParticles(ParticleTypes.WARPED_SPORE,center.x,center.y,center.z,8,.25,.125,.25,.03);
   sl.playSound(null,p,SoundEvents.ZOMBIE_AMBIENT,SoundSource.BLOCKS,.55f,1.35f);
  }
  private static BlockPos pickPosition(ServerLevel l,BlockPos p){
   for(int i=0;i<8;i++){
    var pos=p.offset(l.random.nextInt(7)-3,0,l.random.nextInt(7)-3);
    if(!l.hasChunkAt(pos))continue;
    while(pos.getY()>p.getY()-4&&l.isEmptyBlock(pos.below()))pos=pos.below();
    while(pos.getY()<p.getY()+4&&!l.isEmptyBlock(pos))pos=pos.above();
    if(l.isEmptyBlock(pos)&&l.isEmptyBlock(pos.above())&&l.getBlockState(pos.below()).isFaceSturdy(l,pos.below(),Direction.UP))return pos;
   }return null;
  }
  @SuppressWarnings("unchecked") private static EntityType<? extends Zombie> pickZombie(RandomSource r){
   int roll=r.nextInt(53);
   if(roll<40)return Plantz.BROWNCOAT.get();
   if(roll<48)return Plantz.NEWSPAPER_ZOMBIE.get();
   if(roll<50){
    var digger=ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("plantz","digger_zombie"));
    if(digger!=null)return (EntityType<? extends Zombie>)digger;
    return Plantz.BROWNCOAT.get();
   }
   return roll<52?Plantz.DISCO.get():Plantz.ALL_STAR.get();
  }
 }

 private static final class OmenBottle extends Item {
  OmenBottle(){super(new Properties().stacksTo(16).rarity(Rarity.UNCOMMON));}
  @Override public InteractionResultHolder<ItemStack> use(Level l,Player p,InteractionHand hand){return ItemUtils.startUsingInstantly(l,p,hand);}
  @Override public int getUseDuration(ItemStack s){return 32;}
  @Override public UseAnim getUseAnimation(ItemStack s){return UseAnim.DRINK;}
  @Override public ItemStack finishUsingItem(ItemStack s,Level l,LivingEntity e){
   if(!l.isClientSide)e.addEffect(new MobEffectInstance(MobEffects.BAD_OMEN,120000,amplifier(s)));
   if(e instanceof Player p&&!p.getAbilities().instabuild){
    s.shrink(1);var empty=new ItemStack(Items.GLASS_BOTTLE);if(s.isEmpty())return empty;if(!p.getInventory().add(empty))p.drop(empty,false);
   } return s;
  }
  @Override public void appendHoverText(ItemStack s,Level l,java.util.List<net.minecraft.network.chat.Component> tooltip,TooltipFlag flag){tooltip.add(net.minecraft.network.chat.Component.translatable("item.plantz.ominous_bottle.level",amplifier(s)+1));}
  private static int amplifier(ItemStack s){var tag=s.getTag();return tag==null?0:Math.max(0,Math.min(4,tag.getInt("BadOmenAmplifier")));}
 }
}
