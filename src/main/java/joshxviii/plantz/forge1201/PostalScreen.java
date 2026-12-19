// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

final class PostalScreen extends AbstractContainerScreen<PostalMenus.Box> {
 private final List<AddressButton> entries=new ArrayList<>();
 private EditBox search;
 private Button send;
 private int first,old=-2;
 private List<Integer> filtered=List.of();
 PostalScreen(PostalMenus.Box menu,Inventory inv,Component title){super(menu,inv,title);imageHeight=180;inventoryLabelY=88;}
 private int rows(){return menu.collector?8:4;}
 private int limit(){return Math.max(0,filtered.size()-rows());}
 private ResourceLocation image(String path){
  return new ResourceLocation("plantz","textures/gui/"+path+".png");
 }
 private void texture(GuiGraphics g,String path,int x,int y,int w,int h){g.blit(image(path),x,y,0,0,w,h,w,h);}
 @Override protected void init(){
  super.init();activeSearch();
 }
 private void activeSearch(){
  String previous=search==null?"":search.getValue();
  entries.clear();
  search=addRenderableWidget(new EditBox(font,leftPos+(menu.collector?29:54),topPos+(menu.collector?59:17),91,11,Component.translatable("gui.plantz.mail_search")));
  search.setBordered(false);search.setTextColor(0xfffcf0d0);search.setMaxLength(40);search.setValue(previous);
  search.setResponder(text->{first=0;rebuild();});
  if(!menu.collector){
   send=addRenderableWidget(new Button(leftPos+18,topPos+55,20,14,Component.translatable("gui.plantz.mail_send"),b->send(PostalMenus.SEND),java.util.function.Supplier::get){
    @Override public void renderWidget(GuiGraphics g,int x,int y,float d){
     texture(g,"mailbox/send_button"+(active&&isHoveredOrFocused()?"_hover":""),getX(),getY(),width,height);
    }
   });
   send.setTooltip(Tooltip.create(Component.translatable("gui.plantz.mail_send")));
  }
  rebuild();
 }
 private void rebuild(){
  String filter=search.getValue().strip().toLowerCase(Locale.ROOT);
  ArrayList<Integer> result=new ArrayList<>();
  for(int i=0;i<menu.addresses.size();i++){
   if(menu.addresses.get(i).name().getString().toLowerCase(Locale.ROOT).contains(filter))result.add(i);
  }
  filtered=List.copyOf(result);first=Math.min(first,limit());
  for(var e:entries)removeWidget(e);
  entries.clear();
  for(int i=first;i<Math.min(first+rows(),filtered.size());i++){
   int row=i-first,index=filtered.get(i);
   var button=new AddressButton(index,leftPos+(menu.collector?140:52),topPos+(menu.collector?19+row*8:28+row*14));
   entries.add(addRenderableWidget(button));
  }
 }
 private void send(int id){if(minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);}
 @Override protected void containerTick(){
  super.containerTick();
  if(send!=null)send.active=menu.selected.get()>=0&&!menu.getSlot(0).getItem().isEmpty();
  if(menu.selected.get()!=old){
   old=menu.selected.get();if(menu.collector&&search.getValue().isEmpty()&&old>=0&&old<menu.addresses.size())search.setSuggestion(menu.addresses.get(old).name().getString(32));
   else search.setSuggestion(null);
  }
 }
 @Override public boolean keyPressed(int key,int scan,int modifiers){
  // Preserve text editing without triggering inventory hotbar swaps.
  if(search.isFocused()&&key!=256&&search.keyPressed(key,scan,modifiers))return true;
  if(search.isFocused()&&key!=256&&key!=258&&key!=257)return true;
  return super.keyPressed(key,scan,modifiers);
 }
 @Override public boolean mouseScrolled(double x,double y,double dy){
  if(x>=leftPos&&x<leftPos+176&&y>=topPos+12&&y<topPos+87&&limit()>0){
   first=Math.max(0,Math.min(limit(),first-(int)Math.signum(dy)));rebuild();return true;
  }
  return super.mouseScrolled(x,y,dy);
 }
 @Override protected void renderBg(GuiGraphics g,float ticks,int mx,int my){
  g.blit(image(menu.collector?"mail_collection_box/background":"mailbox/background"),leftPos,topPos,0,0,imageWidth,imageHeight,256,256);
  int x=leftPos+151,y=topPos+25+(limit()>0?(int)((float)first/limit()*42):0);
  texture(g,"mailbox/scroller"+(limit()==0?"_disabled":""),x,y,12,15);
  if(menu.collector)texture(g,"mail_collection_box/title_"+(menu.selected.get()<0?"unselected":"selected"),leftPos+25,topPos+55,
   menu.selected.get()<0?97:101,14);
 }
 @Override protected void renderLabels(GuiGraphics graphics,int mx,int my){
  int shade=menu.collector?0x4a372b:net.minecraft.world.item.DyeColor.byId(menu.senderColor.get()).getFireworkColor();
  graphics.drawString(font,font.plainSubstrByWidth(title.getString(),155),8,5,0x332a20,false);
  graphics.drawString(font,playerInventoryTitle,8,88,0x332a20,false);
  if(search.getValue().isEmpty()&&!search.isFocused()&&(!menu.collector||menu.selected.get()<0))
   graphics.drawString(font,Component.translatable("gui.plantz.mail_search"),menu.collector?29:54,menu.collector?59:17,0xffe1d2b0,false);
  if(!menu.collector)graphics.fill(5,5,6,13,shade|0xff000000);
 }
 @Override public void render(GuiGraphics graphics,int x,int y,float partial){
  renderBackground(graphics);super.render(graphics,x,y,partial);renderTooltip(graphics,x,y);
 }
 final class AddressButton extends Button {
  private final int index;
  AddressButton(int index,int x,int y){
   super(x,y,menu.collector?8:97,menu.collector?8:14,menu.addresses.get(index).name(),b->PostalScreen.this.send(index),DEFAULT_NARRATION);
   this.index=index;setTooltip(Tooltip.create(menu.addresses.get(index).name()));
  }
  @Override public void renderWidget(GuiGraphics g,int mouseX,int mouseY,float dt){
   boolean active=menu.selected.get()==index;
   String label=menu.collector
    ?"mail_collection_box/"+(active?"selected":isHoveredOrFocused()?"highlighted":"unselected")
    :"mailbox/address"+(active?"_selected":isHoveredOrFocused()?"_highlighted":"");
   texture(g,label,getX(),getY(),width,height);
   if(!menu.collector)g.drawString(font,font.plainSubstrByWidth(getMessage().getString(),87),getX()+5,getY()+3,0x402c1e,false);
  }
 }
}
