// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;
import net.minecraft.network.syncher.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;

@Mod("plantz")
public final class Plantz {
 static final DeferredRegister<Item> ITEMS=DeferredRegister.create(ForgeRegistries.ITEMS,"plantz");
 static final DeferredRegister<EntityType<?>> MOBS=DeferredRegister.create(ForgeRegistries.ENTITY_TYPES,"plantz");
 static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS=DeferredRegister.create(ForgeRegistries.BLOCKS,"plantz");
 static final DeferredRegister<net.minecraft.sounds.SoundEvent> SOUNDS=DeferredRegister.create(ForgeRegistries.SOUND_EVENTS,"plantz");
 private static RegistryObject<net.minecraft.sounds.SoundEvent> sound(String id){return SOUNDS.register(id,()->net.minecraft.sounds.SoundEvent.createVariableRangeEvent(new ResourceLocation("plantz",id)));}
 static final RegistryObject<net.minecraft.sounds.SoundEvent> DISCO_BOOGIE=sound("entity.disco_zombie.boogie"),DISCO_SUMMON=sound("entity.disco_zombie.summon"),DISCO_VOICE=sound("entity.disco_zombie.ambient"),ZAP_SOUND=sound("entity.projectile.electric_zap");
 static final RegistryObject<EntityType<LateZombie.Disco>> DISCO=MOBS.register("disco_zombie",()->EntityType.Builder.<LateZombie.Disco>of(LateZombie.Disco::new,MobCategory.MONSTER).sized(.64f,1.96f).clientTrackingRange(8).build("plantz:disco_zombie"));
 static final RegistryObject<EntityType<LateZombie.Dancer>> BACKUP_DANCER=MOBS.register("backup_dancer",()->EntityType.Builder.<LateZombie.Dancer>of(LateZombie.Dancer::new,MobCategory.MONSTER).sized(.64f,1.96f).clientTrackingRange(8).build("plantz:backup_dancer"));
 static final RegistryObject<EntityType<LateZombie.Slide>> ELECTRIC_SLIDE=MOBS.register("electric_slide",()->EntityType.Builder.<LateZombie.Slide>of(LateZombie.Slide::new,MobCategory.MONSTER).sized(.64f,1.96f).clientTrackingRange(8).build("plantz:electric_slide"));
 static final RegistryObject<EntityType<LateZombie.Giant>> GARGANTUAR=MOBS.register("gargantuar",()->EntityType.Builder.<LateZombie.Giant>of(LateZombie.Giant::new,MobCategory.MONSTER).sized(2.261f,4.256f).clientTrackingRange(10).build("plantz:gargantuar"));
 static final RegistryObject<Item> PARTY_HAT=ITEMS.register("party_hat",()->new ArmorItem(ArmorMaterials.LEATHER,ArmorItem.Type.HELMET,new Item.Properties()));
 static final RegistryObject<Item> ROLLER_SKATES=ITEMS.register("roller_skates",DiscoEquipment.Skates::new);
 enum ElectricType{
  PLANT("plant_electric"), ZOMBIE("zombie_electric");
  final net.minecraft.resources.ResourceKey<net.minecraft.world.damagesource.DamageType> damageKey;
  ElectricType(String id){damageKey=net.minecraft.resources.ResourceKey.create(Registries.DAMAGE_TYPE,new ResourceLocation("plantz",id));}
 }
 static final net.minecraft.resources.ResourceKey<net.minecraft.world.damagesource.DamageType> ZAP_DAMAGE=net.minecraft.resources.ResourceKey.create(Registries.DAMAGE_TYPE,new ResourceLocation("plantz","electric_zap"));
 static final DeferredRegister<net.minecraft.world.effect.MobEffect> EFFECTS=DeferredRegister.create(ForgeRegistries.MOB_EFFECTS,"plantz");
 static final RegistryObject<net.minecraft.world.level.block.Block> PLANT_FLAG_BLOCK=BLOCKS.register("plantz_flag",PlantBanner::new);
 static final RegistryObject<net.minecraft.world.effect.MobEffect> GARDEN_HERO=EFFECTS.register("garden_hero",()->new net.minecraft.world.effect.MobEffect(net.minecraft.world.effect.MobEffectCategory.BENEFICIAL,0x7f913a){});
 static final RegistryObject<net.minecraft.world.effect.MobEffect> ZOMBIE_OMEN=EFFECTS.register("zombie_omen",PlantBanner.Omen::new);
 static final RegistryObject<net.minecraft.world.effect.MobEffect> ELECTRIFIED=EFFECTS.register("electrified",CombatEffects.Electrified::new), HYPNOTIZED=EFFECTS.register("hypnotize",CombatEffects.Hypnotized::new);
 static final RegistryObject<Item> PLANT_FLAG=ITEMS.register("plantz_flag",()->new BlockItem(PLANT_FLAG_BLOCK.get(),new Item.Properties()));
 static final RegistryObject<Item> FOOTBALL_HELMET=ITEMS.register("football_helmet",()->new ArmorItem(ArmorMaterials.CHAIN,ArmorItem.Type.HELMET,new Item.Properties()));
 static final RegistryObject<Item> TACO=ITEMS.register("taco",()->new Item(new Item.Properties().food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(10).saturationMod(1.1f).build())));
 static final RegistryObject<EntityType<AllStar>> ALL_STAR=MOBS.register("all_star",()->EntityType.Builder.<AllStar>of(AllStar::new,MobCategory.MONSTER).sized(.6f,1.95f).clientTrackingRange(8).build("plantz:all_star"));
 static final RegistryObject<EntityType<FootballImp>> IMP=MOBS.register("imp",()->EntityType.Builder.<FootballImp>of(FootballImp::new,MobCategory.MONSTER).sized(.45f,.95f).clientTrackingRange(8).build("plantz:imp"));
 static final net.minecraft.resources.ResourceKey<net.minecraft.world.damagesource.DamageType> PLANT_DAMAGE=net.minecraft.resources.ResourceKey.create(Registries.DAMAGE_TYPE,new ResourceLocation("plantz","plant"));
 static final RegistryObject<net.minecraft.world.level.block.Block> MAILBOX_BLOCK=BLOCKS.register("mailbox",RewardMail.Mailbox::new);
 static final RegistryObject<Item> MAILBOX_ITEM=ITEMS.register("mailbox",()->new BlockItem(MAILBOX_BLOCK.get(),new Item.Properties()));
 static final RegistryObject<Item> REWARD_LETTER=ITEMS.register("reward_letter",RewardMail.Envelope::new);
 static final RegistryObject<Item> LETTER=ITEMS.register("letter",()->new Item(new Item.Properties()));
 static final RegistryObject<Item> NEWSPAPER=ITEMS.register("newspaper",()->new Item(new Item.Properties()));
 static final RegistryObject<Item> WATERING_CAN=ITEMS.register("watering_can",WateringCan::new);
 static final RegistryObject<Item> GLOVE=ITEMS.register("gardening_glove",GardeningGlove::new);
 static final RegistryObject<Item> BRAIN=ITEMS.register("brain",()->new Item(new Item.Properties().food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(5).saturationMod(.1f)
   .effect(()->new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.HUNGER,180,3),1)
   .effect(()->new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.CONFUSION,200,0),1).build())));
 static final RegistryObject<EntityType<NewspaperZombie>> NEWSPAPER_ZOMBIE=MOBS.register("newspaper_zombie",()->EntityType.Builder.<NewspaperZombie>of(NewspaperZombie::new,MobCategory.MONSTER).sized(.6f,1.95f).clientTrackingRange(8).build("plantz:newspaper_zombie"));
 static final RegistryObject<net.minecraft.world.level.block.Block> POT_BLOCK=BLOCKS.register("plant_pot",PlantPot::new);
 static final RegistryObject<Item> POT_ITEM=ITEMS.register("plant_pot",()->new BlockItem(POT_BLOCK.get(),new Item.Properties()));
 static final RegistryObject<Item> SEED=ITEMS.register("seed_packet",Progression.Packet::new);
 static final RegistryObject<Item> GUIDE=ITEMS.register("almanac",Almanac::new);
 static final RegistryObject<Item> CONE_HAT=ITEMS.register("cone",()->new Item(new Item.Properties()));
 static final RegistryObject<Item> SUN_BOTTLE_ITEM=ITEMS.register("sun_bottle",SunBottle::new);
 static final RegistryObject<EntityType<SunBottle.Flight>> SUN_BOTTLE_FLIGHT=MOBS.register("thrown_sun_bottle",()->EntityType.Builder.<SunBottle.Flight>of(SunBottle.Flight::new,MobCategory.MISC).sized(.25f,.25f).clientTrackingRange(6).updateInterval(2).build("plantz:thrown_sun_bottle"));
 static final RegistryObject<EntityType<Browncoat>> BROWNCOAT=MOBS.register("browncoat",()->EntityType.Builder.<Browncoat>of(Browncoat::new,MobCategory.MONSTER).sized(.6f,1.95f).clientTrackingRange(8).build("plantz:browncoat"));
 static final RegistryObject<EntityType<SunOrb>> SUN_ORB=MOBS.register("sun",()->EntityType.Builder.<SunOrb>of(SunOrb::new,MobCategory.MISC).sized(.30f,.30f).clientTrackingRange(8).updateInterval(2).build("plantz:sun"));
 static final RegistryObject<EntityType<Plant>> FLOWER=plant("sunflower",1.1f), SHOOTER=plant("peashooter",1f), WALL=plant("wallnut",1.125f), ICE=plant("ice_peashooter",1f), FIRE=plant("fire_peashooter",1f), MUSHROOM=plant("sunshroom",.85f), POTATO=plant("potatomine",.35f), CHERRY=plant("cherrybomb",.78f), REPEATER=plant("repeater",1f), SQUASH=plant("squash",1.1f), HYPNO=plant("hypnoshroom",1.3f), ELECTRIC_PEA=plant("electric_peashooter",1.0f);
 static RegistryObject<EntityType<Plant>> plant(String name,float height){return MOBS.register(name,()->{ var b=EntityType.Builder.<Plant>of(Plant::new,MobCategory.AMBIENT).sized(name.equals("wallnut")?1:name.equals("squash")?.98f:name.equals("hypnoshroom")?.6f:name.equals("potatomine")?.65f:name.equals("cherrybomb")?.68f:.8f,height).clientTrackingRange(8);if(name.equals("fire_peashooter"))b.fireImmune();return b.build("plantz:"+name);});}
 static final RegistryObject<EntityType<Pea>> PROJECTILE=MOBS.register("pea",()->EntityType.Builder.<Pea>of(Pea::new,MobCategory.MISC).sized(.24f,.24f).clientTrackingRange(8).updateInterval(1).build("plantz:pea"));
 static final RegistryObject<Item> SUN=ITEMS.register("sun",()->new BoneMealItem(new Item.Properties()));
 static final RegistryObject<Item> PEA=ITEMS.register("pea",()->new Item(new Item.Properties()));
 static final RegistryObject<Item> SUN_SEED=ITEMS.register("sunflower_seed_packet",()->new Seed(FLOWER,5)),PEA_SEED=ITEMS.register("peashooter_seed_packet",()->new Seed(SHOOTER,5)),WALL_SEED=ITEMS.register("wallnut_seed_packet",()->new Seed(WALL,5)),ICE_SEED=ITEMS.register("ice_peashooter_seed_packet",()->new Seed(ICE,7)),FIRE_SEED=ITEMS.register("fire_peashooter_seed_packet",()->new Seed(FIRE,7));
 static final RegistryObject<Item> FLAG=ITEMS.register("brainz_flag",()->new Item(new Item.Properties().stacksTo(1)){
  @Override public InteractionResult useOn(UseOnContext ctx){
   if(!(ctx.getLevel() instanceof ServerLevel level))return InteractionResult.SUCCESS;
   if(ctx.getPlayer()==null||level.getDifficulty()==Difficulty.PEACEFUL)return InteractionResult.FAIL;
   return RaidBook.fromFlagItem(level,ctx.getClickedPos().above(),ctx.getPlayer())?InteractionResult.CONSUME:InteractionResult.FAIL;
  }
 });
 public Plantz(){RosterPlants.register();GardenRoster.init();SeedMutations.init();NavalMobs.bootstrap();DiggerZombie.init();Balloons.init();GardenPaint.init();GardenRecord.init();GardenTransport.init();ArmyMobs.initialize();IEventBus bus=FMLJavaModLoadingContext.get().getModEventBus();Graveyards.init(bus);GardenGear.init(bus);GardenTiers.init();PlantLaunch.init(bus);GardenHardware.init(bus);Almanac.init(bus);Postal.init(bus);bus.addListener(ArmyMobs::attributes);bus.addListener((net.minecraftforge.event.entity.SpawnPlacementRegisterEvent e)->e.register(NavalMobs.YETI.get(),
  net.minecraft.world.entity.SpawnPlacements.Type.ON_GROUND,net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
  NavalMobs.Yeti::coldHabitat,net.minecraftforge.event.entity.SpawnPlacementRegisterEvent.Operation.REPLACE));ITEMS.register(bus);MOBS.register(bus);BLOCKS.register(bus);EFFECTS.register(bus);SOUNDS.register(bus);bus.addListener(Progression::registerSpawnRules);bus.addListener(RosterPlants::placements);bus.addListener(GardenRoster::placements);net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(Progression::introduce);net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(VillageTrades::add);net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(Progression::dropBrain);net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(ExtraPlants::addVillageLoot);bus.addListener(this::attributes);bus.addListener(this::tabs);}
 void attributes(EntityAttributeCreationEvent event){RosterPlants.attributes(event);GardenRoster.attributes(event);var attr=Mob.createMobAttributes().add(Attributes.MAX_HEALTH,20).add(Attributes.FOLLOW_RANGE,14).add(Attributes.MOVEMENT_SPEED,0).add(Attributes.KNOCKBACK_RESISTANCE,1).build();event.put(DiggerZombie.TYPE.get(),DiggerZombie.attributes().build());event.put(Balloons.ENTITY.get(),Balloons.attributes().build());event.put(DISCO.get(),LateZombie.Disco.attributes().build());event.put(BACKUP_DANCER.get(),LateZombie.Dancer.attributes().build());event.put(ELECTRIC_SLIDE.get(),LateZombie.Slide.attributes().build());event.put(GARGANTUAR.get(),LateZombie.Giant.attributes().build());event.put(HYPNO.get(),Mob.createMobAttributes().add(Attributes.MAX_HEALTH,4).add(Attributes.MOVEMENT_SPEED,0).build());event.put(ELECTRIC_PEA.get(),attr);event.put(ALL_STAR.get(),AllStar.attributes().build());event.put(IMP.get(),FootballImp.attributes().build());event.put(REPEATER.get(),attr);event.put(SQUASH.get(),Mob.createMobAttributes().add(Attributes.MAX_HEALTH,35).add(Attributes.MOVEMENT_SPEED,0).add(Attributes.KNOCKBACK_RESISTANCE,1).build());event.put(BROWNCOAT.get(),Browncoat.attributes().build());event.put(NEWSPAPER_ZOMBIE.get(),Browncoat.attributes().build());event.put(CHERRY.get(),attr);event.put(FLOWER.get(),attr);event.put(MUSHROOM.get(),attr);event.put(POTATO.get(),Mob.createMobAttributes().add(Attributes.MAX_HEALTH,8).add(Attributes.MOVEMENT_SPEED,0).add(Attributes.KNOCKBACK_RESISTANCE,1).build());event.put(SHOOTER.get(),attr);event.put(ICE.get(),attr);event.put(FIRE.get(),attr);event.put(WALL.get(),Mob.createMobAttributes().add(Attributes.MAX_HEALTH,50).add(Attributes.ARMOR,8).add(Attributes.ARMOR_TOUGHNESS,5).add(Attributes.MOVEMENT_SPEED,0).add(Attributes.KNOCKBACK_RESISTANCE,1).build());}
 void tabs(BuildCreativeModeTabContentsEvent e){if(e.getTabKey()==CreativeModeTabs.BUILDING_BLOCKS){e.accept(GardenHardware.STRONG_ALLOY_ITEM.get());e.accept(GardenHardware.TREAD_ALLOY_ITEM.get());e.accept(GardenHardware.SMOOTH_ALLOY_ITEM.get());}if(e.getTabKey()==CreativeModeTabs.FUNCTIONAL_BLOCKS){for(var species:RosterPlants.Kind.values())e.accept(Progression.seed(species.type(),null));for(var plant:java.util.List.of(FLOWER,SHOOTER,WALL,ICE,FIRE,MUSHROOM,POTATO,CHERRY,REPEATER,SQUASH,HYPNO,ELECTRIC_PEA))e.accept(Progression.seed(plant.get(),null));e.accept(SUN.get());e.accept(SUN_BOTTLE_ITEM.get());e.accept(POT_ITEM.get());e.accept(GardenHardware.ZEN_ITEM.get());e.accept(GardenHardware.BATTERY_ITEM.get());e.accept(GardenHardware.ALLOY.get());e.accept(GardenHardware.ALLOY_BLOCK_ITEM.get());e.accept(GardenHardware.ZOMBURGER.get());e.accept(GardenRoster.GNOME_ITEM.get());e.accept(GardenTransport.ITEM.get());e.accept(GardenGear.DOOR.get());e.accept(GardenGear.HELMET.get());e.accept(GardenGear.DUCK.get());e.accept(GardenGear.COFFIN.get());e.accept(GardenPaint.ITEM.get());e.accept(GardenRecord.DISC.get());Balloons.ITEMS.values().forEach(b->e.accept(b.get()));for(var next:java.util.List.of(GardenRoster.SEA,GardenRoster.KELP,GardenRoster.NUT,GardenRoster.MARIGOLD))e.accept(Progression.seed(next.get(),null));e.accept(GUIDE.get());e.accept(PLANT_FLAG.get());e.accept(FOOTBALL_HELMET.get());e.accept(TACO.get());e.accept(PARTY_HAT.get());e.accept(ROLLER_SKATES.get());e.accept(MAILBOX_ITEM.get());e.accept(Postal.COLLECTION_ITEM.get());for(var box:Postal.COLORS.values())e.accept(box.get().asItem());e.accept(LETTER.get());e.accept(NEWSPAPER.get());e.accept(WATERING_CAN.get());e.accept(GLOVE.get());e.accept(FLAG.get());}}
 static final class Seed extends Item{
  final RegistryObject<EntityType<Plant>> type;final int cost;Seed(RegistryObject<EntityType<Plant>> type,int cost){super(new Properties());this.type=type;this.cost=cost;}
  @Override public InteractionResult useOn(UseOnContext c){return Progression.place(c,type.get());}
 }
 public static class Plant extends PathfinderMob {
  private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> EXTRA_STAGE=net.minecraft.network.syncher.SynchedEntityData.defineId(Plant.class,net.minecraft.network.syncher.EntityDataSerializers.INT);
  private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> TIER=net.minecraft.network.syncher.SynchedEntityData.defineId(Plant.class,net.minecraft.network.syncher.EntityDataSerializers.INT);
  private static final EntityDataAccessor<Long> START=SynchedEntityData.defineId(Plant.class,EntityDataSerializers.LONG);
  private static final EntityDataAccessor<Integer> ACTION=SynchedEntityData.defineId(Plant.class,EntityDataSerializers.INT);
  private static final EntityDataAccessor<Float> AIM=SynchedEntityData.defineId(Plant.class,EntityDataSerializers.FLOAT);
  private static final EntityDataAccessor<Float> ELEVATION=SynchedEntityData.defineId(Plant.class,EntityDataSerializers.FLOAT);
  private static final EntityDataAccessor<Boolean> SLEEP=SynchedEntityData.defineId(Plant.class,EntityDataSerializers.BOOLEAN);
  private static final EntityDataAccessor<Boolean> BURIED=SynchedEntityData.defineId(Plant.class,EntityDataSerializers.BOOLEAN);
  final PlantMotion motion=new PlantMotion();
  int action(){return entityData.get(ACTION);}
  long started(){return entityData.get(START);}
  boolean asleep(){return entityData.get(SLEEP);}
  void sleep(boolean asleep){entityData.set(SLEEP,asleep);}
  void buried(boolean value){entityData.set(BURIED,value);}
  boolean buried(){return entityData.get(BURIED);}
  float facing(){return entityData.get(AIM);}
  float elevation(){return entityData.get(ELEVATION);}
  void aim(float y,float x){entityData.set(AIM,y);entityData.set(ELEVATION,x);}
  void animation(int a,long start){entityData.set(ACTION,a);entityData.set(START,start);}
  int tierRevision=-1;
  int tier(){return entityData.get(TIER);}
  void setTier(int value,boolean heal){entityData.set(TIER,GardenTiers.cap(value));GardenTiers.apply(this,heal);}
  @Override protected void defineSynchedData(){super.defineSynchedData();entityData.define(TIER,0);entityData.define(EXTRA_STAGE,0);entityData.define(CAFFEINATED,false);entityData.define(WEARER_ID,-1);entityData.define(ROLLING,false);
   entityData.define(START,-1L);entityData.define(ACTION,0);entityData.define(AIM,720f);
   entityData.define(ELEVATION,0f);entityData.define(SLEEP,false);entityData.define(BURIED,false);}
  int getExtraStage(){return entityData.get(EXTRA_STAGE);}
  void setExtraStage(int value){entityData.set(EXTRA_STAGE,value);}
  // Only GardenRoster's active kelp attack uses these server-side fields.
  java.util.UUID kelpPullTarget;
  int kelpTargetMissingTicks;
  int actionTicks,water,growTime,seedSun,unrooted,powered,burst;java.util.UUID owner,attachment,wearer;int coffeeTicks,rollTicks;
  final java.util.Set<java.util.UUID> rolledOver=new java.util.HashSet<>();
  private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> WEARER_ID=net.minecraft.network.syncher.SynchedEntityData.defineId(Plant.class,net.minecraft.network.syncher.EntityDataSerializers.INT);
  void syncWearer(int id){entityData.set(WEARER_ID,id);}
  private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> ROLLING=net.minecraft.network.syncher.SynchedEntityData.defineId(Plant.class,net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);
  void syncRoll(boolean roll){entityData.set(ROLLING,roll);}
  boolean bowling(){return entityData.get(ROLLING);}
  int wornBy(){return entityData.get(WEARER_ID);}
  @Override public boolean shouldBeSaved(){return wearer==null&&super.shouldBeSaved();}
  private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> CAFFEINATED=net.minecraft.network.syncher.SynchedEntityData.defineId(Plant.class,net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);
  boolean caffeinated(){return entityData.get(CAFFEINATED);}
  void applyCoffee(int t){coffeeTicks=t;entityData.set(CAFFEINATED,t>0);}
  public Plant(EntityType<? extends Plant> t,Level l){super(t,l);actionTicks= t==FLOWER.get()?900:t==MUSHROOM.get()?1300:t==POTATO.get()?170+random.nextInt(40):t==CHERRY.get()?20:19;
   var kind=RosterPlants.byType.get(t);
   if(kind==RosterPlants.Kind.BEAN||kind==RosterPlants.Kind.GRAVE)actionTicks=0;
   if(t==POTATO.get())buried(true);}
  @Override public boolean isPushable(){return false;}
  @Override public boolean canBreatheUnderwater(){return getType()==GardenRoster.SEA.get()||getType()==GardenRoster.KELP.get()||super.canBreatheUnderwater();}
  @Override public boolean canBeCollidedWith(){return wornBy()<0&&rollTicks<=0&&(getType()==WALL.get()||getType()==GardenRoster.NUT.get())&&isAlive();}
  @Override public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag n){super.addAdditionalSaveData(n);n.putInt("ActionTicks",actionTicks);if(getType()==REPEATER.get())n.putInt("Burst",burst);if(getType()==SQUASH.get())n.putInt("SquashTime",getExtraStage());if(getType()==MUSHROOM.get())n.putInt("MushroomAge",getExtraStage());if(getType()==CHERRY.get())n.putInt("CherryFuse",getExtraStage());if(owner!=null)n.putUUID("Planter",owner);if(attachment!=null)n.putUUID("PlantzAttachment",attachment);if(wearer!=null)n.putUUID("PlantzWearer",wearer);if(rollTicks>0){n.putInt("PlantzRollTicks",rollTicks);var hit=new net.minecraft.nbt.ListTag();for(var id:rolledOver)hit.add(net.minecraft.nbt.NbtUtils.createUUID(id));n.put("PlantzRolledOver",hit);}if(coffeeTicks>0)n.putInt("PlantzCoffeeTicks",coffeeTicks);if(RosterPlants.byType.containsKey(getType()))n.putInt("RosterStage",getExtraStage());if(getType()==GardenRoster.KELP.get())GardenRoster.saveKelpPull(this,n);n.putInt("Water",water);n.putInt("GrowTime",growTime);n.putInt("SeedSun",seedSun);if(tier()>0)n.putInt(GardenTiers.KEY,tier());if(getType()==GardenRoster.MARIGOLD.get())n.putString("PlantColor",GardenRoster.color(this));}
  @Override public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag n){super.readAdditionalSaveData(n);if(n.contains("ActionTicks"))actionTicks=n.getInt("ActionTicks");if(n.contains("Burst"))burst=n.getInt("Burst");if(n.contains("SquashTime"))setExtraStage(n.getInt("SquashTime"));if(getType()==POTATO.get())buried(actionTicks>0);if(n.contains("MushroomAge"))setExtraStage(n.getInt("MushroomAge"));if(n.contains("CherryFuse"))setExtraStage(n.getInt("CherryFuse"));if(n.hasUUID("Planter")){owner=n.getUUID("Planter");setPersistenceRequired();}if(n.hasUUID("PlantzAttachment"))attachment=n.getUUID("PlantzAttachment");if(n.hasUUID("PlantzWearer"))wearer=n.getUUID("PlantzWearer");rollTicks=n.getInt("PlantzRollTicks");syncRoll(rollTicks>0);for(var id:n.getList("PlantzRolledOver",net.minecraft.nbt.Tag.TAG_INT_ARRAY))rolledOver.add(net.minecraft.nbt.NbtUtils.loadUUID(id));applyCoffee(n.getInt("PlantzCoffeeTicks"));if(n.contains("RosterStage"))setExtraStage(n.getInt("RosterStage"));if(getType()==GardenRoster.KELP.get())GardenRoster.loadKelpPull(this,n);if(getType()==GardenRoster.MARIGOLD.get())setExtraStage(GardenRoster.color(n.getString("PlantColor")));water=n.getInt("Water");growTime=n.getInt("GrowTime");seedSun=n.getInt("SeedSun");if(n.contains(GardenTiers.KEY)){setTier(n.getInt(GardenTiers.KEY),false);if(n.contains("Health",99))setHealth(Math.min(getMaxHealth(),n.getFloat("Health")));}}
  @Override public boolean removeWhenFarAway(double dist){return owner==null;}
  @Override public InteractionResult mobInteract(Player p,InteractionHand h){if(wornBy()>=0)return InteractionResult.PASS;var wearing=HeadGarden.attach(this,p,h);if(wearing!=InteractionResult.PASS)return wearing;var result=Progression.interact(this,p,h);return result==InteractionResult.PASS?super.mobInteract(p,h):result;}
  @Override public boolean hurt(net.minecraft.world.damagesource.DamageSource source,float damage){
   if(!level().isClientSide&&RosterPlants.armored(this,source,damage))return true;
   if(!level().isClientSide&&level().getBlockState(Progression.plantGround(this)).is(Progression.POT))damage*=.5f;
   boolean hit=super.hurt(source,damage);
   if(hit&&getType()==HYPNO.get()&&level() instanceof ServerLevel sl&&ExtraPlants.awake(this)&&source.getEntity() instanceof LivingEntity attacker){
    motion.begin(this,PlantMotion.NORMAL);
    if(CombatEffects.turn(attacker,800))sl.sendParticles(net.minecraft.core.particles.ParticleTypes.SPORE_BLOSSOM_AIR,getX(),getY()+.45,getZ(),36,.6,.35,.6,.02);
   }
   return hit;
  }
  @Override public void die(net.minecraft.world.damagesource.DamageSource s){if(GardenRoster.onDeath(this,s))return;if(getType()==HYPNO.get())CombatEffects.hypnosisCloud(this);super.die(s);}
  @Override public void thunderHit(ServerLevel l,LightningBolt bolt){
   if(getType()!=SHOOTER.get()){super.thunderHit(l,bolt);return;}
   var replacement=ELECTRIC_PEA.get().create(l);if(replacement==null)return;
   replacement.moveTo(getX(),getY(),getZ(),getYRot(),getXRot());replacement.owner=owner;replacement.setTier(tier(),false);replacement.water=water;replacement.growTime=growTime;replacement.seedSun=seedSun;if(owner!=null)replacement.setPersistenceRequired();
   replacement.setHealth(getHealth());if(hasCustomName())replacement.setCustomName(getCustomName());
   if(l.addFreshEntity(replacement))discard();
  }
  @Override public void aiStep(){var rolling=PlantLaunch.before(this);super.aiStep();if(!(level() instanceof ServerLevel s)||!isAlive())return;
   motion.update(this);GardenTiers.refresh(this);if(PlantLaunch.after(this,s,rolling))return;if(wearer==null)GardenRoster.floatPlant(this);if(coffeeTicks>0&&--coffeeTicks==0)applyCoffee(0);if(powered>0)powered--;if(!RosterPlants.utility(getType())&&getType()!=SQUASH.get()&&owner!=null&&wearer==null&&!isPassenger()&&onGround()&&!(GardenRoster.water(getType())?GardenRoster.aquaticRoot(this):RosterPlants.canRoot(getType(),s.getBlockState(Progression.plantGround(this))))){
    if(++unrooted>=100&&unrooted%20==0)hurt(damageSources().generic(),2);
   }else{unrooted=0;}
   if(wearer==null&&Progression.progress(this,s)||ExtraPlants.runSpecial(this,s)||RosterPlants.tick(this,s)||GardenRoster.tick(this,s))return;
   if(getType()==SQUASH.get()){HalftimePlants.squashTick(this,s);return;}
   if(getType()==CHERRY.get()){Cherry.tick(this,s);return;}
   if(getType()==WALL.get()||getType()==HYPNO.get())return;
   if(getType()==FLOWER.get()){if(s.isDay()&&actionTicks==11)motion.begin(this,PlantMotion.NORMAL);if(s.isDay()&&--actionTicks<=0){SunOrb.award(s,position().add(0,.57,0),1);actionTicks=(int)((890+random.nextInt(31))*(powered>0?.8:1));}return;}
   int delay=getType()==REPEATER.get()?2:3;
   if(!motion.search(this,delay))return;
   var target=s.getEntitiesOfClass(Monster.class,getBoundingBox().inflate(14),m->m.isAlive()&&!CombatEffects.hypnotized(m)&&!(m instanceof Creeper)&&(m instanceof Zombie||owner!=null)&&hasLineOfSight(m)).stream().min(java.util.Comparator.comparingDouble(m->motion.locked(m)?-1:distanceToSqr(m))).orElse(null);
   if(!motion.ready(this,target,delay))return;
   var pea=new Pea(PROJECTILE.get(),s);pea.setOwner(this);pea.flavor(getType()==FIRE.get()?2:getType()==ICE.get()?1:getType()==ELECTRIC_PEA.get()?3:0);pea.setPos(PlantMotion.origin(this,target,.44,.80));
   pea.shoot(target.getX()-pea.getX(),target.getY(.5)-pea.getY(),target.getZ()-pea.getZ(),1.2f,0);s.addFreshEntity(pea);if(getType()==REPEATER.get()){actionTicks=burst++==0?(powered>0?4:5):(powered>0?11:14);if(burst>=2)burst=0;}else if(getType()==ELECTRIC_PEA.get())actionTicks=powered>0?17:22;else actionTicks=powered>0?15:19;
  }
 }
 public static class Pea extends ThrowableItemProjectile {
  private static final EntityDataAccessor<Integer> ELEMENT=SynchedEntityData.defineId(Pea.class,EntityDataSerializers.INT);
  int element;
  int flavor(){return entityData.get(ELEMENT);}
  void flavor(int n){element=n;entityData.set(ELEMENT,n);}
  @Override protected void defineSynchedData(){super.defineSynchedData();entityData.define(ELEMENT,0);}
  @Override public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag n){super.addAdditionalSaveData(n);n.putInt("Element",element);}
  @Override public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag n){super.readAdditionalSaveData(n);flavor(n.getInt("Element"));}
  public Pea(EntityType<? extends Pea> t,Level l){super(t,l);setNoGravity(true);}
  @Override protected Item getDefaultItem(){return PEA.get();}
  @Override protected boolean canHitEntity(Entity e){return !(e instanceof Plant)&&super.canHitEntity(e);}
  @Override protected void onHitEntity(EntityHitResult hit){
   super.onHitEntity(hit);
   if(!(level() instanceof ServerLevel l)||!(hit.getEntity() instanceof LivingEntity target)||CombatEffects.hypnotized(target))return;
   if(element==3){target.addEffect(new net.minecraft.world.effect.MobEffectInstance(ELECTRIFIED.get(),50,0),getOwner());CombatEffects.arc(l,position(),target.getEyePosition());}
   var key=element==3?ElectricType.PLANT.damageKey:PLANT_DAMAGE;
   boolean dealt=target.hurt(CombatEffects.source(l,key,this,getOwner()),element>=2||getOwner() instanceof Plant plant&&plant.getType()==REPEATER.get()?1.25f:1f);
   if(dealt&&element==2)target.setRemainingFireTicks(Math.max(target.getRemainingFireTicks(),70));
   if(dealt&&element==1)target.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,100,0));
  }
  @Override protected void onHit(HitResult r){super.onHit(r);if(!level().isClientSide)discard();}
  @Override public void tick(){super.tick();if(tickCount>80&&!level().isClientSide)discard();}
 }
}