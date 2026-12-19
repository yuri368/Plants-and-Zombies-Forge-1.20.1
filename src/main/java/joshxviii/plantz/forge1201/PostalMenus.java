// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.*;

// Forge vanilla open-screen and button flow; the server owns the address snapshot and all inventory changes.
final class PostalMenus {
 static final int LIMIT=120,CLEAR=124,SEND=125;
 private static final DeferredRegister<MenuType<?>> TYPES=DeferredRegister.create(ForgeRegistries.MENU_TYPES,"plantz");
 static final RegistryObject<MenuType<Box>> LETTERBOX=TYPES.register("mailbox",()->IForgeMenuType.create(
  (id,inv,buffer)->new Box(id,inv,null,false,read(buffer))));
 static final RegistryObject<MenuType<Box>> COLLECTOR=TYPES.register("mail_collection_box",()->IForgeMenuType.create(
  (id,inv,buffer)->new Box(id,inv,null,true,read(buffer))));
 static void register(IEventBus bus){TYPES.register(bus);}
 record Address(BlockPos position,UUID identity,Component name,int color){}
 enum Result{NONE,SENT,FULL,GONE,NO_SELECTION,EMPTY,QUEUED;boolean accepted(){return this==SENT||this==QUEUED;}}
 static List<Address> addresses(Postal.Storage local,ServerLevel level){
  return PostalQueue.get(level).nearby(level,local.getBlockPos()).stream()
   .map(box->new Address(box.pos(),box.id(),Component.literal(box.name()),box.color())).toList();
 }
 static void write(FriendlyByteBuf out,List<Address> addresses){
  out.writeVarInt(addresses.size());
  for(var address:addresses){out.writeBlockPos(address.position());out.writeUUID(address.identity());out.writeComponent(address.name());out.writeInt(address.color());}
 }
 static List<Address> read(FriendlyByteBuf in){
  int n=in.readVarInt();if(n<0||n>LIMIT)throw new IllegalArgumentException("Invalid postal list size");
  var result=new ArrayList<Address>(n);
  for(int i=0;i<n;i++)result.add(new Address(in.readBlockPos(),in.readUUID(),in.readComponent(),in.readInt()));
  return List.copyOf(result);
 }
 static final class Box extends AbstractContainerMenu {
  final Postal.Storage local;
  final boolean collector;
  final List<Address> addresses;
  final Container slotsStorage;
  final int count;
  final DataSlot selected=DataSlot.standalone(),result=DataSlot.standalone(),senderColor=DataSlot.standalone();
  long lastSend=Long.MIN_VALUE;
  Box(int id,Inventory inv,Postal.Storage local,boolean collector,List<Address> addresses){
   super((collector?COLLECTOR:LETTERBOX).get(),id);
   this.local=local;this.collector=collector;this.addresses=List.copyOf(addresses);count=collector?10:1;
   slotsStorage=collector&&local!=null?local:new SimpleContainer(count);
   selected.set(-1);addDataSlot(selected);addDataSlot(result);addDataSlot(senderColor);
   if(local instanceof Postal.Inbox inbox)senderColor.set(inbox.shade().getId());
   if(local instanceof Postal.Outgoing active)active.lid(true);
   if(local instanceof Postal.Outgoing outgoing&&outgoing.destination!=null){
    for(int i=0;i<addresses.size();i++)if(addresses.get(i).position().equals(outgoing.destination)&&(outgoing.destinationId==null||addresses.get(i).identity().equals(outgoing.destinationId))){selected.set(i);break;}
   }
   for(int i=0;i<count;i++)addSlot(new Slot(slotsStorage,i,collector?31+18*(i%5):20,collector?17+18*(i/5):32));
   for(int i=0;i<27;i++)addSlot(new Slot(inv,9+i,8+18*(i%9),98+18*(i/9)));
   for(int i=0;i<9;i++)addSlot(new Slot(inv,i,8+18*i,156));
  }
  @Override public boolean stillValid(Player player){
   return local==null?player.level().isClientSide:local.stillValid(player);
  }
  @Override public boolean clickMenuButton(Player p,int button){
   if(!stillValid(p)||local==null||!(local.getLevel() instanceof ServerLevel level))return false;
   if(button==SEND&&!collector){
    long now=level.getGameTime();if(lastSend!=Long.MIN_VALUE&&now-lastSend<4)return false;
    lastSend=now; int at=selected.get();var item=slotsStorage.getItem(0);
    Result status=at<0||at>=addresses.size()?Result.NO_SELECTION:item.isEmpty()?Result.EMPTY:checkSend(level,addresses.get(at),item,p);
    result.set(status.ordinal());
    if(status.accepted()){slotsStorage.setItem(0,ItemStack.EMPTY);local.setChanged();}
    level.playSound(null,local.getBlockPos(),status.accepted()?SoundEvents.UI_LOOM_SELECT_PATTERN:SoundEvents.BARREL_CLOSE,SoundSource.BLOCKS,.3f,1.2f);
    p.displayClientMessage(Component.translatable("gui.plantz.post_reply."+status.name().toLowerCase(Locale.ROOT)),true);
    broadcastChanges();return true;
   }
   if(button!=CLEAR&&(button<0||button>=addresses.size()))return false;
   if(button!=CLEAR&&!isAvailable(level,addresses.get(button)))return false;
   int index=button==CLEAR||button==selected.get()?-1:button;
   selected.set(index);result.set(Result.NONE.ordinal());
   if(collector&&local instanceof Postal.Outgoing o){o.destination=index<0?null:addresses.get(index).position();o.destinationId=index<0?null:addresses.get(index).identity();o.setChanged();}
   broadcastChanges();return true;
  }
  private Result checkSend(ServerLevel level,Address address,ItemStack item,Player p){
   if(!isAvailable(level,address))return Result.GONE;
   var status=PostalQueue.get(level).dispatch(level,local.getBlockPos(),address.position(),address.identity(),item);
   if(status.accepted()&&p instanceof net.minecraft.server.level.ServerPlayer server)AlmanacProgress.award(server,"send_mail","sent");
   return status;
  }
  private boolean isAvailable(ServerLevel level,Address a){
   var pos=a.position();var book=PostalQueue.get(level);var entry=book.lookup(pos);
   return !local.getBlockPos().equals(pos)&&local.getBlockPos().closerThan(pos,129)&&entry!=null&&entry.id().equals(a.identity())&&book.valid(level,entry);
  }
  @Override public ItemStack quickMoveStack(Player p,int i){
   if(i<0||i>=slots.size()||!stillValid(p))return ItemStack.EMPTY;
   var slot=slots.get(i);if(!slot.hasItem())return ItemStack.EMPTY;
   var current=slot.getItem();var original=current.copy();
   if(i<count){if(!moveItemStackTo(current,count,slots.size(),true))return ItemStack.EMPTY;}
   else if(!moveItemStackTo(current,0,count,false))return ItemStack.EMPTY;
   if(current.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();
   slot.onTake(p,current);return original;
  }
  @Override public void removed(Player p){
   super.removed(p);
   if(local instanceof Postal.Outgoing active)active.lid(false);
   if(!collector&&local!=null&&!p.level().isClientSide)clearContainer(p,slotsStorage);
  }
 }
}
