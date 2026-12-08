package org.figuramc.figura.model.rendering.texture;

import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant;

import net.minecraft.client.renderer.rendertype.*;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import net.minecraft.util.TriState;
import net.minecraft.util.Util;
import org.figuramc.figura.utils.FiguraIdentifier;

import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.BiFunction;
import java.util.function.Function;

public enum FiguraRenderTypes {
    NONE(null),

    CUTOUT(RenderTypes::entityCutout),
    CUTOUT_CULL(RenderTypes::entityCutoutCull),
    CUTOUT_EMISSIVE_SOLID(resourceLocation -> FiguraRenderType.CUTOUT_EMISSIVE_SOLID.apply(resourceLocation, true)),

    TRANSLUCENT(RenderTypes::entityTranslucent),
    TRANSLUCENT_CULL(RenderTypes::entityTranslucentCull),

    EMISSIVE(RenderTypes::eyes),
    EMISSIVE_SOLID(resourceLocation -> RenderTypes.beaconBeam(resourceLocation, false)),
    EYES(RenderTypes::eyes),

    END_PORTAL(t -> RenderTypes.endPortal(), false),
    END_GATEWAY(t -> RenderTypes.endGateway(), false),
    TEXTURED_PORTAL(FiguraRenderType.TEXTURED_PORTAL),

    GLINT(t -> FiguraRenderType.ENTITY_GLINT, false, false),
    GLINT2(t -> FiguraRenderType.GLINT, false, false),
    TEXTURED_GLINT(FiguraRenderType.TEXTURED_GLINT, true, false),

    LINES(t -> RenderTypes.lines(), false),
    LINES_STRIP(t -> RenderTypes.lines(), false),
    SOLID(t -> FiguraRenderType.SOLID, false),

    BLURRY(FiguraRenderType.BLURRY);

    private final Function<Identifier, RenderType> func;
    private final boolean texture, offset;

    FiguraRenderTypes(Function<Identifier, RenderType> func) {
        this(func, true);
    }

    FiguraRenderTypes(Function<Identifier, RenderType> func, boolean texture) {
        this(func, texture, true);
    }

    FiguraRenderTypes(Function<Identifier, RenderType> func, boolean texture, boolean offset) {
        this.func = func;
        this.texture = texture;
        this.offset = offset;
    }

    public boolean isOffset() {
        return offset;
    }

    public RenderType get(Identifier id) {
        if (!texture)
            return func.apply(id);

        return id == null || func == null ? null : func.apply(id);
    }

    private abstract static class FiguraRenderType extends RenderType {
        public FiguraRenderType(String name, RenderSetup setup) {
            super(name, setup);
        }

        public static final RenderType SOLID = new RenderType(
                "figura_solid",
                RenderSetup.builder(FiguraRenderPipelines::figuraSolid)
                        .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
                        .setOutline(RenderSetup.OutlineProperty.NONE)
                        .createRenderSetup()
        );

        private static final BiFunction<Identifier, Boolean, RenderType> CUTOUT_EMISSIVE_SOLID = Util.memoize(
                (texture, affectsOutline) ->
                        new RenderType("figura_cutout_emissive_solid",
                                RenderSetup.builder(FiguraRenderPipelines::cutoutEmissiveSolid)
                                        .withTexture("Sampler0", texture)
                                        .affectsCrumbling()
                                        .sortOnUpload()
                                        .useOverlay()
                                        .setOutline(affectsOutline ? RenderSetup.OutlineProperty.AFFECTS_OUTLINE : RenderSetup.OutlineProperty.NONE)
                                        .createRenderSetup()
                        )
        );


        public static final Function<Identifier, RenderType> TEXTURED_PORTAL = Util.memoize(
                texture -> new RenderType(
                        "figura_textured_portal",
                        RenderSetup.nonOitBuilder(RenderPipelines.endPortal(new RenderPipelines.EndPortalParameters(true, false)))
                                
                                .withTexture("Sampler0", texture)
                                .withTexture("Sampler1", texture)
                                .setOutline(RenderSetup.OutlineProperty.NONE)
                                .createRenderSetup()
                )
        );

        public static final Function<Identifier, RenderType> BLURRY = Util.memoize(
                texture -> new RenderType(
                        "figura_blurry",
                        RenderSetup.builder(stage -> RenderPipelines.entity(new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.TRANSLUCENT, stage)))
                                .affectsCrumbling()
                                .sortOnUpload()
                                .useLightmap()
                                .useOverlay()
                                .withTexture("Sampler0", texture, () -> {
                                    GpuDevice device = RenderSystem.getDevice();
                                    TextureHandle handle = Minecraft.getInstance().getTextureManager().getTexture(texture);
                                    // basically copy it the sampler the texture set to linear to blur it
                                    return device.createSampler(handle.sampler().getAddressModeU(), handle.sampler().getAddressModeV(),
                                            FilterMode.LINEAR, FilterMode.LINEAR, handle.sampler().getMaxAnisotropy(), handle.sampler().getMaxLod());
                                })
                                .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                                .createRenderSetup()
                )
        );

        public static final RenderType ENTITY_GLINT = new RenderType(
                "figura_entity_glint",
                RenderSetup.nonOitBuilder(RenderPipelines.GLINT)
                        .withTexture("Sampler0", ItemFeatureRenderer.ENCHANTED_GLINT_ITEM)
                        .setTextureTransform(TextureTransform.ENTITY_GLINT_TEXTURING)
                        .withForcedSolidModelPhase()
                        .createRenderSetup()
        );

        public static final RenderType GLINT = new RenderType(
                "figura_glint",
                RenderSetup.nonOitBuilder(RenderPipelines.GLINT)
                        .withTexture("Sampler0", ItemFeatureRenderer.ENCHANTED_GLINT_ITEM)
                        .setTextureTransform(TextureTransform.GLINT_TEXTURING)
                        .withForcedSolidModelPhase()
                        .createRenderSetup()
        );

        public static final Function<Identifier, RenderType> TEXTURED_GLINT = Util.memoize(
                texture -> new RenderType(
                        "figura_textured_glint_direct",
                        RenderSetup.nonOitBuilder(RenderPipelines.GLINT)
                                .withTexture("Sampler0", texture)
                                .setTextureTransform(TextureTransform.ENTITY_GLINT_TEXTURING)
                                .withForcedSolidModelPhase()
                                .createRenderSetup()
                )
        );
    }

    public static class FiguraRenderPipelines extends RenderPipelines {
        private static final RenderPipeline.Snippet FIGURA_SOLID_SNIPPET = RenderPipeline.builder(MATRICES_FOG_SNIPPET).withVertexShader(new FiguraIdentifier("core/solid")).withFragmentShader(new FiguraIdentifier("core/solid")).withDepthStencilState(DepthStencilState.DEFAULT).withCull(false).withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR_NORMAL).withPrimitiveTopology(PrimitiveTopology.QUADS).buildSnippet();

        private static final RenderPipeline.Snippet CUTOUT_EMISSIVE_SOLID_SNIPPET = RenderPipeline.builder(MATRICES_FOG_SNIPPET)
                .withVertexShader("core/rendertype_beacon_beam")
                .withFragmentShader("core/rendertype_beacon_beam")
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                .withVertexBinding(0, DefaultVertexFormat.BLOCK)
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                .withDepthStencilState(DepthStencilState.DEFAULT)
                .withCull(false)
                .buildSnippet();

        public static RenderPipeline figuraSolid(OitStage stage) {
            return translucent(stage, "figura_solid", FIGURA_SOLID_SNIPPET);
        }

        public static RenderPipeline cutoutEmissiveSolid(OitStage stage) {
            return translucent(stage, "figura_cutout_emissive_solid", CUTOUT_EMISSIVE_SOLID_SNIPPET);
        }

        private static RenderPipeline translucent(OitStage stage, String name, RenderPipeline.Snippet snippet) {
            return dynamicPipeline(stage, name, s -> finishDynamicPipeline(RenderPipeline.builder(snippet), name, true, s,
                    builder -> builder.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))));
        }
    }
}