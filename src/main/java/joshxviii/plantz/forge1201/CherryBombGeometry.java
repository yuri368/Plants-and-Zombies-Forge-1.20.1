// MPL-2.0; model geometry from joshxviii/plants-and-zombies @ 172fcb9.
package joshxviii.plantz.forge1201;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
final class CherryBombGeometry {
public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(1.0F, 6.0F, -1.0F));

		PartDefinition stem = body.addOrReplaceChild("stem", CubeListBuilder.create(), PartPose.offset(-1.0F, 0.125F, 1.25F));

		PartDefinition stem2 = stem.addOrReplaceChild("stem2", CubeListBuilder.create().texOffs(32, 0).addBox(-6.0F, -11.0F, 0.0F, 12.0F, 11.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 10.875F, -0.25F));

		PartDefinition leaves = stem.addOrReplaceChild("leaves", CubeListBuilder.create(), PartPose.offset(1.0F, -0.125F, -0.25F));

		PartDefinition leaf1 = leaves.addOrReplaceChild("leaf1", CubeListBuilder.create().texOffs(32, 11).addBox(0.0F, 0.0F, -3.0F, 5.0F, 0.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition leaf1_tip_2 = leaf1.addOrReplaceChild("leaf1_tip_2", CubeListBuilder.create().texOffs(34, 17).addBox(0.0F, 0.0F, -3.0F, 3.0F, 0.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(5.0F, 0.0F, 0.0F));

		PartDefinition leaf2 = leaves.addOrReplaceChild("leaf2", CubeListBuilder.create().texOffs(32, 11).addBox(0.0F, 0.0F, -3.0F, 5.0F, 0.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -3.1416F, 0.0F, 3.1416F));

		PartDefinition leaf2_tip_2 = leaf2.addOrReplaceChild("leaf2_tip_2", CubeListBuilder.create().texOffs(34, 17).addBox(0.0F, 0.0F, -3.0F, 3.0F, 0.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(5.0F, 0.0F, 0.0F));

		PartDefinition head_1 = stem.addOrReplaceChild("head_1", CubeListBuilder.create().texOffs(0, 16).addBox(-3.5F, 0.0F, -4.0F, 7.0F, 7.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offset(-4.5F, 10.875F, 0.25F));

		PartDefinition head_2 = stem.addOrReplaceChild("head_2", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, 0.0F, -4.5F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(3.5F, 9.875F, -0.25F));

		return LayerDefinition.create(meshdefinition, 64, 64);
}
}