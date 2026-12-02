/*
 * This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0.
 * If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * Based on Mermod by ThatPreston: https://github.com/ThatPreston/Mermod
 * Changed for Curious Curses: Yarn mappings, Curse of the Deep instead of the sea necklace, one tail style, and the tail stays on land.
 */

package nl.onis.curiouscurses.client.render.tail;

import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import nl.onis.curiouscurses.CuriousCursesMod;

import java.util.EnumSet;
import java.util.Set;

public final class TailModelData {

    private TailModelData() {}

    public static final EntityModelLayer LAYER =
            new EntityModelLayer(Identifier.of(CuriousCursesMod.MOD_ID, "tail"), "main");

    private static final Set<Direction> FRONT_ONLY = EnumSet.of(Direction.NORTH);
    private static final Set<Direction> BACK_ONLY = EnumSet.of(Direction.SOUTH);
    private static final Dilation TAIL_DILATION = new Dilation(-0.25F, 0, -0.25F);

    public static TexturedModelData create() {
        ModelData data = new ModelData();
        ModelPartData main = data.getRoot().addChild("main", ModelPartBuilder.create(), ModelTransform.NONE);
        ModelPartData waist = main.addChild("waist", ModelPartBuilder.create()
                .uv(24, 0).cuboid(-4, 0, -2, 8, 12, 4, new Dilation(0.1F)), ModelTransform.NONE);

        ModelPartData tail1 = waist.addChild("tail1", ModelPartBuilder.create()
                .uv(0, 0).cuboid(-4, 0, -2, 8, 4, 4), ModelTransform.pivot(0, 12, 0));
        ModelPartData tail2 = tail1.addChild("tail2", ModelPartBuilder.create()
                .uv(0, 8).cuboid(-4, 0, -2, 8, 3, 4, TAIL_DILATION), ModelTransform.pivot(0, 4, 0));
        ModelPartData tail3 = tail2.addChild("tail3", ModelPartBuilder.create()
                .uv(0, 15).cuboid(-3.5F, 0, -1.5F, 7, 2, 3), ModelTransform.pivot(0, 3, 0));
        ModelPartData tail4 = tail3.addChild("tail4", ModelPartBuilder.create()
                .uv(0, 20).cuboid(-3.5F, 0, -1.5F, 7, 2, 3, TAIL_DILATION), ModelTransform.pivot(0, 2, 0));
        ModelPartData tail5 = tail4.addChild("tail5", ModelPartBuilder.create()
                .uv(0, 25).cuboid(-3, 0, -1, 6, 2, 2), ModelTransform.pivot(0, 2, 0));
        ModelPartData tail6 = tail5.addChild("tail6", ModelPartBuilder.create()
                .uv(0, 29).cuboid(-3, 0, -1, 6, 2, 2, TAIL_DILATION), ModelTransform.pivot(0, 2, 0));
        ModelPartData tail7 = tail6.addChild("tail7", ModelPartBuilder.create()
                .uv(0, 33).cuboid(-2.5F, 0, -0.5F, 5, 2, 1), ModelTransform.pivot(0, 2, 0));
        tail7.addChild("fin", addQuad(ModelPartBuilder.create(), -11.5F, 0, 0, 23, 24, 0, 40, false),
                ModelTransform.pivot(0, 2, 0));

        addSideFins(waist, 4, 8, 5, 4, 24, 40);
        addSideFins(tail1, 4, 0, 5, 4, 24, 44);
        addSideFins(tail2, 3, 0, 6, 3, 24, 48);
        addSideFins(tail3, 3, 0, 6, 2, 24, 51);
        addSideFins(tail4, 3, 0, 6, 2, 24, 53);
        addSideFins(tail5, 3, 0, 6, 2, 24, 55);
        addSideFins(tail6, 2, 0, 7, 2, 24, 57);
        addSideFins(tail7, 2, 0, 7, 5, 24, 59);

        return TexturedModelData.of(data, 48, 64);
    }

    private static ModelPartBuilder addQuad(ModelPartBuilder builder, float x, float y, float z,
                                            float width, float height, int u, int v, boolean mirror) {
        builder.mirrored(mirror).uv(u, v).cuboid(x, y, z, width, height, 0, FRONT_ONLY);
        builder.mirrored(!mirror).uv((int) (u - width), v).cuboid(x, y, z, width, height, 0, BACK_ONLY);
        return builder;
    }

    private static void addSideFins(ModelPartData part, float x, float y, float width, float height, int u, int v) {
        ModelPartBuilder builder = ModelPartBuilder.create();
        addQuad(builder, x, y, 0, width, height, u, v, true);
        addQuad(builder, -width - x, y, 0, width, height, u, v, false);
        part.addChild("sidefins", builder, ModelTransform.NONE);
    }
}