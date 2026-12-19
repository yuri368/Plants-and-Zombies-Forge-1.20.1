// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;
import net.minecraft.client.model.HierarchicalModel;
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
 @SubscribeEvent public static void layers(EntityRenderersEvent.RegisterLayerDefinitions e){RosterRender.layers(e);GardenRosterRender.layers(e);BalloonsRender.layers(e);e.registerLayerDefinition(loc("peashooter"),PeaShooterGeometry::createBodyLayer);e.registerLayerDefinition(loc("wallnut"),WallNutGeometry::createBodyLayer);e.registerLayerDefinition(loc("ice_peashooter"),IcePeaShooterGeometry::createBodyLayer);e.registerLayerDefinition(loc("fire_peashooter"),FirePeaShooterGeometry::createBodyLayer);e.registerLayerDefinition(loc("sunshroom"),SunShroomGeometry::createBodyLayer);e.registerLayerDefinition(loc("potatomine"),PotatoMineGeometry::createBodyLayer);e.registerLayerDefinition(loc("cherrybomb"),CherryBombGeometry::createBodyLayer);e.registerLayerDefinition(loc("disco_zombie"),DiscoZombieGeometry::createBodyLayer);e.registerLayerDefinition(loc("electric_slide"),ElectricSlideGeometry::createBodyLayer);e.registerLayerDefinition(loc("gargantuar"),GargantuarGeometry::createBodyLayer);e.registerLayerDefinition(loc("hypnoshroom"),HypnoShroomGeometry::createBodyLayer);e.registerLayerDefinition(loc("electric_peashooter"),ElectricPeaShooterGeometry::createBodyLayer);e.registerLayerDefinition(loc("all_star"),AllStarGeometry::createBodyLayer);e.registerLayerDefinition(loc("imp"),ImpGeometry::createBodyLayer);e.registerLayerDefinition(loc("repeater"),RepeaterGeometry::createBodyLayer);e.registerLayerDefinition(loc("squash"),SquashGeometry::createBodyLayer);e.registerLayerDefinition(loc("sunflower"),SunflowerGeometry::createBodyLayer);}
 @SubscribeEvent public static void entities(EntityRenderersEvent.RegisterRenderers e){RosterRender.entities(e);GardenRosterRender.entities(e);e.registerEntityRenderer(GardenTransport.TYPE.get(),c->new MinecartRenderer<>(c,net.minecraft.client.model.geom.ModelLayers.MINECART));BalloonsRender.entities(e);e.registerEntityRenderer(Plantz.WALL.get(),c->new Renderer(c,"wallnut"));e.registerEntityRenderer(Plantz.ICE.get(),c->new Renderer(c,"ice_peashooter"));e.registerEntityRenderer(Plantz.FIRE.get(),c->new Renderer(c,"fire_peashooter"));e.registerEntityRenderer(Plantz.MUSHROOM.get(),c->new Renderer(c,"sunshroom"));e.registerEntityRenderer(Plantz.POTATO.get(),c->new Renderer(c,"potatomine"));e.registerEntityRenderer(Plantz.CHERRY.get(),c->new Renderer(c,"cherrybomb"));e.registerEntityRenderer(Plantz.DISCO.get(),c->new LateRender.Renderer<>(c,"disco_zombie",.45f));e.registerEntityRenderer(Plantz.ELECTRIC_SLIDE.get(),c->new LateRender.Renderer<>(c,"electric_slide",.45f));e.registerEntityRenderer(Plantz.GARGANTUAR.get(),c->new LateRender.Renderer<>(c,"gargantuar",.9f));e.registerEntityRenderer(Plantz.BACKUP_DANCER.get(),c->new ZombieRenderer(c){@Override public ResourceLocation getTextureLocation(net.minecraft.world.entity.monster.Zombie z){return DANCER_TEXTURE;}});e.registerEntityRenderer(Plantz.HYPNO.get(),c->new Renderer(c,"hypnoshroom"));e.registerEntityRenderer(Plantz.ELECTRIC_PEA.get(),c->new Renderer(c,"electric_peashooter"));e.registerEntityRenderer(Plantz.ALL_STAR.get(),c->new FootballRender.SportRenderer<>(c,"all_star",.5f));e.registerEntityRenderer(Plantz.IMP.get(),c->new FootballRender.SportRenderer<>(c,"imp",.24f));e.registerEntityRenderer(Plantz.REPEATER.get(),c->new Renderer(c,"repeater"));e.registerEntityRenderer(Plantz.SQUASH.get(),c->new Renderer(c,"squash"));e.registerEntityRenderer(Plantz.FLOWER.get(),c->new Renderer(c,"sunflower"));e.registerEntityRenderer(Plantz.SHOOTER.get(),c->new Renderer(c,"peashooter"));e.registerEntityRenderer(Plantz.PROJECTILE.get(),ThrownItemRenderer::new);e.registerEntityRenderer(GardenPaint.BALL.get(),ThrownItemRenderer::new);e.registerEntityRenderer(Plantz.SUN_BOTTLE_FLIGHT.get(),ThrownItemRenderer::new);e.registerEntityRenderer(Plantz.NEWSPAPER_ZOMBIE.get(),c->new ZombieRenderer(c){@Override public ResourceLocation getTextureLocation(net.minecraft.world.entity.monster.Zombie z){return z.getOffhandItem().is(Plantz.NEWSPAPER.get())?NEWSPAPER_CALM:NEWSPAPER_ANGRY;}});e.registerEntityRenderer(Plantz.BROWNCOAT.get(),c->new ZombieRenderer(c){@Override public ResourceLocation getTextureLocation(net.minecraft.world.entity.monster.Zombie z){if(z instanceof Browncoat b)return switch(b.coat()){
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
 static class Model extends HierarchicalModel<Plantz.Plant>{
  final ModelPart root,idleStem;
  Model(ModelPart p,boolean sunflower){root=p;idleStem=sunflower?p.getChild("body").getChild("stem"):null;}
  public ModelPart root(){return root;}
  void pose(float age,boolean bowling){
   float sway=.025f*(float)Math.sin(age*.09f);
   if(idleStem==null)root.zRot=sway;
   else{root.zRot=0;idleStem.zRot=sway;} // The four ground leaves do not inherit the bending stem.
   root.xRot=bowling?age*.47f:0;
  }
  public void setupAnim(Plantz.Plant e,float a,float b,float age,float yaw,float pitch){pose(age,e.bowling());}
 }
 static final ResourceLocation DANCER_TEXTURE=new ResourceLocation("plantz","textures/entity/zombie/backup_dancer/backup_dancer.png"), HYPNO_SLEEP=new ResourceLocation("plantz","textures/entity/plant/hypnoshroom/hypnoshroom_sleep.png");
 static final ResourceLocation NEWSPAPER_CALM=new ResourceLocation("plantz","textures/entity/zombie/newspaper_zombie/newspaper_zombie.png"),NEWSPAPER_ANGRY=new ResourceLocation("plantz","textures/entity/zombie/newspaper_zombie/newspaper_zombie_angry.png");
 static final ResourceLocation BROWNCOAT_TEXTURE=new ResourceLocation("plantz","textures/entity/zombie/browncoat/browncoat.png");
 static final ResourceLocation TEXTURE_SLEEP=new ResourceLocation("plantz","textures/entity/plant/sunflower/sunflower_sleep.png"), TEXTURE_LOW=new ResourceLocation("plantz","textures/entity/plant/wallnut/wallnut_damage_low.png"), TEXTURE_MEDIUM=new ResourceLocation("plantz","textures/entity/plant/wallnut/wallnut_damage_medium.png");
 static class Renderer extends MobRenderer<Plantz.Plant,Model>{ResourceLocation texture;Renderer(EntityRendererProvider.Context c,String name){super(c,new Model(c.bakeLayer(loc(name)),name.equals("sunflower")),.33f);texture=new ResourceLocation("plantz","textures/entity/plant/"+name+"/"+name+".png");}public ResourceLocation getTextureLocation(Plantz.Plant p){if(p.getType()==Plantz.HYPNO.get()&&!ExtraPlants.awake(p))return HYPNO_SLEEP;if(p.getType()==Plantz.FLOWER.get()&&!p.level().isDay())return TEXTURE_SLEEP;if(p.getType()==Plantz.WALL.get()){float h=p.getHealth()/p.getMaxHealth();if(h<.34f)return TEXTURE_LOW;if(h<.67f)return TEXTURE_MEDIUM;}return texture;}}
}