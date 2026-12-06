package net.donila.friend.extra;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import java.util.*;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.*;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.Vec3;
import static net.minecraft.commands.Commands.*;

public final class ExtraCommands {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher,registries,environment) -> {
            var waypoints=literal("waypoint")
                .then(literal("list").executes(c -> waypoint(c,"list")));
            for (String action : List.of("save","send","remove")) {
                var name=argument("name",StringArgumentType.word());
                if(!action.equals("save")) name.suggests((c,b) -> SharedSuggestionProvider.suggest(
                    c.getSource().getLevel().getDataStorage().computeIfAbsent(Waypoints.TYPE).places.keySet(),b));
                waypoints.then(literal(action).then(name.executes(c->waypoint(c,action))));
            }
            var preview=literal("preview").then(argument("line",StringArgumentType.word())
                .suggests((c,b)->SharedSuggestionProvider.suggest(Dialogue.ids(),b))
                .executes(c -> {
                    var cat=nearest(c.getSource()); String line=StringArgumentType.getString(c,"line");
                    if(cat==null) return fail(c.getSource(),"No story Borya is loaded in this dimension.");
                    if(!Dialogue.speak(cat,line)) return fail(c.getSource(),"Unknown dialogue line for this Minecraft version.");
                    return success(c.getSource(),"Requested Borya’s dialogue: "+line+".",1);
                }));
            var fun=literal("fun").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(literal("crowd").executes(c->crowd(c.getSource(),12,null))
                    .then(argument("count",IntegerArgumentType.integer(1,48)).executes(c->crowd(c.getSource(),IntegerArgumentType.getInteger(c,"count"),null))
                        .then(argument("group",StringArgumentType.word()).executes(c -> crowd(c.getSource(),IntegerArgumentType.getInteger(c,"count"),StringArgumentType.getString(c,"group"))))))
                .then(literal("fight").then(argument("fighters",EntityArgument.entities())
                    .then(argument("targets",EntityArgument.entities()).executes(c -> {
                        var source=c.getSource();
                        var fighters=EntityArgument.getEntities(c,"fighters").stream().filter(FunBorya.class::isInstance)
                            .map(FunBorya.class::cast).filter(e->e.level()==source.getLevel()&&e.isAlive()).toList();
                        var targets=EntityArgument.getEntities(c,"targets").stream().filter(LivingEntity.class::isInstance)
                            .map(LivingEntity.class::cast).filter(e->e.level()==source.getLevel() && e.isAlive()).toList();
                        int assigned=0;
                        for (var actor : fighters) {
                            var options=targets.stream().filter(t -> t!=actor && actor.canAttack(t)).toList();
                            if(options.isEmpty()) continue;
                            var opponent=options.get(assigned%options.size());
                            actor.setTarget(opponent);
                            if(opponent instanceof FunBorya other && !fighters.contains(other) && other.getTarget()==null)
                                other.setTarget(actor);
                            assigned++;
                        }
                        return assigned==0 ? fail(source,"Select a fun Borya and a different attackable target in this dimension.")
                            : success(source,"Assigned fighting targets to "+assigned+" fun Boryas.",assigned);
                    }))))
                .then(literal("ceasefire").executes(c -> {
                    int count=0;
                    for(var actor : c.getSource().getLevel().getEntities(FunBorya.TYPE, e -> e.getTarget()!=null)) {
                        actor.setTarget(null); actor.getNavigation().stop(); count++;
                    }
                    return success(c.getSource(),"Stopped "+count+" fun Boryas.",count);
                }))
                .then(literal("clear").executes(c -> {
                    var actors=c.getSource().getLevel().getEntities(FunBorya.TYPE, Entity::isAlive);
                    actors.forEach(Entity::discard);
                    return success(c.getSource(),"Cleared "+actors.size()+" fun Boryas.",actors.size());
                }));
            dispatcher.register(literal("borya").then(literal("admin").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(waypoints).then(literal("dialogue").then(preview)).then(literal("voice").then(preview))).then(fun));
        });
    }
    private static BoryaEntity nearest(CommandSourceStack source) {
        return source.getLevel().getEntities(ModEntities.BORYA,Entity::isAlive).stream()
            .min(Comparator.comparingDouble(e -> e.distanceToSqr(source.getPosition()))).orElse(null);
    }
    private static int success(CommandSourceStack source,String text,int n) {
        source.sendSuccess(() -> Component.literal(text),false);return n;
    }
    private static int fail(CommandSourceStack source,String text) { source.sendFailure(Component.literal(text));return 0; }
    private static int waypoint(CommandContext<CommandSourceStack> c,String action) {
        var source=c.getSource(); var level=source.getLevel(); var db=level.getDataStorage().computeIfAbsent(Waypoints.TYPE);
        if(action.equals("list")) return success(source,db.places.isEmpty()?"No waypoints in this dimension.":String.join(", ",db.places.keySet()),db.places.size());
        String name=StringArgumentType.getString(c,"name");
        if(!name.matches("[A-Za-z0-9_-]{1,32}")) return fail(source,"Use 1–32 letters, digits, hyphens or underscores.");
        if(action.equals("save")) {
            if(db.places.containsKey(name)) return fail(source,"That waypoint already exists.");
            db.places.put(name,BlockPos.containing(source.getPosition()));db.setDirty();
            return success(source,"Saved "+name+" in this dimension.",1);
        }
        var pos=db.places.get(name);
        if(pos==null) return fail(source,"No waypoint named "+name+" in this dimension.");
        if(action.equals("remove")) { db.places.remove(name);db.setDirty();return success(source,"Removed "+name+".",1); }
        var cat=nearest(source); if(cat==null) return fail(source,"No story Borya is loaded in this dimension.");
        var dest=Vec3.atBottomCenterOf(pos);
        if(!level.getWorldBorder().isWithinBounds(pos) || !level.noCollision(cat,cat.getBoundingBox().move(dest.subtract(cat.position()))))
            return fail(source,"Borya cannot fit at this waypoint.");
        if(!cat.teleportTo(level,dest.x,dest.y,dest.z,Set.of(),cat.getYRot(),cat.getXRot(),false)) return fail(source,"Borya could not teleport.");
        cat.getNavigation().stop();return success(source,"Sent Borya to "+name+".",1);
    }
    private static int crowd(CommandSourceStack source,int count,String group) {
        if(group!=null && !group.matches("[a-z0-9_]{1,24}")) return fail(source,"Use 1–24 lowercase letters, digits or underscores for a group.");
        var level=source.getLevel();var center=source.getPosition();
        int room=96-level.getEntities(FunBorya.TYPE,Entity::isAlive).size(), spawned=0;
        for(int i=0;i<Math.min(room,count);i++) {
            double angle=i*2.39996323, radius=1.6+0.75*Math.sqrt(i);
            var actor=FunBorya.TYPE.create(level,EntitySpawnReason.COMMAND); if(actor==null) continue;
            var at=BlockPos.containing(center.x+radius*Math.cos(angle),center.y,center.z+radius*Math.sin(angle));
            boolean fits=false;
            for(int dy : new int[]{0,1,-1,2,-2}) {
                var feet=at.offset(0,dy,0);
                if(!level.getWorldBorder().isWithinBounds(feet) || level.getBlockState(feet.below()).getCollisionShape(level,feet.below()).isEmpty()) continue;
                actor.snapTo(Vec3.atBottomCenterOf(feet)); if(level.noCollision(actor)) {fits=true;break;}
            }
            if(fits) {
                if(group!=null) actor.addTag("borya_"+group);
                if(level.addFreshEntity(actor)) spawned++;
            }
        }
        return spawned==0 ? fail(source,"No room to spawn a crowd here.")
            : success(source,"Spawned "+spawned+" fun Boryas"+(group==null?"":" tagged borya_"+group)+" for two minutes.",spawned);
    }
}
