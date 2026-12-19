// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import java.util.*;
import java.util.function.Predicate;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.*;
import net.minecraft.resources.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.registries.RegistryObject;

/** Native 1.20.1 adaptation of the original dye projectile, readied color and wash-off effects. */
final class GardenPaint {
 static final String AMMO="PlantzDye";
 static final RegistryObject<Item> ITEM=Plantz.ITEMS.register("dye_blaster",DyeBlaster::new);
 static final RegistryObject<EntityType<Paint>> BALL=Plantz.MOBS.register("paint_ball",
  ()->EntityType.Builder.<Paint>of(Paint::new,MobCategory.MISC).sized(.28f,.28f).clientTrackingRange(8).updateInterval(3).build("plantz:paint_ball"));
 static final RegistryObject<SoundEvent> FIRE=Plantz.SOUNDS.register("item.dye_blaster",()->SoundEvent.createVariableRangeEvent(new ResourceLocation("plantz","item.dye_blaster")));
 static final EnumMap<DyeColor,RegistryObject<MobEffect>> COLORS=new EnumMap<>(DyeColor.class);
 static final ResourceKey<DamageType> PAINT=ResourceKey.create(Registries.DAMAGE_TYPE,new ResourceLocation("plantz","paint"));
 static void init(){
  for(var color:DyeColor.values())COLORS.put(color,Plantz.EFFECTS.register("painted/"+color.getName(),()->new Coating(color)));
  net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(GardenPaint::wash);
 }
 static void wash(LivingEvent.LivingTickEvent e){
  var entity=e.getEntity();if(entity.level().isClientSide||!entity.isEyeInFluid(FluidTags.WATER))return;
  for(var value:COLORS.values())if(entity.hasEffect(value.get()))entity.removeEffect(value.get());
 }
 static DyeColor loaded(ItemStack stack){
  var n=stack.getTag();return n!=null&&n.contains(AMMO,99)?DyeColor.byId(n.getInt(AMMO)):null;
 }
 static final class DyeBlaster extends ProjectileWeaponItem {
  DyeBlaster(){super(new Properties().durability(855));}
  @Override public int getEnchantmentValue(){return 1;}
  @Override public boolean isValidRepairItem(ItemStack tool,ItemStack material){return material.is(GardenHardware.ALLOY.get());}
  @Override public Predicate<ItemStack> getAllSupportedProjectiles(){return s->s.getItem() instanceof DyeItem;}
  @Override public Predicate<ItemStack> getSupportedHeldProjectiles(){return getAllSupportedProjectiles();}
  @Override public int getDefaultProjectileRange(){return 12;}
  @Override public int getUseDuration(ItemStack s){return 72000;}
  @Override public UseAnim getUseAnimation(ItemStack s){return UseAnim.CROSSBOW;}
  @Override public InteractionResultHolder<ItemStack> use(Level l,Player p,InteractionHand h){
   var s=p.getItemInHand(h);if(!p.isAlive()||loaded(s)==null&&!p.getAbilities().instabuild&&p.getProjectile(s).isEmpty())return InteractionResultHolder.fail(s);
   p.startUsingItem(h);return InteractionResultHolder.consume(s);
  }
  DyeColor reload(Level l,Player p,ItemStack s){
   var dye=p.getProjectile(s);DyeColor result;
   if(dye.getItem() instanceof DyeItem item){result=item.getDyeColor();if(!p.getAbilities().instabuild){dye.shrink(1);p.getInventory().setChanged();}}
   else if(p.getAbilities().instabuild)result=DyeColor.WHITE;
   else return null;
   s.getOrCreateTag().putInt(AMMO,result.getId());
   l.playSound(null,p.blockPosition(),SoundEvents.CROSSBOW_LOADING_END,SoundSource.NEUTRAL,.3f,1.4f);
   return result;
  }
  @Override public void onUseTick(Level l,LivingEntity user,ItemStack s,int remaining){
   if(!(l instanceof ServerLevel level)||!(user instanceof Player p))return;
   var dye=loaded(s);
   if(dye==null){reload(level,p,s);return;}
   if(remaining%4!=0)return;
   var paint=BALL.get().create(level);if(paint==null)return;
   var at=p.getEyePosition().add(p.getLookAngle().scale(.5));paint.setPos(at);paint.color(dye);paint.setOwner(p);
   paint.shootFromRotation(p,p.getXRot(),p.getYRot(),0,1.2f,8);if(!level.addFreshEntity(paint))return;
   level.playSound(null,p.blockPosition(),FIRE.get(),SoundSource.NEUTRAL,.3f,.7f);
   if(!p.getAbilities().instabuild){s.hurtAndBreak(1,p,e->e.broadcastBreakEvent(e.getUsedItemHand()));if(level.random.nextFloat()<.4f){s.removeTagKey(AMMO);if(!s.isEmpty())reload(level,p,s);}}
  }
  @Override public void appendHoverText(ItemStack s,Level level,List<Component> lines,TooltipFlag f){lines.add(Component.translatable("item.plantz.dye_blaster.description","40%"));}
 }
 static final class Coating extends MobEffect {
  final DyeColor dye;
  Coating(DyeColor c){super(MobEffectCategory.HARMFUL,c.getFireworkColor());dye=c;}
  @Override public boolean isDurationEffectTick(int t,int amp){return t%10==0;}
  @Override public void applyEffectTick(LivingEntity target,int amp){
   if(target.level() instanceof ServerLevel s&&!target.isEyeInFluid(FluidTags.WATER)){
    s.sendParticles(new DustParticleOptions(Vec3.fromRGB24(dye.getFireworkColor()).toVector3f(),.6f+Math.min(amp*.1f,.4f)),target.getX(),target.getY(.36),target.getZ(),2,.1,.12,.1,.015);
   }
  }
 }
 static final class Paint extends ThrowableItemProjectile {
  static final EntityDataAccessor<Integer> COLOR=SynchedEntityData.defineId(Paint.class,EntityDataSerializers.INT);
  Paint(EntityType<? extends Paint> type,Level l){super(type,l);}
  @Override protected void defineSynchedData(){super.defineSynchedData();entityData.define(COLOR,0);}
  DyeColor color(){return DyeColor.byId(entityData.get(COLOR));}
  void color(DyeColor c){entityData.set(COLOR,c.getId());}
  @Override protected Item getDefaultItem(){return Items.WHITE_DYE;}
  @Override public ItemStack getItem(){return new ItemStack(DyeItem.byColor(color()));}
  @Override protected float getGravity(){return .04f;}
  @Override protected void onHitEntity(EntityHitResult hit){
   super.onHitEntity(hit);
   if(!(level() instanceof ServerLevel l)||!(hit.getEntity() instanceof LivingEntity target))return;
   var source=new DamageSource(l.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(PAINT),this,getOwner());
   if(!target.hurt(source,1.5f))return;
   var status=COLORS.get(color()).get();var prior=target.getEffect(status);
   target.addEffect(new MobEffectInstance(status,220,prior==null?0:Math.min(20,prior.getAmplifier()+1),false,true,false));
   if(target instanceof Sheep sheep)sheep.setColor(color());
  }
  @Override protected void onHit(HitResult hit){
   super.onHit(hit);
   if(level() instanceof ServerLevel l){l.sendParticles(new DustParticleOptions(Vec3.fromRGB24(color().getFireworkColor()).toVector3f(),1),getX(),getY(),getZ(),18,.13,.13,.13,.23);discard();}
  }
  @Override public void tick(){
   super.tick();
   if(level().isClientSide)level().addParticle(new DustParticleOptions(Vec3.fromRGB24(color().getFireworkColor()).toVector3f(),.85f),getX(),getY(),getZ(),0,0,0);
   else if(tickCount>110)discard();
  }
  @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);n.putInt("DyeColor",color().getId());}
  @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);color(DyeColor.byId(n.getInt("DyeColor")));}
  @Override public Packet<ClientGamePacketListener> getAddEntityPacket(){return NetworkHooks.getEntitySpawningPacket(this);}
 }
}
