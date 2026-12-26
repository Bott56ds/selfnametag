package dev.bott.selfnametag.mixin;

import java.util.Optional;
import dev.bott.selfnametag.SelfNametag;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public class EntityRendererMixin {
    // Badges ON: untouched, so the server's own prefix, suffix and fonts are drawn.
    @Inject(method = "getNameTag(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/network/chat/Component;", at = @At("RETURN"), cancellable = true)
    private void selfnametag$plainName(Entity entity, CallbackInfoReturnable<Component> cir) {
        Minecraft mc = Minecraft.getInstance();
        if (SelfNametag.showBadges || mc.player == null || entity != mc.player) return;
        String name = mc.player.getGameProfile().name();
        Style style = cir.getReturnValue().visit(
            (s, text) -> text.contains(name) ? Optional.of(s) : Optional.<Style>empty(),
            Style.EMPTY).orElse(Style.EMPTY);
        cir.setReturnValue(Component.literal(name).setStyle(style));
    }
}
