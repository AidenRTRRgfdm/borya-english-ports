package net.donila.friend.extra;

import com.google.gson.Gson;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.WeakHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public final class Dialogue {
    public record Line(String id, String topic, String text, List<String> triggers, String mood) {}

    private static final Map<String, Line> lines = new TreeMap<>();
    private static final Map<String, List<Line>> byTrigger = new HashMap<>();
    private static final Set<Identifier> observedEntities = new HashSet<>();
    private static final Set<Identifier> observedBabies = new HashSet<>();
    private static final Map<BoryaEntity, History> histories = new WeakHashMap<>();
    private static final TagKey<Structure> campTag = TagKey.create(Registries.STRUCTURE, Identifier.withDefaultNamespace("abandoned_camp"));
    private static final Map<String, String> nativeMoods = Map.of(
        "calm", "спокойно", "joy", "радость", "fear", "испуг",
        "question", "вопрос", "grumble", "ворчит", "angry", "злой");

    private static final class History {
        long next;
        final Map<String, Long> topics = new HashMap<>();
    }

    public static void register() {
        var data = Objects.requireNonNull(Dialogue.class.getResourceAsStream("/assets/mcfriend/dialogue.json"));
        try (var reader = new InputStreamReader(data, StandardCharsets.UTF_8)) {
            for (Line line : new Gson().fromJson(reader, Line[].class)) {
                lines.put(line.id(), line);
                for (String trigger : line.triggers()) {
                    byTrigger.computeIfAbsent(trigger, unused -> new ArrayList<>()).add(line);
                    if (trigger.startsWith("entity:")) observedEntities.add(Identifier.withDefaultNamespace(trigger.substring(7)));
                    if (trigger.startsWith("baby:")) observedBabies.add(Identifier.withDefaultNamespace(trigger.substring(5)));
                }
            }
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    public static Set<String> ids() {
        return Collections.unmodifiableSet(lines.keySet());
    }

    public static boolean speak(BoryaEntity cat, String id) {
        Line line = lines.get(id);
        if (line == null || !(cat.level() instanceof ServerLevel)) return false;
        String mood = line.mood() == null ? "calm" : line.mood();
        cat.bubble().сказать(line.text(), nativeMoods.getOrDefault(mood, "спокойно"));
        return true;
    }

    private static void add(Set<String> contexts, String kind, Identifier id) {
        if (id != null && id.getNamespace().equals("minecraft")) contexts.add(kind + ":" + id.getPath());
    }

    public static void observe(BoryaEntity cat) {
        if (!(cat.level() instanceof ServerLevel level) || cat.tickCount % 40 != 0 || cat.погиб() || cat.bubble().говорит()) return;
        Player player = level.getNearestPlayer(cat.getX(), cat.getY(), cat.getZ(), 16.0,
            entity -> entity.isAlive() && !entity.isSpectator());
        if (player == null) return;
        long now = level.getGameTime();
        History history = histories.computeIfAbsent(cat, unused -> new History());
        if (now < history.next) return;

        Set<String> contexts = new LinkedHashSet<>();
        var mount = player.getVehicle();
        if (mount != null) add(contexts, "riding", BuiltInRegistries.ENTITY_TYPE.getKey(mount.getType()));
        if (byTrigger.containsKey("structure:abandoned_camp")
                && level.structureManager().getStructureWithPieceAt(player.blockPosition(), campTag).isValid()) {
            contexts.add("structure:abandoned_camp");
        }
        add(contexts, "item", BuiltInRegistries.ITEM.getKey(player.getMainHandItem().getItem()));
        add(contexts, "item", BuiltInRegistries.ITEM.getKey(player.getOffhandItem().getItem()));
        for (var entity : level.getEntities(cat, cat.getBoundingBox().inflate(10.0))) {
            Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
            boolean matchesEntity = observedEntities.contains(id);
            boolean matchesBaby = observedBabies.contains(id) && entity instanceof LivingEntity living && living.isBaby();
            if ((!matchesEntity && !matchesBaby) || !entity.isAlive() || !cat.hasLineOfSight(entity)) continue;
            if (matchesBaby) add(contexts, "baby", id);
            if (matchesEntity) add(contexts, "entity", id);
        }
        var hit = player.pick(8.0, 1.0F, false);
        if (hit instanceof BlockHitResult block && hit.getType() == HitResult.Type.BLOCK) {
            add(contexts, "block", BuiltInRegistries.BLOCK.getKey(level.getBlockState(block.getBlockPos()).getBlock()));
        }
        BlockPos pos = cat.blockPosition();
        for (BlockPos near : BlockPos.betweenClosed(pos.offset(-2, -1, -2), pos.offset(2, 1, 2))) {
            add(contexts, "block", BuiltInRegistries.BLOCK.getKey(level.getBlockState(near).getBlock()));
        }
        level.getBiome(pos).unwrapKey().ifPresent(key -> add(contexts, "biome", key.identifier()));

        for (String context : contexts) {
            var options = byTrigger.get(context);
            if (options == null) continue;
            var available = options.stream().filter(line -> now >= history.topics.getOrDefault(line.topic(), 0L)).toList();
            if (available.isEmpty()) continue;
            Line line = available.get(level.getRandom().nextInt(available.size()));
            if (speak(cat, line.id()) && cat.bubble().говорит()) {
                history.next = now + 900;
                history.topics.put(line.topic(), now + 12000);
            }
            break;
        }
    }
}
