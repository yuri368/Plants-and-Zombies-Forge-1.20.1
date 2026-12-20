// SPDX-License-Identifier: MPL-2.0
// Adapted from the supplied upstream 1.5.3 (172fcb9).
package joshxviii.plantz.forge1201;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraftforge.client.event.EntityRenderersEvent;

final class ShotRenderer<T extends ThrowableItemProjectile> extends EntityRenderer<T>{
 private enum Skin {
  PEA("pea","Pea"), ICE("pea_ice","Pea"), FIRE("pea_fire_emissive","Pea"),
  ELECTRIC("pea_electric_emissive","Pea"), SPORE("spore","SmallProjectile"),
  WATER("water_spore","SmallProjectile"), CAB("cabbage","Cabbage"),
  BUTTER("butter","Butter"), KERNEL("kernel","Kernel"), NEEDLE("needle","Needle"),
  WINTER("frozen_melon","Melon"), MELON("melon","Melon");
  final ResourceLocation texture;
  final String mesh;
  Skin(String id,String mesh){
   this.texture=new ResourceLocation("plantz","textures/entity/projectile/"+id+".png");
   this.mesh=mesh;
  }
 }
 private final java.util.EnumMap<Skin,ModelPart> models=new java.util.EnumMap<>(Skin.class);
 ShotRenderer(EntityRendererProvider.Context context){
  super(context);
  for(var skin:Skin.values())models.put(skin,context.bakeLayer(layer(skin.mesh)));
 }
 static ModelLayerLocation layer(String mesh){return Renderers.loc("shot_"+mesh.toLowerCase(java.util.Locale.ROOT));}
 private Skin select(T t){
  if(t instanceof Plantz.Pea pea)return switch(pea.flavor()){
   case 1->Skin.ICE;case 2->Skin.FIRE;case 3->Skin.ELECTRIC;default->Skin.PEA;};
  if(t instanceof RosterPlants.Shot s)return switch(s.ammo()){
   case CAB->Skin.CAB;case BUTTER->Skin.BUTTER;case KERNEL->Skin.KERNEL;
   case NEEDLE->Skin.NEEDLE;case WINTER->Skin.WINTER;case MELON->Skin.MELON;
   default->Skin.SPORE;};
  return Skin.WATER;
 }
 @Override public ResourceLocation getTextureLocation(T t){return select(t).texture;}
 @Override public void render(T t,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
  Skin skin=select(t);
  pose.pushPose();
  var v=t.getDeltaMovement();
  pose.mulPose(Axis.YP.rotationDegrees(180f-(float)Math.toDegrees(Math.atan2(-v.x,v.z))));
  pose.mulPose(Axis.XP.rotation((float)Math.atan2(v.y,v.horizontalDistance())));
  if(skin==Skin.MELON||skin==Skin.WINTER||skin==Skin.CAB||skin==Skin.KERNEL||skin==Skin.BUTTER)
   pose.mulPose(Axis.XP.rotation((t.tickCount+partial)*.36f));
  pose.scale(-1,-1,1);
  pose.translate(0,-1.5,0);
  models.get(skin).render(pose,buffers.getBuffer(RenderType.entityCutoutNoCull(skin.texture)),
    skin==Skin.FIRE||skin==Skin.ELECTRIC?15728880:light,OverlayTexture.NO_OVERLAY);
  pose.popPose();
  super.render(t,yaw,partial,pose,buffers,light);
 }
 static void layers(EntityRenderersEvent.RegisterLayerDefinitions event){
  event.registerLayerDefinition(layer("Pea"),ShotRenderer::makePea);
  event.registerLayerDefinition(layer("SmallProjectile"),ShotRenderer::makeSmallProjectile);
  event.registerLayerDefinition(layer("Cabbage"),ShotRenderer::makeCabbage);
  event.registerLayerDefinition(layer("Butter"),ShotRenderer::makeButter);
  event.registerLayerDefinition(layer("Kernel"),ShotRenderer::makeKernel);
  event.registerLayerDefinition(layer("Needle"),ShotRenderer::makeNeedle);
  event.registerLayerDefinition(layer("Melon"),ShotRenderer::makeMelon);
 }
 private static LayerDefinition makePea(){
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 16, 16);
 }
 private static LayerDefinition makeSmallProjectile(){
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 25.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 16, 16);
 }
 private static LayerDefinition makeCabbage(){
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, -1.5708F, 0.0F));

        return LayerDefinition.create(meshdefinition, 32, 32);
 }
 private static LayerDefinition makeButter(){
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -4.0F, -3.0F, 9.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(3.5F, 24.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 32, 32);
 }
 private static LayerDefinition makeKernel(){
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 16, 16);
 }
 private static LayerDefinition makeNeedle(){
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offsetAndRotation(-0.75F, 24.0F, 0.0F, 0.0F, -1.5708F, 0.0F));

        PartDefinition cube_r1 = body.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(8, -3).addBox(0.0F, -3.0F, -1.5F, 0.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, -0.25F, 1.5708F, 0.0F, -1.5708F));

        PartDefinition cube_r2 = body.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(0, -3).addBox(0.0F, -3.0F, -1.5F, 0.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, -0.25F, 1.5708F, 0.0F, 0.0F));

        PartDefinition cube_r3 = body.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(8, -2).addBox(0.0F, 0.0F, -2.5F, 0.0F, 7.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.5F, 0.0F, -1.25F, 1.5708F, 0.0F, -1.5708F));

        PartDefinition cube_r4 = body.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(0, -2).addBox(0.0F, 0.0F, -2.5F, 0.0F, 7.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -0.5F, -1.25F, 1.5708F, 0.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 16, 16);
 }
 private static LayerDefinition makeMelon(){
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -6.0F, -7.0F, 12.0F, 11.0F, 14.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 24.5F, 0.0F, 0.0F, -1.5708F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
 }
}
