// SPDX-License-Identifier: MPL-2.0
// Geometry from the pinned Plants & Zombies project.
package joshxviii.plantz.forge1201;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
final class SeaShroomGeometry {
public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 13).addBox(-3.0F, -5.9826F, -3.0133F, 6.0F, 6.0F, 6.0F, new CubeDeformation(0.0F))
				.texOffs(24, 17).addBox(-1.0F, -2.4826F, -4.0133F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -0.0174F, 0.0133F));

		PartDefinition barrel = head.addOrReplaceChild("barrel", CubeListBuilder.create().texOffs(24, 13).addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -1.4826F, -4.0133F));

		PartDefinition cap = head.addOrReplaceChild("cap", CubeListBuilder.create().texOffs(2, 1).addBox(-3.5F, -3.3108F, -3.1947F, 7.0F, 4.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -4.1946F, -0.0719F, -0.0873F, 0.0F, 0.0F));

		PartDefinition roots = body.addOrReplaceChild("roots", CubeListBuilder.create(), PartPose.offset(0.0F, -1.0F, 0.0F));

		PartDefinition rootTR = roots.addOrReplaceChild("rootTR", CubeListBuilder.create().texOffs(26, 24).addBox(0.0F, 0.0F, -0.5F, 0.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.0F, 0.0F, -1.5F));

		PartDefinition rootTL = roots.addOrReplaceChild("rootTL", CubeListBuilder.create().texOffs(25, 24).addBox(0.0F, 0.0F, -0.5F, 0.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(2.0F, 0.0F, -1.5F));

		PartDefinition rootTBR = roots.addOrReplaceChild("rootTBR", CubeListBuilder.create().texOffs(26, 24).addBox(0.0F, 0.0F, -0.5F, 0.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.0F, 0.0F, 1.5F));

		PartDefinition rootBL = roots.addOrReplaceChild("rootBL", CubeListBuilder.create().texOffs(25, 24).addBox(0.0F, 0.0F, -0.5F, 0.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(2.0F, 0.0F, 1.5F));

		PartDefinition rootML = roots.addOrReplaceChild("rootML", CubeListBuilder.create().texOffs(25, 24).addBox(0.0F, 0.0F, -0.5F, 0.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(2.75F, 0.0F, 0.0F));

		PartDefinition rootMR = roots.addOrReplaceChild("rootMR", CubeListBuilder.create().texOffs(26, 24).addBox(0.0F, 0.0F, -0.5F, 0.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.75F, 0.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 32, 32);
	}
}
