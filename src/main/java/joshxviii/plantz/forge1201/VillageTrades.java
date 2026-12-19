// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.npc.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraftforge.event.village.VillagerTradesEvent;

final class VillageTrades {
 private VillageTrades(){}
 static void add(VillagerTradesEvent e){
  if(e.getType()!=VillagerProfession.FARMER)return;
  e.getTrades().get(1).add((v,r)->trade(new ItemStack(Plantz.SUN.get(),32),ItemStack.EMPTY,new ItemStack(Items.EMERALD),10,5,.1f));
  e.getTrades().get(2).add((v,r)->trade(emerald(r,1,2),ItemStack.EMPTY,Progression.seed(Plantz.POTATO.get(),null),10,8,.2f));
  e.getTrades().get(2).add((v,r)->trade(emerald(r,10,15),new ItemStack(Plantz.SUN.get(),num(r,10,16)),new ItemStack(Plantz.WATERING_CAN.get()),3,25,.3f));
  e.getTrades().get(3).add((v,r)->trade(emerald(r,8,16),ItemStack.EMPTY,Progression.seed(Plantz.CHERRY.get(),null),10,8,.2f));
  e.getTrades().get(3).add((v,r)->trade(emerald(r,12,20),new ItemStack(Plantz.SUN.get(),num(r,12,22)),new ItemStack(Plantz.GLOVE.get()),1,15,.1f));
 }
 static MerchantOffer trade(ItemStack first,ItemStack second,ItemStack result,int uses,int xp,float priceMultiplier){return new MerchantOffer(first,second,result,uses,xp,priceMultiplier);}
 private static int num(RandomSource r,int low,int high){return low+r.nextInt(high-low+1);}
 private static ItemStack emerald(RandomSource r,int low,int high){return new ItemStack(Items.EMERALD,num(r,low,high));}
}