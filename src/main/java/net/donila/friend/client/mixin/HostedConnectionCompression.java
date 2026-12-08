package net.donila.friend.client.mixin;

import io.netty.channel.ChannelPipeline;
import net.fabricmc.loader.api.FabricLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.viaversion.viaversion.platform.ViaChannelInitializer", remap = false)
abstract class HostedConnectionCompression {
    @Unique
    private static final boolean mcfriend$affectedVia = FabricLoader.getInstance()
        .getModContainer("viafabricplus")
        .map(mod -> mod.getMetadata().getVersion().getFriendlyString().equals("4.4.15"))
        .orElse(false);

    // ViaFabricPlus also receives compression events on the host's accepted vanilla connections.
    // Only a translated connection has Via handlers for it to move around the compression handlers.
    @Inject(method = "reorderPipeline(Lio/netty/channel/ChannelPipeline;Ljava/lang/String;Ljava/lang/String;)V",
        at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void mcfriend$skipAbsentHostHandlers(ChannelPipeline pipeline, String compress,
            String decompress, CallbackInfo callback) {
        if (mcfriend$affectedVia && pipeline.channel().parent() != null
                && pipeline.context("via-encoder") == null && pipeline.context("via-decoder") == null) {
            callback.cancel();
        }
    }
}
