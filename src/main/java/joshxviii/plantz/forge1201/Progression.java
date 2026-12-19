// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.registries.ForgeRegistries;

final class Progression {
 static final TagKey<Block> PLANTABLE=TagKey.create(Registries.BLOCK,new ResourceLocation("plantz","plantable"));
 static final TagKey<Block> FARMABLE=TagKey.create(Registries.BLOCK,new ResourceLocation("plantz","farmable"));
 static final TagKey<Block> POT=TagKey.create(Registries.BLOCK,new ResourceLocation("plantz","gives_plant_pot_protection"));
 private static final int BASE_TIME=12000, TICKS_PER_SUN=2400;
 private Progression(){}
 static void introduce(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event){
  if(!(event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player))return;
  var data=player.getPersistentData();var saved=data.getCompound(Player.PERSISTED_NBT_TAG);
  if(saved.getBoolean("plantz:Introduced"))return;
  saved.putBoolean("plantz:Introduced",true);data.put(Player.PERSISTED_NBT_TAG,saved);
  player.sendSystemMessage(Component.translatable("guide.plantz.intro"));
 }
 static void dropBrain(net.minecraftforge.event.entity.living.LivingDropsEvent e){
  var victim=e.getEntity();if(!(victim instanceof net.minecraft.world.entity.monster.Zombie)||!(victim.level() instanceof ServerLevel level)||!level.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)||level.random.nextFloat()>=.03f)return;
  var killer=e.getSource().getEntity();if(killer instanceof Player||killer instanceof Plantz.Plant)e.getDrops().add(new ItemEntity(level,victim.getX(),victim.getY(),victim.getZ(),new ItemStack(Plantz.BRAIN.get())));
 }
 static void registerSpawnRules(SpawnPlacementRegisterEvent e){
  e.register(DiggerZombie.TYPE.get(),SpawnPlacements.Type.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,DiggerZombie::maySpawn,SpawnPlacementRegisterEvent.Operation.REPLACE);
  e.register(Plantz.HYPNO.get(),SpawnPlacements.Type.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,ExtraPlants::naturalCave,SpawnPlacementRegisterEvent.Operation.REPLACE);
  e.register(Plantz.DISCO.get(),SpawnPlacements.Type.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,LateZombie::natural,SpawnPlacementRegisterEvent.Operation.REPLACE);
  e.register(Plantz.ELECTRIC_SLIDE.get(),SpawnPlacements.Type.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,LateZombie.Slide::thunder,SpawnPlacementRegisterEvent.Operation.REPLACE);
  e.register(Plantz.ALL_STAR.get(),SpawnPlacements.Type.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,AllStar::canSpawn,SpawnPlacementRegisterEvent.Operation.REPLACE);
  e.register(Plantz.IMP.get(),SpawnPlacements.Type.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,FootballImp::canSpawn,SpawnPlacementRegisterEvent.Operation.REPLACE);
  e.register(Plantz.NEWSPAPER_ZOMBIE.get(),SpawnPlacements.Type.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,NewspaperZombie::spawnRule,SpawnPlacementRegisterEvent.Operation.REPLACE);
  e.register(Plantz.MUSHROOM.get(),SpawnPlacements.Type.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,ExtraPlants::naturalCave,SpawnPlacementRegisterEvent.Operation.REPLACE);
  e.register(Plantz.BROWNCOAT.get(),SpawnPlacements.Type.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,Browncoat::spawnRule,SpawnPlacementRegisterEvent.Operation.REPLACE);
  for(EntityType<Plantz.Plant> t:List.of(Plantz.FLOWER.get(),Plantz.SHOOTER.get(),Plantz.WALL.get(),Plantz.ICE.get(),Plantz.FIRE.get()))
   e.register(t,SpawnPlacements.Type.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,Progression::spawnRule,SpawnPlacementRegisterEvent.Operation.REPLACE);
 }
 static boolean spawnRule(EntityType<Plantz.Plant> type,ServerLevelAccessor l,MobSpawnType reason,BlockPos p,RandomSource rng){
  return p.getY()>l.getSeaLevel()-8 && l.getBlockState(p.below()).is(PLANTABLE) && l.getBlockState(p).getCollisionShape(l,p).isEmpty()
    && l.getFluidState(p).isEmpty() && (reason==MobSpawnType.SPAWNER?rng.nextFloat()<0.6f:l.getEntitiesOfClass(Plantz.Plant.class,new AABB(p).inflate(42),v->v.tickCount>0).isEmpty());
 }
 static int cost(EntityType<?> type){int completed=GardenRoster.cost(type);if(completed>=0)return completed;var species=RosterPlants.byType.get(type);if(species!=null)return species.cost;return type==Plantz.ELECTRIC_PEA.get()?8:type==Plantz.HYPNO.get()?7:type==Plantz.ICE.get()||type==Plantz.FIRE.get()||type==Plantz.CHERRY.get()||type==Plantz.REPEATER.get()?7:type==Plantz.MUSHROOM.get()?6:type==Plantz.POTATO.get()?3:type==Plantz.SQUASH.get()?4:5;}
 static ItemStack seed(EntityType<?> type,Float health){
  var stack=new ItemStack(Plantz.SEED.get());var n=stack.getOrCreateTag();n.putString("Plant",ForgeRegistries.ENTITY_TYPES.getKey(type).toString());if(health!=null)n.putFloat("PlantHealth",health);return stack;
 }
 static EntityType<Plantz.Plant> variant(ItemStack stack){
  if(stack.getTag()==null)return null;
  return switch(stack.getTag().getString("Plant")){
   case "plantz:sunflower" -> Plantz.FLOWER.get(); case "plantz:peashooter" -> Plantz.SHOOTER.get(); case "plantz:wallnut" -> Plantz.WALL.get();
   case "plantz:ice_peashooter" -> Plantz.ICE.get(); case "plantz:fire_peashooter" -> Plantz.FIRE.get(); case "plantz:sunshroom" -> Plantz.MUSHROOM.get(); case "plantz:potatomine" -> Plantz.POTATO.get(); case "plantz:cherrybomb" -> Plantz.CHERRY.get(); case "plantz:seashroom" -> GardenRoster.SEA.get();case "plantz:tanglekelp" -> GardenRoster.KELP.get();case "plantz:marigold" -> GardenRoster.MARIGOLD.get();case "plantz:explode_o_nut" -> GardenRoster.NUT.get();case "plantz:repeater" -> Plantz.REPEATER.get(); case "plantz:squash" -> Plantz.SQUASH.get(); case "plantz:hypnoshroom" -> Plantz.HYPNO.get(); case "plantz:electric_peashooter" -> Plantz.ELECTRIC_PEA.get(); default -> {var species=RosterPlants.byId.get(stack.getTag().getString("Plant"));yield species==null?null:species.type();}
  };
 }
 static InteractionResult place(UseOnContext c,EntityType<Plantz.Plant> type){return place(c,type,c.getItemInHand(),false);}
 static InteractionResult place(UseOnContext c,EntityType<Plantz.Plant> type,ItemStack payload,boolean glove){
  if(type==null||c.getPlayer()==null||c.getClickedFace()!=Direction.UP&&!GardenRoster.water(type))return InteractionResult.FAIL;
  if(!(c.getLevel() instanceof ServerLevel level))return InteractionResult.SUCCESS;
  var p=c.getPlayer();var soil=c.getClickedPos();var ground=level.getBlockState(soil);var wet=GardenRoster.water(type)&&GardenRoster.inWater(level,soil);var above=wet?soil:soil.above();var inPot=!wet&&ground.getBlock() instanceof PlantPot;
  if(!wet&&(c.getClickedFace()!=Direction.UP||GardenRoster.water(type)&&!ground.is(FARMABLE)))return InteractionResult.FAIL;
  if(!level.mayInteract(p,soil)||!p.mayUseItemAt(above,Direction.UP,c.getItemInHand())||!wet&&!RosterPlants.canRoot(type,ground)||!wet&&!level.getBlockState(above).canBeReplaced())return InteractionResult.FAIL;
  var plant=type.create(level);if(plant==null)return InteractionResult.FAIL;
  var shape=ground.getCollisionShape(level,soil);double height=shape.isEmpty()?1:shape.max(Direction.Axis.Y);
  if(wet)height=.16;else if(inPot)height=ground.is(GardenHardware.ZEN.get())?7.0/16.0:6.0/16.0;
  float yaw=inPot?ground.getValue(PlantPot.FACING).toYRot():p.getYRot()+180;
  plant.moveTo(soil.getX()+.5,soil.getY()+height,soil.getZ()+.5,yaw,0);plant.yBodyRot=yaw;plant.yHeadRot=yaw;
  // The pot is a vessel: its walls may overlap the plant's visual leaves, not the space above.
  AABB box=plant.getBoundingBox();AABB room=inPot?new AABB(box.minX,soil.getY()+.5,box.minZ,box.maxX,box.maxY,box.maxZ):box;
  if(!level.noCollision(plant,room))return InteractionResult.FAIL;
  var overlapping=level.getEntitiesOfClass(Plantz.Plant.class,box);
  if(RosterPlants.shell(type)){
   if(overlapping.stream().anyMatch(a->RosterPlants.shell(a.getType())))return InteractionResult.FAIL;
   var crop=overlapping.stream().filter(a->!RosterPlants.utility(a.getType())&&(a.owner==null||a.owner.equals(p.getUUID())||p.getAbilities().instabuild)).findFirst().orElse(null);
   if(!overlapping.isEmpty()&&crop==null)return InteractionResult.FAIL;
   if(crop!=null)plant.attachment=crop.getUUID();
  }else if(!RosterPlants.utility(type)&&!overlapping.isEmpty())return InteractionResult.FAIL;
  int cost=cost(type);var creative=p.getAbilities().instabuild;var inv=p.getInventory();
  if(!creative&&!glove&&GardenHardware.sunAvailable(p)<cost){p.displayClientMessage(Component.translatable("message.plantz.cost",cost),true);return InteractionResult.FAIL;}
  var n=payload.getTag();
  plant.setTier(GardenTiers.tier(payload),n==null||!n.contains("PlantHealth",99));
  if(n!=null&&n.contains("PlantHealth",99))plant.setHealth(Math.max(1,Math.min(plant.getMaxHealth(),n.getFloat("PlantHealth"))));
  if(payload.hasCustomHoverName())plant.setCustomName(payload.getHoverName());
  plant.owner=p.getUUID();if(type==GardenRoster.MARIGOLD.get()&&n!=null)plant.setExtraStage(GardenRoster.color(n.getString("PlantColor")));if(wet)plant.setNoGravity(true);
  if(glove&&n!=null){if(n.hasUUID("Planter"))plant.owner=n.getUUID("Planter");plant.water=n.getInt("Water");plant.growTime=n.getInt("GrowTime");plant.seedSun=n.getInt("SeedSun");plant.actionTicks=n.getInt("ActionTicks");if(type!=GardenRoster.MARIGOLD.get())plant.setExtraStage(n.getInt("MushroomAge"));}
  plant.setPersistenceRequired();
  if(!level.addFreshEntity(plant))return InteractionResult.FAIL;
  if(!creative&&!glove){GardenHardware.spend(p,cost);c.getItemInHand().shrink(1);inv.setChanged();}
  plant.playSound(net.minecraft.sounds.SoundEvents.BIG_DRIPLEAF_PLACE,1,1);return InteractionResult.CONSUME;
 }
 static class Packet extends Item {
  Packet(){super(new Properties());}
  @Override public Component getName(ItemStack stack){var type=variant(stack);return type==null?super.getName(stack):Component.translatable("item.plantz.packet_for",type.getDescription());}
  @Override public InteractionResult useOn(UseOnContext c){return place(c,variant(c.getItemInHand()));}
  @Override public InteractionResultHolder<ItemStack> use(Level l,Player p,InteractionHand hand){
   var stack=p.getItemInHand(hand);var type=variant(stack);
   if(!GardenRoster.water(type))return InteractionResultHolder.pass(stack);
   var hit=getPlayerPOVHitResult(l,p,ClipContext.Fluid.SOURCE_ONLY);
   if(hit.getType()!=net.minecraft.world.phys.HitResult.Type.BLOCK||!GardenRoster.inWater(l,hit.getBlockPos()))return InteractionResultHolder.pass(stack);
   return new InteractionResultHolder<>(place(new UseOnContext(p,hand,hit),type),stack);
  }
 }
 static boolean onFarm(Plantz.Plant p){return p.level().getBlockState(plantGround(p)).is(FARMABLE);}
 static BlockPos plantGround(Plantz.Plant p){return BlockPos.containing(p.getX(),p.getY()-.015,p.getZ());}
 static int seedSunCost(Plantz.Plant p){if(p.getType()==GardenRoster.MARIGOLD.get())return 32;int base=Math.max(4,cost(p.getType())*2);return p.water>1?base/2:base;}
 static InteractionResult interact(Plantz.Plant plant,Player player,InteractionHand hand){
  var stack=player.getItemInHand(hand);var level=plant.level();var creative=player.getAbilities().instabuild;boolean allowed=creative||plant.owner==null||plant.owner.equals(player.getUUID());
  if(stack.is(Plantz.GLOVE.get()))return GardeningGlove.pickUp(plant,player,stack);
  if(stack.is(ItemTags.SHOVELS)){
   if(!allowed)return InteractionResult.FAIL;
   if(level instanceof ServerLevel sl){
    if(!creative||plant.hasCustomName()){var seed=GardenTiers.carry(plant,GardenRoster.retain(plant,seed(plant.getType(),plant.getHealth())));if(plant.hasCustomName())seed.setHoverName(plant.getCustomName());plant.spawnAtLocation(seed,.5f);}
    if(!creative)stack.hurtAndBreak(4,player,v->v.broadcastBreakEvent(hand));plant.playSound(net.minecraft.sounds.SoundEvents.ROOTED_DIRT_BREAK,1,1);plant.discard();
   }return InteractionResult.sidedSuccess(level.isClientSide);
  }
  if(stack.is(Plantz.SUN.get())){
   if(plant.owner==null||plant.getHealth()<plant.getMaxHealth()||(allowed&&onFarm(plant)&&plant.water>0&&plant.growTime==0)){
    if(level instanceof ServerLevel sl){
     if(plant.owner==null){double ratio=(30.0-cost(plant.getType()))/(30.0+cost(plant.getType()));if(sl.random.nextDouble()<ratio*ratio*ratio){plant.owner=player.getUUID();plant.setPersistenceRequired();player.displayClientMessage(Component.translatable("message.plantz.tamed"),true);}else player.displayClientMessage(Component.translatable("message.plantz.tame_retry"),true);}
     else if(plant.getHealth()<plant.getMaxHealth())plant.heal(2);
     else if(plant.seedSun++>=seedSunCost(plant)){if(plant.owner!=null&&sl.getPlayerByUUID(plant.owner) instanceof net.minecraft.server.level.ServerPlayer owner)AlmanacProgress.award(owner,"grow_plant_seeds","grow_seeds");
      plant.water=0;plant.seedSun=0;
      SeedMutations.resolve(sl,plant,sl.random).forEach(item->plant.spawnAtLocation(item,.5f));
     }
     if(!creative)stack.shrink(1);
    }return InteractionResult.sidedSuccess(level.isClientSide);
   }
  }
  boolean bucket=stack.is(Items.WATER_BUCKET);boolean bottle=stack.is(Items.POTION)&&PotionUtils.getPotion(stack)==Potions.WATER;
  boolean can=stack.is(Plantz.WATERING_CAN.get())&&WateringCan.water(stack)>0;
  if((bucket||bottle||can)&&plant.owner!=null&&allowed&&onFarm(plant)&&plant.water==0){
   if(level instanceof ServerLevel){water(plant,bucket?8:can?2:1);if(!creative){if(can)WateringCan.change(stack,-2);else player.setItemInHand(hand,ItemUtils.createFilledResult(stack,player,new ItemStack(bucket?Items.BUCKET:Items.GLASS_BOTTLE)));}}
   return InteractionResult.sidedSuccess(level.isClientSide);
  }
  if(stack.isEmpty()&&allowed&&plant.owner!=null&&onFarm(plant)){
   if(level instanceof ServerLevel)player.displayClientMessage(plant.water==0?Component.translatable("message.plantz.water"):plant.growTime>0?Component.translatable("message.plantz.wait",String.format(java.util.Locale.ROOT,"%d:%02d",plant.growTime/1200,plant.growTime/20%60)):Component.translatable("message.plantz.feed",Math.max(1,seedSunCost(plant)-plant.seedSun+1)),true);
   return InteractionResult.sidedSuccess(level.isClientSide);
  }
  return InteractionResult.PASS;
 }
 static void water(Plantz.Plant plant,int amount){plant.water=amount;int ticks=BASE_TIME+cost(plant.getType())*TICKS_PER_SUN;plant.growTime=plant.level().getBlockState(plantGround(plant)).is(GardenHardware.ZEN.get())?ticks*3/4:ticks;}
 static boolean progress(Plantz.Plant plant,ServerLevel level){
  if(plant.owner==null||!onFarm(plant))return false;
  if(plant.water<=0&&plant.tickCount%200==0&&level.isRainingAt(plant.blockPosition().above()))water(plant,1);
  if(plant.water>0&&plant.growTime>0)plant.growTime--;
  if(plant.getType()==GardenRoster.MARIGOLD.get()&&plant.water>0&&plant.seedSun>0&&plant.tickCount%25==0)
   level.sendParticles(net.minecraft.core.particles.ParticleTypes.FIREWORK,plant.getX(),plant.getY(),plant.getZ(),Math.max(1,plant.seedSun*10/32),.1,0,.1,.05);
  return true;
 }
}