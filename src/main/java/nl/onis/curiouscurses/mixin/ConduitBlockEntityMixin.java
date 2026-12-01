package nl.onis.curiouscurses.mixin;

import net.minecraft.block.entity.ConduitBlockEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import nl.onis.curiouscurses.config.ModConfig;
import nl.onis.curiouscurses.enchantments.curse.CurseOfTheDeep;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(ConduitBlockEntity.class)
public abstract class ConduitBlockEntityMixin {

    @Inject(method = "givePlayersEffects", at = @At("HEAD"))
    private static void curiouscurses$protectCursedOnLand(
            World world,
            BlockPos pos,
            List<BlockPos> activatingBlocks,
            CallbackInfo ci
    ) {
        if (world.isClient() || !ModConfig.get().curseOfTheDeep.conduitProtection) {
            return;
        }

        int range = activatingBlocks.size() / 7 * 16;
        Box box = new Box(pos).expand(range).stretch(0.0, world.getHeight(), 0.0);

        for (PlayerEntity player : world.getNonSpectatingEntities(PlayerEntity.class, box)) {
            if (!player.isTouchingWaterOrRain()
                    && pos.isWithinDistance(player.getBlockPos(), range)
                    && CurseOfTheDeep.hasCurse(player)) {
                player.addStatusEffect(new StatusEffectInstance(
                        StatusEffects.CONDUIT_POWER, 260, 0, true, true
                ));
            }
        }
    }
}
