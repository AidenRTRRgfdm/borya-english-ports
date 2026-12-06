package net.donila.friend.extra;

import com.google.gson.Gson;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.*;

public final class Dialogue {
    public record Line(String id, String topic, String text, List<String> triggers) {}
    private static final Map<String,Line> lines = new TreeMap<>();
    private static final Map<String,List<Line>> byTrigger = new HashMap<>();
    private static final Map<String,SoundEvent> audio = new HashMap<>();
    private static final Map<BoryaEntity,History> histories = new WeakHashMap<>();
    private static final class History { long next; final Map<String,Long> topics = new HashMap<>(); }
    public static void register() {
        try (var in = new InputStreamReader(Objects.requireNonNull(Dialogue.class.getResourceAsStream("/assets/mcfriend/dialogue.json")), StandardCharsets.UTF_8)) {
            for (Line line : new Gson().fromJson(in, Line[].class)) {
                lines.put(line.id(),line);
                for (String t : line.triggers()) byTrigger.computeIfAbsent(t,k->new ArrayList<>()).add(line);
                var key = McFriend.id("dialogue."+line.id());
                audio.put(line.id(), Registry.register(BuiltInRegistries.SOUND_EVENT,key,SoundEvent.createVariableRangeEvent(key)));
            }
        } catch(IOException ex) { throw new UncheckedIOException(ex); }
    }
    public static Set<String> ids() { return Collections.unmodifiableSet(lines.keySet()); }
    public static boolean speak(BoryaEntity cat, String id) {
        var line=lines.get(id);
        if (line==null || !(cat.level() instanceof ServerLevel level)) return false;
        cat.bubble().сказать(line.text(),"spoken_english");
        level.playSound(null,cat.getX(),cat.getY(),cat.getZ(),audio.get(id),SoundSource.NEUTRAL,0.9f,1f);
        return true;
    }
    private static void add(Set<String> contexts,String kind,net.minecraft.resources.Identifier key) {
        if (key != null && key.getNamespace().equals("minecraft")) contexts.add(kind+":"+key.getPath());
    }
    public static void observe(BoryaEntity cat) {
        if (!(cat.level() instanceof ServerLevel level) || cat.tickCount % 40 != 0 || cat.погиб() || cat.bubble().говорит()) return;
        Player player = level.getNearestPlayer(cat,16.0);
        if (player==null || player.isSpectator()) return;
        long now=level.getGameTime();
        History h=histories.computeIfAbsent(cat,k->new History());
        if (now<h.next) return;
        Set<String> contexts = new LinkedHashSet<>();
        add(contexts,"item",BuiltInRegistries.ITEM.getKey(player.getMainHandItem().getItem()));
        add(contexts,"item",BuiltInRegistries.ITEM.getKey(player.getOffhandItem().getItem()));
        for (var mob : level.getEntitiesOfClass(LivingEntity.class,cat.getBoundingBox().inflate(10),
                other -> other!=cat && other.isAlive() && cat.hasLineOfSight(other))) {
            var key=BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());
            if(mob.isBaby()) add(contexts,"baby",key);
            add(contexts,"entity",key);
        }
        var hit=player.pick(8.0,1f,false);
        if(hit instanceof BlockHitResult block && hit.getType()==HitResult.Type.BLOCK)
            add(contexts,"block",BuiltInRegistries.BLOCK.getKey(level.getBlockState(block.getBlockPos()).getBlock()));
        BlockPos pos=cat.blockPosition();
        for (BlockPos near : BlockPos.betweenClosed(pos.offset(-2,-1,-2),pos.offset(2,1,2)))
            add(contexts,"block",BuiltInRegistries.BLOCK.getKey(level.getBlockState(near).getBlock()));
        level.getBiome(pos).unwrapKey().ifPresent(key -> add(contexts,"biome",key.identifier()));
        for(String context : contexts) {
            var options=byTrigger.get(context); if(options==null) continue;
            var available=options.stream().filter(l->now>=h.topics.getOrDefault(l.topic(),0L)).toList();
            if(available.isEmpty()) continue;
            Line line=available.get(level.getRandom().nextInt(available.size()));
            if(speak(cat,line.id())) { h.next=now+900; h.topics.put(line.topic(),now+12000); }
            break;
        }
    }
}
