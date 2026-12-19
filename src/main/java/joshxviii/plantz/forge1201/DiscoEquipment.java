// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import java.util.UUID;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.*;

final class DiscoEquipment {
 static final class Skates extends ArmorItem {
  private static final UUID SPEED=UUID.fromString("3fdb053a-e06f-4e15-b7ae-7f8b88bdef9e");
  private static final Multimap<Attribute,AttributeModifier> ATTRS=ImmutableMultimap.of(Attributes.MOVEMENT_SPEED,new AttributeModifier(SPEED,"plantz roller skates",.75,AttributeModifier.Operation.MULTIPLY_BASE));
  Skates(){super(ArmorMaterials.LEATHER,Type.BOOTS,new Item.Properties().durability(750).rarity(Rarity.RARE));}
  @Override public Multimap<Attribute,AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot){return slot==EquipmentSlot.FEET?ATTRS:ImmutableMultimap.of();}
 }
}