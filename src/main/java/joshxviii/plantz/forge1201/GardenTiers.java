// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import java.nio.charset.StandardCharsets;
import java.util.*;
import com.google.gson.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.registries.ForgeRegistries;

final class GardenTiers extends SimpleJsonResourceReloadListener {
 static final String KEY="PlantzTier";
 private static final GardenTiers INSTANCE=new GardenTiers();
 private static final Stats DEFAULT=new Stats(new double[]{1.5,0,1.25,0,1.1,0});
 private int revision;
 private Map<ResourceLocation,Stats> stats=Map.of();
 record Stats(double[] byStat){double stat(Stat s){return byStat[s.ordinal()];}}
 enum Stat{
  STRENGTH("strength",null,false),DEFENSE("defense",Attributes.ARMOR,true),
  HEALTH("health",Attributes.MAX_HEALTH,false),MOTION("movement_speed",Attributes.MOVEMENT_SPEED,false),
  ACTION("action_speed",Attributes.ATTACK_SPEED,false),SPECIALTY("specialty",null,true);
  final String key;final Attribute attribute;final boolean additive;final UUID unique,base;
  Stat(String key,Attribute a,boolean additive){this.key=key;attribute=a;this.additive=additive;
   unique=UUID.nameUUIDFromBytes(("plantz:affinity/"+key).getBytes(StandardCharsets.UTF_8));
   base=UUID.nameUUIDFromBytes(("plantz:affinity/"+key+"_base").getBytes(StandardCharsets.UTF_8));
  }
 }
 private GardenTiers(){super(new Gson(),"plant_affinity");}
 static void init(){
  net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(GardenTiers::reloadAffinities);
  net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(GardenTiers::hit);
 }
 private static void reloadAffinities(AddReloadListenerEvent e){e.addListener(INSTANCE);}
 @Override protected void apply(Map<ResourceLocation,JsonElement> data,ResourceManager resources,ProfilerFiller profiler){
  var result=new HashMap<ResourceLocation,Stats>();
  for(var entry:data.entrySet()){
   if(!entry.getValue().isJsonObject())continue;
   var v=entry.getValue().getAsJsonObject();double[] changes=new double[Stat.values().length];
   for(Stat s:Stat.values())try{double x=v.has(s.key)?v.get(s.key).getAsDouble():0;changes[s.ordinal()]=Double.isFinite(x)?Mth.clamp(x,-8,8):0;}catch(RuntimeException invalid){changes[s.ordinal()]=0;}
   result.put(entry.getKey(),new Stats(changes));
  }
  stats=Map.copyOf(result);revision++;
 }
 static int cap(int n){return Mth.clamp(n,0,4);}
 static int tier(ItemStack s){return s.hasTag()?cap(s.getTag().getInt(KEY)):0;}
 static void put(ItemStack s,int t){if(t>0)s.getOrCreateTag().putInt(KEY,cap(t));else s.removeTagKey(KEY);}
 static ItemStack carry(Plantz.Plant plant,ItemStack seed){put(seed,plant.tier());return seed;}
 static Component name(int tier){return Component.translatable("gui.plantz.seed_tier",cap(tier)+1);}
 static double perTier(EntityType<?> type,Stat stat){return INSTANCE.stats.getOrDefault(ForgeRegistries.ENTITY_TYPES.getKey(type),DEFAULT).stat(stat);}
 static double perTier(Plantz.Plant plant,Stat stat){return perTier(plant.getType(),stat);}
 static double bonus(Plantz.Plant p,Stat stat){return Math.max(-.9,perTier(p,stat)*p.tier());}
 static int delay(Plantz.Plant p,int n){return Math.max(1,(int)Math.floor(n/(1+bonus(p,Stat.ACTION))));}
 static int special(Plantz.Plant p,int t){return Math.max(1,(int)Math.floor(t*(1+bonus(p,Stat.SPECIALTY))+.5));}
 static int specialAmp(Plantz.Plant p,int i){return Mth.clamp(i+(int)Math.floor(bonus(p,Stat.SPECIALTY)+.000001),0,255);}
 static double yield(Plantz.Plant p){return Math.max(0,1+perTier(p,Stat.SPECIALTY)*(p.tier()+1));}
 static void refresh(Plantz.Plant p){if(p.tierRevision!=INSTANCE.revision&&p.tier()>0)apply(p,false);}
 static void apply(Plantz.Plant p,boolean heal){
  if(p.level().isClientSide)return;
  p.tierRevision=INSTANCE.revision;
  for(var s:Stat.values()){
   if(s.attribute==null)continue;
   var attr=p.getAttribute(s.attribute);if(attr==null)continue;
   attr.removeModifier(s.unique);attr.removeModifier(s.base);
   double v=bonus(p,s);if(v==0)continue;
   if(!s.additive&&attr.getBaseValue()==0)attr.addTransientModifier(new AttributeModifier(s.base,"plantz affinity base "+s.key,1,AttributeModifier.Operation.ADDITION));
   attr.addTransientModifier(new AttributeModifier(s.unique,"plantz affinity "+s.key,v,s.additive?AttributeModifier.Operation.ADDITION:AttributeModifier.Operation.MULTIPLY_TOTAL));
  }
  p.setHealth(heal?p.getMaxHealth():Math.min(p.getHealth(),p.getMaxHealth()));
 }
 private static void hit(LivingHurtEvent e){
  if(e.getSource().getEntity() instanceof Plantz.Plant p&&p.tier()>0)e.setAmount(e.getAmount()*(float)(1+bonus(p,Stat.STRENGTH)));
 }
}

