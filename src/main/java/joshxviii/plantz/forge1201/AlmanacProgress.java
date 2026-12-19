// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.FakePlayer;

final class AlmanacProgress {
 static final String[] GATES={"grow_plant_seeds","level_up","obtain_brain","craft_plant_flag",
  "win_zombie_raid","taco_time","obtain_gardening_glove","send_mail","brainz_alloy"};
 private AlmanacProgress(){}
 static boolean isReal(ServerPlayer p){return !(p instanceof FakePlayer);}
 static int bit(String id){
  if(id==null)return 0;
  for(int i=0;i<GATES.length;i++)if(GATES[i].equals(id))return 1<<i;
  throw new IllegalArgumentException("Unknown Almanac gate: "+id);
 }
 static boolean unlocked(String id,int mask){return id==null||(mask&bit(id))!=0;}
 static int mask(ServerPlayer p){
  if(p.isCreative())return (1<<GATES.length)-1;
  if(!isReal(p))return 0;
  int mask=0;
  for(int i=0;i<GATES.length;i++){
   var gate=p.server.getAdvancements().getAdvancement(new ResourceLocation("plantz",GATES[i]));
   if(gate!=null&&p.getAdvancements().getOrStartProgress(gate).isDone())mask|=1<<i;
  }
  return mask;
 }
 static void award(ServerPlayer p,String id,String name){
  if(!isReal(p))return;
  var gate=p.server.getAdvancements().getAdvancement(new ResourceLocation("plantz",id));
  if(gate!=null)p.getAdvancements().award(gate,name);
 }
 static void noticeSeed(ServerPlayer p,ItemStack seed){
  if(!seed.isEmpty()&&Progression.variant(seed)!=null&&GardenTiers.tier(seed)>0)award(p,"level_up","obtain_tiered_seed");
 }
 static void boss(ServerPlayer p){
  if(!isReal(p))return;
  var gate=p.server.getAdvancements().getAdvancement(new ResourceLocation("plantz","taco_time"));
  if(gate==null)return;
  var first=p.getAdvancements().getOrStartProgress(gate).getCriterion("boss_1");
  p.getAdvancements().award(gate,first!=null&&first.isDone()?"boss_2":"boss_1");
 }
}
