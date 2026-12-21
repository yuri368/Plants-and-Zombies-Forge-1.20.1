// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import java.util.*;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.*;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.*;

// Backport of the original wearable flotation, coffin shell and door shield equipment.
final class GardenGear {
 static final RegistryObject<Item> DOOR=Plantz.ITEMS.register("door_shield",DoorShield::new);
 static final RegistryObject<Item> DUCK=Plantz.ITEMS.register("ducky_tube",()->new Wearable(EquipmentSlot.LEGS,200,Items.PHANTOM_MEMBRANE,"item.plantz.ducky_tube.description"));
 static final RegistryObject<Item> COFFIN=Plantz.ITEMS.register("coffin",()->new Wearable(EquipmentSlot.CHEST,60,null,"component.plantz.worn_body_blocker"));
 static final RegistryObject<Item> HELMET=Plantz.ITEMS.register("plant_pot_helmet",()->new Wearable(EquipmentSlot.HEAD,385,Items.BRICK,"item.plantz.plant_pot_helmet.description"));
 static final DeferredRegister<RecipeSerializer<?>> RECIPES=DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS,"plantz");
 static final RegistryObject<RecipeSerializer<?>> DOOR_RECIPE=RECIPES.register("door_shield",()->new SimpleCraftingRecipeSerializer<>(DoorRecipe::new));
 static void init(IEventBus bus){
  RECIPES.register(bus);
  net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(GardenGear::buoyancy);
  net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(GardenGear::bodyDefense);
 }
 static double upward(LivingEntity e){
  if(!e.getItemBySlot(EquipmentSlot.LEGS).is(DUCK.get())||e instanceof Player p&&p.getAbilities().flying)return 0;
  var fluid=e.level().getFluidState(BlockPos.containing(e.getX(),e.getY(.45),e.getZ()));
  if(fluid.isEmpty())return 0;
  double base=fluid.is(FluidTags.LAVA)?.1:.015;
  if(e.isEyeInFluid(FluidTags.WATER))base=.135;
  if(e.isEyeInFluid(FluidTags.LAVA))base=.15;
  if(e.isShiftKeyDown())base*=fluid.is(FluidTags.LAVA)?0:.2;
  return base;
 }
 private static void buoyancy(LivingEvent.LivingTickEvent event){
  var e=event.getEntity();if(e.level().isClientSide)return;
  double up=upward(e);if(up<=0)return;
  var v=e.getDeltaMovement();e.setDeltaMovement(v.x,v.y+up,v.z);e.fallDistance=0;
  if(e.tickCount%45==0&&e.getRandom().nextBoolean())e.getItemBySlot(EquipmentSlot.LEGS).hurtAndBreak(1,e,p->p.broadcastBreakEvent(EquipmentSlot.LEGS));
 }
 private static void bodyDefense(LivingAttackEvent event){
  var e=event.getEntity();var item=e.getItemBySlot(EquipmentSlot.CHEST);var s=event.getSource();float damage=event.getAmount();
  if(e.level().isClientSide||damage<=0||s.getSourcePosition()==null||s.is(DamageTypeTags.BYPASSES_SHIELD))return;
  if(item.is(COFFIN.get())){
   item.hurtAndBreak(Math.max(1,1+(int)damage),e,p->p.broadcastBreakEvent(EquipmentSlot.CHEST));
   e.playSound(SoundEvents.SHIELD_BLOCK,.7f,.9f);event.setCanceled(true);
  }else if(e instanceof Mob mob&&guard(mob,s,damage))event.setCanceled(true);
 }
 static ItemStack shield(Block b){
  var s=new ItemStack(DOOR.get());var key=ForgeRegistries.BLOCKS.getKey(b);
  if(b instanceof DoorBlock&&key!=null)s.getOrCreateTag().putString("Door",key.toString());
  return s;
 }
 static Block door(ItemStack s){
  if(!s.is(DOOR.get())||!s.hasTag())return Blocks.OAK_DOOR;
  var key=ResourceLocation.tryParse(s.getTag().getString("Door"));if(key==null)return Blocks.OAK_DOOR;
  var block=ForgeRegistries.BLOCKS.getValue(key);return block instanceof DoorBlock?block:Blocks.OAK_DOOR;
 }
 static boolean guard(LivingEntity mob,DamageSource damage,float amount){
  var stack=mob.getOffhandItem();
  if(amount<=0||!stack.is(DOOR.get())||damage.is(DamageTypeTags.BYPASSES_SHIELD)||damage.getSourcePosition()==null)return false;
  var att=damage.getSourcePosition();
  var dir=att.subtract(mob.position()).multiply(1,0,1).normalize();
  if(mob.getLookAngle().multiply(1,0,1).normalize().dot(dir)<.01)return false;
  stack.hurtAndBreak(Math.max(1,1+(int)amount),mob,m->m.broadcastBreakEvent(EquipmentSlot.OFFHAND));
  mob.playSound(SoundEvents.SHIELD_BLOCK,1,.8f);return true;
 }
 static class Wearable extends Item implements Equipable{
  final EquipmentSlot slot;final Item repair;final String advice;
  Wearable(EquipmentSlot slot,int hp,Item repair,String advice){super(new Properties().durability(hp).rarity(slot==EquipmentSlot.HEAD?Rarity.UNCOMMON:Rarity.COMMON));this.slot=slot;this.repair=repair;this.advice=advice;}
  @Override public EquipmentSlot getEquipmentSlot(){return slot;}
  @Override public net.minecraft.sounds.SoundEvent getEquipSound(){return SoundEvents.ARMOR_EQUIP_GENERIC;}
  @Override public int getEnchantmentValue(){return 1;}
  @Override public boolean isValidRepairItem(ItemStack armor,ItemStack material){return repair==null?material.is(ItemTags.PLANKS):material.is(repair);}
  @Override public InteractionResultHolder<ItemStack> use(Level l,Player p,InteractionHand h){return swapWithEquipmentSlot(this,l,p,h);}
  @Override public void appendHoverText(ItemStack stack,Level l,List<Component> rows,TooltipFlag f){rows.add(Component.translatable(advice).withStyle(ChatFormatting.DARK_GRAY,ChatFormatting.ITALIC));}
 }
 static final class DoorShield extends ShieldItem {
  private static final Multimap<Attribute,AttributeModifier> GUARD=ImmutableMultimap.of(Attributes.ARMOR,new AttributeModifier(UUID.fromString("5cc58376-9bd6-4459-a2eb-62062f9169e6"),"plantz door armor",2,AttributeModifier.Operation.ADDITION));
  DoorShield(){super(new Properties().durability(336));}
  @Override public Component getName(ItemStack s){return Component.translatable("item.plantz.door_shield.type",door(s).getName());}
  @Override public Multimap<Attribute,AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot){return slot==EquipmentSlot.MAINHAND||slot==EquipmentSlot.OFFHAND?GUARD:super.getDefaultAttributeModifiers(slot);}
 }
 static final class DoorRecipe extends CustomRecipe {
  DoorRecipe(ResourceLocation id,CraftingBookCategory cate){super(id,cate);}
  @Override public boolean canCraftInDimensions(int w,int h){return w*h>=2;}
  @Override public RecipeSerializer<?> getSerializer(){return DOOR_RECIPE.get();}
  @Override public boolean matches(CraftingContainer c,Level l){return find(c)!=null;}
  @Override public ItemStack assemble(CraftingContainer c,RegistryAccess r){var door=find(c);return door==null?ItemStack.EMPTY:shield(door);}
  private static Block find(CraftingContainer inv){
   Block b=null;int shields=0,nonempty=0;
   for(int i=0;i<inv.getContainerSize();i++){
    var s=inv.getItem(i);if(s.isEmpty())continue;nonempty++;
    if(s.is(Items.SHIELD))shields++;else if(s.getItem() instanceof BlockItem item&&item.getBlock() instanceof DoorBlock)b=item.getBlock();
   }
   return nonempty==2&&shields==1?b:null;
  }
 }
}

