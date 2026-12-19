// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import java.util.function.Consumer;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.SurfaceRules;
import terrablender.api.*;
import static terrablender.api.ParameterUtils.*;

final class GraveBlender {
 static final ResourceLocation NAME=new ResourceLocation("plantz","graveyard");
 static final ResourceKey<Biome> BIOME=ResourceKey.create(Registries.BIOME,NAME);

 static void register(){
  Regions.register(new Region(NAME,RegionType.OVERWORLD,1){
   @Override public void addBiomes(Registry<Biome> registry,Consumer<Pair<Climate.ParameterPoint,ResourceKey<Biome>>> o){
    var overlay=new VanillaParameterOverlayBuilder();
    var coordinates=new ParameterPointListBuilder()
        .temperature(Temperature.span(Temperature.COOL,Temperature.WARM))
        .humidity(Humidity.span(Humidity.NEUTRAL,Humidity.HUMID))
        .continentalness(Continentalness.MID_INLAND,Continentalness.FAR_INLAND)
        .erosion(Erosion.EROSION_5,Erosion.EROSION_6)
        .depth(Depth.SURFACE,Depth.FLOOR)
        .weirdness(Weirdness.MID_SLICE_NORMAL_ASCENDING,Weirdness.MID_SLICE_NORMAL_DESCENDING)
        .build();
    coordinates.forEach(p->overlay.add(p,BIOME));overlay.build().forEach(o);
   }
  });
  SurfaceRuleManager.addSurfaceRules(SurfaceRuleManager.RuleCategory.OVERWORLD,"plantz",
    SurfaceRules.ifTrue(SurfaceRules.isBiome(BIOME),SurfaceRules.ifTrue(SurfaceRules.abovePreliminarySurface(),SurfaceRules.sequence(
     SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR,SurfaceRules.ifTrue(SurfaceRules.waterBlockCheck(-1,0),SurfaceRules.state(Blocks.MYCELIUM.defaultBlockState()))),
     SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR,SurfaceRules.state(Blocks.DIRT.defaultBlockState()))))));
 }
}
