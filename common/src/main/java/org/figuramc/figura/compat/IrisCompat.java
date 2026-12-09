package org.figuramc.figura.compat;

import net.irisshaders.iris.api.v0.IrisApi;
import net.irisshaders.iris.api.v0.IrisProgram;
import net.minecraft.client.renderer.oit.OitStage;
import org.figuramc.figura.model.rendering.texture.FiguraRenderTypes;

public class IrisCompat {
    public static void assignPipelinesToIrisPrograms() {
        IrisApi.getInstance().assignPipeline(FiguraRenderTypes.FiguraRenderPipelines.figuraSolid(null), IrisProgram.ENTITIES);
        for (OitStage stage : OitStage.values())
            IrisApi.getInstance().assignPipeline(FiguraRenderTypes.FiguraRenderPipelines.figuraSolid(stage), IrisProgram.ENTITIES);
    }
}
