// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.world.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.registries.*;

final class Almanac extends Item {
 static final int PAGES=28, PLANTS_PER_PAGE=15, PLANT_PAGES=3;
 static final String UUID_KEY="AlmanacOwner",NAME_KEY="AlmanacOwnerName",PAGE_KEY="AlmanacPage";
 // Default order from the original plantz:almanac_entries tag.
 static final String[] PLANTS={
  "peashooter","sunflower","cherrybomb","wallnut","potatomine","ice_peashooter","chomper","repeater",
  "puffshroom","sunshroom","fumeshroom","grave_buster","hypnoshroom","scaredyshroom","iceshroom","doomshroom",
  "squash","tanglekelp","seashroom","cactus","pumpkin","cabbagepult","kernelpult","coffeebean",
  "melonpult","winter_melon","bonkchoy","explode_o_nut","fire_peashooter","electric_peashooter","lightning_reed","marigold"};
 private static final DeferredRegister<MenuType<?>> MENUS=DeferredRegister.create(ForgeRegistries.MENU_TYPES,"plantz");
 static final RegistryObject<MenuType<CollectionMenu>> MENU=MENUS.register("almanac",()->IForgeMenuType.create(
  (id,inventory,buffer)->new CollectionMenu(id,inventory,buffer.readBoolean()?InteractionHand.OFF_HAND:InteractionHand.MAIN_HAND)));
 static void init(IEventBus bus){MENUS.register(bus);}
 Almanac(){super(new Properties().stacksTo(1));}
 static UUID owner(ItemStack book,Player player){
  var n=book.getTag();return n!=null&&n.hasUUID(UUID_KEY)?n.getUUID(UUID_KEY):player.getUUID();
 }
 static void bind(ItemStack book,Player p){
  var n=book.getOrCreateTag();
  if(!n.hasUUID(UUID_KEY))n.putUUID(UUID_KEY,p.getUUID());
  if(n.getUUID(UUID_KEY).equals(p.getUUID()))n.putString(NAME_KEY,p.getGameProfile().getName());
 }
 @Override public void onCraftedBy(ItemStack book,Level level,Player p){super.onCraftedBy(book,level,p);if(!level.isClientSide)bind(book,p);}
 @Override public void appendHoverText(ItemStack book,Level level,List<Component> text,TooltipFlag flag){
  if(book.hasTag()&&book.getTag().contains(NAME_KEY))text.add(Component.translatable("gui.plantz.almanac_owner",book.getTag().getString(NAME_KEY)));
  text.add(Component.translatable("gui.plantz.almanac_guide_help"));
 }
 @Override public InteractionResultHolder<ItemStack> use(Level l,Player p,InteractionHand hand){
  ItemStack book=p.getItemInHand(hand);
  if(p.isShiftKeyDown()){
   if(l.isClientSide)DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->Renderers::openAlmanac);
  }else if(p instanceof ServerPlayer server){
   bind(book,p);
   NetworkHooks.openScreen(server,new SimpleMenuProvider((id,inv,viewer)->new CollectionMenu(id,inv,hand),
    Component.translatable("gui.plantz.almanac")),buf->buf.writeBoolean(hand==InteractionHand.OFF_HAND));
  }
  p.playSound(SoundEvents.BOOK_PAGE_TURN,1f,1f);
  p.awardStat(Stats.ITEM_USED.get(this));
  return InteractionResultHolder.sidedSuccess(book,l.isClientSide);
 }
 static ResourceLocation plantKey(int index){return new ResourceLocation("plantz",PLANTS[index]);}
 static boolean matching(ItemStack s,int index){
  var type=Progression.variant(s);return type!=null&&plantKey(index).equals(ForgeRegistries.ENTITY_TYPES.getKey(type));
 }
 static final class Holdings extends SavedData {
  final Map<UUID,SimpleContainer> collections=new HashMap<>();
  final Map<UUID,Integer> readTopics=new HashMap<>();
  int seen(UUID p){return readTopics.getOrDefault(p,0);}
  void markSeen(UUID p,int bits){int mask=seen(p)|bits;if(mask!=seen(p)){readTopics.put(p,mask);setDirty();}}
  static Holdings get(ServerLevel l){return l.getServer().overworld().getDataStorage().computeIfAbsent(Holdings::load,Holdings::new,"plantz_almanacs");}
  static Holdings load(CompoundTag tag){
   var data=new Holdings();
   for(var raw:tag.getList("Players",Tag.TAG_COMPOUND)){
    var n=(CompoundTag)raw;if(!n.hasUUID("Owner"))continue;
    var contents=data.collection(n.getUUID("Owner"));
    for(var rawItem:n.getList("Seeds",Tag.TAG_COMPOUND)){
     var item=(CompoundTag)rawItem;int index=item.getInt("Entry");if(index<0||index>=PLANTS.length)continue;
     var seed=ItemStack.of(item.getCompound("Seed"));if(matching(seed,index)){seed.setCount(1);contents.setItem(index,seed);}
    }
   }
   for(var raw:tag.getList("InformationSeen",Tag.TAG_COMPOUND)){var n=(CompoundTag)raw;if(n.hasUUID("Reader"))data.readTopics.put(n.getUUID("Reader"),n.getInt("Gates"));}
   data.setDirty(false);return data;
  }
  SimpleContainer collection(UUID owner){
   return collections.computeIfAbsent(owner,v->{
    var inv=new SimpleContainer(PLANTS.length);inv.addListener(c->setDirty());return inv;
   });
  }
  @Override public CompoundTag save(CompoundTag target){
   var books=new ListTag();
   for(var entry:collections.entrySet()){
    if(entry.getValue().isEmpty())continue;
    var n=new CompoundTag();n.putUUID("Owner",entry.getKey());var seeds=new ListTag();
    for(int i=0;i<PLANTS.length;i++){
     var stack=entry.getValue().getItem(i);if(stack.isEmpty())continue;
     var item=new CompoundTag();item.putInt("Entry",i);item.put("Seed",stack.save(new CompoundTag()));seeds.add(item);
    }
    n.put("Seeds",seeds);books.add(n);
   }
   target.put("Players",books);var read=new ListTag();for(var e:readTopics.entrySet()){if(e.getValue()==0)continue;var n=new CompoundTag();n.putUUID("Reader",e.getKey());n.putInt("Gates",e.getValue());read.add(n);}target.put("InformationSeen",read);return target;
  }
 }
 static final class CollectionMenu extends AbstractContainerMenu {
  final Player viewer;final InteractionHand hand;final Inventory inventory;final ItemStack activeBook;
  final int lockedIndex;final SimpleContainer collection;
  static final int SEEDS=0, INFORMATION=1, INFO_INDEX=12, PLANTS_TAB=13, INFO_TOPIC=20, PLANT_PROFILE=48;
  final DataSlot page=DataSlot.standalone(),readOnly=DataSlot.standalone(),tab=DataSlot.standalone(),
    topic=DataSlot.standalone(),profile=DataSlot.standalone(),unlocked=DataSlot.standalone(),seen=DataSlot.standalone();
  final List<DataSlot> affinity=new ArrayList<>();Holdings holdings;int refreshTime=-1;
  CollectionMenu(int id,Inventory inv,InteractionHand h){
   super(MENU.get(),id);inventory=inv;viewer=inv.player;hand=h;activeBook=viewer.getItemInHand(h);
   lockedIndex=h==InteractionHand.MAIN_HAND?inv.selected:40;
   if(viewer.level() instanceof ServerLevel level){
    var owner=owner(activeBook,viewer);readOnly.set(owner.equals(viewer.getUUID())?0:1);
    holdings=Holdings.get(level);collection=holdings.collection(owner);
    int which=activeBook.hasTag()?activeBook.getTag().getInt(PAGE_KEY):0;page.set(Math.max(0,Math.min(PLANT_PAGES-1,which)));
    tab.set(activeBook.hasTag()&&activeBook.getTag().getInt("AlmanacTab")==INFORMATION?INFORMATION:SEEDS);
    topic.set(activeBook.hasTag()&&activeBook.getTag().contains("AlmanacTopic")?Math.max(-1,Math.min(AlmanacInfo.BOOK.size()-1,activeBook.getTag().getInt("AlmanacTopic"))):-1);
    seen.set(holdings.seen(viewer.getUUID()));
   }else collection=new SimpleContainer(PLANTS.length);
   addDataSlot(page);addDataSlot(readOnly);addDataSlot(tab);addDataSlot(topic);addDataSlot(profile);addDataSlot(unlocked);addDataSlot(seen);
   for(var ignored:GardenTiers.Stat.values())affinity.add(addDataSlot(DataSlot.standalone()));
   profile.set(page.get()*PLANTS_PER_PAGE);if(tab.get()==SEEDS)topic.set(-1);refreshState();
   for(int i=0;i<PLANTS.length;i++)addSlot(new SeedSlot(i));
   for(int row=0;row<3;row++)for(int col=0;col<9;col++)addSlot(new CarrySlot(9+row*9+col,20+18*col,153+18*row));
   for(int i=0;i<9;i++)addSlot(new CarrySlot(i,20+i*18,211));
  }
  boolean readOnly(){return readOnly.get()!=0;}
  int currentPage(){return page.get();}
  int heldSeeds(){int n=0;for(int i=0;i<PLANTS.length;i++)if(!collection.getItem(i).isEmpty())n++;return n;}
  final class SeedSlot extends Slot {
   SeedSlot(int index){super(collection,index,17+index%3*27,15+(index%PLANTS_PER_PAGE)/3*24);}
   @Override public boolean isActive(){return tab.get()==SEEDS&&getContainerSlot()/PLANTS_PER_PAGE==currentPage();}
   @Override public boolean mayPlace(ItemStack s){return isActive()&&!readOnly()&&matching(s,getContainerSlot());}
   @Override public boolean mayPickup(Player p){return isActive()&&!readOnly();}
   @Override public int getMaxStackSize(){return 1;}
   @Override public void setChanged(){super.setChanged();checkCompletion();}
  }
  final class CarrySlot extends Slot {
   CarrySlot(int i,int x,int y){super(inventory,i,x,y);}
   @Override public boolean mayPickup(Player p){return getContainerSlot()!=lockedIndex;}
   @Override public boolean mayPlace(ItemStack stack){return getContainerSlot()!=lockedIndex;}
  }
  void checkCompletion(){
   if(!(viewer instanceof ServerPlayer p)||readOnly()||heldSeeds()!=PLANTS.length)return;
   award(p,"fill_almanac","almanac_full");
   for(int i=0;i<PLANTS.length;i++)if(GardenTiers.tier(collection.getItem(i))<GardenTiers.cap(Integer.MAX_VALUE))return;
   award(p,"fill_almanac_max","almanac_max_tier");
  }
  private void award(ServerPlayer p,String id,String criterion){
   var change=p.server.getAdvancements().getAdvancement(new ResourceLocation("plantz",id));
   if(change!=null)p.getAdvancements().award(change,criterion);
  }
  @Override public boolean stillValid(Player p){return p.level().isClientSide||p.getItemInHand(hand)==activeBook&&activeBook.is(Plantz.GUIDE.get());}
  @Override public boolean clickMenuButton(Player p,int button){
   if(!stillValid(p)||p.level().isClientSide)return false;
   if(button>=0&&button<PLANT_PAGES){
    tab.set(SEEDS);page.set(button);profile.set(button*PLANTS_PER_PAGE);
   }else if(button==PLANTS_TAB)tab.set(SEEDS);
   else if(button==INFO_INDEX){tab.set(INFORMATION);topic.set(-1);}
   else if(button>=INFO_TOPIC&&button<INFO_TOPIC+AlmanacInfo.BOOK.size()){
    tab.set(INFORMATION);topic.set(button-INFO_TOPIC);recordSeen();
   }else if(button>=PLANT_PROFILE&&button<PLANT_PROFILE+PLANTS.length){
    int requested=button-PLANT_PROFILE;if(tab.get()!=SEEDS||requested/PLANTS_PER_PAGE!=page.get())return false;profile.set(requested);
   }else return false;
   var n=activeBook.getOrCreateTag();n.putInt(PAGE_KEY,page.get());n.putInt("AlmanacTab",tab.get());n.putInt("AlmanacTopic",topic.get());
   refreshState();broadcastChanges();return true;
  }
  @Override public void broadcastChanges(){refreshState();super.broadcastChanges();}
  private void refreshState(){
   if(!(viewer instanceof ServerPlayer p)||holdings==null)return;
   var species=ForgeRegistries.ENTITY_TYPES.getValue(plantKey(profile.get()));int cursor=0;
   for(var stat:GardenTiers.Stat.values())affinity.get(cursor++).set((int)Math.max(-32000,Math.min(32000,Math.round(1000*GardenTiers.perTier(species,stat)))));
   int tick=viewer.tickCount;if(tick==refreshTime)return;refreshTime=tick;
   for(int i=0;i<collection.getContainerSize();i++)AlmanacProgress.noticeSeed(p,collection.getItem(i));
   for(var held:p.getInventory().items)AlmanacProgress.noticeSeed(p,held);
   unlocked.set(AlmanacProgress.mask(p));
  }
  private void recordSeen(){
   if(holdings==null||!(viewer instanceof ServerPlayer p)||p.isCreative()||topic.get()<0)return;
   holdings.markSeen(p.getUUID(),AlmanacInfo.BOOK.get(topic.get()).seenBits(unlocked.get()));
   seen.set(holdings.seen(p.getUUID()));
  }
  @Override public void clicked(int slotId,int button,ClickType type,Player p){
   if(type==ClickType.SWAP&&button==lockedIndex)return;
   if(slotId>=0&&slotId<PLANTS.length){if(!slots.get(slotId).isActive())return;if(type==ClickType.PICKUP&&!p.level().isClientSide)profile.set(slotId);}
   super.clicked(slotId,button,type,p);
  }
  @Override public boolean canTakeItemForPickAll(ItemStack s,Slot slot){return !(slot instanceof SeedSlot)&&super.canTakeItemForPickAll(s,slot);}
  @Override public ItemStack quickMoveStack(Player p,int index){
   if(readOnly()||index<0||index>=slots.size())return ItemStack.EMPTY;
   var slot=slots.get(index);if(!slot.hasItem()||!slot.mayPickup(p))return ItemStack.EMPTY;
   var source=slot.getItem();var result=source.copy();
   if(index<PLANTS.length){
    if(!moveItemStackTo(source,PLANTS.length,slots.size(),true))return ItemStack.EMPTY;
   }else{
    int match=-1;for(int i=0;i<PLANTS.length;i++)if(matching(source,i)){match=i;break;}
    if(match<0)return ItemStack.EMPTY;
    var seed=slots.get(match);
    if(seed.hasItem()&&source.getCount()!=1)return ItemStack.EMPTY;
    var saved=seed.getItem().copy();
    var deposited=source.copy();deposited.setCount(1);seed.set(deposited);
    source.shrink(1);
    if(!saved.isEmpty()){slot.set(saved);clickMenuButton(p,match/PLANTS_PER_PAGE);return result;}
    clickMenuButton(p,match/PLANTS_PER_PAGE);
   }
   if(source.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();
   return result;
  }
 }
}

