package nl.onis.curiouscurses.client.render.parrot;

import nl.onis.curiouscurses.curses.CurseOfTheAvian;
import nl.onis.curiouscurses.curses.Curses;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.util.Identifier;
import nl.onis.curiouscurses.CuriousCursesMod;
import org.lwjgl.opengl.GL11;

import java.util.HashMap;
import java.util.Map;

/**
 * Cuts a player's skin up and stitches it onto a parrot texture: your head on
 * the parrot's head, your shirt on its body, your arms on its wings, your
 * pants on its tail. It looks cursed, which is the point.
 *
 * The face is either your own face stretched to fit, or parrot eyes and a beak
 * on top of the color from under your chin (the parrotFace config option).
 *
 * The parrot texture is drawn at 8 times the normal resolution, so a whole
 * face fits on the parrot's tiny head.
 */
public final class ParrotSkinBaker {

    /** Pixels per parrot texture pixel. */
    private static final int DETAIL = 8;
    /** The vanilla parrot texture is 32 x 32. */
    private static final int SIZE = 32 * DETAIL;
    /** How long to wait before trying again when a skin isn't loaded yet. */
    private static final long RETRY_MILLIS = 1000;

    /** Parrot eyes and beak, the same colors as on every vanilla parrot. */
    private static final int EYE_COLOR = 0xFF000000;
    private static final int BEAK_COLOR = 0xFF0F0F0F;
    private static final int BEAK_TIP_COLOR = 0xFF252525;

    /** Skin texture and face style → parrot texture made from it. */
    private static final Map<Key, Identifier> BAKED = new HashMap<>();
    private static final Map<Key, Long> RETRY_AT = new HashMap<>();

    private record Key(Identifier skin, CurseOfTheAvian.ParrotFace face) {}

    private ParrotSkinBaker() {}

    /** The parrot texture for this player's skin, or null if it isn't ready yet. */
    public static Identifier get(AbstractClientPlayerEntity player) {
        return BAKED.get(key(player.getSkinTextures()));
    }

    private static Key key(SkinTextures skin) {
        return new Key(skin.texture(), Curses.AVIAN.settings().parrotFace);
    }

    /** Makes the parrot texture for this player's skin, if it doesn't exist yet. Call on the render thread. */
    public static void prepare(AbstractClientPlayerEntity player) {
        SkinTextures skin = player.getSkinTextures();
        Identifier skinId = skin.texture();
        Key key = key(skin);
        if (BAKED.containsKey(key)) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now < RETRY_AT.getOrDefault(key, 0L)) {
            return;
        }

        NativeImage skinImage = readSkin(skinId);
        if (skinImage == null) {
            // The skin is still downloading: use a normal parrot for now.
            RETRY_AT.put(key, now + RETRY_MILLIS);
            return;
        }

        NativeImage parrot;
        try {
            parrot = bake(skinImage, skin.model() == SkinTextures.Model.SLIM, key.face());
        } finally {
            skinImage.close();
        }

        Identifier parrotId = Identifier.of(CuriousCursesMod.MOD_ID, "parrot_skin/"
                + key.face().name().toLowerCase(java.util.Locale.ROOT) + "/" + skinId.getNamespace() + "/" + skinId.getPath());
        MinecraftClient.getInstance().getTextureManager()
                .registerTexture(parrotId, new NativeImageBackedTexture(parrot));
        BAKED.put(key, parrotId);
        RETRY_AT.remove(key);
    }

    /** Frees all parrot textures, for example when leaving a world. */
    public static void clear() {
        TextureManager textures = MinecraftClient.getInstance().getTextureManager();
        BAKED.values().forEach(textures::destroyTexture);
        BAKED.clear();
        RETRY_AT.clear();
    }

    /** Reads a skin back from the graphics card, since the game doesn't keep its pixels around. */
    private static NativeImage readSkin(Identifier skinId) {
        AbstractTexture texture = MinecraftClient.getInstance().getTextureManager().getOrDefault(skinId, null);
        if (texture == null) {
            return null;
        }
        RenderSystem.bindTexture(texture.getGlId());
        int width = GlStateManager._getTexLevelParameter(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_WIDTH);
        int height = GlStateManager._getTexLevelParameter(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_HEIGHT);
        // Old 64 x 32 skins are already converted to 64 x 64 by the game. HD skins are fine too.
        if (width < 64 || width != height || width % 64 != 0) {
            return null;
        }
        NativeImage image = new NativeImage(width, height, false);
        image.loadFromTextureImage(0, false);

        if (isEmpty(image, width / 64)) {
            image.close();
            return null;
        }
        return image;
    }

    /** A skin that hasn't been uploaded yet reads back as fully see-through. */
    private static boolean isEmpty(NativeImage skin, int scale) {
        for (int y = 8 * scale; y < 16 * scale; y++) {
            for (int x = 8 * scale; x < 16 * scale; x++) {
                if (skin.getOpacity(x, y) != 0) {
                    return false;
                }
            }
        }
        return true;
    }

    private static NativeImage bake(NativeImage skin, boolean slim, CurseOfTheAvian.ParrotFace face) {
        int scale = skin.getWidth() / 64;
        flattenOverlays(skin, scale);

        int armWidth = slim ? 3 : 4;
        Box skinHead = Box.of(0, 0, 8, 8, 8);
        Box skinBody = Box.of(16, 16, 8, 12, 4);
        Box skinArm = Box.of(40, 16, armWidth, 12, 4);
        Box skinLeg = Box.of(0, 16, 4, 12, 4);
        Rect hair = skinHead.top();
        Rect backOfHead = skinHead.back();
        Rect mouth = new Rect(11, 13, 2, 3);
        Rect shoes = new Rect(4, 28, 4, 4);

        // Calloc'd, so everything we don't paint stays see-through.
        NativeImage parrot = new NativeImage(SIZE, SIZE, true);
        Painter paint = new Painter(skin, scale, parrot);

        // Where each part sits on the vanilla parrot texture (see ParrotEntityModel).
        Box parrotHead = Box.of(2, 2, 2, 3, 2);
        Box beakTop = Box.of(11, 7, 1, 2, 1);
        Box beakBottom = Box.of(16, 7, 1, 2, 1);

        paint.box(Box.of(2, 8, 3, 6, 3), skinBody);        // body: your shirt
        paint.box(Box.of(19, 8, 1, 5, 3), skinArm);        // wings: your arms
        paint.box(Box.of(22, 1, 3, 4, 1), skinLeg);        // tail: your pants
        paint.all(Box.of(10, 0, 2, 1, 4), hair);           // crest on top of the head: your hair
        paint.all(Box.of(2, 18, 0, 5, 4), backOfHead);     // feather on the head: the back of your hair
        paint.all(Box.of(14, 18, 1, 2, 1), shoes);         // legs: your shoes

        if (face == CurseOfTheAvian.ParrotFace.SKIN) {
            paint.box(parrotHead, skinHead);               // head: your face, stretched
            paint.all(beakTop, mouth);                     // beak: your mouth
            paint.all(beakBottom, mouth);
        } else {
            // Head: the color from under your chin, with your hair on top and at the back.
            Rect chin = skinHead.bottom();
            paint.box(parrotHead, new Box(hair, chin, chin, chin, chin, backOfHead));
            // Parrot eyes sit on the sides of the head, one pixel each, like on a real parrot.
            paint.fill(new Rect(3, 4, 1, 1), EYE_COLOR);
            paint.fill(new Rect(6, 4, 1, 1), EYE_COLOR);
            paint.fillAll(beakTop, BEAK_COLOR);
            paint.fill(new Rect(11, 9, 4, 1), BEAK_TIP_COLOR); // a slightly lighter tip, like vanilla
            paint.fillAll(beakBottom, BEAK_COLOR);
        }
        return parrot;
    }

    /** Draws the second skin layer (hat, jacket, sleeves, pants) onto the first. */
    private static void flattenOverlays(NativeImage skin, int scale) {
        overlay(skin, scale, 32, 0, 0, 0, 32, 16);    // hat
        overlay(skin, scale, 16, 32, 16, 16, 24, 16); // jacket
        overlay(skin, scale, 40, 32, 40, 16, 16, 16); // right sleeve
        overlay(skin, scale, 48, 48, 32, 48, 16, 16); // left sleeve
        overlay(skin, scale, 0, 32, 0, 16, 16, 16);   // right pants leg
        overlay(skin, scale, 0, 48, 16, 48, 16, 16);  // left pants leg
    }

    private static void overlay(NativeImage skin, int scale, int fromX, int fromY, int toX, int toY, int w, int h) {
        for (int y = 0; y < h * scale; y++) {
            for (int x = 0; x < w * scale; x++) {
                int color = skin.getColor(fromX * scale + x, fromY * scale + y);
                if ((color >>> 24) >= 128) {
                    skin.setColor(toX * scale + x, toY * scale + y, color);
                }
            }
        }
    }

    /** A rectangle on a texture, in normal (not scaled) pixels. */
    private record Rect(int x, int y, int w, int h) {}

    /** The six faces of a model box, laid out on its texture the way Minecraft does it. */
    private record Box(Rect top, Rect bottom, Rect right, Rect front, Rect left, Rect back) {
        static Box of(int u, int v, int width, int height, int depth) {
            return new Box(
                    new Rect(u + depth, v, width, depth),
                    new Rect(u + depth + width, v, width, depth),
                    new Rect(u, v + depth, depth, height),
                    new Rect(u + depth, v + depth, width, height),
                    new Rect(u + depth + width, v + depth, depth, height),
                    new Rect(u + depth + width + depth, v + depth, width, height)
            );
        }

        Rect[] faces() {
            return new Rect[]{top, bottom, right, front, left, back};
        }
    }

    /** Copies skin rectangles onto the parrot texture, stretching them to fit. */
    private record Painter(NativeImage skin, int skinScale, NativeImage parrot) {

        /** Each face of the parrot box gets the matching face of the skin box. */
        void box(Box to, Box from) {
            Rect[] toFaces = to.faces();
            Rect[] fromFaces = from.faces();
            for (int i = 0; i < toFaces.length; i++) {
                rect(toFaces[i], fromFaces[i]);
            }
        }

        /** Every face of the parrot box gets the same part of the skin. */
        void all(Box to, Rect from) {
            for (Rect face : to.faces()) {
                rect(face, from);
            }
        }

        /** Every face of the parrot box gets one color. */
        void fillAll(Box to, int color) {
            for (Rect face : to.faces()) {
                fill(face, color);
            }
        }

        void fill(Rect to, int color) {
            for (int y = 0; y < to.h() * DETAIL; y++) {
                for (int x = 0; x < to.w() * DETAIL; x++) {
                    parrot.setColor(to.x() * DETAIL + x, to.y() * DETAIL + y, color);
                }
            }
        }

        void rect(Rect to, Rect from) {
            int width = to.w() * DETAIL;
            int height = to.h() * DETAIL;
            if (width == 0 || height == 0) {
                return;
            }
            int fromWidth = from.w() * skinScale;
            int fromHeight = from.h() * skinScale;
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int skinX = from.x() * skinScale + x * fromWidth / width;
                    int skinY = from.y() * skinScale + y * fromHeight / height;
                    parrot.setColor(to.x() * DETAIL + x, to.y() * DETAIL + y, skin.getColor(skinX, skinY));
                }
            }
        }
    }
}