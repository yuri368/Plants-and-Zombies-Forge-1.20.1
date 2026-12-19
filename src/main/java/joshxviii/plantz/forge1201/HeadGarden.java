// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.*;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.*;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Per-player worn plant state, backed by player NBT and never redundantly saved as a chunk entity. */
@Mod.EventBusSubscriber(modid="plantz")
final class HeadGarden {
 static final String PENDING="plantz:WornPlant";
 private static final Map<Player,Plantz.Plant> CARRIED=new WeakHashMap<>();
 static boolean eligible(Player p){
  return p.isAlive()&&!p.isSpectator()&&p.getItemBySlot(EquipmentSlot.HEAD).is(GardenGear.HELMET.get());
 }
 static Plantz.Plant worn(Player p){
  var plant=CARRIED.get(p);
  if(plant!=null&&(plant.isRemoved()||!p.getUUID().equals(plant.wearer))){CARRIED.remove(p);return null;}
  return plant;
 }
 static InteractionResult attach(Plantz.Plant plant,Player p,InteractionHand hand){
  if(hand!=InteractionHand.MAIN_HAND||!p.getMainHandItem().isEmpty()||!p.isSecondaryUseActive()||!eligible(p))return InteractionResult.PASS;
  if(plant.owner==null||(!plant.owner.equals(p.getUUID())&&!p.getAbilities().instabuild))return InteractionResult.FAIL;
  if(plant.level().isClientSide)return InteractionResult.SUCCESS;
  if(plant.wearer!=null||worn(p)!=null||p.getPersistentData().contains(PENDING,Tag.TAG_COMPOUND))return InteractionResult.FAIL;
  if(plant.attachment!=null)return InteractionResult.FAIL; // Never steal a shell still associated with another crop.
  plant.stopRiding();plant.rollTicks=0;plant.syncRoll(false);plant.rolledOver.clear();
  link(plant,p);plant.playSound(SoundEvents.ARMOR_EQUIP_TURTLE,.8f,1);
  return InteractionResult.CONSUME;
 }
 static void link(Plantz.Plant plant,Player p){
  plant.wearer=p.getUUID();plant.syncWearer(p.getId());
  CARRIED.put(p,plant);position(plant,p);remember(plant,p);
 }
 static void remember(Plantz.Plant plant,Player p){
  var data=plant.saveWithoutId(new CompoundTag());data.putString("id",net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(plant.getType()).toString());
  p.getPersistentData().put(PENDING,data);
 }
 static void position(Plantz.Plant plant,Player p){
  var rotated=new Vec3(0,.55,0).xRot(-p.getXRot()*Mth.DEG_TO_RAD).yRot(-p.getYRot()*Mth.DEG_TO_RAD);
  var at=p.position().add(rotated.x,p.getEyeHeight()+rotated.y-.25,rotated.z);
  plant.setNoGravity(true);plant.setDeltaMovement(Vec3.ZERO);plant.setPos(at);
  if(plant.getTarget()==null){plant.setYRot(p.getYRot());plant.yHeadRot=p.getYRot();plant.yBodyRot=p.getYRot();plant.setXRot(0);}
 }
 static InteractionResult replant(Player p,BlockPos soil,Direction face){
  if(!p.isSecondaryUseActive()||p.isSpectator()||face!=Direction.UP)return InteractionResult.PASS;
  if(!(p.level() instanceof ServerLevel l))return InteractionResult.PASS;
  var plant=worn(p);if(plant==null||plant.level()!=l)return InteractionResult.PASS;
  var ground=l.getBlockState(soil);var roots=ground.getCollisionShape(l,soil);
  var destination=soil.above();
  if(!RosterPlants.canRoot(plant.getType(),ground)||!l.mayInteract(p,soil)||!p.mayUseItemAt(destination,face,p.getMainHandItem()))return InteractionResult.PASS;
  double height=roots.isEmpty()?1:roots.max(Direction.Axis.Y);
  boolean pot=ground.getBlock() instanceof PlantPot;
  if(pot)height=ground.is(GardenHardware.ZEN.get())?7.0/16:6.0/16;
  var at=new Vec3(soil.getX()+.5,soil.getY()+height,soil.getZ()+.5);
  var box=plant.getBoundingBox().move(at.subtract(plant.position()));
  var room=pot?new AABB(box.minX,soil.getY()+.5,box.minZ,box.maxX,box.maxY,box.maxZ):box;
  if(!l.noCollision(plant,room)||l.getEntitiesOfClass(Plantz.Plant.class,box,v->v!=plant&&v.isAlive()).size()>0)return InteractionResult.FAIL;
  clear(plant,p);plant.setPos(at);plant.setDeltaMovement(Vec3.ZERO);
  plant.playSound(SoundEvents.ARMOR_EQUIP_GENERIC,.8f,1);
  return InteractionResult.CONSUME;
 }
 static void clear(Plantz.Plant plant,Player p){
  CARRIED.remove(p);p.getPersistentData().remove(PENDING);
  plant.wearer=null;plant.syncWearer(-1);plant.setNoGravity(false);
 }
 static void stash(Player p){
  var plant=worn(p);if(plant==null)return;
  remember(plant,p);CARRIED.remove(p);plant.discard();
 }
 static void drop(Plantz.Plant plant,Player p){
  clear(plant,p);var seed=GardeningGlove.pack(plant);plant.spawnAtLocation(seed,.25f);plant.discard();
  p.playSound(SoundEvents.ROOTED_DIRT_BREAK,.8f,1);
 }
 static boolean restore(Player p,ServerLevel l){
  if(!p.getPersistentData().contains(PENDING,Tag.TAG_COMPOUND)||worn(p)!=null)return false;
  var store=p.getPersistentData().getCompound(PENDING).copy();
  var probe=EntityType.loadEntityRecursive(store,l,e->e);
  if(!(probe instanceof Plantz.Plant plant)||!plant.isAlive())return false;
  if(!eligible(p)){
   p.spawnAtLocation(GardeningGlove.pack(plant),.25f);p.getPersistentData().remove(PENDING);return false;
  }
  if(l.getEntity(plant.getUUID()) instanceof Plantz.Plant active&&p.getUUID().equals(active.wearer)){
   link(active,p);return true;
  }
  if(l.getEntity(plant.getUUID())!=null)plant.setUUID(UUID.randomUUID());
  plant.wearer=p.getUUID();plant.syncWearer(p.getId());position(plant,p);
  if(!l.addFreshEntity(plant))return false;link(plant,p);return true;
 }
 @SubscribeEvent static void block(PlayerInteractEvent.RightClickBlock e){
  if(e.getHand()!=InteractionHand.MAIN_HAND||!e.getEntity().getMainHandItem().isEmpty())return;
  var result=replant(e.getEntity(),e.getPos(),e.getFace());
  if(result!=InteractionResult.PASS){e.setCancellationResult(result);e.setCanceled(true);}
 }
 @SubscribeEvent static void tick(net.minecraftforge.event.TickEvent.PlayerTickEvent e){
  if(e.phase!=net.minecraftforge.event.TickEvent.Phase.END||!(e.player.level() instanceof ServerLevel l)||!e.player.isAlive())return;
  upkeep(e.player,l);
 }
 static void upkeep(Player p,ServerLevel l){
  var plant=worn(p);
  if(plant!=null&&plant.level()!=l){stash(p);plant=null;}
  if(plant==null){restore(p,l);return;}
  if(!plant.isAlive()){clear(plant,p);return;}
  if(!eligible(p)){drop(plant,p);return;}
  position(plant,p);remember(plant,p);
 }
 @SubscribeEvent static void out(PlayerEvent.PlayerLoggedOutEvent e){stash(e.getEntity());}
 @SubscribeEvent static void changed(PlayerEvent.PlayerChangedDimensionEvent e){stash(e.getEntity());}
 @SubscribeEvent(priority=EventPriority.LOWEST) static void death(LivingDeathEvent e){
  if(e.isCanceled()||e.getEntity().level().isClientSide)return;
  if(e.getEntity() instanceof Player p){var plant=worn(p);if(plant!=null)drop(plant,p);}
  else if(e.getEntity() instanceof Plantz.Plant plant&&plant.wearer!=null&&plant.level() instanceof ServerLevel l){
   var p=l.getPlayerByUUID(plant.wearer);if(p!=null&&worn(p)==plant)clear(plant,p);
  }
 }
}
