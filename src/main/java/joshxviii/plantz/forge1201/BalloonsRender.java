// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;

final class BalloonsRender {
 static void layers(EntityRenderersEvent.RegisterLayerDefinitions event){event.registerLayerDefinition(Renderers.loc("balloon"),BalloonGeometry::createBodyLayer);}
 static void entities(EntityRenderersEvent.RegisterRenderers event){
  event.registerEntityRenderer(Balloons.ENTITY.get(),ctx->new MobRenderer<Balloons.Balloon,Model>(ctx,new Model(ctx.bakeLayer(Renderers.loc("balloon"))),.2f){
   @Override public ResourceLocation getTextureLocation(Balloons.Balloon b){return new ResourceLocation("plantz","textures/entity/balloon/"+b.color().getName()+".png");}
  });
 }
 static final class Model extends HierarchicalModel<Balloons.Balloon>{
  final ModelPart base;
  Model(ModelPart p){base=p;}
  @Override public ModelPart root(){return base;}
  @Override public void setupAnim(Balloons.Balloon b,float walk,float amount,float age,float yaw,float pitch){
   base.xRot=(float)(Math.sin(age*.05)*.04);base.zRot=(float)(Math.sin(age*.07)*.09);
  }
 }
}

