// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import java.time.LocalDate;
import java.time.MonthDay;
import java.time.temporal.ChronoUnit;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.registries.ForgeRegistries;

/** Native rendition of pinned upstream WaveType and BossType. ZOMBOSS upstream has zero weight and an empty roster. */
final class RaidPlans {
 enum Actor {
  BROWN("browncoat"), PAPER("newspaper_zombie"), ALL_STAR("all_star"), IMP("imp"), DISCO("disco_zombie"), SLIDE("electric_slide"),
  TUNNELER("digger_zombie"), GRAVE("grave_digger"), YETI("zombie_yeti"), ZOMBAT("zombat"), BARON("baron_von_bats"),
  PIRATE("pirate_captain"), GHOST("pirate_captain_ghost"), GIANT("gargantuar"),
  ENGINEER("engineer_zombie"), SOLDIER("soldier_zombie"), DRONE("zombie_drone"), ROBO("robo_zombie"), BRAINZ("super_brainz");
  final ResourceLocation id;
  Actor(String path){id=new ResourceLocation("plantz",path);}
  boolean registered(){return ForgeRegistries.ENTITY_TYPES.containsKey(id);}
  Zombie create(ServerLevel level){
   var type=ForgeRegistries.ENTITY_TYPES.getValue(id);
   return type!=null&&type.create(level) instanceof Zombie z?z:null;
  }
 }
 record Cohort(Actor actor,int count,RaidBook.BossKind boss){}
 static boolean halloween(LocalDate now){
  long days=ChronoUnit.DAYS.between(now,MonthDay.of(10,31).atYear(now.getYear()));
  return days>=-1&&days<=14;
 }
 static double weight(RewardMail.Kind type,int wave,float omen,boolean credits,boolean halloween){
  return switch(type){
   case DEFAULT -> credits?1.2:1.75;
   case BUCKET -> wave<=4?.11+omen*.02:0;
   case HALFTIME -> wave>=2&&wave<=6?.11+omen*.04:0;
   case DISCO -> wave>=4&&wave<=15?.08+omen*.03:0;
   case WINTER -> wave>=5&&wave<=9&&Actor.YETI.registered()?.12+omen*.04+(credits?.03:0):0;
   case ZOMBOWEEN -> wave>=4&&wave<=11&&halloween&&Actor.ZOMBAT.registered()?1:0;
   case PIRATE -> wave>=9&&wave<=15&&Actor.PIRATE.registered()?.13+omen*.05+(credits?.08:0):0;
   case ROBO -> wave>=10&&wave<=16&&credits&&Actor.ROBO.registered()?.2+omen*.05:0;
   case LEAGUE -> wave>=12&&wave<=20&&credits&&Actor.BRAINZ.registered()?.2+omen*.05:0;
   default -> 0;
  };
 }
 static RewardMail.Kind choose(RandomSource random,int wave,float omen,boolean credits,boolean halloween){
  // Use upstream order. Each entry is weighted exactly once, and no seasonal/credit weight enters outside its valid range.
  var themes=Order.THEMES;
  double sum=0;for(var theme:themes)sum+=weight(theme,wave,omen,credits,halloween);
  double roll=random.nextDouble()*sum;
  for(var theme:themes){roll-=weight(theme,wave,omen,credits,halloween);if(roll<0)return theme;}
  return RewardMail.Kind.DEFAULT;
 }
 private static final class Order {
  static final List<RewardMail.Kind> THEMES=List.of(RewardMail.Kind.DEFAULT,RewardMail.Kind.BUCKET,RewardMail.Kind.HALFTIME,RewardMail.Kind.DISCO,
    RewardMail.Kind.WINTER,RewardMail.Kind.ZOMBOWEEN,RewardMail.Kind.PIRATE,RewardMail.Kind.ROBO,RewardMail.Kind.LEAGUE);
 }
 static double bossWeight(RaidBook.BossKind boss,int wave,RewardMail.Kind theme){
  boolean normal=theme==RewardMail.Kind.DEFAULT;
  return switch(boss){
   case ALL_STAR -> wave>=1&&wave<=7?1:0;
   case BARON -> wave>=6&&wave<=18&&(normal||theme==RewardMail.Kind.ZOMBOWEEN)&&Actor.BARON.registered()?2:0;
   case BOOGALOO -> wave>=6&&wave<=18&&(normal||theme==RewardMail.Kind.DISCO)?1.5:0;
   case GARGANTUAR -> wave>=9&&wave<=30&&(normal||theme==RewardMail.Kind.PIRATE)?3:0;
   case GENERAL -> wave>=10&&(normal||theme==RewardMail.Kind.ROBO)&&Actor.ROBO.registered()?1:0;
   default -> 0;
  };
 }
 static RaidBook.BossKind pickBossType(RandomSource random,int wave,RewardMail.Kind kind){
  var all=RaidBook.BossKind.values();
  double sum=0;for(var boss:all)sum+=bossWeight(boss,wave,kind);
  double roll=random.nextDouble()*sum;
  for(var boss:all){roll-=bossWeight(boss,wave,kind);if(roll<0)return boss;}
  return RaidBook.BossKind.NONE;
 }
 static List<Cohort> roster(RandomSource r,int wave,RewardMail.Kind kind,float omen,boolean credits,RaidBook.BossKind boss){
  var b=new Builder(r,omen,credits);
  switch(kind){
  case BUCKET -> b.add(Actor.BROWN,5+wave*1.6,3).add(Actor.PAPER,1+wave*.7,1);
  case HALFTIME -> b.add(Actor.BROWN,6+wave*.9,3).add(Actor.ALL_STAR,2.5+(wave-2)*.6,2,10).add(Actor.IMP,3+(wave-2)*.8,1);
  case DISCO -> {
   b.add(Actor.BROWN,6.5+wave*1.4,5).add(Actor.IMP,3+wave*.75,3);
   if(wave>2)b.add(Actor.DISCO,.4+(wave-2)*.35,0);
   if(wave>7)b.add(Actor.SLIDE,.3+wave*.2,0,3);
  }
  case WINTER -> b.add(Actor.BROWN,5+wave*.9,5).add(Actor.IMP,2+wave*.7,2).add(Actor.YETI,1+(wave-4)*.3,1).digger(wave);
  case ZOMBOWEEN -> {
   b.add(Actor.BROWN,6.25+wave*.9,5).add(Actor.IMP,1+wave*.4,0,5).add(Actor.ZOMBAT,1.4+wave*.8,2).add(Actor.GRAVE,.5+wave*.35,1);
   if(r.nextFloat()<.4){if(wave>7)b.add(Actor.BRAINZ,.4+(wave-7)*.3,0,2);}else if(wave>6)b.add(Actor.GHOST,.55+(wave-6)*.4,0,6);
  }
  case PIRATE -> {
   b.add(Actor.BROWN,6.5+wave*1.4,5).add(Actor.IMP,3+wave*.6,2);
   if(credits)b.add(Actor.PIRATE,1+wave*.4,1);else if(wave>10)b.fixed(Actor.PIRATE,1);
   b.digger(wave);
  }
  case ROBO -> b.add(Actor.BROWN,.7+wave*1.2,2).add(Actor.DRONE,2+wave*.9,2,10).add(Actor.ENGINEER,.6+wave*.45,1).add(Actor.SOLDIER,2+wave*.6,1).add(Actor.ROBO,.3+wave*.2,0,4);
  case LEAGUE -> b.add(Actor.BROWN,4+wave*1.5,5).add(Actor.BRAINZ,1+wave*.3,3);
  default -> {
   b.add(Actor.BROWN,Math.pow(7d*wave,.7),3).add(Actor.PAPER,wave*.5,0);
   if(wave>3)b.add(Actor.TUNNELER,.7+(wave-3)*.4,0);
   if(wave>4)b.add(Actor.IMP,.7+(wave-4)*.7,0);
   if(wave>5)b.add(Actor.ALL_STAR,.5+(wave-5)*.5,0).add(Actor.DISCO,.8+(wave-7)*.35,0);
   if(wave>7)b.add(Actor.ENGINEER,1+(wave-7)*.4,0,Integer.MAX_VALUE,true);
   if(credits&&wave>10)b.add(Actor.SOLDIER,1+(wave-10)*.4,0);
   if(r.nextFloat()<.4){if(wave>15)b.add(Actor.BRAINZ,.3+(wave-15)*.3,0,2);}else if(wave>16)b.add(Actor.ROBO,.3+(wave-16)*.3,0,2);
   b.digger(wave);
  }
  }
  switch(boss){
   case NONE -> {}
   case ALL_STAR -> b.boss(Actor.ALL_STAR,wave,3,boss);
   case BARON -> b.boss(Actor.BARON,wave,6,boss);
   case BOOGALOO -> b.boss(Actor.SLIDE,wave,6,boss);
   case GARGANTUAR -> b.boss(Actor.GIANT,wave,7.5,boss);
   case GENERAL -> b.boss(Actor.ROBO,wave,6.5,boss);
  }
  return List.copyOf(b.out);
 }
 private static final class Builder {
  final List<Cohort> out=new ArrayList<>();final RandomSource random;final float omen;final boolean credits;
  Builder(RandomSource random,float omen,boolean credits){this.random=random;this.omen=omen;this.credits=credits;}
  Builder add(Actor type,double base,int minimum){return add(type,base,minimum,Integer.MAX_VALUE);}
  Builder add(Actor type,double base,int minimum,int maximum){return add(type,base,minimum,maximum,credits);}
  Builder add(Actor type,double base,int minimum,int maximum,boolean postCredits){
   double raw=Math.max(0,base)*(1+(omen-1)*.002)*(postCredits?1.2:1);
   return fixed(type,Math.min(maximum,Math.max(minimum,(int)Math.ceil(raw*(.85+random.nextDouble()*.3)))));
  }
  Builder fixed(Actor type,int n){if(n>0&&type.registered())out.add(new Cohort(type,n,RaidBook.BossKind.NONE));return this;}
  void digger(int wave){if(wave>4&&random.nextFloat()<.175)fixed(Actor.GRAVE,1);}
  void boss(Actor type,int wave,double divisor,RaidBook.BossKind boss){if(type.registered())out.add(new Cohort(type,Math.max(1,(int)(wave/divisor)),boss));}
 }
}
