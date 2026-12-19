// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import java.util.*;
import com.google.gson.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.resources.*;
import net.minecraft.tags.TagKey;
import net.minecraft.util.*;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.*;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.registries.ForgeRegistries;

/** Legacy datapack implementation of the pinned upstream's ordered seed_mutation rules. */
final class SeedMutations extends SimpleJsonResourceReloadListener {
 static final SeedMutations INSTANCE=new SeedMutations();
 private volatile Map<ResourceLocation,Plan> plans=Map.of();
 private SeedMutations(){super(new Gson(),"seed_mutation");}
 static void init(){net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(SeedMutations::registerReload);}
 private static void registerReload(AddReloadListenerEvent event){event.addListener(INSTANCE);}
 record Plan(boolean multiply,List<Rule> rules){}
 record Rule(float chance,List<String> biomes,String weather,JsonElement time,JsonElement result){
  boolean matches(ServerLevel l,Plantz.Plant p,RandomSource random){
   if(random.nextFloat()>=chance)return false;
   if(weather!=null){
    boolean allowed=switch(weather){case "thunder"->l.isThundering();case "rain"->l.isRaining()&&!l.isThundering();case "clear"->!l.isRaining();default->false;};
    if(!allowed)return false;
   }
   if(!biomes.isEmpty()){
    var actual=l.getBiome(p.blockPosition());boolean any=false;
    for(String k:biomes){boolean tag=k.startsWith("#");var id=ResourceLocation.tryParse(tag?k.substring(1):k);
     if(id!=null&&(tag?actual.is(TagKey.create(Registries.BIOME,id)):actual.unwrapKey().map(x->x.location().equals(id)).orElse(false))){any=true;break;}}
    if(!any)return false;
   }
   if(time==null)return true;
   if(time.isJsonPrimitive())return switch(time.getAsString()){case "day"->l.isDay();case "night"->l.isNight();default->false;};
   var t=time.getAsJsonObject();int now=(int)Math.floorMod(l.getDayTime(),24000);
   int lo=GsonHelper.getAsInt(t,"min"),hi=GsonHelper.getAsInt(t,"max");
   return lo<=hi?now>=lo&&now<=hi:now>=lo||now<=hi;
  }
 }
 @Override protected void apply(Map<ResourceLocation,JsonElement> entries,ResourceManager mgr,ProfilerFiller profiler){
  var next=new HashMap<ResourceLocation,Plan>();
  for(var e:entries.entrySet()){
   try{
    var doc=e.getValue().getAsJsonObject();var rules=new ArrayList<Rule>();
    for(var row:doc.getAsJsonArray("mutations")){
     var r=row.getAsJsonObject();var biomes=new ArrayList<String>();
     if(r.has("biome")){var selected=r.get("biome");if(selected.isJsonArray())for(var b:selected.getAsJsonArray())biomes.add(b.getAsString());else biomes.add(selected.getAsString());}
     if(!r.has("result"))continue;float chance=GsonHelper.getAsFloat(r,"chance",1);
     if(!Float.isFinite(chance))continue;
     rules.add(new Rule(Mth.clamp(chance,0,1),List.copyOf(biomes),GsonHelper.getAsString(r,"weather",null),r.get("time"),r.get("result")));
    }
    next.put(e.getKey(),new Plan(GsonHelper.getAsBoolean(doc,"use_affinity_multiplier",false),List.copyOf(rules)));
   }catch(RuntimeException invalid){com.mojang.logging.LogUtils.getLogger().warn("Ignoring invalid seed mutation {}",e.getKey(),invalid);}
  }
  plans=Map.copyOf(next);
 }
 static List<ItemStack> resolve(ServerLevel l,Plantz.Plant plant,RandomSource rng){
  var plan=INSTANCE.plans.get(ForgeRegistries.ENTITY_TYPES.getKey(plant.getType()));
  if(plan!=null)for(var rule:plan.rules){
   if(!rule.matches(l,plant,rng))continue;
   double affinity=plan.multiply?GardenTiers.yield(plant):1;
   int rolls=Math.min(32,(int)affinity+(rng.nextDouble()<affinity-(int)affinity?1:0));
   var result=new ArrayList<ItemStack>();
   for(int i=0;i<rolls;i++)result.addAll(roll(l,plant,rule.result,rng));
   return result;
  }
  var seed=Progression.seed(plant.getType(),null);
  if(plant.tier()>0&&l.getBlockState(Progression.plantGround(plant)).is(GardenHardware.ZEN.get()))GardenTiers.put(seed,rng.nextInt(plant.tier()));
  return List.of(seed);
 }
 private static List<ItemStack> roll(ServerLevel l,Plantz.Plant p,JsonElement out,RandomSource rng){
  if(out.isJsonPrimitive()){
   var id=ResourceLocation.tryParse(out.getAsString());
   var type=id==null?null:ForgeRegistries.ENTITY_TYPES.getValue(id);
   if(type!=null){var packet=Progression.seed(type,null);if(Progression.variant(packet)!=null)return List.of(packet);}
   return List.of();
  }
  var d=out.getAsJsonObject();
  if(d.has("loot_table")){
   var id=ResourceLocation.tryParse(d.get("loot_table").getAsString());if(id==null)return List.of();
   var params=new LootParams.Builder(l).withParameter(LootContextParams.ORIGIN,p.position()).create(LootContextParamSets.CHEST);
   return l.getServer().getLootData().getLootTable(id).getRandomItems(params);
  }
  if(d.has("item")){
   var key=ResourceLocation.tryParse(d.get("item").getAsString());var item=key==null?null:ForgeRegistries.ITEMS.getValue(key);if(item==null)return List.of();
   int n=1;
   if(d.has("count")){
    var c=d.get("count");if(c.isJsonPrimitive())n=c.getAsInt();
    else {var r=c.getAsJsonObject();int lo=Mth.clamp(GsonHelper.getAsInt(r,"min"),1,64),hi=Mth.clamp(GsonHelper.getAsInt(r,"max"),lo,64);n=lo+rng.nextInt(hi-lo+1);}
   }
   return List.of(new ItemStack(item,Mth.clamp(n,1,item.getMaxStackSize())));
  }
  return List.of();
 }
}

