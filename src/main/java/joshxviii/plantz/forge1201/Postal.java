// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.*;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.*;

// Same-level physical mail directory and persistent outgoing/incoming inventories.
final class Postal {
 static final Map<DyeColor,RegistryObject<Block>> COLORS=new EnumMap<>(DyeColor.class);
 static final DeferredRegister<BlockEntityType<?>> TYPES=DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES,"plantz");
 static final RegistryObject<Block> COLLECTION=Plantz.BLOCKS.register("mail_collection_box",Collection::new);
 static final RegistryObject<Item> COLLECTION_ITEM=Plantz.ITEMS.register("mail_collection_box",()->new BlockItem(COLLECTION.get(),new Item.Properties()));
 static final RegistryObject<BlockEntityType<Inbox>> INBOX=TYPES.register("mailbox",()->{
  var list=new ArrayList<Block>();list.add(Plantz.MAILBOX_BLOCK.get());for(var box:COLORS.values())list.add(box.get());
  return BlockEntityType.Builder.of(Inbox::new,list.toArray(Block[]::new)).build(null);
 });
 static final RegistryObject<BlockEntityType<Outgoing>> OUTGOING=TYPES.register("mail_collection_box",()->BlockEntityType.Builder.of(Outgoing::new,COLLECTION.get()).build(null));
 static void init(IEventBus bus){
  for(var color:DyeColor.values())if(color!=DyeColor.WHITE){
   String id=color.getName()+"_mailbox";RegistryObject<Block> block=Plantz.BLOCKS.register(id,RewardMail.Mailbox::new);
   COLORS.put(color,block);Plantz.ITEMS.register(id,()->new BlockItem(block.get(),new Item.Properties()));
  }
  TYPES.register(bus);PostalMenus.register(bus);
 }
 static final class Directory extends SavedData {
  final Set<BlockPos> boxes=new LinkedHashSet<>();
  static Directory get(ServerLevel l){return l.getDataStorage().computeIfAbsent(Directory::load,Directory::new,"plantz_postal_directory");}
  static Directory load(CompoundTag n){var d=new Directory();for(long p:n.getLongArray("Boxes"))d.boxes.add(BlockPos.of(p));return d;}
  void put(BlockPos p){if(boxes.add(p.immutable()))setDirty();}
  void remove(BlockPos p){if(boxes.remove(p))setDirty();}
  @Override public CompoundTag save(CompoundTag n){n.putLongArray("Boxes",boxes.stream().mapToLong(BlockPos::asLong).toArray());return n;}
  List<BlockPos> nearby(ServerLevel l,BlockPos p){
   return boxes.stream().filter(v->v.closerThan(p,129)&&l.hasChunkAt(v)&&l.getBlockEntity(v) instanceof Inbox).sorted(Comparator.<BlockPos>comparingDouble(v->v.distSqr(p)).thenComparingLong(BlockPos::asLong)).toList();
  }
 }
 static abstract class Storage extends BlockEntity implements Container,MenuProvider {
  final NonNullList<ItemStack> slots;UUID owner;Component nickname;
  Storage(BlockEntityType<?> type,BlockPos p,BlockState s,int size){super(type,p,s);slots=NonNullList.withSize(size,ItemStack.EMPTY);}
  boolean allow(Player p){return owner==null||owner.equals(p.getUUID());}
  void claim(Player p){if(owner==null){owner=p.getUUID();setChanged();}}
  void nameFrom(ItemStack item){if(item.hasCustomHoverName()){nickname=Component.literal(item.getHoverName().getString(64));setChanged();}}
  void open(ServerPlayer p){
   if(!(level instanceof ServerLevel server)||!allow(p)||!stillValid(p))return;
   var choices=PostalMenus.addresses(this,server);boolean collector=this instanceof Outgoing;
   net.minecraftforge.network.NetworkHooks.openScreen(p,new SimpleMenuProvider(
     (id,inv,player)->new PostalMenus.Box(id,inv,this,collector,choices),getDisplayName()),
     buffer->PostalMenus.write(buffer,choices));
  }
  @Override public int getContainerSize(){return slots.size();}
  @Override public boolean isEmpty(){return slots.stream().allMatch(ItemStack::isEmpty);}
  @Override public ItemStack getItem(int index){return index>=0&&index<slots.size()?slots.get(index):ItemStack.EMPTY;}
  @Override public ItemStack removeItem(int index,int count){var out=ContainerHelper.removeItem(slots,index,count);if(!out.isEmpty()){setChanged();signal();}return out;}
  @Override public ItemStack removeItemNoUpdate(int index){return ContainerHelper.takeItem(slots,index);}
  @Override public void setItem(int index,ItemStack item){if(index>=0&&index<slots.size()){slots.set(index,item);setChanged();signal();}}
  @Override public boolean stillValid(Player p){return !isRemoved()&&level!=null&&level.getBlockEntity(getBlockPos())==this&&allow(p)&&p.distanceToSqr(getBlockPos().getCenter())<=64;}
  @Override public void clearContent(){for(int i=0;i<slots.size();i++)slots.set(i,ItemStack.EMPTY);setChanged();signal();}
  void signal(){if(level instanceof ServerLevel s)s.updateNeighbourForOutputSignal(worldPosition,getBlockState().getBlock());}
  @Override public void load(CompoundTag n){super.load(n);for(int i=0;i<slots.size();i++)slots.set(i,ItemStack.EMPTY);ContainerHelper.loadAllItems(n,slots);owner=n.hasUUID("PostalOwner")?n.getUUID("PostalOwner"):null;nickname=n.contains("PostalName",Tag.TAG_STRING)?Component.literal(n.getString("PostalName")):null;}
  @Override protected void saveAdditional(CompoundTag n){super.saveAdditional(n);ContainerHelper.saveAllItems(n,slots);if(owner!=null)n.putUUID("PostalOwner",owner);if(nickname!=null){n.putString("PostalName",nickname.getString(64));n.putString("CustomName",Component.Serializer.toJson(nickname));}}
  @Override public Component getDisplayName(){return nickname==null?getBlockState().getBlock().getName():nickname;}
 }
 static final class Inbox extends Storage {
  UUID identity=UUID.randomUUID();
  Inbox(BlockPos p,BlockState s){super(INBOX.get(),p,s,5);}
  void remember(){if(level instanceof ServerLevel s)PostalQueue.get(s).remember(this);}
  @Override void claim(Player p){super.claim(p);remember();}
  @Override void nameFrom(ItemStack item){super.nameFrom(item);remember();}
  @Override public void load(CompoundTag n){super.load(n);if(n.hasUUID("MailboxIdentity"))identity=n.getUUID("MailboxIdentity");}
  @Override protected void saveAdditional(CompoundTag n){super.saveAdditional(n);n.putUUID("MailboxIdentity",identity);}
  @Override public void onLoad(){super.onLoad();if(level instanceof ServerLevel s){Directory.get(s).put(getBlockPos());remember();PostalQueue.get(s).flush(this);setChanged();visual(true);}}
  void visual(boolean afterEject){
   if(!(level instanceof ServerLevel l))return;
   var s=getBlockState();if(!(s.getBlock() instanceof RewardMail.Mailbox))return;
   var from=s.getValue(RewardMail.Mailbox.VISUAL);
   if(from==RewardMail.MailVisual.EJECTING&&!afterEject)return;
   var to=isEmpty()?RewardMail.MailVisual.INACTIVE:RewardMail.MailVisual.HAS_MAIL;
   if(from!=to)l.setBlock(worldPosition,s.setValue(RewardMail.Mailbox.VISUAL,to),Block.UPDATE_CLIENTS);
  }
  @Override void signal(){super.signal();visual(false);}
  @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player p){return allow(p)?new PostalMenus.Box(id,inv,this,false,level instanceof ServerLevel server?PostalMenus.addresses(this,server):List.of()):null;}
  DyeColor shade(){for(var entry:COLORS.entrySet())if(getBlockState().is(entry.getValue().get()))return entry.getKey();return DyeColor.WHITE;}
  int color(){return shade().getFireworkColor();}
  boolean eject(Player p){
   if(!(level instanceof ServerLevel server)||isEmpty()||!allow(p))return false;
   var face=getBlockState().getValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING);
   var where=getBlockPos().getCenter().add(face.getStepX()*.65,.12,face.getStepZ()*.65);
   var current=getBlockState();
   server.setBlock(worldPosition,current.setValue(RewardMail.Mailbox.VISUAL,RewardMail.MailVisual.EJECTING),Block.UPDATE_CLIENTS);
   server.scheduleTick(worldPosition,current.getBlock(),6);
   for(int i=0;i<getContainerSize();i++){
    var stack=getItem(i);if(stack.isEmpty())continue;
    var output=new net.minecraft.world.entity.item.ItemEntity(server,where.x,where.y,where.z,stack.copy());
    output.setDeltaMovement(face.getStepX()*.13,.13,face.getStepZ()*.13);output.setDefaultPickUpDelay();
    if(server.addFreshEntity(output))setItem(i,ItemStack.EMPTY);
   }
   server.playSound(null,getBlockPos(),SoundEvents.ITEM_PICKUP,net.minecraft.sounds.SoundSource.BLOCKS,.5f,1.1f);return true;
  }
  boolean accept(ItemStack input){
   if(input.isEmpty())return false;
   var tryCopy=slots.stream().map(ItemStack::copy).toArray(ItemStack[]::new);
   int left=input.getCount();
   for(int i=0;i<tryCopy.length&&left>0;i++){
    var stack=tryCopy[i];if(stack.isEmpty()||!ItemStack.isSameItemSameTags(stack,input))continue;
    int add=Math.min(left,stack.getMaxStackSize()-stack.getCount());if(add>0){stack.grow(add);left-=add;}
   }
   for(int i=0;i<tryCopy.length&&left>0;i++)if(tryCopy[i].isEmpty()){
    int add=Math.min(left,input.getMaxStackSize());var parcel=input.copy();parcel.setCount(add);tryCopy[i]=parcel;left-=add;
   }
   if(left!=0)return false;
   for(int i=0;i<tryCopy.length;i++)slots.set(i,tryCopy[i]);setChanged();signal();return true;
  }
 }
 static final class Outgoing extends Storage {
  BlockPos destination;UUID destinationId;boolean powered;
  Outgoing(BlockPos p,BlockState s){super(OUTGOING.get(),p,s,10);}
  @Override public void onLoad(){super.onLoad();lid(false);}
  void lid(boolean open){
   if(level instanceof ServerLevel l&&getBlockState().is(COLLECTION.get())&&getBlockState().getValue(Collection.OPEN)!=open)
    l.setBlock(worldPosition,getBlockState().setValue(Collection.OPEN,open),Block.UPDATE_CLIENTS);
  }
  @Override public AbstractContainerMenu createMenu(int id,Inventory inv,Player p){return allow(p)?new PostalMenus.Box(id,inv,this,true,level instanceof ServerLevel server?PostalMenus.addresses(this,server):List.of()):null;}
  void select(ServerLevel sl,Player p){
   var choices=PostalQueue.get(sl).nearby(sl,getBlockPos());int previous=-1;
   for(int i=0;i<choices.size();i++)if(choices.get(i).pos().equals(destination))previous=i;
   if(choices.isEmpty()){destination=null;destinationId=null;p.displayClientMessage(Component.translatable("message.plantz.post_no_target"),true);}
   else{
    var next=choices.get((previous+1)%choices.size());destination=next.pos();destinationId=next.id();
    p.displayClientMessage(Component.translatable("message.plantz.post_target",destination.getX(),destination.getY(),destination.getZ()),true);
   }
   setChanged();
  }
  boolean send(){
   if(!(level instanceof ServerLevel l)||destination==null)return false;
   var queue=PostalQueue.get(l);
   if(destinationId==null){var active=queue.lookup(destination);if(active==null)return false;destinationId=active.id();setChanged();}
   for(int i=0;i<slots.size();i++){
    var item=slots.get(i);if(item.isEmpty())continue;
    if(!queue.dispatch(l,getBlockPos(),destination,destinationId,item).accepted())return false;
    slots.set(i,ItemStack.EMPTY);setChanged();signal();
    l.playSound(null,getBlockPos(),SoundEvents.UI_LOOM_TAKE_RESULT,net.minecraft.sounds.SoundSource.BLOCKS,.45f,1.2f);return true;
   }
   return false;
  }
  @Override public void load(CompoundTag n){super.load(n);destination=n.contains("Target",Tag.TAG_LONG)?BlockPos.of(n.getLong("Target")):null;destinationId=n.hasUUID("TargetIdentity")?n.getUUID("TargetIdentity"):null;powered=n.getBoolean("Powered");}
  @Override protected void saveAdditional(CompoundTag n){super.saveAdditional(n);if(destination!=null)n.putLong("Target",destination.asLong());if(destinationId!=null)n.putUUID("TargetIdentity",destinationId);n.putBoolean("Powered",powered);}
 }
 static final class Collection extends HorizontalDirectionalBlock implements EntityBlock,SimpleWaterloggedBlock {
  static final net.minecraft.world.level.block.state.properties.BooleanProperty WATER=BlockStateProperties.WATERLOGGED;
  static final net.minecraft.world.level.block.state.properties.BooleanProperty OPEN=BlockStateProperties.OPEN;
  Collection(){super(Properties.of().strength(2).sound(SoundType.METAL).noOcclusion());registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(WATER,false).setValue(OPEN,false));}
  @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,WATER,OPEN);}
  @Override public BlockState getStateForPlacement(BlockPlaceContext c){return defaultBlockState().setValue(FACING,c.getHorizontalDirection().getOpposite()).setValue(WATER,c.getLevel().getFluidState(c.getClickedPos()).getType()==Fluids.WATER);}
  @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new Outgoing(p,s);}
  @Override public BlockState rotate(BlockState s,Rotation rotation){return s.setValue(FACING,rotation.rotate(s.getValue(FACING)));}
  @Override public FluidState getFluidState(BlockState s){return s.getValue(WATER)?Fluids.WATER.getSource(false):super.getFluidState(s);}
  @Override public BlockState updateShape(BlockState s,Direction d,BlockState n,LevelAccessor l,BlockPos p,BlockPos np){if(s.getValue(WATER))l.scheduleTick(p,Fluids.WATER,Fluids.WATER.getTickDelay(l));return super.updateShape(s,d,n,l,p,np);}
  @Override public VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return box(1,0,1,15,16,15);}
  @Override public void setPlacedBy(Level l,BlockPos p,BlockState s,LivingEntity e,ItemStack held){if(l.getBlockEntity(p) instanceof Outgoing a&&e instanceof Player player)a.claim(player);}
  @Override public InteractionResult use(BlockState s,Level l,BlockPos p,Player player,InteractionHand h,BlockHitResult hit){
   if(!(l instanceof ServerLevel sl))return InteractionResult.SUCCESS;
   if(!(sl.getBlockEntity(p) instanceof Outgoing box)||!box.allow(player))return InteractionResult.FAIL;
   box.claim(player);
   if(player.isShiftKeyDown())box.select(sl,player);
   else if(player instanceof ServerPlayer server)box.open(server);
   return InteractionResult.CONSUME;
  }
  @Override public void onRemove(BlockState s,Level l,BlockPos p,BlockState replacement,boolean moving){if(!s.is(replacement.getBlock())&&l.getBlockEntity(p) instanceof Outgoing o){Containers.dropContents(l,p,o);l.updateNeighbourForOutputSignal(p,this);}super.onRemove(s,l,p,replacement,moving);}
  @Override public boolean hasAnalogOutputSignal(BlockState s){return true;}
  @Override public int getAnalogOutputSignal(BlockState s,Level l,BlockPos p){return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(l.getBlockEntity(p));}
  @Override public void neighborChanged(BlockState s,Level l,BlockPos p,Block changed,BlockPos from,boolean moving){
   if(l.isClientSide||!(l.getBlockEntity(p) instanceof Outgoing b))return;
   boolean powered=l.hasNeighborSignal(p);
   if(powered&&!b.powered)b.send();
   if(b.powered!=powered){b.powered=powered;b.setChanged();}
  }
 }
}

