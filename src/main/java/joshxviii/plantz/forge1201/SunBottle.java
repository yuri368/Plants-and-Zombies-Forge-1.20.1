// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;

final class SunBottle extends Item {
 SunBottle(){super(new Properties());}
 @Override public InteractionResultHolder<ItemStack> use(Level l,Player p,InteractionHand hand){
  var stack=p.getItemInHand(hand);
  if(l instanceof ServerLevel s){
   var shot=new Flight(Plantz.SUN_BOTTLE_FLIGHT.get(),s);
   shot.setOwner(p);shot.setItem(stack);shot.setPos(p.getX(),p.getY()+p.getEyeHeight()*.75,p.getZ());
   shot.shootFromRotation(p,p.getXRot(),p.getYRot(),-20,.7f,1);
   if(s.addFreshEntity(shot)){if(!p.getAbilities().instabuild)stack.shrink(1);s.playSound(null,p.blockPosition(),SoundEvents.SPLASH_POTION_THROW,SoundSource.PLAYERS,.5f,1);}
  }
  return InteractionResultHolder.sidedSuccess(stack,l.isClientSide);
 }
 static final class Flight extends ThrowableItemProjectile {
  Flight(EntityType<? extends Flight> t,Level l){super(t,l);}
  @Override protected Item getDefaultItem(){return Plantz.SUN_BOTTLE_ITEM.get();}
  @Override protected void onHit(HitResult r){super.onHit(r);if(level() instanceof ServerLevel s){
   Vec3 offset=r instanceof BlockHitResult b?Vec3.atLowerCornerOf(b.getDirection().getNormal()).scale(.3):getDeltaMovement().normalize().scale(-.3);
   s.levelEvent(2002,blockPosition(),0xffe45a);SunOrb.award(s,r.getLocation().add(offset),8);discard();
  }}
 }
}