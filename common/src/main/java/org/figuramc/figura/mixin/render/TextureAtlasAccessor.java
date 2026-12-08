package org.figuramc.figura.mixin.render;

import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Intrinsic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Mixin(value = TextureAtlas.class, priority = 900)
public interface TextureAtlasAccessor {
    @Intrinsic
    @Accessor("texturesByName")
    Map<Identifier, TextureAtlasSprite> figura$getTexturesByName();

    @Intrinsic
    @Accessor("width")
    int figura$getWidth();

    @Intrinsic
    @Accessor("height")
    int figura$getHeight();
}
