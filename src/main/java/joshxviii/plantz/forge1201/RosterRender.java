// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;

final class RosterRender {
 static void layers(EntityRenderersEvent.RegisterLayerDefinitions e){
  for(var k:RosterPlants.Kind.values())e.registerLayerDefinition(Renderers.loc(k.id),()->switch(k){
   case ICE->RosterGeometry.ICE();case DOOM->RosterGeometry.DOOM();case PUFF->RosterGeometry.PUFF();
   case SCAREDY->RosterGeometry.SCAREDY();case FUME->RosterGeometry.FUME();case REED->RosterGeometry.REED();case CACTUS->RosterGeometry.CACTUS();
   case CABBAGE->RosterGeometry.CABBAGE();case KERNEL->RosterGeometry.KERNEL();case MELON->RosterGeometry.MELON();case WINTER->RosterGeometry.WINTER();
   case CHOY->RosterGeometry.CHOY();case CHOMPER->RosterGeometry.CHOMPER();case BEAN->RosterGeometry.BEAN();case GRAVE->RosterGeometry.GRAVE();case PUMPKIN->RosterGeometry.PUMPKIN();
  });
 }
 static void entities(EntityRenderersEvent.RegisterRenderers e){
  e.registerEntityRenderer(RosterPlants.projectiles.get(),c->new ThrownItemRenderer<>(c,.65f,false));
  for(var k:RosterPlants.Kind.values())e.registerEntityRenderer(k.type(),c->new Renderers.Renderer(c,k.id){
   @Override public ResourceLocation getTextureLocation(Plantz.Plant p){
    if(k.night&&!ExtraPlants.awake(p))return new ResourceLocation("plantz","textures/entity/plant/"+k.id+"/"+k.id+"_sleep.png");
    return super.getTextureLocation(p);
   }
  });
 }
}
