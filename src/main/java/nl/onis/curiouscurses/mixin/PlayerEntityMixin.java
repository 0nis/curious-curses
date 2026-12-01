package nl.onis.curiouscurses.mixin;

import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.player.PlayerEntity;
import nl.onis.curiouscurses.enchantments.curse.CurseOfTheDeep;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin {

    @Inject(method = "updatePose", at = @At("HEAD"), cancellable = true)
    private void curiouscurses$forceCrawl(CallbackInfo ci) {
        PlayerEntity player = (PlayerEntity) (Object) this;

        if (player.getWorld().isClient() && !player.isMainPlayer()) {
            ci.cancel();
            return;
        }

        if (CurseOfTheDeep.shouldCrawl(player)) {
            player.setPose(EntityPose.SWIMMING);
            ci.cancel();
        }
    }

    @ModifyExpressionValue(
            method = "getBlockBreakingSpeed",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/attribute/EntityAttributeInstance;getValue()D"
            )
    )
    private double curiouscurses$noSubmergedPenalty(double original) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        if (CurseOfTheDeep.hasCurse(player)) {
            return Math.max(1.0, original);
        }
        return original;
    }

    @Inject(method = "getBlockBreakingSpeed", at = @At("RETURN"), cancellable = true)
    private void curiouscurses$noFloatingPenalty(
            BlockState block,
            CallbackInfoReturnable<Float> cir
    ) {
        PlayerEntity player = (PlayerEntity) (Object) this;

        if (player.isTouchingWater()
                && !player.isOnGround()
                && CurseOfTheDeep.hasCurse(player)) {
            cir.setReturnValue(cir.getReturnValueF() * 5.0F);
        }
    }
}
