package nl.onis.curiouscurses.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import nl.onis.curiouscurses.enchantments.curse.CurseOfTheDeep;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {

    @Inject(method = "updateSwimming", at = @At("HEAD"), cancellable = true)
    private void curiouscurses$forceSwim(CallbackInfo ci) {
        if ((Object) this instanceof PlayerEntity player
                && CurseOfTheDeep.shouldForceSwim(player)) {
            player.setSwimming(true);
            ci.cancel();
        }
    }

    @Inject(method = "getFinalGravity", at = @At("HEAD"), cancellable = true)
    private void curiouscurses$noGravityInWater(CallbackInfoReturnable<Double> cir) {
        if ((Object) this instanceof PlayerEntity player
                && CurseOfTheDeep.shouldFloat(player)) {
            cir.setReturnValue(0.0);
        }
    }
}
