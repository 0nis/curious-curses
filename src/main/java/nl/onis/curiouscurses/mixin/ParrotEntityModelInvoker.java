package nl.onis.curiouscurses.mixin;

import net.minecraft.client.render.entity.model.ParrotEntityModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ParrotEntityModel.class)
public interface ParrotEntityModelInvoker {

    @Invoker("animateModel")
    void curiouscurses$animateModel(ParrotEntityModel.Pose pose);

    @Invoker("setAngles")
    void curiouscurses$setAngles(
            ParrotEntityModel.Pose pose, int danceAngle,
            float limbAngle, float limbDistance, float wingFlap,
            float headYaw, float headPitch
    );
}