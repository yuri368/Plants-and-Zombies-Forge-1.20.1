// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.WeakHashMap;
import net.minecraft.client.animation.*;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="plantz",bus=Mod.EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class ArmyRender{
 @SubscribeEvent public static void layers(EntityRenderersEvent.RegisterLayerDefinitions e){
  e.registerLayerDefinition(Renderers.loc("engineer_zombie"),ArmyGeometry::engineer_zombie);
  e.registerLayerDefinition(Renderers.loc("soldier_zombie"),ArmyGeometry::soldier_zombie);
  e.registerLayerDefinition(Renderers.loc("robo_zombie"),ArmyGeometry::robo_zombie);
  e.registerLayerDefinition(Renderers.loc("super_brainz"),ArmyGeometry::super_brainz);
  e.registerLayerDefinition(Renderers.loc("zombie_drone"),ArmyGeometry::zombie_drone);
  e.registerLayerDefinition(Renderers.loc("zombie_turret"),ArmyGeometry::zombie_turret);
  e.registerLayerDefinition(Renderers.loc("electro_turret"),ArmyGeometry::electro_turret);
 }
 @SubscribeEvent public static void entities(EntityRenderersEvent.RegisterRenderers e){
  e.registerEntityRenderer(ArmyMobs.ENGINEER.get(),c->new Renderer<>(c,"engineer_zombie",.42f,false,true));
  e.registerEntityRenderer(ArmyMobs.SOLDIER.get(),c->new Renderer<>(c,"soldier_zombie",.42f,false,false));
  e.registerEntityRenderer(ArmyMobs.ROBO.get(),c->new Renderer<>(c,"robo_zombie",.64f,false,true));
  e.registerEntityRenderer(ArmyMobs.BRAINZ.get(),c->new Renderer<>(c,"super_brainz",.62f,false,true));
  e.registerEntityRenderer(ArmyMobs.DRONE.get(),c->new Renderer<>(c,"zombie_drone",.25f,true,true));
  e.registerEntityRenderer(ArmyMobs.TURRET.get(),c->new Renderer<>(c,"zombie_turret",.34f,true,true));
  e.registerEntityRenderer(ArmyMobs.ELECTRO_TURRET.get(),c->new Renderer<>(c,"electro_turret",.34f,true,true));
  e.registerEntityRenderer(ArmyMobs.SHOT.get(),ThrownItemRenderer::new);
 }
 static final class Model<T extends ArmyMobs.Unit> extends HierarchicalModel<T>{
  final ModelPart root;
  final org.joml.Vector3f scratch=new org.joml.Vector3f();
  // The renderer/model is shared between entities. Clients joining or tracking an
  // already transformed Robo start in its settled pose without replaying entry.
  final WeakHashMap<ArmyMobs.Robo,TankPose> tankPoses=new WeakHashMap<>();
  static final class TankPose {
   boolean tank;
   float changedAt=Float.NEGATIVE_INFINITY;
   TankPose(boolean tank){this.tank=tank;}
  }
  Model(ModelPart root){this.root=root;}
  @Override public ModelPart root(){return root;}
  void key(AnimationDefinition def,float tick){KeyframeAnimations.animate(this,def,(long)(tick*50),1,scratch);}
  void direction(String part,float yaw,float pitch){getAnyDescendantWithName(part).ifPresent(n->{n.yRot+=yaw*Mth.DEG_TO_RAD;n.xRot+=pitch*Mth.DEG_TO_RAD;});}
  @Override public void setupAnim(T u,float stride,float amount,float time,float yaw,float pitch){
   root.getAllParts().forEach(ModelPart::resetPose);
   float step=Mth.cos(stride*.6662f)*1.35f*Math.min(1,amount),n=u.age()+time-Mth.floor(time);
   if(u instanceof ArmyMobs.Robo r){
    var pose=tankPoses.computeIfAbsent(r,robo->new TankPose(robo.tank()));
    if(pose.tank!=r.tank()){pose.tank=r.tank();pose.changedAt=time;}
    var morph=pose.tank?RoboZombieAnimation.transform_tank:RoboZombieAnimation.transform_idle;
    float duration=morph.lengthInSeconds()*20, sinceChange=time-pose.changedAt;
    boolean morphing=sinceChange>=0&&sinceChange<duration;
    // Keep the settled morph's pose too, including tucked-up treads in the upright form.
    key(morph,morphing?sinceChange:duration);
    // Attack animation keeps using the server-synchronized action age even
    // while the shape is changing; never reset combat to drive a client pose.
    if(r.action()==ArmyMobs.MISSILING)key(RoboZombieAnimation.missile,Math.min(29.6f,n));
    else if(r.action()==ArmyMobs.BASHING)key(RoboZombieAnimation.attack,Math.min(15.2f,n));
    else if(!morphing){
     if(pose.tank)key(RoboZombieAnimation.idle_tank,time);
     else if(amount>.07f)key(RoboZombieAnimation.walk,stride*4);
     else key(RoboZombieAnimation.idle,time);
    }
   }else if(u instanceof ArmyMobs.Brainz b){
    if(b.action()==ArmyMobs.PUNCHING)key(b.left()?SuperBrainzAnimation.left_punch:SuperBrainzAnimation.right_punch,Math.min(n,10.4f));
    else if(b.action()==ArmyMobs.BEAMING)key(SuperBrainzAnimation.action,n);
    else if(b.isNoGravity())key(SuperBrainzAnimation.fly,0);
    else if(amount>.07f)key(SuperBrainzAnimation.walk,stride*5);
    else {
     // Keep the upstream idle arm pose, with the gentle motion of its
     // procedural zombie-arm idle; the bundled zero-duration looping asset
     // is only a pose, not a clock.
     float bob=Mth.sin(time*.09f)*.046f, outward=.05f+Mth.cos(time*.067f)*.04f;
     getAnyDescendantWithName("left_arm").ifPresent(arm->{arm.xRot+=-67.5f*Mth.DEG_TO_RAD+bob;arm.zRot+=outward;});
     getAnyDescendantWithName("right_arm").ifPresent(arm->{arm.xRot+=-67.5f*Mth.DEG_TO_RAD-bob;arm.zRot-=outward;});
    }
   }else if(u instanceof ArmyMobs.Drone){
    if(time<25)key(ZombieDroneAnimation.init,time);else key(ZombieDroneAnimation.idle,time);
    if(u.action()==ArmyMobs.BASHING)key(ZombieDroneAnimation.action,Math.min(13.6f,n));
    getAnyDescendantWithName("propeller").ifPresent(p->p.yRot+=time*1.4f); 
   }else if(u instanceof ArmyMobs.Turret t){
    if(t.electro()){
     if(time<20)key(ElectroTurretAnimation.init,time);else key(ElectroTurretAnimation.idle,time);
     if(t.action()==ArmyMobs.BOT_SHOOTING)key(ElectroTurretAnimation.action,Math.min(20,n));
    }else{
     if(time<14)key(ZombieTurretAnimation.init,time);else key(ZombieTurretAnimation.idle,time);
     if(t.action()==ArmyMobs.BOT_SHOOTING)key(ZombieTurretAnimation.action,Math.min(10.4f,n));
    }
   }else{
    getAnyDescendantWithName("left_leg").ifPresent(p->p.xRot+=step);
    getAnyDescendantWithName("right_leg").ifPresent(p->p.xRot-=step);
    if(u instanceof ArmyMobs.Engineer&&u.action()==ArmyMobs.BUILDING)key(EngineerZombieAnimation.build,n);
    else if(u instanceof ArmyMobs.Soldier&&u.action()==ArmyMobs.FIRE_DYE)direction("right_arm",yaw,-80+pitch);
    else{
     getAnyDescendantWithName("left_arm").ifPresent(p->p.xRot-=step*.55f);
     getAnyDescendantWithName("right_arm").ifPresent(p->p.xRot+=step*.55f);
    }
   }
   direction("head",yaw,pitch);
  }
 }
 static final class Renderer<T extends ArmyMobs.Unit> extends MobRenderer<T,Model<T>>{
  final String base,plain;
  Renderer(EntityRendererProvider.Context c,String id,float shadow,boolean machine,boolean emissive){
   super(c,new Model<>(c.bakeLayer(Renderers.loc(id))),shadow);base="textures/entity/"+(machine?"blueprint_machine":"zombie")+"/"+id+"/";plain=id;
   if(emissive)addLayer(new EyesLayer<T,Model<T>>(this){
    @Override public RenderType renderType(){return RenderType.eyes(texture(plain+"_emissive"));}
    @Override public void render(PoseStack poses,net.minecraft.client.renderer.MultiBufferSource buffer,int light,T u,float limb,float amount,float partial,float age,float yaw,float pitch){
     var type=RenderType.eyes(texture(name(u)+"_emissive"));
     getParentModel().renderToBuffer(poses,buffer.getBuffer(type),net.minecraft.client.renderer.LightTexture.FULL_BRIGHT,net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,1,1,1,1);
    }
   });
  }
  String name(T u){
   if(u instanceof ArmyMobs.Robo r&&r.boss())return plain+"_general";
   if(u instanceof ArmyMobs.Brainz b&&b.variant()!=0)return plain+(b.variant()==1?"_toxic":"_electro");
   return plain;
  }
  ResourceLocation texture(String path){return new ResourceLocation("plantz",base+path+".png");}
  @Override public ResourceLocation getTextureLocation(T u){return texture(name(u));}
  @Override protected void scale(T u,PoseStack pose,float partial){if(u instanceof ArmyMobs.Robo r&&r.boss())pose.scale(1.33f,1.33f,1.33f);}
 }
}
