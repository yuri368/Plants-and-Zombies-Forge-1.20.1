// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import java.util.List;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

final class GardeningGlove extends Item {
 static final String CARRY="PackedPlant";
 GardeningGlove(){super(new Properties().durability(325).rarity(Rarity.UNCOMMON));}
 @Override public int getEnchantmentValue(){return 10;}
 @Override public boolean isValidRepairItem(ItemStack item,ItemStack material){return material.is(Items.LEATHER);}
 static ItemStack pack(Plantz.Plant plant){
  var payload=GardenTiers.carry(plant,GardenRoster.retain(plant,Progression.seed(plant.getType(),plant.getHealth())));
  var n=payload.getOrCreateTag();if(plant.owner!=null)n.putUUID("Planter",plant.owner);n.putInt("Water",plant.water);n.putInt("GrowTime",plant.growTime);n.putInt("SeedSun",plant.seedSun);n.putInt("ActionTicks",plant.actionTicks);n.putInt("MushroomAge",plant.getExtraStage());
  if(plant.hasCustomName())payload.setHoverName(plant.getCustomName());return payload;
 }
 static void restore(Plantz.Plant plant,ItemStack payload,Player owner){
  var n=payload.getOrCreateTag();
  plant.setTier(GardenTiers.tier(payload),!n.contains("PlantHealth",99));
  if(n.contains("PlantHealth",99))plant.setHealth(Math.max(1,Math.min(plant.getMaxHealth(),n.getFloat("PlantHealth"))));
  plant.owner=n.hasUUID("Planter")?n.getUUID("Planter"):owner.getUUID();plant.setPersistenceRequired();
  plant.water=n.getInt("Water");plant.growTime=n.getInt("GrowTime");plant.seedSun=n.getInt("SeedSun");plant.actionTicks=n.getInt("ActionTicks");
  plant.setExtraStage(plant.getType()==GardenRoster.MARIGOLD.get()?GardenRoster.color(n.getString("PlantColor")):n.getInt("MushroomAge"));
  if(payload.hasCustomHoverName())plant.setCustomName(payload.getHoverName());
 }
 static void wear(ItemStack glove,Player owner,InteractionHand hand){
  if(owner.getAbilities().instabuild)return;
  var held=packed(glove);
  if(glove.getDamageValue()+1>=glove.getMaxDamage()&&!held.isEmpty()){
   owner.drop(held,false);glove.removeTagKey(CARRY);
  }
  glove.hurtAndBreak(1,owner,player->player.broadcastBreakEvent(hand));
 }
 static ItemStack packed(ItemStack glove){
  return glove.getTag()!=null&&glove.getTag().contains(CARRY,Tag.TAG_COMPOUND)?ItemStack.of(glove.getTag().getCompound(CARRY)):ItemStack.EMPTY;
 }
 static InteractionResult pickUp(Plantz.Plant plant,Player owner,ItemStack glove){
  if(!owner.isShiftKeyDown()||plant.owner==null||(!owner.getAbilities().instabuild&&!plant.owner.equals(owner.getUUID())))return InteractionResult.PASS;
  if(!packed(glove).isEmpty()){
   if(!plant.level().isClientSide)owner.displayClientMessage(Component.translatable("message.plantz.glove_full"),true);
   return InteractionResult.FAIL;
  }
  if(!plant.level().isClientSide){
   var payload=pack(plant);glove.getOrCreateTag().put(CARRY,payload.save(new CompoundTag()));
   plant.playSound(SoundEvents.ARMOR_EQUIP_LEATHER,1,1);plant.discard();
   wear(glove,owner,owner.getOffhandItem()==glove?InteractionHand.OFF_HAND:InteractionHand.MAIN_HAND);
  }
  return InteractionResult.sidedSuccess(plant.level().isClientSide);
 }
 @Override public InteractionResult useOn(UseOnContext ctx){
  var carried=packed(ctx.getItemInHand());var type=Progression.variant(carried);if(type==null)return ctx.getPlayer()==null?InteractionResult.PASS:HeadGarden.replant(ctx.getPlayer(),ctx.getClickedPos(),ctx.getClickedFace());
  var result=Progression.place(ctx,type,carried,true);
  if(result.consumesAction()&&!ctx.getLevel().isClientSide)PlantLaunch.removePlant(ctx.getItemInHand(),ctx.getPlayer(),ctx.getHand());
  return result;
 }
 @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
  var glove=player.getItemInHand(hand);
  if(Progression.variant(packed(glove))==null||PlantLaunch.strength(glove)<1)return InteractionResultHolder.pass(glove);
  player.startUsingItem(hand);return InteractionResultHolder.consume(glove);
 }
 @Override public int getUseDuration(ItemStack stack){return 1;}
 @Override public UseAnim getUseAnimation(ItemStack stack){return UseAnim.BRUSH;}
 @Override public ItemStack finishUsingItem(ItemStack glove,Level level,LivingEntity owner){
  if(level instanceof ServerLevel server&&owner instanceof Player player)PlantLaunch.toss(server,player,player.getUsedItemHand(),glove);
  return glove;
 }
 @Override public void appendHoverText(ItemStack stack,Level level,List<Component> tooltip,TooltipFlag flag){
  var type=Progression.variant(packed(stack));tooltip.add(type==null?Component.translatable("tooltip.plantz.glove"):Component.translatable("tooltip.plantz.glove_loaded",type.getDescription()));if(PlantLaunch.strength(stack)>0)tooltip.add(Component.translatable("tooltip.plantz.glove_lob"));
 }
}