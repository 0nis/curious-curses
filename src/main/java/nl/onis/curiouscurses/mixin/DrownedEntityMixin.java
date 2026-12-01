package nl.onis.curiouscurses.mixin;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.DrownedEntity;
import net.minecraft.entity.player.PlayerEntity;
import nl.onis.curiouscurses.config.ModConfig;
import nl.onis.curiouscurses.enchantments.curse.CurseOfTheDeep;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DrownedEntity.class)
public abstract class DrownedEntityMixin {

    @Inject(method = "canDrownedAttackTarget", at = @At("HEAD"), cancellable = true)
    private void curiouscurses$ignoreCursed(
            LivingEntity target,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (target instanceof PlayerEntity player
                && ModConfig.get().curseOfTheDeep.drownedIgnorePlayers
                && CurseOfTheDeep.hasCurse(player)) {
            cir.setReturnValue(false);
        }
    }
}
