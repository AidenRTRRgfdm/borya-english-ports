package net.donila.friend.client.wheel;

import net.donila.friend.client.LocalPlaySession;
import net.donila.friend.client.skills.SkillsScreen;
import net.donila.friend.platform.ClientOnly;
import net.donila.friend.wheel.Wheel;
import net.donila.friend.wheel.WheelAsk;
import net.donila.friend.wheel.WheelPick;
import net.donila.friend.wheel.WheelShow;
import net.minecraft.client.Minecraft;

@ClientOnly
public final class LocalWheel {
    private LocalWheel() {}

    public static void register() {
        Wheel.setLocalReply((player, response) ->
            LocalPlaySession.deliver(player, client -> show(client, response)));
        ClientBoryaHighlight.register();
    }

    public static void ask(WheelAsk request) {
        LocalPlaySession.send(request, player -> Wheel.открыть(player, request));
    }

    public static void pick(WheelPick choice) {
        LocalPlaySession.send(choice, player -> Wheel.выбрал(player, choice));
    }

    public static void show(Minecraft client, WheelShow response) {
        var screen = client.screen;
        if (screen == null || screen instanceof SkillsScreen skills && skills.shouldCloseOnEsc()) {
            client.setScreen(new WheelScreen(response));
        }
    }
}
