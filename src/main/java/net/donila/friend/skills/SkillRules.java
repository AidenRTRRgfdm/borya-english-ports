package net.donila.friend.skills;

import java.util.List;

final class SkillRules {
    private record Node(String id, int tier, String previous) {
        Node(String id, int tier) {
            this(id, tier, "");
        }
    }

    // The native fight and mine screens unlock a tier by counting earlier purchases
    // and require the previous node for connected rows and explicit dependencies.
    private static final List<Node> FIGHT = List.of(
        new Node("м1", 1), new Node("м2", 2, "м1"), new Node("м3", 3, "м2"),
        new Node("м4", 4, "м3"), new Node("м5", 5, "м4"),
        new Node("б1", 1), new Node("б2", 2, "б1"), new Node("б3", 3, "б2"),
        new Node("б4", 4, "б3"), new Node("лук", 2), new Node("скелеты", 3),
        new Node("крипер", 4), new Node("размах", 2, "м1"), new Node("щит", 3),
        new Node("прыжок", 4)
    );
    private static final List<Node> MINE = List.of(
        new Node("к1", 1), new Node("к2", 2, "к1"), new Node("к3", 3, "к2"),
        new Node("к4", 4, "к3"), new Node("к5", 5, "к4"), new Node("сам", 3, "к3"),
        new Node("удача1", 3), new Node("удача2", 4, "удача1"),
        new Node("удача3", 5, "удача2"), new Node("находки", 4, "сам")
    );

    private SkillRules() {}

    private static boolean available(String branch, String id, List<Node> tree, int[] walls) {
        for (Node node : tree) {
            if (!node.id.equals(id)) continue;
            if (OpenSkills.открыт(branch, id) ||
                !node.previous.isEmpty() && !OpenSkills.открыт(branch, node.previous)) return false;
            for (int tier = 1; tier < node.tier; tier++) {
                int owned = 0;
                for (Node earlier : tree) {
                    if (earlier.tier <= tier && OpenSkills.открыт(branch, earlier.id)) owned++;
                }
                if (owned < walls[tier - 1]) return false;
            }
            return true;
        }
        return false;
    }

    static boolean purchase(String branch, String node) {
        return switch (branch) {
            case "borya" -> BoryaProgress.взять(node);
            case "fight" -> OpenSkills.бой() && available(branch, node, FIGHT, FightProgress.НУЖНО)
                && FightProgress.взять(node);
            case "mine" -> OpenSkills.шахта() && available(branch, node, MINE, MineProgress.НУЖНО)
                && MineProgress.взять(node);
            default -> false;
        };
    }
}
