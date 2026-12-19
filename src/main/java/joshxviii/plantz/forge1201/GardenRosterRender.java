// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;

final class GardenRosterRender {
 static void layers(EntityRenderersEvent.RegisterLayerDefinitions e){
  e.registerLayerDefinition(Renderers.loc("seashroom"),SeaShroomGeometry::createBodyLayer);
  e.registerLayerDefinition(Renderers.loc("tanglekelp"),TangleKelpGeometry::createBodyLayer);
  e.registerLayerDefinition(Renderers.loc("marigold"),MarigoldGeometry::createBodyLayer);
  e.registerLayerDefinition(Renderers.loc("explode_o_nut"),WallNutGeometry::createBodyLayer);
 }
 static void entities(EntityRenderersEvent.RegisterRenderers e){
  e.registerEntityRenderer(GardenRoster.SPORE.get(),c->new ThrownItemRenderer<>(c,.55f,false));
  e.registerEntityRenderer(GardenRoster.SEA.get(),c->new Renderers.Renderer(c,"seashroom"){
   @Override public ResourceLocation getTextureLocation(Plantz.Plant p){return ExtraPlants.awake(p)?super.getTextureLocation(p):art("seashroom","seashroom_sleep");}
  });
  e.registerEntityRenderer(GardenRoster.KELP.get(),c->new Renderers.Renderer(c,"tanglekelp"));
  e.registerEntityRenderer(GardenRoster.MARIGOLD.get(),c->new Renderers.Renderer(c,"marigold"){
   @Override public ResourceLocation getTextureLocation(Plantz.Plant p){var shade=GardenRoster.color(p);return shade.equals("none")?super.getTextureLocation(p):art("marigold","marigold_"+shade);}
  });
  e.registerEntityRenderer(GardenRoster.NUT.get(),c->new Renderers.Renderer(c,"explode_o_nut"){
   @Override public ResourceLocation getTextureLocation(Plantz.Plant p){
    float hp=p.getHealth()/p.getMaxHealth();return hp<.34f?art("explode_o_nut","explode_o_nut_damage_low"):hp<.67f?art("explode_o_nut","explode_o_nut_damage_medium"):super.getTextureLocation(p);
   }
  });
 }
 static ResourceLocation art(String plant,String path){return new ResourceLocation("plantz","textures/entity/plant/"+plant+"/"+path+".png");}
}

