// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.loot.*;
import net.minecraft.world.level.storage.loot.parameters.*;
import net.minecraft.world.phys.*;
import net.minecraft.world.phys.shapes.*;

final class RewardMail extends SavedData {
 private static final String STORE="plantz_village_mail";
 enum Kind {
  DEFAULT("default_easy"), BUCKET("bucket"), HALFTIME("halftime"), DISCO("disco_party"), DEFAULT_HARD("default_hard"), WINTER("winter"), ZOMBOWEEN("zomboween"), PIRATE("pirate"), ROBO("army"), LEAGUE("league"), BOSS_BONUS("bonus");
  final String loot;
  Kind(String loot){this.loot=loot;}
  ResourceLocation table(){return new ResourceLocation("plantz","raid/mail_reward_"+loot);}
  Component title(){return Component.translatable("event.plantz.wave."+name().toLowerCase(Locale.ROOT));}
  static Kind parse(String id){try{return valueOf(id);}catch(IllegalArgumentException e){return DEFAULT;}}
 }
 private final Map<UUID,LinkedHashMap<UUID,List<Kind>>> pending=new HashMap<>();
 // A persisted receipt makes re-adding an already delivered raid idempotent across ordinary saves.
 private final LinkedHashSet<UUID> seen=new LinkedHashSet<>();
 static RewardMail get(ServerLevel l){return l.getServer().overworld().getDataStorage().computeIfAbsent(RewardMail::load,RewardMail::new,STORE);}
 static RewardMail load(CompoundTag n){
  var box=new RewardMail();
  for(var item:n.getList("Seen",Tag.TAG_INT_ARRAY))box.seen.add(NbtUtils.loadUUID(item));
  for(var item:n.getList("Pending",Tag.TAG_COMPOUND)){
   var record=(CompoundTag)item;UUID player=record.getUUID("Player"),raid=record.getUUID("Raid");
   List<Kind> contents=new ArrayList<>();for(var k:record.getList("Waves",Tag.TAG_STRING))contents.add(Kind.parse(k.getAsString()));
   box.pending.computeIfAbsent(player,id->new LinkedHashMap<>()).put(raid,List.copyOf(contents));
  }
  return box;
 }
 @Override public CompoundTag save(CompoundTag n){
  var records=new ListTag();var receipts=new ListTag();
  for(var info:pending.entrySet())for(var packet:info.getValue().entrySet()){
   var record=new CompoundTag();record.putUUID("Player",info.getKey());record.putUUID("Raid",packet.getKey());var kinds=new ListTag();for(var kind:packet.getValue())kinds.add(StringTag.valueOf(kind.name()));record.put("Waves",kinds);records.add(record);
  }
  for(var id:seen)receipts.add(NbtUtils.createUUID(id));n.put("Pending",records);n.put("Seen",receipts);return n;
 }
 void queue(UUID owner,UUID raid,List<Kind> waves){
  if(!seen.add(raid))return;
  pending.computeIfAbsent(owner,id->new LinkedHashMap<>()).put(raid,List.copyOf(waves));
  if(seen.size()>4096){var oldest=seen.iterator();oldest.next();oldest.remove();}
  setDirty();
 }
 int count(UUID player){var mail=pending.get(player);if(mail==null)return 0;return mail.values().stream().mapToInt(List::size).sum();}
 int receive(ServerLevel l,Player p,BlockPos pos){
  var records=pending.remove(p.getUUID());if(records==null)return 0;
  setDirty();int total=0;
  for(var waveTypes:records.values())for(var kind:waveTypes){
   if(kind==Kind.DEFAULT||kind==Kind.BOSS_BONUS)for(var stack:roll(l,Vec3.atCenterOf(pos),kind))give(p,stack);
   else give(p,letter(kind));
   total++;
  }
  return total;
 }
 static List<ItemStack> roll(ServerLevel l,Vec3 at,Kind kind){var params=new LootParams.Builder(l).withParameter(LootContextParams.ORIGIN,at).create(LootContextParamSets.CHEST);return l.getServer().getLootData().getLootTable(kind.table()).getRandomItems(params);}
 private static void give(Player p,ItemStack stack){if(!p.addItem(stack))p.drop(stack,false);}
 static ItemStack letter(Kind kind){var item=new ItemStack(Plantz.REWARD_LETTER.get());item.getOrCreateTag().putString("Wave",kind.name());return item;}
 static final class Envelope extends Item {
  Envelope(){super(new Properties());}
  @Override public boolean isFoil(ItemStack stack){return true;}
  @Override public Component getName(ItemStack stack){return stack.getTag()==null?super.getName(stack):Component.translatable("item.plantz.reward_letter_kind",Kind.parse(stack.getTag().getString("Wave")).title());}
  @Override public InteractionResultHolder<ItemStack> use(Level l,Player p,InteractionHand hand){
   var item=p.getItemInHand(hand);if(item.getTag()==null||!item.getTag().contains("Wave",Tag.TAG_STRING))return InteractionResultHolder.pass(item);
   if(l instanceof ServerLevel level){
    var stacks=roll(level,p.position(),Kind.parse(item.getTag().getString("Wave")));
    item.shrink(1);for(var loot:stacks)give(p,loot);p.playNotifySound(net.minecraft.sounds.SoundEvents.UI_LOOM_SELECT_PATTERN,net.minecraft.sounds.SoundSource.PLAYERS,.75f,1);
   }
   return InteractionResultHolder.sidedSuccess(item,l.isClientSide);
  }
 }
 enum MailVisual implements net.minecraft.util.StringRepresentable {
  INACTIVE("inactive"),HAS_MAIL("has_mail"),EJECTING("ejecting");
  final String id;MailVisual(String id){this.id=id;}@Override public String getSerializedName(){return id;}
 }
 static final class Mailbox extends HorizontalDirectionalBlock implements net.minecraft.world.level.block.EntityBlock {
  static final net.minecraft.world.level.block.state.properties.EnumProperty<MailVisual> VISUAL=net.minecraft.world.level.block.state.properties.EnumProperty.create("mailbox_state",MailVisual.class);
  @Override public void tick(BlockState s,ServerLevel level,BlockPos p,net.minecraft.util.RandomSource rng){
   if(level.getBlockEntity(p) instanceof Postal.Inbox box){PostalQueue.get(level).flush(box);box.visual(true);}
  }
  @Override public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(BlockPos p,BlockState state){return new Postal.Inbox(p,state);}
  @Override public void setPlacedBy(Level l,BlockPos p,BlockState state,net.minecraft.world.entity.LivingEntity holder,ItemStack placed){
   if(l.getBlockEntity(p) instanceof Postal.Inbox postal){postal.nameFrom(placed);if(holder instanceof Player player)postal.claim(player);}
  }
  @Override public void onRemove(BlockState state,Level l,BlockPos p,BlockState newState,boolean moving){
   if(!state.is(newState.getBlock())&&l instanceof ServerLevel server){
    if(l.getBlockEntity(p) instanceof Postal.Inbox box){
     net.minecraft.world.Containers.dropContents(l,p,box);
     PostalQueue.get(server).remove(server,p,box.identity);
    }
    Postal.Directory.get(server).remove(p);server.updateNeighbourForOutputSignal(p,this);
   }
   super.onRemove(state,l,p,newState,moving);
  }
  @Override public boolean hasAnalogOutputSignal(BlockState state){return true;}
  @Override public int getAnalogOutputSignal(BlockState state,Level level,BlockPos p){return net.minecraft.world.inventory.AbstractContainerMenu.getRedstoneSignalFromBlockEntity(level.getBlockEntity(p));}
  Mailbox(){super(Properties.of().strength(2).sound(SoundType.METAL).noOcclusion());registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(VISUAL,MailVisual.INACTIVE));}
  @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder){builder.add(FACING,VISUAL);}
  @Override public BlockState getStateForPlacement(BlockPlaceContext c){return defaultBlockState().setValue(FACING,c.getHorizontalDirection().getOpposite());}
  @Override public BlockState rotate(BlockState state,Rotation direction){return state.setValue(FACING,direction.rotate(state.getValue(FACING)));}
  @Override public BlockState mirror(BlockState state,Mirror mirror){return rotate(state,mirror.getRotation(state.getValue(FACING)));}
  @Override public VoxelShape getShape(BlockState state,BlockGetter l,BlockPos p,CollisionContext c){return state.getValue(FACING).getAxis()==Direction.Axis.X?box(2,0,4,14,11,12):box(4,0,2,12,11,14);}
  @Override public InteractionResult use(BlockState state,Level l,BlockPos pos,Player p,InteractionHand h,BlockHitResult hit){
   if(l instanceof ServerLevel s){int delivered=get(s).receive(s,p,pos);p.displayClientMessage(delivered>0?Component.translatable("message.plantz.mail_redeemed",delivered):Component.translatable("message.plantz.mail_empty"),true);
    if(delivered>0)s.playSound(null,pos,net.minecraft.sounds.SoundEvents.IRON_TRAPDOOR_OPEN,net.minecraft.sounds.SoundSource.BLOCKS,.75f,1.2f);
    if(s.getBlockEntity(pos) instanceof Postal.Inbox inbox&&inbox.allow(p)){
     inbox.claim(p);if(delivered==0&&p instanceof ServerPlayer sp&&(p.isShiftKeyDown()||!inbox.eject(p)))inbox.open(sp);
    }}

   return InteractionResult.sidedSuccess(l.isClientSide);
  }
 }
}