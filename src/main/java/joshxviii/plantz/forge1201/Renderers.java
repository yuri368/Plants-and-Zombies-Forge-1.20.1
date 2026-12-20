// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.util.Mth;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="plantz",bus=Mod.EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class Renderers {
 static ModelLayerLocation loc(String n){return new ModelLayerLocation(new ResourceLocation("plantz",n),"main");}
 @SubscribeEvent public static void layers(EntityRenderersEvent.RegisterLayerDefinitions e){e.registerLayerDefinition(loc("sunshroom_baby"),YoungSunGeometry::createBodyLayer);ShotRenderer.layers(e);RosterRender.layers(e);GardenRosterRender.layers(e);BalloonsRender.layers(e);e.registerLayerDefinition(loc("peashooter"),PeaShooterGeometry::createBodyLayer);e.registerLayerDefinition(loc("wallnut"),WallNutGeometry::createBodyLayer);e.registerLayerDefinition(loc("ice_peashooter"),IcePeaShooterGeometry::createBodyLayer);e.registerLayerDefinition(loc("fire_peashooter"),FirePeaShooterGeometry::createBodyLayer);e.registerLayerDefinition(loc("sunshroom"),SunShroomGeometry::createBodyLayer);e.registerLayerDefinition(loc("potatomine"),PotatoMineGeometry::createBodyLayer);e.registerLayerDefinition(loc("cherrybomb"),CherryBombGeometry::createBodyLayer);e.registerLayerDefinition(loc("disco_zombie"),DiscoZombieGeometry::createBodyLayer);e.registerLayerDefinition(loc("electric_slide"),ElectricSlideGeometry::createBodyLayer);e.registerLayerDefinition(loc("gargantuar"),GargantuarGeometry::createBodyLayer);e.registerLayerDefinition(loc("hypnoshroom"),HypnoShroomGeometry::createBodyLayer);e.registerLayerDefinition(loc("electric_peashooter"),ElectricPeaShooterGeometry::createBodyLayer);e.registerLayerDefinition(loc("all_star"),AllStarGeometry::createBodyLayer);e.registerLayerDefinition(loc("imp"),ImpGeometry::createBodyLayer);e.registerLayerDefinition(loc("repeater"),RepeaterGeometry::createBodyLayer);e.registerLayerDefinition(loc("squash"),SquashGeometry::createBodyLayer);e.registerLayerDefinition(loc("sunflower"),SunflowerGeometry::createBodyLayer);}
 @SubscribeEvent public static void entities(EntityRenderersEvent.RegisterRenderers e){RosterRender.entities(e);GardenRosterRender.entities(e);e.registerEntityRenderer(GardenTransport.TYPE.get(),c->new MinecartRenderer<>(c,net.minecraft.client.model.geom.ModelLayers.MINECART));BalloonsRender.entities(e);e.registerEntityRenderer(Plantz.WALL.get(),c->new Renderer(c,"wallnut"));e.registerEntityRenderer(Plantz.ICE.get(),c->new Renderer(c,"ice_peashooter"));e.registerEntityRenderer(Plantz.FIRE.get(),c->new Renderer(c,"fire_peashooter"));e.registerEntityRenderer(Plantz.MUSHROOM.get(),c->new Renderer(c,"sunshroom"));e.registerEntityRenderer(Plantz.POTATO.get(),c->new Renderer(c,"potatomine"));e.registerEntityRenderer(Plantz.CHERRY.get(),c->new Renderer(c,"cherrybomb"));e.registerEntityRenderer(Plantz.DISCO.get(),c->new LateRender.Renderer<>(c,"disco_zombie",.45f));e.registerEntityRenderer(Plantz.ELECTRIC_SLIDE.get(),c->new LateRender.Renderer<>(c,"electric_slide",.45f));e.registerEntityRenderer(Plantz.GARGANTUAR.get(),c->new LateRender.Renderer<>(c,"gargantuar",.9f));e.registerEntityRenderer(Plantz.BACKUP_DANCER.get(),c->new ZombieRenderer(c){@Override public ResourceLocation getTextureLocation(net.minecraft.world.entity.monster.Zombie z){return DANCER_TEXTURE;}});e.registerEntityRenderer(Plantz.HYPNO.get(),c->new Renderer(c,"hypnoshroom"));e.registerEntityRenderer(Plantz.ELECTRIC_PEA.get(),c->new Renderer(c,"electric_peashooter"));e.registerEntityRenderer(Plantz.ALL_STAR.get(),c->new FootballRender.SportRenderer<>(c,"all_star",.5f));e.registerEntityRenderer(Plantz.IMP.get(),c->new FootballRender.SportRenderer<>(c,"imp",.24f));e.registerEntityRenderer(Plantz.REPEATER.get(),c->new Renderer(c,"repeater"));e.registerEntityRenderer(Plantz.SQUASH.get(),c->new Renderer(c,"squash"));e.registerEntityRenderer(Plantz.FLOWER.get(),c->new Renderer(c,"sunflower"));e.registerEntityRenderer(Plantz.SHOOTER.get(),c->new Renderer(c,"peashooter"));e.registerEntityRenderer(Plantz.PROJECTILE.get(),ShotRenderer::new);e.registerEntityRenderer(GardenPaint.BALL.get(),ThrownItemRenderer::new);e.registerEntityRenderer(Plantz.SUN_BOTTLE_FLIGHT.get(),ThrownItemRenderer::new);e.registerEntityRenderer(Plantz.NEWSPAPER_ZOMBIE.get(),c->new ZombieRenderer(c){@Override public ResourceLocation getTextureLocation(net.minecraft.world.entity.monster.Zombie z){return z.getOffhandItem().is(Plantz.NEWSPAPER.get())?NEWSPAPER_CALM:NEWSPAPER_ANGRY;}});e.registerEntityRenderer(Plantz.BROWNCOAT.get(),c->new ZombieRenderer(c){@Override public ResourceLocation getTextureLocation(net.minecraft.world.entity.monster.Zombie z){if(z instanceof Browncoat b)return switch(b.coat()){
  case 1->NavalRender.skin("browncoat","browncoat_buccaneer");case 2->NavalRender.skin("browncoat","browncoat_snowcoat");case 3->NavalRender.skin("browncoat","browncoat_vampire");default->BROWNCOAT_TEXTURE;};
  return BROWNCOAT_TEXTURE;}});e.registerEntityRenderer(Plantz.SUN_ORB.get(),c->new ThrownItemRenderer<>(c,1.25f,true));}
 @SubscribeEvent public static void colorItem(net.minecraftforge.client.event.RegisterColorHandlersEvent.Item e){e.register((stack,tint)->{var loaded=GardenPaint.loaded(stack);return tint==0&&loaded!=null?loaded.getFireworkColor():-1;},GardenPaint.ITEM.get());}
 @SubscribeEvent public static void itemProperties(net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent e){
  e.enqueueWork(()->{net.minecraft.client.gui.screens.MenuScreens.register(Almanac.MENU.get(),AlmanacScreen::new);
   net.minecraft.client.gui.screens.MenuScreens.register(PostalMenus.LETTERBOX.get(),PostalScreen::new);
   net.minecraft.client.gui.screens.MenuScreens.register(PostalMenus.COLLECTOR.get(),PostalScreen::new);});

  e.enqueueWork(()->net.minecraft.client.renderer.item.ItemProperties.register(GardenPaint.ITEM.get(),new ResourceLocation("plantz","loaded"),(s,l,p,id)->GardenPaint.loaded(s)==null?0:1));
  e.enqueueWork(()->net.minecraft.client.renderer.item.ItemProperties.register(Plantz.WATERING_CAN.get(),new ResourceLocation("plantz","water"),(stack,l,p,seed)->WateringCan.water(stack)>0?1:0));
  e.enqueueWork(()->net.minecraft.client.renderer.item.ItemProperties.register(Plantz.SEED.get(),new ResourceLocation("plantz","species"),(stack,l,p,seed)->{
   var v=Progression.variant(stack);if(v==null)return 0;if(v==Plantz.FLOWER.get())return 1;if(v==Plantz.SHOOTER.get())return 2;
   if(v==Plantz.WALL.get())return 3;if(v==Plantz.ICE.get())return 4;if(v==Plantz.FIRE.get())return 5;if(v==Plantz.MUSHROOM.get())return 6;if(v==Plantz.POTATO.get())return 7;if(v==Plantz.CHERRY.get())return 8;if(v==Plantz.REPEATER.get())return 9;if(v==Plantz.SQUASH.get())return 10;if(v==Plantz.HYPNO.get())return 11;if(v==GardenRoster.SEA.get())return 40;if(v==GardenRoster.KELP.get())return 41;if(v==GardenRoster.MARIGOLD.get())return 42;if(v==GardenRoster.NUT.get())return 43;var kind=RosterPlants.byType.get(v);return kind==null?12:13+kind.ordinal();
  }));
 }
 static void openAlmanac(){
  var pages=new java.util.ArrayList<net.minecraft.network.chat.Component>();for(int i=0;i<Almanac.PAGES;i++)pages.add(net.minecraft.network.chat.Component.translatable("guide.plantz.page."+i));
  net.minecraft.client.Minecraft.getInstance().setScreen(new net.minecraft.client.gui.screens.inventory.BookViewScreen(new net.minecraft.client.gui.screens.inventory.BookViewScreen.BookAccess(){
   public int getPageCount(){return pages.size();}
   public net.minecraft.network.chat.FormattedText getPageRaw(int page){return pages.get(page);}
  }));
 }
 private record Tracks(String joint, AnimationDefinition idle, AnimationDefinition action, AnimationDefinition sleep, AnimationDefinition init){}
 private static Tracks clips(String name){
  return switch(name){
   case "peashooter" -> new Tracks("stem", PeaShooterAnimation.idle, PeaShooterAnimation.action, PeaShooterAnimation.sleep, PeaShooterAnimation.init);
   case "sunflower" -> new Tracks("stem", SunflowerAnimation.idle, SunflowerAnimation.action, SunflowerAnimation.sleep, SunflowerAnimation.init);
   case "cherrybomb" -> new Tracks("body", CherryBombAnimation.idle, null, CherryBombAnimation.sleep, CherryBombAnimation.init);
   case "wallnut" -> new Tracks("body", WallNutAnimation.idle, WallNutAnimation.action, WallNutAnimation.sleep, WallNutAnimation.init);
   case "potatomine" -> new Tracks("body", PotatoMineAnimation.idle, PotatoMineAnimation.action, PotatoMineAnimation.sleep, PotatoMineAnimation.init);
   case "ice_peashooter" -> new Tracks("stem", IcePeaAnimation.idle, IcePeaAnimation.action, IcePeaAnimation.sleep, IcePeaAnimation.init);
   case "chomper" -> new Tracks("stem", ChomperAnimation.idle, ChomperAnimation.action, ChomperAnimation.sleep, ChomperAnimation.init);
   case "repeater" -> new Tracks("stem", RepeaterAnimation.idle, RepeaterAnimation.action, RepeaterAnimation.sleep, RepeaterAnimation.init);
   case "puffshroom" -> new Tracks("body", PuffShroomAnimation.idle, PuffShroomAnimation.action, PuffShroomAnimation.sleep, PuffShroomAnimation.init);
   case "sunshroom" -> new Tracks("body", SunShroomAnimation.idle, SunShroomAnimation.action, SunShroomAnimation.sleep, SunShroomAnimation.init);
   case "fumeshroom" -> new Tracks("body", FumeShroomAnimation.idle, FumeShroomAnimation.action, FumeShroomAnimation.sleep, FumeShroomAnimation.init);
   case "grave_buster" -> new Tracks("body", GraveBusterAnimation.idle, GraveBusterAnimation.action, GraveBusterAnimation.sleep, GraveBusterAnimation.init);
   case "hypnoshroom" -> new Tracks("body", HypnoShroomAnimation.idle, HypnoShroomAnimation.action, HypnoShroomAnimation.sleep, HypnoShroomAnimation.init);
   case "scaredyshroom" -> new Tracks("body", ScaredyShroomAnimation.idle, ScaredyShroomAnimation.action, ScaredyShroomAnimation.sleep, ScaredyShroomAnimation.init);
   case "iceshroom" -> new Tracks("body", IceShroomAnimation.idle, IceShroomAnimation.action, IceShroomAnimation.sleep, IceShroomAnimation.init);
   case "doomshroom" -> new Tracks("body", DoomShroomAnimation.idle, DoomShroomAnimation.action, DoomShroomAnimation.sleep, DoomShroomAnimation.init);
   case "squash" -> new Tracks("body", SquashAnimation.idle, SquashAnimation.action, SquashAnimation.sleep, SquashAnimation.init);
   case "tanglekelp" -> new Tracks("body", TangleKelpAnimation.idle, null, null, TangleKelpAnimation.init);
   case "seashroom" -> new Tracks("body", SeaShroomAnimation.idle, SeaShroomAnimation.action, SeaShroomAnimation.sleep, SeaShroomAnimation.init);
   case "cactus" -> new Tracks("head", CactusAnimation.idle, CactusAnimation.action, CactusAnimation.sleep, CactusAnimation.init);
   case "pumpkin" -> new Tracks("body", PumpkinAnimation.idle, null, PumpkinAnimation.sleep, PumpkinAnimation.init);
   case "cabbagepult" -> new Tracks("head", CabbagePultAnimation.idle, CabbagePultAnimation.action, CabbagePultAnimation.sleep, CabbagePultAnimation.init);
   case "kernelpult" -> new Tracks("head", KernelPultAnimation.idle, KernelPultAnimation.action, KernelPultAnimation.sleep, KernelPultAnimation.init);
   case "coffeebean" -> new Tracks("body", CoffeeBeanAnimation.idle, CoffeeBeanAnimation.action, CoffeeBeanAnimation.sleep, CoffeeBeanAnimation.init);
   case "melonpult" -> new Tracks("body", MelonPultAnimation.idle, MelonPultAnimation.action, MelonPultAnimation.sleep, MelonPultAnimation.init);
   case "winter_melon" -> new Tracks("body", MelonPultAnimation.idle, MelonPultAnimation.action, MelonPultAnimation.sleep, MelonPultAnimation.init);
   case "bonkchoy" -> new Tracks("body", BonkChoyAnimation.idle, BonkChoyAnimation.action, BonkChoyAnimation.sleep, BonkChoyAnimation.init);
   case "explode_o_nut" -> new Tracks("body", WallNutAnimation.idle, WallNutAnimation.action, WallNutAnimation.sleep, WallNutAnimation.init);
   case "fire_peashooter" -> new Tracks("stem", FirePeaAnimation.idle, FirePeaAnimation.action, FirePeaAnimation.sleep, FirePeaAnimation.init);
   case "electric_peashooter" -> new Tracks("stem", ElectricPeaAnimation.idle, ElectricPeaAnimation.action, ElectricPeaAnimation.sleep, ElectricPeaAnimation.init);
   case "lightning_reed" -> new Tracks("stem", LightningReedAnimation.idle, LightningReedAnimation.action, LightningReedAnimation.sleep, LightningReedAnimation.init);
   case "marigold" -> new Tracks("stem", MarigoldAnimation.idle, null, MarigoldAnimation.sleep, MarigoldAnimation.init);
   case "sunshroom_baby" -> new Tracks("body", SunShroomBabyAnimation.idle, SunShroomBabyAnimation.action, SunShroomBabyAnimation.sleep, SunShroomBabyAnimation.init);
   default -> throw new IllegalArgumentException(name);
  };
 }

 static class Model extends HierarchicalModel<Plantz.Plant>{
  final ModelPart adult,young;
  private ModelPart root;
  final String name;
  final Tracks normal,baby;
  final org.joml.Vector3f scratch=new org.joml.Vector3f();
  Model(EntityRendererProvider.Context c,String name){
   this.name=name;
   root=adult=c.bakeLayer(loc(name));
   normal=clips(name);
   young=name.equals("sunshroom")?c.bakeLayer(loc("sunshroom_baby")):null;
   baby=young==null?null:clips("sunshroom_baby");
  }
  public ModelPart root(){return root;}
  private void play(AnimationDefinition def,float tick,float weight){
   if(def!=null&&weight>0)KeyframeAnimations.animate(this,def,(long)(Math.max(0,tick)*50),weight,scratch);
  }
  private void roll(Plantz.Plant p,float age){
   var node=root.getChild("roll");
   node.xRot=age*.47f;
   node.yRot=0;node.zRot=0;
  }
  private void aim(Plantz.Plant p,Tracks clips,float partial){
   if(p.facing()==720f)return;
   // The vanilla renderer has already applied body yaw. Apply only its residual
   // to the moving branch so that the rooted leaves keep their planted heading.
   float diff=Mth.wrapDegrees(p.facing()-Mth.rotLerp(partial,p.yBodyRotO,p.yBodyRot));
   getAnyDescendantWithName(clips.joint()).ifPresent(m->m.yRot+=diff*Mth.DEG_TO_RAD);
   if(!name.endsWith("pult")&&!name.equals("winter_melon")&&!name.equals("tanglekelp"))
    getAnyDescendantWithName("head").ifPresent(m->m.xRot+=p.elevation()*Mth.DEG_TO_RAD);
  }
  public void setupAnim(Plantz.Plant p,float stride,float amount,float age,float yaw,float pitch){
   boolean small=young!=null&&p.getExtraStage()<3400;
   root=small?young:adult;
   var def=small?baby:normal;
   root.getAllParts().forEach(ModelPart::resetPose);
   float partial=age-p.tickCount;
   float time=p.started()<0?100000f:(p.level().getGameTime()-p.started())+partial;
   int action=p.action();
   if(p.bowling()&&root.hasChild("roll")){roll(p,age);return;}
   if(p.asleep()&&def.sleep()!=null){play(def.sleep(),age,1);return;}
   var idle=def.idle();
   if(name.equals("tanglekelp")&&!p.isInWater())idle=TangleKelpAnimation.idle_land;
   if(name.equals("seashroom")&&!p.isInWater())idle=SeaShroomAnimation.idle_land;
   if(p.buried()){play(PotatoMineAnimation.hide,age,1);return;}
   boolean chewing=action==PlantMotion.CHEW&&time>=19&&time<708;
   if(chewing)idle=ChomperAnimation.chew;
   if(action==PlantMotion.HIDE||action==PlantMotion.RISE&&name.equals("scaredyshroom")){
    float hide=action==PlantMotion.HIDE?time:10.4f-time;
    if(hide>0){
     play(ScaredyShroomAnimation.hide,Math.min(10.4f,hide),1);
     root.getChild("body").yRot+=.045f*Mth.cos(age*3.25f);
     aim(p,def,partial);return;
    }
   }
   var act=action==PlantMotion.UPPERCUT?BonkChoyAnimation.uppercut:def.action();
   if(action==PlantMotion.RISE)act=name.equals("potatomine")?PotatoMineAnimation.warmup:null;
   if(chewing||action==0)act=null;
   float duration=act==null?0:act.lengthInSeconds()*20;
   boolean active=act!=null&&time>=0&&time<duration;
   // Keep looping motion out of the release pose. Blend the idle back on recovery.
   float weight=active?Mth.clamp(Math.min(time,duration-time)/2,0f,1f):0;
   play(idle,age,1-weight);
   if(active){
    boolean lob=name.endsWith("pult")||name.equals("winter_melon");
    if(lob){
     // Freeze the release pose briefly. Cross-fade past the original downstroke
     // to keep the basket above the soil. The payload returns during recovery.
     float launch=name.equals("cabbagepult")?10.5f:11.5f;
     float approach=Mth.clamp((time-8)/3.5f,0,1);
     float recovery=Mth.clamp((time-12.5f)/2f,0,1);
     play(act,time<8?time:Mth.lerp(approach,8,launch),weight*(1-recovery));
     play(act,Math.max(14.5f,time),weight*recovery);
     var load=getAnyDescendantWithName("projectile").orElseThrow();
     float visible=time<12?1:Mth.clamp((time-18)/2,0,1);
     load.xScale=load.yScale=load.zScale=visible;
    }else{
     float at=time;
     if(name.endsWith("peashooter")||name.equals("repeater")){
      float release=name.equals("repeater")?2:3;
      at=time<release?time*4.5f/release:
       Mth.lerp((time-release)/(duration-release),4.5f,duration);
     }
     play(act,at,weight);
    }
   }
   if(name.equals("cherrybomb")&&p.getExtraStage()>0){
    float fuse=p.getExtraStage()/30f;
    float swell=1+fuse*fuse*.28f+.035f*fuse*Mth.sin(age*1.9f);
    var body=root.getChild("body");
    body.xScale*=swell;body.yScale*=swell;body.zScale*=swell;
   }
   if(name.equals("tanglekelp")&&p.getExtraStage()>0){
    float tension=.32f+.12f*Mth.sin(age*.32f);
    for(String part:new String[]{"right_kelp","left_kelp"})
     getAnyDescendantWithName(part).ifPresent(m->m.xRot+=tension);
   }
   aim(p,def,partial);
  }
 }
 static final ResourceLocation DANCER_TEXTURE=new ResourceLocation("plantz","textures/entity/zombie/backup_dancer/backup_dancer.png"), HYPNO_SLEEP=new ResourceLocation("plantz","textures/entity/plant/hypnoshroom/hypnoshroom_sleep.png");
 static final ResourceLocation NEWSPAPER_CALM=new ResourceLocation("plantz","textures/entity/zombie/newspaper_zombie/newspaper_zombie.png"),NEWSPAPER_ANGRY=new ResourceLocation("plantz","textures/entity/zombie/newspaper_zombie/newspaper_zombie_angry.png");
 static final ResourceLocation BROWNCOAT_TEXTURE=new ResourceLocation("plantz","textures/entity/zombie/browncoat/browncoat.png");
 static final ResourceLocation TEXTURE_SLEEP=new ResourceLocation("plantz","textures/entity/plant/sunflower/sunflower_sleep.png"), TEXTURE_LOW=new ResourceLocation("plantz","textures/entity/plant/wallnut/wallnut_damage_low.png"), TEXTURE_MEDIUM=new ResourceLocation("plantz","textures/entity/plant/wallnut/wallnut_damage_medium.png");
 static class Renderer extends MobRenderer<Plantz.Plant,Model>{ResourceLocation texture;Renderer(EntityRendererProvider.Context c,String name){super(c,new Model(c,name),.33f);texture=new ResourceLocation("plantz","textures/entity/plant/"+name+"/"+name+".png");}public ResourceLocation getTextureLocation(Plantz.Plant p){if(p.getType()==Plantz.HYPNO.get()&&!ExtraPlants.awake(p))return HYPNO_SLEEP;if(p.getType()==Plantz.MUSHROOM.get()){
   String stage=p.getExtraStage()<3400?"_baby":"";
   return new ResourceLocation("plantz","textures/entity/plant/sunshroom/sunshroom"+stage+(p.asleep()?"_sleep":"")+".png");
  }
  if(p.getType()==RosterPlants.Kind.KERNEL.type()&&p.action()==PlantMotion.BUTTER)
   return new ResourceLocation("plantz","textures/entity/plant/kernelpult/kernelpult_butter.png");
  if(p.getType()==Plantz.FLOWER.get()&&p.asleep())return TEXTURE_SLEEP;if(p.getType()==Plantz.WALL.get()){float h=p.getHealth()/p.getMaxHealth();if(h<.34f)return TEXTURE_LOW;if(h<.67f)return TEXTURE_MEDIUM;}return texture;}}
}