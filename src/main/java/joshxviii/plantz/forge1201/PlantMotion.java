// SPDX-License-Identifier: MPL-2.0
package joshxviii.plantz.forge1201;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;

/** Server timeline. Client render classes must never be resolved from this class. */
final class PlantMotion {
    static final int NORMAL=1, BUTTER=2, UPPERCUT=3, BITE=4, HIDE=5, RISE=6, DIG=7, CHEW=8;
    private int pendingId=-1;
    private long release;
    private LivingEntity focus;
    private long followUntil;

    void begin(Plantz.Plant p,int kind){
        p.animation(kind,p.level().getGameTime());
    }

    void cancel(Plantz.Plant p){
        if(pendingId!=-1)p.animation(0,-1);
        pendingId=-1;
        focus=null;
    }

    void update(Plantz.Plant p){
        boolean sleeping=p.getType()==Plantz.FLOWER.get()?!p.level().isDay():
            (RosterPlants.night(p)||p.getType()==GardenRoster.SEA.get())&&!ExtraPlants.awake(p);
        p.sleep(sleeping);
        if(sleeping){cancel(p);return;}
        if(focus!=null){
            if(!focus.isAlive()||focus.level()!=p.level()||p.level().getGameTime()>followUntil)focus=null;
            else aim(p,focus);
        }
    }

    void aim(Plantz.Plant p, LivingEntity t){
        double dx=t.getX()-p.getX(),dz=t.getZ()-p.getZ();
        double d=Math.hypot(dx,dz);
        if(d<.001)return;
        float yaw=(float)Math.toDegrees(Math.atan2(-dx,dz));
        float pitch=(float)-Math.toDegrees(Math.atan2(t.getY(.5)-p.getY(.75),d));
        p.aim(yaw,Mth.clamp(pitch,-45f,45f));
    }

    // The windup consumes the last ticks of the existing cooldown.
    boolean search(Plantz.Plant p,int delay){
        int before=p.actionTicks;
        if(before>0)p.actionTicks--;
        if(pendingId!=-1)return true;
        if(before>delay)return false;
        return p.getType()==GardenRoster.SEA.get() || (p.tickCount+delay)%3==0;
    }

    // Prefer a still valid locked target through release. Entries have already
    // been filtered by the plant's actual range and visibility rules.
    boolean locked(LivingEntity candidate){
        return candidate.getId()==pendingId;
    }

    boolean ready(Plantz.Plant p,LivingEntity target,int delay){
        if(target==null){cancel(p);return false;}
        long now=p.level().getGameTime();
        if(pendingId!=target.getId()){
            var k=RosterPlants.byType.get(p.getType());
            int kind=NORMAL;
            if(k==RosterPlants.Kind.KERNEL&&p.getRandom().nextFloat()<.25f)kind=BUTTER;
            if(k==RosterPlants.Kind.CHOY&&p.getRandom().nextFloat()<.23f)kind=UPPERCUT;
            if(k==RosterPlants.Kind.CHOMPER)kind=BITE;
            pendingId=target.getId();
            release=now+delay;
            begin(p,kind);
        }
        focus=target;followUntil=now+20;
        aim(p,target);
        if(now<release)return false;
        pendingId=-1;
        return true;
    }

    // Do not spawn on the far side of a close target or through an adjacent wall.
    static Vec3 origin(Plantz.Plant p,LivingEntity t,double forward,double height){
        var base=p.position().add(0,height,0);
        var diff=t.position().subtract(p.position()).multiply(1,0,1);
        var end=base.add(diff.normalize().scale(Math.min(forward,Math.max(0,diff.length()-.35))));
        var level=p.level();
        var hit=level.clip(new net.minecraft.world.level.ClipContext(p.getEyePosition(),end,
            net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,p));
        return hit.getType()==net.minecraft.world.phys.HitResult.Type.MISS?end:p.getEyePosition();
    }
}

