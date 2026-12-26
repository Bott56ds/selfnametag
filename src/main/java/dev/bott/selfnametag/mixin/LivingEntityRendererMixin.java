package dev.bott.selfnametag.mixin;

import dev.bott.selfnametag.SelfNametag;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.scores.Team;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {
    @Inject(method = "shouldShowName(Lnet/minecraft/world/entity/LivingEntity;D)Z", at = @At("HEAD"), cancellable = true)
    private void selfnametag$showOwn(LivingEntity entity, double distanceSq, CallbackInfoReturnable<Boolean> cir) {
        Minecraft mc = Minecraft.getInstance();
        if (!SelfNametag.showName || entity != mc.player) return;
        if (mc.options.getCameraType().isFirstPerson() || entity.isInvisible()) return;
        Team team = entity.getTeam();
        if (team != null && team.getNameTagVisibility() == Team.Visibility.NEVER) return;
        cir.setReturnValue(true);
    }
}
