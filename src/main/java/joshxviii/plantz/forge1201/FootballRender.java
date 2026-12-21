// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemDisplayContext;

final class FootballRender {
 private FootballRender(){}
 static final class SportModel<T extends Zombie> extends HierarchicalModel<T>{
  private final ModelPart main,body,head,leftArm,rightArm,leftLeg,rightLeg;
  SportModel(ModelPart root){main=root;body=root.getChild("root");head=body.getChild("head");leftArm=body.getChild("left_arm");rightArm=body.getChild("right_arm");leftLeg=body.getChild("left_leg");rightLeg=body.getChild("right_leg");}
  @Override public ModelPart root(){return main;}
  @Override public void setupAnim(T z,float walk,float amplitude,float age,float yaw,float pitch){
   main.getAllParts().forEach(ModelPart::resetPose);
   boolean charging=z instanceof AllStar a&&a.charging()>0;
   head.yRot+=yaw*Mth.DEG_TO_RAD;head.xRot+=pitch*Mth.DEG_TO_RAD;
   float pulse=Mth.cos(walk*.6662f),leg=1.35f*Math.min(1,amplitude);
   leftLeg.xRot+=pulse*leg;rightLeg.xRot-=pulse*leg;
   if(charging){body.xRot=.18f;leftArm.xRot=-.85f;rightArm.xRot=-.85f;}
   else{leftArm.xRot+=pulse*leg*.56f;rightArm.xRot-=pulse*leg*.56f;}
   if(z instanceof FootballImp&&attackTime>0f){
    // Upstream imp action is two alternating strikes driven by hand swing, not by walking.
    float swing=Mth.clamp(attackTime,0f,1f);
    swingArm(leftArm,swing*2f,1f);
    swingArm(rightArm,swing*2f-1f,-1f);
   }
  }
  private static void swingArm(ModelPart arm,float phase,float side){
   if(phase<=0f||phase>=1f)return;
   float stroke=Mth.sin(phase*Mth.PI)*Mth.DEG_TO_RAD;
   arm.xRot-=30.3611f*stroke;
   arm.yRot+=side*40.7895f*stroke;
   arm.zRot-=side*20.9409f*stroke;
  }
 }
 static final class SportRenderer<T extends Zombie> extends MobRenderer<T,SportModel<T>>{
  private final ResourceLocation normal,giga;private static final ResourceLocation DISC=new ResourceLocation("plantz","textures/entity/zombie/imp/imp_disco_ball.png"),DISC_PRIMED=new ResourceLocation("plantz","textures/entity/zombie/imp/imp_disco_ball_primed.png");
  SportRenderer(EntityRendererProvider.Context ctx,String n,float shadow){
   super(ctx,new SportModel<>(ctx.bakeLayer(Renderers.loc(n))),shadow);
   normal=new ResourceLocation("plantz","textures/entity/zombie/"+n+"/"+n+".png");
   giga=new ResourceLocation("plantz","textures/entity/zombie/all_star/all_star_giga.png");
   if(n.equals("imp"))addLayer(new RenderLayer<T,SportModel<T>>(this){
    @Override public void render(PoseStack transforms,MultiBufferSource out,int light,T entity,float limb,float distance,float partial,float age,float yaw,float pitch){
     var helmet=entity.getItemBySlot(EquipmentSlot.HEAD);if(!helmet.is(Plantz.FOOTBALL_HELMET.get()))return;
     transforms.pushPose();
     getParentModel().body.translateAndRotate(transforms);getParentModel().head.translateAndRotate(transforms);
     transforms.translate(0,-.27,0);transforms.mulPose(Axis.YP.rotationDegrees(180));transforms.scale(.56f,.56f,.56f);
     net.minecraft.client.Minecraft.getInstance().getItemRenderer().renderStatic(helmet,ItemDisplayContext.FIXED,light,OverlayTexture.NO_OVERLAY,transforms,out,entity.level(),entity.getId());
     transforms.popPose();
    }
   });
  }
  @Override public ResourceLocation getTextureLocation(T z){if(z instanceof FootballImp i){if(i.disco())return i.primed()?DISC_PRIMED:DISC;
   if(i.variant()==1)return NavalRender.skin("imp",i.primed()?"imp_pirate_primed":"imp_pirate");if(i.variant()==2)return NavalRender.skin("imp","imp_yeti");}
   return z instanceof AllStar a&&a.giga()?giga:normal;}
  @Override protected void scale(T z,PoseStack pose,float f){if(z instanceof AllStar a&&a.giga())pose.scale(1.33f,1.33f,1.33f);}
 }
}