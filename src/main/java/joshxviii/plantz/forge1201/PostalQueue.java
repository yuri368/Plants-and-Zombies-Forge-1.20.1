// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Keeps ordinary named parcels for an unloaded recipient without forcing its chunk.
 * Unlike the newer UI packet flow, the native 1.20 menu consumes the accepted sender stack exactly once.
 */
@Mod.EventBusSubscriber(modid="plantz")
final class PostalQueue extends SavedData {
 private static final int MAX_WAITING=256,PER_BOX=8,LAST_ADDRESS=128;
 private final Map<BlockPos,Entry> directory=new LinkedHashMap<>();
 private final List<Parcel> waiting=new ArrayList<>();
 record Entry(BlockPos pos,UUID id,String name,int color){}
 record Parcel(BlockPos pos,UUID id,ItemStack stack){}
 @SubscribeEvent public static void tick(TickEvent.LevelTickEvent event){
  if(event.phase!=TickEvent.Phase.END||!(event.level instanceof ServerLevel level)||level.getGameTime()%20!=0)return;
  get(level).retryTicking(level);
 }
 private void retryTicking(ServerLevel level){
  if(waiting.isEmpty())return;
  // A full chunk can come back from cache without running Inbox.onLoad again.
  // Snapshot pending positions: resolving a pending block entity can itself call onLoad/flush.
  var positions=new LinkedHashSet<BlockPos>();
  for(var parcel:waiting)positions.add(parcel.pos);
  for(var pos:positions){
   var chunk=level.getChunkSource().getChunkNow(pos.getX()>>4,pos.getZ()>>4);
   if(chunk==null||!level.isPositionEntityTicking(pos))continue;
   if(chunk.getBlockEntity(pos) instanceof Postal.Inbox inbox&&!inbox.isRemoved())flush(inbox);
  }
 }
 static PostalQueue get(ServerLevel l){return l.getDataStorage().computeIfAbsent(PostalQueue::load,PostalQueue::new,"plantz_postal_backlog");}
 static PostalQueue load(CompoundTag tag){
  var book=new PostalQueue();
  for(var item:tag.getList("Addresses",Tag.TAG_COMPOUND)){
   var n=(CompoundTag)item;if(!n.hasUUID("Identity"))continue;
   var p=BlockPos.of(n.getLong("Position"));var name=n.getString("Name");
   if(name.length()>64)name=name.substring(0,64);
   book.directory.put(p,new Entry(p,n.getUUID("Identity"),name,n.getInt("Color")&0xffffff));
  }
  for(var item:tag.getList("Parcels",Tag.TAG_COMPOUND)){
   if(book.waiting.size()>=MAX_WAITING)break;
   var n=(CompoundTag)item;if(!n.hasUUID("Identity"))continue;
   var pos=BlockPos.of(n.getLong("Position"));var id=n.getUUID("Identity");var s=ItemStack.of(n.getCompound("Item"));
   if(!s.isEmpty()&&book.known(pos,id)&&book.waiting.stream().filter(v->v.id.equals(id)).count()<PER_BOX)book.waiting.add(new Parcel(pos,id,s));
  }
  return book;
 }
 @Override public CompoundTag save(CompoundTag out){
  var addresses=new ListTag();var parcels=new ListTag();
  for(var e:directory.values()){
   var n=new CompoundTag();n.putLong("Position",e.pos.asLong());n.putUUID("Identity",e.id);n.putString("Name",e.name);n.putInt("Color",e.color);addresses.add(n);
  }
  for(var parcel:waiting){
   var n=new CompoundTag();n.putLong("Position",parcel.pos.asLong());n.putUUID("Identity",parcel.id);n.put("Item",parcel.stack.save(new CompoundTag()));parcels.add(n);
  }
  out.put("Addresses",addresses);out.put("Parcels",parcels);return out;
 }
 void remember(Postal.Inbox box){
  if(box.owner==null)return;
  var pos=box.getBlockPos().immutable();var next=new Entry(pos,box.identity,box.getDisplayName().getString(64),box.color());
  var old=directory.put(pos,next);
  if(!next.equals(old))setDirty();
 }
 boolean known(BlockPos p,UUID id){var entry=directory.get(p);return id!=null&&entry!=null&&id.equals(entry.id);}
 Entry lookup(BlockPos p){return directory.get(p);}
 List<Entry> nearby(ServerLevel l,BlockPos from){
  return directory.values().stream().filter(e->!from.equals(e.pos)&&from.closerThan(e.pos,LAST_ADDRESS+1)&&valid(l,e))
   .sorted(Comparator.<Entry>comparingDouble(e->e.pos.distSqr(from)).thenComparingLong(e->e.pos.asLong())).limit(PostalMenus.LIMIT).toList();
 }
 boolean valid(ServerLevel l,Entry e){
  if(!known(e.pos,e.id))return false;
  return !l.hasChunkAt(e.pos)||l.getBlockEntity(e.pos) instanceof Postal.Inbox in&&in.owner!=null&&in.identity.equals(e.id);
 }
 int waiting(UUID box){return (int)waiting.stream().filter(p->p.id.equals(box)).count();}
 boolean queue(BlockPos pos,UUID id,ItemStack item){
  if(item.isEmpty()||!known(pos,id)||waiting.size()>=MAX_WAITING||waiting(id)>=PER_BOX)return false;
  waiting.add(new Parcel(pos.immutable(),id,item.copy()));setDirty();return true;
 }
 boolean flush(Postal.Inbox receiver){
  if(receiver.owner==null||waiting.isEmpty())return false;
  var it=waiting.iterator();boolean changed=false;
  while(it.hasNext()){
   var parcel=it.next();
   if(!parcel.pos.equals(receiver.getBlockPos())||!parcel.id.equals(receiver.identity))continue;
   if(receiver.accept(parcel.stack)){it.remove();changed=true;}
  }
  if(changed)setDirty();
  return changed;
 }
 void remove(ServerLevel l,BlockPos p,UUID id){
  if(!known(p,id))return;
  directory.remove(p);
  var it=waiting.iterator();
  while(it.hasNext()){
   var e=it.next();if(e.id.equals(id)&&e.pos.equals(p)){Containers.dropItemStack(l,p.getX()+.5,p.getY()+.5,p.getZ()+.5,e.stack.copy());it.remove();}
  }
  setDirty();
 }
 PostalMenus.Result dispatch(ServerLevel l,BlockPos origin,BlockPos pos,UUID id,ItemStack s){
  if(origin.equals(pos)||!origin.closerThan(pos,LAST_ADDRESS+1)||!known(pos,id))return PostalMenus.Result.GONE;
  if(!l.hasChunkAt(pos))return queue(pos,id,s)?PostalMenus.Result.QUEUED:PostalMenus.Result.FULL;
  if(!(l.getBlockEntity(pos) instanceof Postal.Inbox to)||!to.identity.equals(id)||to.owner==null)return PostalMenus.Result.GONE;
  return to.accept(s)?PostalMenus.Result.SENT:PostalMenus.Result.FULL;
 }
}

