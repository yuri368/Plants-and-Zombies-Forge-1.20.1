// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Minecart;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.RegistryObject;

final class GardenTransport {
 static final RegistryObject<EntityType<Cart>> TYPE=Plantz.MOBS.register("plant_pot_minecart",()->EntityType.Builder.<Cart>of(Cart::new,MobCategory.MISC).sized(.98f,.7f).clientTrackingRange(8).updateInterval(3).build("plantz:plant_pot_minecart"));
 static final RegistryObject<Item> ITEM=Plantz.ITEMS.register("plant_pot_minecart",CartItem::new);
 static void init(){}
 static final class CartItem extends Item {
  CartItem(){super(new Properties().stacksTo(1));}
  @Override public InteractionResult useOn(UseOnContext c){
   var p=c.getClickedPos();var level=c.getLevel();var track=level.getBlockState(p);
   if(!track.is(BlockTags.RAILS))return InteractionResult.FAIL;
   if(!(level instanceof ServerLevel server))return InteractionResult.SUCCESS;
   var cart=TYPE.get().create(server);if(cart==null)return InteractionResult.FAIL;
   double slope=track.getBlock() instanceof BaseRailBlock rail&&track.getValue(rail.getShapeProperty()).isAscending()?.5:0;
   cart.setPos(p.getX()+.5,p.getY()+.0625+slope,p.getZ()+.5);
   if(c.getItemInHand().hasCustomHoverName())cart.setCustomName(c.getItemInHand().getHoverName());
   if(!server.addFreshEntity(cart))return InteractionResult.FAIL;
   if(c.getPlayer()==null||!c.getPlayer().getAbilities().instabuild)c.getItemInHand().shrink(1);
   server.gameEvent(c.getPlayer(),net.minecraft.world.level.gameevent.GameEvent.ENTITY_PLACE,p);
   return InteractionResult.CONSUME;
  }
 }
 static final class Cart extends Minecart {
  Cart(EntityType<?> type,Level l){super(type,l);}
  @Override public BlockState getDefaultDisplayBlockState(){return Plantz.POT_BLOCK.get().defaultBlockState().setValue(PlantPot.FACING,Direction.NORTH);}
  @Override public int getDefaultDisplayOffset(){return 1;}
  @Override protected Item getDropItem(){return ITEM.get();}
  @Override public ItemStack getPickResult(){return new ItemStack(ITEM.get());}
  @Override protected boolean canAddPassenger(Entity passenger){return passenger instanceof Plantz.Plant&&getPassengers().isEmpty();}
  @Override public void activateMinecart(int x,int y,int z,boolean powered){}
  @Override public InteractionResult interact(Player p,InteractionHand hand){
   if(!getPassengers().isEmpty())return InteractionResult.PASS;
   var held=p.getItemInHand(hand);boolean glove=held.is(Plantz.GLOVE.get());
   var packet=glove?GardeningGlove.packed(held):held;
   var type=Progression.variant(packet);
   if(type==null&&packet.getItem() instanceof Plantz.Seed legacy)type=legacy.type.get();
   if(type==null)return InteractionResult.PASS;
   if(!(level() instanceof ServerLevel l))return InteractionResult.SUCCESS;
   var plant=type.create(l);if(plant==null)return InteractionResult.FAIL;
   var data=packet.getTag();plant.owner=p.getUUID();
   plant.moveTo(getX(),getY()+.35,getZ(),getYRot(),0);plant.yBodyRot=getYRot();plant.yHeadRot=getYRot();
   plant.setTier(GardenTiers.tier(packet),data==null||!data.contains("PlantHealth",99));
   if(data!=null){
    if(data.contains("PlantHealth",99))plant.setHealth(Math.max(1,Math.min(plant.getMaxHealth(),data.getFloat("PlantHealth"))));
    if(type==GardenRoster.MARIGOLD.get())plant.setExtraStage(GardenRoster.color(data.getString("PlantColor")));
    if(glove){plant.water=data.getInt("Water");plant.growTime=data.getInt("GrowTime");plant.seedSun=data.getInt("SeedSun");plant.actionTicks=data.getInt("ActionTicks");
     if(data.hasUUID("Planter"))plant.owner=data.getUUID("Planter");
     if(type!=GardenRoster.MARIGOLD.get())plant.setExtraStage(data.getInt("MushroomAge"));}
   }
   if(packet.hasCustomHoverName())plant.setCustomName(packet.getHoverName());
   plant.setPersistenceRequired();
   if(!l.addFreshEntity(plant)||!plant.startRiding(this,true)){plant.discard();return InteractionResult.FAIL;}
   if(glove)held.removeTagKey(GardeningGlove.CARRY);else if(!p.getAbilities().instabuild)held.shrink(1);
   plant.playSound(SoundEvents.BIG_DRIPLEAF_PLACE,1,1);
   l.gameEvent(p,net.minecraft.world.level.gameevent.GameEvent.ENTITY_PLACE,blockPosition());
   if(p instanceof net.minecraft.server.level.ServerPlayer sp)AlmanacProgress.award(sp,"plant_pot_minecart","add_plant");
   return InteractionResult.CONSUME;
  }
 }
}

