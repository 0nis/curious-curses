package nl.onis.curiouscurses.mixin;

import net.minecraft.entity.ai.brain.Brain;
import net.minecraft.entity.ai.brain.Memory;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.player.PlayerEntity;
import nl.onis.curiouscurses.curses.impl.CurseOfPacifism;
import nl.onis.curiouscurses.curses.impl.CurseOfTheStench;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(Brain.class)
public abstract class BrainMixin {
    @Inject(method = "setMemory", at = @At("HEAD"), cancellable = true)
    private void curiouscurses$ignorePacifists(
            MemoryModuleType<?> type,
            Optional<? extends Memory<?>> memory,
            CallbackInfo ci
    ) {
        if (type == MemoryModuleType.ATTACK_TARGET
                && memory.isPresent()
                && memory.get().getValue() instanceof PlayerEntity player
                && (CurseOfPacifism.hasCurse(player) || CurseOfTheStench.repelsHostiles(player))) {
            ci.cancel();
        }
    }
}
