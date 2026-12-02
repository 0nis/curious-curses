package nl.onis.curiouscurses.mixin;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import nl.onis.curiouscurses.config.ModConfig;
import nl.onis.curiouscurses.curses.impl.CurseOfTheDeep;
import nl.onis.curiouscurses.potions.CurseEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Unique
    private int curiouscurses$airBefore;

    @Inject(method = "baseTick", at = @At("HEAD"))
    private void curiouscurses$rememberAir(CallbackInfo ci) {
        curiouscurses$airBefore = ((LivingEntity) (Object) this).getAir();
    }

    @Inject(method = "baseTick", at = @At("TAIL"))
    private void curiouscurses$dryOut(CallbackInfo ci) {
        if (!((Object) this instanceof PlayerEntity player)) {
            return;
        }
        if (player.getWorld().isClient() && !player.isMainPlayer()) {
            return;
        }
        if (!CurseOfTheDeep.hasCurse(player)) {
            return;
        }

        int before = curiouscurses$airBefore;
        if (CurseOfTheDeep.isDryingOut(player)) {
            player.setAir(Math.max(before - 1, 0));
        } else {
            player.setAir(Math.min(before + 4, player.getMaxAir()));
        }
    }

    @Inject(method = "canHaveStatusEffect", at = @At("HEAD"), cancellable = true)
    private void curiouscurses$blockDisabledCurses(
            StatusEffectInstance effect,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (effect.getEffectType().value() instanceof CurseEffect curseEffect && !curseEffect.isEnabled()) {
            cir.setReturnValue(false);
        }
    }

    @ModifyVariable(method = "damage", at = @At("HEAD"), argsOnly = true)
    private float curiouscurses$tridentBonus(float amount, DamageSource source) {
        if (((LivingEntity) (Object) this).getWorld().isClient()) {
            return amount;
        }
        if (source.getAttacker() instanceof PlayerEntity attacker
                && attacker.isTouchingWater()
                && CurseOfTheDeep.isTridentAttack(source)
                && CurseOfTheDeep.hasCurse(attacker)) {
            return amount * (float) ModConfig.get().curseOfTheDeep.tridentDamageMultiplier;
        }
        return amount;
    }
}
