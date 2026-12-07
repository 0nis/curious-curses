package nl.onis.curiouscurses.mixin;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import nl.onis.curiouscurses.curses.Curses;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MobEntity.class)
public abstract class MobEntityMixin {

    @Shadow
    private LivingEntity target;

    @Inject(method = "getTarget", at = @At("RETURN"), cancellable = true)
    private void curiouscurses$dropPacifistTarget(CallbackInfoReturnable<LivingEntity> cir) {
        if (cir.getReturnValue() instanceof PlayerEntity player
                && player == this.target
                && (Curses.PACIFISM.has(player) || Curses.STENCH.repelsHostiles(player))) {
            this.target = null;
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "setTarget", at = @At("HEAD"), cancellable = true)
    private void curiouscurses$ignorePacifists(LivingEntity target, CallbackInfo ci) {
        if (target == null) {
            return;
        }
        if (target instanceof PlayerEntity player
                && (Curses.PACIFISM.has(player) || Curses.STENCH.repelsHostiles(player))) {
            ci.cancel();
            return;
        }
        if (Curses.PACIFISM.has((MobEntity) (Object) this)) {
            ci.cancel();
        }
    }
}
