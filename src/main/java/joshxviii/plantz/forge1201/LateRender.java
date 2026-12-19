// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

final class LateRender {
 private LateRender(){}
 static final class Model<T extends LateZombie> extends HierarchicalModel<T>{
  final ModelPart root,body;
  Model(ModelPart root){this.root=root;body=root.getChild("root");}
  private void pitch(String part,float angle){if(body.hasChild(part))body.getChild(part).xRot+=angle;}
  private void roll(String part,float angle){if(body.hasChild(part))body.getChild(part).zRot+=angle;}
  @Override public ModelPart root(){return root;}
  @Override public void setupAnim(T mob,float stride,float amp,float tick,float yaw,float pitch){
   root.getAllParts().forEach(ModelPart::resetPose);
   if(body.hasChild("head")){body.getChild("head").yRot=yaw*Mth.DEG_TO_RAD;body.getChild("head").xRot=pitch*Mth.DEG_TO_RAD;}
   var walk=Mth.cos(stride*.6662f)*1.3f*Math.min(1,amp);
   pitch("left_leg",walk);pitch("right_leg",-walk);pitch("left_arm",-walk*.65f);pitch("right_arm",walk*.65f);
   if(mob instanceof LateZombie.Giant giant){
    if(body.hasChild("imp"))body.getChild("imp").visible=giant.isCarrying();
    if(body.hasChild("dolphin"))body.getChild("dolphin").visible=giant.isPirate();
    if(mob.action()==4){float wind=Mth.sin(Mth.clamp(mob.age()/28f,0,1)*Mth.PI);pitch("right_arm",-2.1f*wind);body.xRot+=.12f*wind;}
    if(mob.action()==5)pitch("left_arm",-1.8f*Mth.sin(Mth.clamp(mob.age()/42f,0,1)*Mth.PI));
   }
   if(mob instanceof LateZombie.Disco&&mob.action()==1){float pulse=Mth.sin(tick*.35f);roll("left_arm",-.9f);roll("right_arm",.85f);pitch("left_arm",pulse*.55f);body.yRot=pulse*.3f;}
   if(mob instanceof LateZombie.Slide&&mob.action()==3){body.yRot=tick*.75f;roll("left_arm",-1.15f);roll("right_arm",1.15f);}
   if(mob instanceof LateZombie.Slide&&mob.action()==2)pitch("right_arm",-1.4f);
  }
 }
 static final class Renderer<T extends LateZombie> extends MobRenderer<T,Model<T>>{
  final String id;
  final ResourceLocation texture,variant;
  Renderer(EntityRendererProvider.Context ctx,String id,float shadow){
   super(ctx,new Model<>(ctx.bakeLayer(Renderers.loc(id))),shadow);this.id=id;
   texture=new ResourceLocation("plantz","textures/entity/zombie/"+id+"/"+id+".png");
   variant=id.equals("gargantuar")?new ResourceLocation("plantz","textures/entity/zombie/gargantuar/gargantuar_imp.png"):
      new ResourceLocation("plantz","textures/entity/zombie/electric_slide/electric_slide_boogaloo.png");
  }
  @Override public ResourceLocation getTextureLocation(T z){
   if(z instanceof LateZombie.Giant giant){if(giant.isPirate())return NavalRender.skin("gargantuar",giant.isCarrying()?"gargantuar_pirate_imp":"gargantuar_pirate");if(giant.isCarrying())return variant;}
   if(z instanceof LateZombie.Slide&&z.boss())return variant;
   return texture;
  }
  @Override protected void scale(T z,PoseStack pose,float partial){if(z instanceof LateZombie.Giant||z instanceof LateZombie.Slide&&z.boss())pose.scale(1.33f,1.33f,1.33f);}
 }
}