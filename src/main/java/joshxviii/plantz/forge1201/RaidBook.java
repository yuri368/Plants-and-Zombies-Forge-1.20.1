// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="plantz")
public class RaidBook extends SavedData {
 static final String NAME="plantz_core_raids", OWNER="PlantzWaveOwner", BOSS="PlantzRaidBoss";
 static final int MAX_WAVES=20, INTERMISSION=100, NORMAL_TICKS=3000, BOSS_TICKS=4500, FINAL_TICKS=6000, FLAG_HP=500;
 final Map<UUID,Wave> waves=new LinkedHashMap<>();
 final Set<BlockPos> flags=new LinkedHashSet<>();
 static final class Wave {
  final UUID owner;
  UUID raid=UUID.randomUUID();
  final BlockPos center;
  BlockPos anchor;
  int wave,delay,maxWaves,lastBoss,timeLeft,credited,flagHealth=FLAG_HP;
  float omen;
  boolean currentBoss,credits;
  final Set<UUID> live=new HashSet<>();
  final Map<UUID,BlockPos> lastAt=new HashMap<>();
  final List<RewardMail.Kind> cleared=new ArrayList<>();
  RewardMail.Kind current=RewardMail.Kind.DEFAULT;
  ServerBossEvent display;
  Wave(UUID owner,BlockPos center,int maxWaves){this.owner=owner;this.center=center;this.maxWaves=maxWaves;}
  void track(Zombie en){live.add(en.getUUID());lastAt.put(en.getUUID(),en.blockPosition());}
  boolean remove(UUID id){lastAt.remove(id);return live.remove(id);}
  void credit(){
   if(credited>=wave)return;
   credited=wave;cleared.add(current==RewardMail.Kind.DEFAULT&&wave>7?RewardMail.Kind.DEFAULT_HARD:current);
   if(currentBoss)cleared.add(RewardMail.Kind.BOSS_BONUS);
  }
  CompoundTag save(){
   var t=new CompoundTag();t.putUUID("Owner",owner);t.putUUID("RaidId",raid);t.putLong("Center",center.asLong());
   t.putInt("Wave",wave);t.putInt("Delay",delay);t.putInt("MaxWaves",maxWaves);
   t.putString("Current",current.name());t.putInt("LastBoss",lastBoss);t.putFloat("Omen",omen);t.putBoolean("CurrentBoss",currentBoss);t.putBoolean("Credits",credits);
   t.putInt("TimeLeft",timeLeft);t.putInt("CreditedWave",credited);
   if(anchor!=null){t.putLong("Anchor",anchor.asLong());t.putInt("FlagHealth",flagHealth);}
   var ids=new ListTag();for(var id:live)ids.add(NbtUtils.createUUID(id));t.put("Enemies",ids);
   var known=new ListTag();for(var e:lastAt.entrySet()){var entry=new CompoundTag();entry.putUUID("Id",e.getKey());entry.putLong("At",e.getValue().asLong());known.add(entry);}t.put("EnemyPositions",known);
   var list=new ListTag();for(var kind:cleared)list.add(StringTag.valueOf(kind.name()));t.put("Cleared",list);return t;
  }
  static Wave read(CompoundTag t){
   int max=t.contains("MaxWaves")?t.getInt("MaxWaves"):3;
   var result=new Wave(t.getUUID("Owner"),BlockPos.of(t.getLong("Center")),Math.min(MAX_WAVES,Math.max(1,max)));
   if(t.hasUUID("RaidId"))result.raid=t.getUUID("RaidId");
   result.wave=t.getInt("Wave");result.delay=t.getInt("Delay");result.current=RewardMail.Kind.parse(t.getString("Current"));
   result.lastBoss=t.getInt("LastBoss");result.omen=t.getFloat("Omen");result.currentBoss=t.getBoolean("CurrentBoss");result.credits=t.getBoolean("Credits");
   if(t.contains("Anchor")){result.anchor=BlockPos.of(t.getLong("Anchor"));result.flagHealth=t.getInt("FlagHealth");}
   for(var v:t.getList("Enemies",Tag.TAG_INT_ARRAY))result.live.add(NbtUtils.loadUUID(v));
   for(var v:t.getList("EnemyPositions",Tag.TAG_COMPOUND)){var e=(CompoundTag)v;if(e.hasUUID("Id")&&result.live.contains(e.getUUID("Id")))result.lastAt.put(e.getUUID("Id"),BlockPos.of(e.getLong("At")));}
   for(var v:t.getList("Cleared",Tag.TAG_STRING))result.cleared.add(RewardMail.Kind.parse(v.getAsString()));
   if(!t.contains("Cleared"))for(int i=0;i<result.wave-(result.live.isEmpty()?0:1);i++)result.cleared.add(RewardMail.Kind.DEFAULT);
   result.credited=t.contains("CreditedWave")?t.getInt("CreditedWave"):(int)result.cleared.stream().filter(k->k!=RewardMail.Kind.BOSS_BONUS).count();
   result.timeLeft=t.contains("TimeLeft")?t.getInt("TimeLeft"):duration(result);
   return result;
  }
 }
 static RaidBook get(ServerLevel l){return l.getDataStorage().computeIfAbsent(RaidBook::load,RaidBook::new,NAME);}
 static RaidBook load(CompoundTag t){
  var b=new RaidBook();for(long flag:t.getLongArray("PlantFlags"))b.flags.add(BlockPos.of(flag));
  for(var entry:t.getList("Raids",Tag.TAG_COMPOUND)){var w=Wave.read((CompoundTag)entry);b.waves.put(w.owner,w);}return b;
 }
 @Override public CompoundTag save(CompoundTag t){
  t.putLongArray("PlantFlags",flags.stream().mapToLong(BlockPos::asLong).toArray());var list=new ListTag();for(var w:waves.values())list.add(w.save());t.put("Raids",list);return t;
 }
 static boolean sawCredits(Player p){return p instanceof ServerPlayer server&&server.saveWithoutId(new CompoundTag()).getBoolean("seenCredits");}
 static int wavesFor(Difficulty difficulty,float omen,boolean credits){return Math.min(MAX_WAVES,2+difficulty.getId()+(int)Math.ceil(2*omen)+(credits?2:0));}
 static boolean free(RaidBook book,BlockPos center,Player player){
  return !book.waves.containsKey(player.getUUID())&&book.waves.values().stream().noneMatch(w->w.center.closerThan(center,64));
 }
 static boolean start(ServerLevel l,BlockPos p,Player player){return start(l,p,player,null,0);}
 static boolean fromFlagItem(ServerLevel l,BlockPos anchor,Player player){
  var at=l.getBlockState(anchor);var flag=Plantz.PLANT_FLAG_BLOCK.get();
  if(!free(get(l),anchor.above(),player))return false;
  if(!at.is(flag)){
   if(!at.canBeReplaced()||!l.getFluidState(anchor).isEmpty()||!l.getBlockState(anchor.below()).isFaceSturdy(l,anchor.below(),Direction.UP))return false;
   if(!l.setBlockAndUpdate(anchor,flag.defaultBlockState().setValue(PlantBanner.FACING,player.getDirection().getOpposite())))return false;
  }
  return start(l,anchor.above(),player,anchor,0);
 }
 private static boolean start(ServerLevel l,BlockPos p,Player player,BlockPos anchor,int omen){
  var b=get(l);if(l.getDifficulty()==Difficulty.PEACEFUL||!free(b,p,player))return false;
  boolean credits=sawCredits(player);
  var w=new Wave(player.getUUID(),p,wavesFor(l.getDifficulty(),omen,credits));
  w.credits=credits;w.omen=omen;w.anchor=anchor;w.delay=INTERMISSION;b.waves.put(w.owner,w);b.setDirty();return true;
 }
 static boolean startWithOmen(ServerLevel l,BlockPos p,Player player,int strength){
  var b=get(l);var active=b.waves.get(player.getUUID());int n=Math.max(1,Math.min(5,strength));
  if(active==null)return start(l,p,player,p.below(),n);
  if(!active.center.closerThan(p,64)||active.wave>=active.maxWaves)return false;
  if(active.wave==0){active.omen+=n;active.maxWaves=wavesFor(l.getDifficulty(),active.omen,active.credits);}
  else {active.maxWaves=Math.min(MAX_WAVES,active.maxWaves+n);active.omen+=n*.5f;}
  b.setDirty();return true;
 }
 enum BossKind { NONE, ALL_STAR, BARON, BOOGALOO, GARGANTUAR, GENERAL }
 static double bossProbability(int next,int lastBoss){
  if(next<=1)return 0;
  double gap=(next-Math.max(lastBoss+1,1))/5d;
  return Math.pow(Math.max(0,Math.min(1,gap)),2.5);
 }
 static double gigaProbability(int next,int lastBoss){return next<=7?bossProbability(next,lastBoss):0;}
 static BossKind eligibleBoss(RandomSource r,int wave,RewardMail.Kind kind){return RaidPlans.pickBossType(r,wave,kind);}
 static BossKind pickBoss(RandomSource r,int wave,int last,RewardMail.Kind kind){
  return r.nextDouble()>=bossProbability(wave,last)?BossKind.NONE:eligibleBoss(r,wave,kind);
 }
 static boolean isBoss(Zombie en){return en.getPersistentData().getBoolean(BOSS)||en instanceof AllStar star&&star.giga()||en instanceof LateZombie late&&late.boss();}
 static void attachThrown(ServerLevel l,Zombie from,Zombie reinforcement){
  if(!from.getPersistentData().hasUUID(OWNER))return;
  var id=from.getPersistentData().getUUID(OWNER);var book=get(l);var wave=book.waves.get(id);
  if(wave==null||!wave.live.contains(from.getUUID()))return;
  reinforcement.getPersistentData().putUUID(OWNER,id);reinforcement.setPersistenceRequired();
  targetPlants(reinforcement);wave.track(reinforcement);book.setDirty();
 }
 private static void targetPlants(Zombie z){z.targetSelector.addGoal(1,new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>(z,Plantz.Plant.class,true));}
 @SubscribeEvent public static void join(EntityJoinLevelEvent e){
  if(e.getLevel() instanceof ServerLevel&&e.getEntity() instanceof Zombie z&&z.getPersistentData().hasUUID(OWNER))targetPlants(z);
 }
 @SubscribeEvent(priority=net.minecraftforge.eventbus.api.EventPriority.LOWEST)
 public static void death(LivingDeathEvent e){
  if(!(e.getEntity().level() instanceof ServerLevel l)||!(e.getEntity() instanceof Zombie z)||!z.getPersistentData().hasUUID(OWNER))return;
  var b=get(l);var w=b.waves.get(z.getPersistentData().getUUID(OWNER));
  if(w!=null&&w.remove(z.getUUID())){b.setDirty();if(isBoss(z)&&l.getPlayerByUUID(w.owner) instanceof ServerPlayer owner)AlmanacProgress.boss(owner);}
 }
 static int duration(Wave w){return w.wave>=w.maxWaves?FINAL_TICKS:w.currentBoss?BOSS_TICKS:NORMAL_TICKS;}
 @SubscribeEvent public static void tick(TickEvent.LevelTickEvent e){
  if(e.phase!=TickEvent.Phase.END||!(e.level instanceof ServerLevel l)||l.getGameTime()%10!=0)return;
  var b=get(l);
  for(var f=b.flags.iterator();f.hasNext();){
   var pos=f.next();if(!l.hasChunkAt(pos))continue;
   if(!l.getBlockState(pos).is(Plantz.PLANT_FLAG_BLOCK.get())){f.remove();b.setDirty();}
   else if(l.getGameTime()%20==Math.floorMod(pos.asLong(),2)*10)PlantBanner.pulse(l,pos);
  }
  for(var it=b.waves.values().iterator();it.hasNext();){
   var w=it.next();
   if(!l.hasChunkAt(w.center)){hide(w);continue;}
   if(l.getDifficulty()==Difficulty.PEACEFUL||w.anchor!=null&&!l.getBlockState(w.anchor).is(Plantz.PLANT_FLAG_BLOCK.get())){
    end(l,w,false);it.remove();b.setDirty();continue;
   }
   var players=l.getPlayers(p->p.isAlive()&&!p.isSpectator()&&p.distanceToSqr(Vec3.atCenterOf(w.center))<=64*64);
   if(players.isEmpty()){hide(w);continue;}
   var starter=l.getPlayerByUUID(w.owner);var target=starter!=null&&players.contains(starter)?starter:players.get(0);
   if(!w.credits&&w.wave==0&&starter!=null&&sawCredits(starter)){w.credits=true;w.maxWaves=wavesFor(l.getDifficulty(),w.omen,true);b.setDirty();}
   updateRaiders(l,w);
   if(w.anchor!=null&&w.flagHealth<=0){l.destroyBlock(w.anchor,false);end(l,w,false);it.remove();b.setDirty();continue;}
   if(w.live.isEmpty()&&w.wave>=w.maxWaves){
    w.credit();end(l,w,true);it.remove();b.setDirty();continue;
   }
   if(w.live.isEmpty()){
    if(w.credited<w.wave){w.credit();w.delay=INTERMISSION;}
   }else if(w.timeLeft>0){
    w.timeLeft=Math.max(0,w.timeLeft-10);
    if((w.currentBoss||w.wave>=w.maxWaves)&&w.timeLeft<=200&&w.timeLeft>0&&w.timeLeft%20==0){
     var msg=Component.translatable("message.plantz.raid_countdown",w.timeLeft/20);for(var p:players)p.displayClientMessage(msg,true);
    }
   }
   if(!w.live.isEmpty()&&w.timeLeft<=0&&(w.currentBoss||w.wave>=w.maxWaves)){
    if(w.anchor!=null)l.destroyBlock(w.anchor,false);end(l,w,false);it.remove();b.setDirty();continue;
   }
   updateDisplay(w,players);
   if(!w.live.isEmpty()&&w.timeLeft>0){b.setDirty();continue;}
   if(w.credited<w.wave){w.credit();w.delay=INTERMISSION;}
   if(w.delay>0){w.delay-=10;b.setDirty();continue;}
   int next=w.wave+1;
   var kind=RaidPlans.choose(l.random,next,w.omen,w.credits,RaidPlans.halloween(LocalDate.now()));
   var boss=pickBoss(l.random,next,w.lastBoss,kind);
   var plan=Composition.make(l.random,next,kind,w.omen,boss,w.credits);
   boolean previousBoss=w.currentBoss;w.currentBoss=false;
   if(spawn(l,w,target,plan,kind)>0){
    w.wave=next;w.current=kind;w.timeLeft=duration(w);
    if(w.currentBoss){w.lastBoss=next;broadcast(players,Component.translatable("message.plantz.boss_wave",Component.translatable("boss.plantz."+boss.name().toLowerCase(Locale.ROOT))));}
    broadcast(players,Component.translatable("message.plantz.wave_kind",next,w.maxWaves,kind.title()));
   }else {w.currentBoss=previousBoss;w.delay=60;}
   b.setDirty();
  }
 }
 private static void updateRaiders(ServerLevel l,Wave w){
  for(var it=w.live.iterator();it.hasNext();){
   var id=it.next();
   if(l.getEntity(id) instanceof Zombie z&&z.isAlive()){
    var current=z.blockPosition();w.lastAt.put(id,current);
    if(!current.closerThan(w.center,180)){z.discard();it.remove();w.lastAt.remove(id);continue;}
    if(w.anchor!=null&&!CombatEffects.hypnotized(z)){
     var dist=z.distanceToSqr(Vec3.atCenterOf(w.anchor));var target=z.getTarget();
     if(dist<=6&&l.getGameTime()%20==0){w.flagHealth-=Math.max(1,(int)z.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE));z.swing(InteractionHand.MAIN_HAND);}
     else if(dist<64*64&&l.getGameTime()%20==0&&(target==null||!target.isAlive()||z.distanceToSqr(target)>64)){
      z.getNavigation().moveTo(w.anchor.getX()+.5,w.anchor.getY(),w.anchor.getZ()+.5,1.15);
     }
    }
   }else{
    var last=w.lastAt.get(id);
    if(last!=null&&l.areEntitiesLoaded(new ChunkPos(last).toLong())){it.remove();w.lastAt.remove(id);}
   }
  }
 }
 private static void updateDisplay(Wave w,List<ServerPlayer> players){
  if(w.display==null)w.display=new ServerBossEvent(Component.empty(),BossEvent.BossBarColor.GREEN,BossEvent.BossBarOverlay.NOTCHED_10);
  w.display.setName(Component.translatable("message.plantz.raid_bar",w.wave,w.maxWaves,w.live.size(),Math.max(0,w.flagHealth)));
  w.display.setProgress(w.anchor!=null?Math.max(0,w.flagHealth)/(float)FLAG_HP:Math.min(1,w.live.size()/15f));
  w.display.setColor(w.currentBoss?BossEvent.BossBarColor.RED:w.live.isEmpty()?BossEvent.BossBarColor.YELLOW:BossEvent.BossBarColor.GREEN);
  var current=Set.copyOf(w.display.getPlayers());for(var p:current)if(!players.contains(p))w.display.removePlayer(p);for(var p:players)if(!current.contains(p))w.display.addPlayer(p);
 }
 private static void hide(Wave w){if(w.display!=null)w.display.removeAllPlayers();}
 private static void broadcast(List<ServerPlayer> players,Component message){for(var p:players)p.displayClientMessage(message,false);}
 private static void end(ServerLevel l,Wave w,boolean victory){
  hide(w);
  var players=l.getPlayers(p->p.isAlive()&&!p.isSpectator()&&p.distanceToSqr(Vec3.atCenterOf(w.center))<=4096);
  if(victory){
   var mail=RewardMail.get(l);mail.queue(w.owner,w.raid,w.cleared);
   for(var p:players){
    if(!p.getUUID().equals(w.owner))mail.queue(p.getUUID(),UUID.nameUUIDFromBytes((w.raid+":"+p.getUUID()).getBytes(StandardCharsets.UTF_8)),w.cleared);
    AlmanacProgress.award(p,"win_zombie_raid","win_zombie_raid");
    p.addEffect(new MobEffectInstance(Plantz.GARDEN_HERO.get(),72000,Math.max(0,w.wave-1),false,true,true));
   }
  }
  for(var id:w.live){var actor=l.getEntity(id);if(actor instanceof Zombie z&&z.getPersistentData().hasUUID(OWNER))z.discard();}
  broadcast(players,Component.translatable(victory?"message.plantz.victory":"message.plantz.defeat"));
 }
 record Composition(List<RaidPlans.Cohort> groups){
  int count(RaidPlans.Actor id,BossKind boss){return groups.stream().filter(g->g.actor()==id&&g.boss()==boss).mapToInt(RaidPlans.Cohort::count).sum();}
  int allStar(){return count(RaidPlans.Actor.ALL_STAR,BossKind.NONE);} int imp(){return count(RaidPlans.Actor.IMP,BossKind.NONE);}
  int giga(){return count(RaidPlans.Actor.ALL_STAR,BossKind.ALL_STAR);} int disco(){return count(RaidPlans.Actor.DISCO,BossKind.NONE);}
  int slide(){return count(RaidPlans.Actor.SLIDE,BossKind.NONE);} int boogaloo(){return count(RaidPlans.Actor.SLIDE,BossKind.BOOGALOO);}
  static Composition make(RandomSource r,int wave,RewardMail.Kind kind){return make(r,wave,kind,0,BossKind.NONE);}
  static Composition make(RandomSource r,int wave,RewardMail.Kind kind,float omen,boolean boss){return make(r,wave,kind,omen,boss?BossKind.ALL_STAR:BossKind.NONE);}
  static Composition make(RandomSource r,int wave,RewardMail.Kind kind,float omen,BossKind boss){return make(r,wave,kind,omen,boss,false);}
  static Composition make(RandomSource r,int wave,RewardMail.Kind kind,float omen,BossKind boss,boolean credits){return new Composition(RaidPlans.roster(r,wave,kind,omen,credits,boss));}
 }
 static int spawn(ServerLevel level,Wave wave,Player owner,Composition plan,RewardMail.Kind kind){
  int total=plan.groups.stream().mapToInt(RaidPlans.Cohort::count).sum(),successful=0,index=0;
  for(var cohort:plan.groups)for(int n=0;n<cohort.count();n++){
   int i=index++;
   for(int attempt=0;attempt<12;attempt++){
    double theta=(i+.15+attempt*.368)*Math.PI*2/total;int radius=(wave.anchor==null?13:17)+attempt/2;
    var col=wave.center.offset((int)(Math.cos(theta)*radius),0,(int)(Math.sin(theta)*radius));if(!level.hasChunkAt(col))continue;
    var pos=level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,col);
    if(Math.abs(pos.getY()-wave.center.getY())>32||!level.getFluidState(pos).isEmpty()||!level.getBlockState(pos.below()).isFaceSturdy(level,pos.below(),Direction.UP))continue;
    var z=cohort.actor().create(level);if(z==null)break;
    z.moveTo(pos.getX()+.5,pos.getY(),pos.getZ()+.5,0,0);
    configureBoss(z,cohort.boss(),kind);
    if(!level.noCollision(z)||!level.getEntitiesOfClass(Zombie.class,z.getBoundingBox().inflate(.25)).isEmpty())continue;
    z.finalizeSpawn(level,level.getCurrentDifficultyAt(pos),MobSpawnType.EVENT,null,null);
    configureEquipment(z,level.random,kind,wave.wave+1);
    z.setPersistenceRequired();z.getPersistentData().putUUID(OWNER,wave.owner);z.setTarget(owner);
    if(level.addFreshEntity(z)){wave.track(z);wave.currentBoss|=cohort.boss()!=BossKind.NONE;successful++;break;}
   }
  }
  return successful;
 }
 private static void configureBoss(Zombie z,BossKind boss,RewardMail.Kind kind){
  if(boss==BossKind.NONE)return;
  z.getPersistentData().putBoolean(BOSS,true);
  if(boss==BossKind.ALL_STAR&&z instanceof AllStar star)star.makeGiga();
  else if(boss==BossKind.BOOGALOO&&z instanceof LateZombie.Slide slide)slide.promote();
  else if(z instanceof LateZombie late)late.markBoss();
 }
 private static void equipment(Zombie z,EquipmentSlot slot,ItemStack item){z.setItemSlot(slot,item);z.setDropChance(slot,0);}
 private static void configureEquipment(Zombie z,RandomSource r,RewardMail.Kind kind,int next){
  if(kind==RewardMail.Kind.HALFTIME&&z instanceof FootballImp imp)imp.helmet();
  if(kind==RewardMail.Kind.DISCO){
   if(z instanceof FootballImp imp)imp.discoBall();
   if((z instanceof FootballImp||z instanceof Browncoat)&&r.nextFloat()<.45f)equipment(z,EquipmentSlot.HEAD,new ItemStack(Plantz.PARTY_HAT.get()));
  }
  if(kind==RewardMail.Kind.WINTER&&z instanceof Browncoat){
   var boots=new ItemStack(Items.LEATHER_BOOTS);
   ((DyeableLeatherItem)Items.LEATHER_BOOTS).setColor(boots,0xffffff);
   if(r.nextFloat()<.65f)boots.enchant(Enchantments.FROST_WALKER,2);
   equipment(z,EquipmentSlot.FEET,boots);
   if(r.nextFloat()<.4f)equipment(z,EquipmentSlot.MAINHAND,new ItemStack(Items.IRON_SHOVEL));
  }
  if(kind==RewardMail.Kind.ZOMBOWEEN&&(z instanceof Browncoat||z instanceof FootballImp)&&r.nextFloat()<.55f)equipment(z,EquipmentSlot.HEAD,new ItemStack(Items.CARVED_PUMPKIN));
  if(kind==RewardMail.Kind.PIRATE&&z instanceof Browncoat&&r.nextFloat()<.4f)equipment(z,EquipmentSlot.MAINHAND,new ItemStack(Items.IRON_SWORD));
  if(kind==RewardMail.Kind.BUCKET){
   if(r.nextFloat()<.65f){if(z instanceof Browncoat b)b.headgear(2);else equipment(z,EquipmentSlot.HEAD,new ItemStack(Items.BUCKET));}
   for(var slot:List.of(EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET))if(r.nextFloat()<.70f){
    var armor=Mob.getEquipmentForSlot(slot,3);if(armor!=null)equipment(z,slot,new ItemStack(armor));
   }
  }
 }
}
