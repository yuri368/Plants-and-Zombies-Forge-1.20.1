// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="plantz",value=Dist.CLIENT)
final class HeadGardenRender {
 @SubscribeEvent static void hideFromOwnerCamera(RenderLivingEvent.Pre<?,?> e){
  var game=Minecraft.getInstance();
  if(game.player!=null&&game.getCameraEntity()==game.player&&game.options.getCameraType().isFirstPerson()&&e.getEntity() instanceof Plantz.Plant plant&&plant.wornBy()==game.player.getId())e.setCanceled(true);
 }
}
