// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.inventory.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

final class AlmanacScreen extends AbstractContainerScreen<Almanac.CollectionMenu> {
 private static final int PAPER=145,TEXT=0x41301f,SUBTEXT=0x716151,INFO_TOP=21,INFO_BOTTOM=132;
 private final List<Button> rows=new ArrayList<>();
 private Button prev,next,index,details;
 private int oldTab=-1,oldTopic=-2,oldMask=-1,oldPlant=-1,scroll,contentHeight;
 private boolean detailed;
 private LivingEntity preview;
 AlmanacScreen(Almanac.CollectionMenu m,Inventory i,Component t){super(m,i,t);imageWidth=201;imageHeight=235;}
 private void draw(GuiGraphics g,String art,int x,int y,int w,int h){
  var key=new ResourceLocation("plantz","textures/gui/almanac/"+art+".png");
  g.blit(key,x,y,0,0,w,h,w,h);
 }
 private Button nav(String art,int x,int y,int w,int h,Component label,java.util.function.IntSupplier id){
  var b=new Button(x,y,w,h,label,a->send(id.getAsInt()),java.util.function.Supplier::get){
   @Override public void renderWidget(GuiGraphics g,int mx,int my,float dt){draw(g,art,getX(),getY(),width,height);}
  };
  b.setTooltip(Tooltip.create(label));return addRenderableWidget(b);
 }
 @Override protected void init(){
  super.init();rows.clear();oldTab=-1;oldTopic=-2;
  nav("tab_icon_plant",leftPos+8,topPos-8,14,13,Component.translatable("gui.plantz.almanac_seed_tab"),()->Almanac.CollectionMenu.PLANTS_TAB);
  nav("tab_icon_info",leftPos+28,topPos-8,14,13,Component.translatable("gui.plantz.almanac.info.contents"),()->Almanac.CollectionMenu.INFO_INDEX);
  prev=nav("page_back",leftPos-9,topPos+135,18,11,Component.translatable("gui.plantz.almanac.nav.prev"),()->menu.page.get()-1);
  next=nav("page_forward",leftPos+192,topPos+135,18,11,Component.translatable("gui.plantz.almanac.nav.next"),()->menu.page.get()+1);
  index=nav("page_index",leftPos+92,topPos+135,18,11,Component.translatable("gui.plantz.almanac.info.contents"),()->Almanac.CollectionMenu.INFO_INDEX);
  details=addRenderableWidget(Button.builder(Component.literal("⋯"),b->{detailed=!detailed;scroll=0;}).tooltip(Tooltip.create(Component.translatable("gui.plantz.almanac.nav.details"))).bounds(leftPos+178,topPos+16,15,13).build());
  var quick=Component.translatable("gui.plantz.almanac_guide");int quickWidth=Math.min(141,Math.max(48,font.width(quick)+15));
  addRenderableWidget(Button.builder(quick,b->{if(minecraft.player!=null)minecraft.player.closeContainer();Renderers.openAlmanac();}).bounds(leftPos+195-quickWidth,topPos-14,quickWidth,15).build());
  sync();
 }
 private void send(int id){if(minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);}
 private void sync(){
  boolean seed=menu.tab.get()==Almanac.CollectionMenu.SEEDS;
  prev.visible=seed&&menu.page.get()>0;next.visible=seed&&menu.page.get()<Almanac.PLANT_PAGES-1;details.visible=seed;
  index.visible=!seed&&menu.topic.get()>=0;
  if(oldTab!=menu.tab.get()||oldTopic!=menu.topic.get()||oldMask!=menu.unlocked.get()){
   oldTab=menu.tab.get();oldTopic=menu.topic.get();oldMask=menu.unlocked.get();scroll=0;
   for(var b:rows)removeWidget(b);rows.clear();
   if(!seed&&oldTopic<0)for(int i=0;i<AlmanacInfo.BOOK.size();i++){
    int id=i;var entry=AlmanacInfo.BOOK.get(i);
    var b=new Button(leftPos+(i%2)*94+7,topPos+21+(i/2)*18,93,18,entry.title(),
      v->send(Almanac.CollectionMenu.INFO_TOPIC+id),java.util.function.Supplier::get){
     @Override public void renderWidget(GuiGraphics g,int mouseX,int mouseY,float dt){
      boolean locked=entry.locked(menu.unlocked.get());
      if(isHoveredOrFocused())g.fill(getX(),getY(),getX()+width,getY()+height,0x27744525);
      var item=ForgeRegistries.ITEMS.getValue(new ResourceLocation(entry.icon()));
      if(item!=null)g.renderFakeItem(new ItemStack(item),getX(),getY());
      if(locked)draw(g,"info_lock",getX()+4,getY()+4,10,10);
      else if((entry.seenBits(menu.unlocked.get())&~menu.seen.get())!=0)draw(g,"info_new",getX()+10,getY()+1,6,11);
      var lines=font.split(entry.title(),width-21);int n=Math.min(2,lines.size());
      int y=getY()+(height-n*font.lineHeight)/2;
      for(int i=0;i<n;i++)g.drawString(font,lines.get(i),getX()+18,y+i*font.lineHeight,locked?SUBTEXT:TEXT,false);
     }
    };
    b.setTooltip(Tooltip.create(entry.title().copy().append("\n").append(entry.summary())));rows.add(addRenderableWidget(b));
   }
  }
 }
 @Override protected void containerTick(){super.containerTick();sync();}
 @Override public boolean mouseClicked(double x,double y,int key){
  if(menu.tab.get()==Almanac.CollectionMenu.SEEDS&&key==0){
   int base=menu.page.get()*Almanac.PLANTS_PER_PAGE;
   for(int i=base;i<Math.min(Almanac.PLANTS.length,base+Almanac.PLANTS_PER_PAGE);i++){
    var slot=menu.getSlot(i);if(isHovering(slot.x,slot.y,16,16,x,y)){send(Almanac.CollectionMenu.PLANT_PROFILE+i);break;}
   }
  }
  return super.mouseClicked(x,y,key);
 }
 @Override public boolean mouseScrolled(double x,double y,double dy){
  if(x>=leftPos&&x<leftPos+201&&y>=topPos+15&&y<=topPos+136&&menu.tab.get()==Almanac.CollectionMenu.INFORMATION&&menu.topic.get()>=0){
   scroll=Math.max(0,Math.min(Math.max(0,contentHeight-(INFO_BOTTOM-INFO_TOP)),scroll-(int)Math.signum(dy)*16));return true;
  }
  return super.mouseScrolled(x,y,dy);
 }
 @Override protected void renderBg(GuiGraphics g,float ticks,int mx,int my){
  boolean seed=menu.tab.get()==Almanac.CollectionMenu.SEEDS;
  draw(g,"background",leftPos,topPos,201,PAPER);
  draw(g,seed?(detailed?"paper_details_background":"paper_background"):"paper_information_background",leftPos,topPos,201,PAPER);
  g.fill(leftPos+12,topPos+146,leftPos+189,topPos+235,0xffbda77f);
  for(var slot:menu.slots)if(slot.isActive()){
   if(slot.index<Almanac.PLANTS.length)draw(g,slot.index==menu.profile.get()?"plant_slot_selected":"plant_slot",leftPos+slot.x-2,topPos+slot.y-2,20,20);
   else{
    int x=leftPos+slot.x,y=topPos+slot.y;g.fill(x-1,y-1,x+17,y+17,0xff725b40);g.fill(x,y,x+16,y+16,0xffead6ae);
   }
  }
  if(seed)renderProfile(g,mx,my);
  else if(menu.topic.get()>=0&&menu.topic.get()<AlmanacInfo.BOOK.size())renderInfo(g,AlmanacInfo.BOOK.get(menu.topic.get()));
 }
 private void renderInfo(GuiGraphics g,AlmanacInfo.Entry entry){
  int x=leftPos+11,y=topPos+INFO_TOP-scroll;
  g.enableScissor(leftPos+8,topPos+INFO_TOP,leftPos+192,topPos+INFO_BOTTOM);
  for(var s:entry.sections()){
   y=drawLines(g,AlmanacInfo.label(entry.id(),s.title()),x,y,171,TEXT)+2;
   String gate=AlmanacProgress.unlocked(entry.gate(),menu.unlocked.get())?s.gate():entry.gate();
   if(!AlmanacProgress.unlocked(gate,menu.unlocked.get())){
    draw(g,"info_lock",x,y,10,10);
    y=drawLines(g,Component.translatable("advancements.plantz."+gate+".description"),x+14,y,157,SUBTEXT);
   }else for(var message:s.lines())y=drawLines(g,message,x+3,y,165,TEXT)+2;
   y+=5;
  }
  g.disableScissor();contentHeight=y-topPos-INFO_TOP+scroll;
  int range=contentHeight-(INFO_BOTTOM-INFO_TOP);if(range>0)draw(g,"scroll_thumb",leftPos+185,topPos+INFO_TOP+(INFO_BOTTOM-INFO_TOP-12)*scroll/Math.max(1,range),6,12);
 }
 private int drawLines(GuiGraphics g,Component text,int x,int y,int width,int color){
  for(FormattedCharSequence line:font.split(text,width)){g.drawString(font,line,x,y,color,false);y+=font.lineHeight+1;}return y;
 }
 private void renderProfile(GuiGraphics g,int mx,int my){
  int sel=menu.profile.get();if(sel<0||sel>=Almanac.PLANTS.length)return;
  var seed=menu.getSlot(sel).getItem();int x=leftPos+104,y=topPos+14;
  if(seed.isEmpty()){draw(g,"unknown",x+25,y+18,34,62);g.drawString(font,"???",x+32,y,TEXT,false);return;}
  var type=Progression.variant(seed);if(type==null)return;
  if(sel!=oldPlant||preview==null&&minecraft.level!=null){
   oldPlant=sel;var entity=minecraft.level==null?null:type.create(minecraft.level);
   preview=entity;
  }
  if(!detailed&&preview!=null){
   draw(g,"model_platform",x+1,y+65,83,21);
   int scale=(int)Math.max(11,Math.min(28,26.0/Math.max(.72,preview.getBbHeight())));
   InventoryScreen.renderEntityInInventoryFollowsMouse(g,x+42,y+70,scale,x+42-mx,y+48-my,preview);
  }else g.renderFakeItem(seed,x+1,y+17);
  int tier=GardenTiers.tier(seed);
  g.drawString(font,font.plainSubstrByWidth(type.getDescription().getString(),69),x+2,y,TEXT,false);
  draw(g,"tier"+(tier+1),x+55,y+12,15,9);
  int costY=y+(detailed?36:86);draw(g,"info_icon_sun",x+2,costY,10,10);
  g.drawString(font,Integer.toString(Progression.cost(type)),x+16,costY+1,TEXT,false);
  if(detailed){
   int row=0;for(var stat:GardenTiers.Stat.values()){
    int yy=y+47+row*11;double v=menu.affinity.get(row).get()/10d;
    draw(g,"info_icon_"+stat.key,x+1,yy,10,10);
    String percentage=String.format(Locale.ROOT,"%+.1f%%",v);
    g.drawString(font,percentage,x+16,yy+1,v<0?0x8b3a30:0x355735,false);row++;
   }
  }else g.drawString(font,GardenTiers.name(tier),x+2,y+100,TEXT,false);
 }
 @Override protected void renderLabels(GuiGraphics g,int mx,int my){
  if(menu.tab.get()==Almanac.CollectionMenu.SEEDS){
   var collection=Component.translatable(menu.readOnly()?"gui.plantz.almanac_readonly":"gui.plantz.almanac_progress",menu.heldSeeds(),Almanac.PLANTS.length);
   var page=Component.translatable("gui.plantz.almanac_page",menu.page.get()+1,Almanac.PLANT_PAGES);
   g.drawString(font,collection,11,6,TEXT,false);
   g.drawString(font,page,imageWidth-12-font.width(page),6,TEXT,false);
   return;
  }
  var top=menu.topic.get()<0?Component.translatable("gui.plantz.almanac.info.contents"):AlmanacInfo.BOOK.get(menu.topic.get()).title();
  g.drawString(font,top,11,6,TEXT,false);
 }
 @Override public void render(GuiGraphics g,int mx,int my,float dt){renderBackground(g);super.render(g,mx,my,dt);renderTooltip(g,mx,my);}
}

