// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import java.util.*;
import net.minecraft.network.chat.Component;

// Original 12 index entries and unlock structure; copy translated phrases from upstream,
// with text substitutions where a 1.20.1 mechanic is intentionally different.
final class AlmanacInfo {
 record Section(String title,String gate,List<Component> lines){}
 record Entry(String id,String group,String icon,String gate,List<Section> sections){
  Component title(){return label(id,"title");}
  Component summary(){return label(id,"summary");}
  int seenBits(int unlock){
   if(!AlmanacProgress.unlocked(gate,unlock))return 0;
   int result=AlmanacProgress.bit(gate);
   for(var section:sections)if(AlmanacProgress.unlocked(section.gate,unlock))result|=AlmanacProgress.bit(section.gate);
   return result;
  }
  boolean locked(int mask){return !AlmanacProgress.unlocked(gate,mask)||sections.stream().noneMatch(s->AlmanacProgress.unlocked(s.gate,mask));}
 }
 static final List<Entry> BOOK=List.of(
  entry("almanac","basics","plantz:almanac",null,
   s("seed_packets",null,"seed_packets.about","seed_packets.details"),s("info",null,"info.about","info.locked")),
  entry("wild","plants","plantz:sun",null,
   s("spawn",null,"biomes"),s("taming",null,"taming_how","taming_cost","taming_after")),
  entry("planting","plants","plantz:plant_pot",null,
   s("ground",null,"ground_how","ground_soil","ground_any","ground_sand","ground_water"),s("pot",null,args("pot_how","50%"))),
  entry("growing","plants","plantz:zen_plant_pot",null,
   s("steps",null,"steps_intro","step_1","step_2","step_3","step_4","busy"),
   s("water",null,"water_intro","water_light","water_light_example","water_strong","water_strong_example","water_can"),
   s("pot",null,args("pot_bonus","25%")),s("rewards",null,"reward_seed","reward_marigold"),
   s("mutations","grow_plant_seeds","mutations_intro"),
   s("zen_tiers","level_up","zen_tiers_intro",args("zen_tiers_example_1","III","II","I"),args("zen_tiers_example_2","II","I","I"),"zen_tiers_mutations")),
  entry("tiers","plants","plantz:seed_packet","level_up",
   s("tiers",null,"tiers_intro","tiers_zen","tiers_raid"),
   s("affinity",null,"affinity_intro","stat_health","stat_movement_speed","stat_strength","stat_defense","stat_action_speed","stat_specialty"),
   s("read",null,"read_math","read_how")),
  entry("zombies","zombies","minecraft:zombie_head",null,
   s("spawn",null,"dark","gravestone"),s("loot","obtain_brain","brains_1201","seeds","special_items")),
  entry("raids","zombies","plantz:plantz_flag",null,
   s("find",null,"find_where_1201","find_craft_1201"),s("start","craft_plant_flag","start_place",args("start_omen",24),"start_wait","start_bottle")),
  entry("difficulty","zombies","plantz:ominous_bottle",null,
   s("count","craft_plant_flag","count_intro",args("count_max",RaidBook.MAX_WAVES),"count_extend","count_credits"),
   s("boss","win_zombie_raid","boss_chance","boss_time"),s("special","taco_time","special_intro","wave_list_1201")),
  entry("inraid","zombies","minecraft:shield",null,
   s("during","craft_plant_flag",args("waves","2.5"),"lose",args("final","5"),args("boost","20%"),"wild"),
   s("rewards","win_zombie_raid",args("hero","60"),"claim","seeds","party")),
  entry("glove","items","plantz:gardening_glove","obtain_gardening_glove",
   s("get",null,"get_how"),s("use",null,"pet","pick","harvest","lobbing")),
  entry("mail","items","plantz:mailbox",null,
   s("send",null,"address","range_1201"),s("box","send_mail","box_how","box_redstone")),
  entry("tech","items","plantz:brainz_alloy","brainz_alloy",s("alloy",null,"alloy_use"),s("battery",null,"battery_use"))
 );
 private record Arg(String key,Object[] args){}
 private record Draft(String title,String gate,Object[] body){}
 private static Arg args(String key,Object... args){return new Arg(key,args);}
 private static Draft s(String title,String gate,Object... body){return new Draft(title,gate,body);}
 private static Entry entry(String id,String group,String icon,String gate,Draft... sections){
  return new Entry(id,group,icon,gate,Arrays.stream(sections).map(s->new Section(s.title,s.gate,
   Arrays.stream(s.body).map(a->a instanceof Arg param?label(id,param.key,param.args):label(id,(String)a)).toList())).toList());
 }
 static Component label(String entry,String key,Object... args){return Component.translatable("almanac.plantz.info."+entry+"."+key,args);}
}
