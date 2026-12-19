// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.*;
import net.minecraftforge.registries.RegistryObject;
/** Exact original record, exposed to the native 1.20.1 jukebox API. */
final class GardenRecord {
 static final RegistryObject<SoundEvent> GROOVE=Plantz.SOUNDS.register("music_disc.grassy_groove",()->SoundEvent.createVariableRangeEvent(new ResourceLocation("plantz","music_disc.grassy_groove")));
 static final RegistryObject<Item> DISC=Plantz.ITEMS.register("music_disc_grassy_groove",()->new RecordItem(0,GROOVE,new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON),117*20));
 static void init(){}
}
