// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="plantz",bus=Mod.EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
final class NavalRender {
 static ResourceLocation skin(String dir,String filename){return new ResourceLocation("plantz","textures/entity/zombie/"+dir+"/"+filename+".png");}
 @SubscribeEvent static void layers(EntityRenderersEvent.RegisterLayerDefinitions e){
  e.registerLayerDefinition(Renderers.loc("digger_zombie"),DiggerZombieGeometry::createBodyLayer);
  e.registerLayerDefinition(Renderers.loc("zombie_yeti"),ZombieYetiGeometry::createBodyLayer);
  e.registerLayerDefinition(Renderers.loc("grave_digger"),GraveDiggerGeometry::createBodyLayer);
  e.registerLayerDefinition(Renderers.loc("zombat"),ZombatGeometry::createBodyLayer);
  e.registerLayerDefinition(Renderers.loc("baron_von_bats"),BaronVonBatsGeometry::createBodyLayer);
  e.registerLayerDefinition(Renderers.loc("pirate_captain"),PirateCaptainGeometry::createBodyLayer);
  e.registerLayerDefinition(Renderers.loc("pirate_captain_ghost"),PirateCaptainGhostGeometry::createBodyLayer);
 }
 @SubscribeEvent static void entities(EntityRenderersEvent.RegisterRenderers e){
  e.registerEntityRenderer(DiggerZombie.TYPE.get(),c->new Renderer<>(c,"digger_zombie",.42f));
  e.registerEntityRenderer(NavalMobs.YETI.get(),c->new Renderer<>(c,"zombie_yeti",.6f));
  e.registerEntityRenderer(NavalMobs.GRAVE_DIGGER.get(),c->new Renderer<>(c,"grave_digger",.4f));
  e.registerEntityRenderer(NavalMobs.ZOMBAT.get(),c->new Renderer<>(c,"zombat",.15f));
  e.registerEntityRenderer(NavalMobs.BARON.get(),c->new Renderer<>(c,"baron_von_bats",.45f));
  e.registerEntityRenderer(NavalMobs.PIRATE.get(),c->new Renderer<>(c,"pirate_captain",.4f));
  e.registerEntityRenderer(NavalMobs.PIRATE_GHOST.get(),c->new Renderer<>(c,"pirate_captain_ghost",.15f));
  e.registerEntityRenderer(NavalMobs.POWDER.get(),c->new ThrownItemRenderer<>(c,1.25f,false));
 }
 static final class Model<T extends LateZombie> extends HierarchicalModel<T> implements ArmedModel,HeadedModel {
  final ModelPart mesh,root;
  Model(ModelPart mesh){this.mesh=mesh;this.root=mesh.hasChild("root")?mesh.getChild("root"):mesh;}
  @Override public ModelPart root(){return mesh;}
  private ModelPart part(String name){if(root.hasChild(name))return root.getChild(name);if(root.hasChild("body")&&root.getChild("body").hasChild(name))return root.getChild("body").getChild(name);return null;}
  private void pitch(String limb,float angle){var p=part(limb);if(p!=null)p.xRot+=angle;}
  @Override public ModelPart getHead(){var h=part("head");return h!=null?h:root;}
  @Override public void translateToHand(HumanoidArm arm,PoseStack s){
   root.translateAndRotate(s);var hand=arm==HumanoidArm.LEFT?"left_arm":"right_arm";
   if(!root.hasChild(hand)&&root.hasChild("body"))root.getChild("body").translateAndRotate(s);
   var p=part(hand);if(p!=null)p.translateAndRotate(s);
  }
  @Override public void setupAnim(T mob,float stride,float amount,float time,float yaw,float pitch){
   mesh.getAllParts().forEach(ModelPart::resetPose);
   var head=part("head");if(head!=null){head.yRot+=yaw*Mth.DEG_TO_RAD*.7f;head.xRot+=pitch*Mth.DEG_TO_RAD*.7f;}
   if(mob instanceof NavalMobs.Bat){float flap=Mth.cos(time*1.28f)*.74f;var l=part("left_wing");var r=part("right_wing");if(l!=null)l.zRot+=flap;if(r!=null)r.zRot-=flap;return;}
   float swing=Mth.cos(stride*.666f)*1.15f*amount;
   pitch("left_leg",swing);pitch("right_leg",-swing);pitch("left_arm",-swing*.54f);pitch("right_arm",swing*.54f);
   if(mob instanceof NavalMobs.Ghost){root.y+=Mth.sin(time*.19f)*.85f;pitch("right_arm",-.8f);}
   switch(mob.action()){
    case 7 -> pitch("right_arm",-Mth.sin(mob.age()*.157f)*1.55f);
    case 8 -> {pitch("right_arm",-.85f-Mth.sin(mob.age()*.37f)*.55f);root.xRot+=.16f;}
    case 9,13 -> {pitch("right_arm",-1.5f);pitch("left_arm",-1.12f);}
    case 10,12,14 -> {pitch("right_arm",-1.25f);pitch("left_arm",-1.25f);root.yRot+=Mth.sin(time*.4f)*.13f;}
   }
  }
 }
 static final class Renderer<T extends LateZombie> extends MobRenderer<T,Model<T>>{
  final ResourceLocation base,lead;final String name;
  Renderer(EntityRendererProvider.Context c,String name,float shadow){
   super(c,new Model<>(c.bakeLayer(Renderers.loc(name))),shadow);this.name=name;base=skin(name,name);lead=skin("zombat","zombat_baron");
   if(!name.equals("zombat")){addLayer(new ItemInHandLayer<>(this,c.getItemInHandRenderer()));addLayer(new CustomHeadLayer<>(this,c.getModelSet(),c.getItemInHandRenderer()));}
  }
  @Override public ResourceLocation getTextureLocation(T mob){return mob instanceof DiggerZombie d&&d.explorer()?skin("digger_zombie","digger_zombie_explorer"):mob instanceof NavalMobs.Bat b&&b.prime()?lead:base;}
  @Override protected RenderType getRenderType(T mob,boolean visible,boolean translucent,boolean outline){
   if(mob instanceof NavalMobs.Baron b&&b.swarm())return null;
   return mob instanceof NavalMobs.Ghost&&visible?RenderType.entityTranslucent(getTextureLocation(mob)):super.getRenderType(mob,visible,translucent,outline);
  }
  @Override protected void scale(T z,PoseStack s,float t){if(z instanceof NavalMobs.Yeti)s.scale(1.25f,1.25f,1.25f);if(z instanceof DiggerZombie d&&d.action()==DiggerZombie.TUNNEL){double phase=(d.age()+t)%41/41.0;s.translate(0,-1.7*Math.sin(Math.PI*phase),0);}}
 }
}
