package nl.onis.curiouscurses.mixin;

import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.Leashable;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import nl.onis.curiouscurses.holders.ParrotHolder;
import nl.onis.curiouscurses.holders.PetHolder;
import nl.onis.curiouscurses.holders.TailHolder;
import nl.onis.curiouscurses.curses.impl.CurseOfTheDeep;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import nl.onis.curiouscurses.curses.impl.CurseOfThePet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin implements TailHolder, Leashable, PetHolder, ParrotHolder {

    @Unique
    private static final TrackedData<Boolean> CURIOUSCURSES_CAN_BE_LEASHED =
            DataTracker.registerData(PlayerEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    @Unique
    private static final TrackedData<Integer> CURIOUSCURSES_TAIL_COLOR =
            DataTracker.registerData(PlayerEntity.class, TrackedDataHandlerRegistry.INTEGER);

    @Unique
    private static final TrackedData<Boolean> CURIOUSCURSES_PARROT =
            DataTracker.registerData(PlayerEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    @Inject(method = "initDataTracker", at = @At("TAIL"))
    private void curiouscurses$addTailColor(DataTracker.Builder builder, CallbackInfo ci) {
        builder.add(CURIOUSCURSES_TAIL_COLOR, 0);
        builder.add(CURIOUSCURSES_CAN_BE_LEASHED, false);
        builder.add(CURIOUSCURSES_PARROT, false);
    }

    // Curse of the Avian

    @Override
    public boolean curiouscurses$isParrot() {
        return ((PlayerEntity) (Object) this).getDataTracker().get(CURIOUSCURSES_PARROT);
    }

    @Override
    public void curiouscurses$setParrot(boolean parrot) {
        ((PlayerEntity) (Object) this).getDataTracker().set(CURIOUSCURSES_PARROT, parrot);
    }

    // Curse of the Pet

    @Unique
    private Leashable.LeashData curiouscurses$leashData;

    @Override
    public Leashable.LeashData getLeashData() {
        return curiouscurses$leashData;
    }

    @Override
    public void setLeashData(Leashable.LeashData leashData) {
        curiouscurses$leashData = leashData;
    }

    @Override
    public boolean canBeLeashed() {
        PlayerEntity player = (PlayerEntity) (Object) this;
        if (player.getWorld().isClient()) {
            return player.getDataTracker().get(CURIOUSCURSES_CAN_BE_LEASHED);
        }
        return CurseOfThePet.hasCurse(player);
    }

    @Override
    public void applyLeashElasticity(Entity leashHolder, float distance) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        if (player.getWorld().isClient() && player.isMainPlayer()) {
            CurseOfThePet.pull(player, leashHolder, distance);
        }
    }

    @Override
    public void curiouscurses$setCanBeLeashed(boolean canBeLeashed) {
        ((PlayerEntity) (Object) this).getDataTracker().set(CURIOUSCURSES_CAN_BE_LEASHED, canBeLeashed);
    }

    // Curse of the Deep

    @Override
    public int curiouscurses$getTailColor() {
        return ((PlayerEntity) (Object) this).getDataTracker().get(CURIOUSCURSES_TAIL_COLOR);
    }

    @Override
    public void curiouscurses$setTailColor(int color) {
        ((PlayerEntity) (Object) this).getDataTracker().set(CURIOUSCURSES_TAIL_COLOR, color);
    }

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
