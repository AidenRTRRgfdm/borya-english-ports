import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import net.fabricmc.mappingio.MappingReader;
import net.fabricmc.mappingio.adapter.MappingNsRenamer;
import net.fabricmc.mappingio.adapter.MappingSourceNsSwitch;
import net.fabricmc.mappingio.format.tiny.Tiny2FileWriter;
import net.fabricmc.mappingio.tree.MemoryMappingTree;

/** Combine Fabric intermediary and Mojang's official names through the game's obfuscated names. */
class JoinMappings {
    public static void main(String[] args) throws Exception {
        var mappings = new MemoryMappingTree();
        MappingReader.read(Path.of(args[0]), mappings);
        var official = new MappingSourceNsSwitch(mappings, "official");
        var renamer = new MappingNsRenamer(official, Map.of("source", "named", "target", "official"));
        MappingReader.read(Path.of(args[1]), renamer);
        try (var writer = new Tiny2FileWriter(Files.newBufferedWriter(Path.of(args[2])), false)) {
            mappings.accept(writer);
        }
    }
}
