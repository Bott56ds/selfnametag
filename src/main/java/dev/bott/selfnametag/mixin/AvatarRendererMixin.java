package dev.bott.selfnametag.mixin;

import dev.bott.selfnametag.SelfNametag;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
public class AvatarRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("TAIL"))
    private void selfnametag$badge(Avatar avatar, AvatarRenderState state, float partialTick, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (!SelfNametag.showName || state.nameTag == null || mc.player == null || avatar != mc.player) return;
        String name = avatar.getName().getString();
        if (!SelfNametag.showBadges) {
            state.nameTag = Component.literal(name);
            return;
        }
        Component tag = avatar.getDisplayName();
        PlayerInfo info = mc.player.connection.getPlayerInfo(mc.player.getUUID());
        // No badge on the overhead name: use the server's tab list name instead.
        if (info != null && info.getTabListDisplayName() != null && tag.getString().equals(name)) {
            tag = info.getTabListDisplayName();
        }
        state.nameTag = tag;
    }
}
