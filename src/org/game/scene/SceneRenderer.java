package org.game.scene;

import java.util.Vector;

import org.game.BasicRenderer;
import org.game.BlendState;
import org.game.CullState;
import org.game.DepthState;
import org.game.GFX;
import org.game.Game;
import org.game.Resource;

public class SceneRenderer extends Resource {

    private BasicRenderer renderer;
    private Vector<SceneNode> renderables = new Vector<>();
    private Vector<SceneNode> lights = new Vector<>();

    public SceneRenderer() throws Exception {
        renderer = new BasicRenderer();
    }

    public BasicRenderer getRenderer() {
        return renderer;
    }

    public void render(Scene scene, int width, int height) throws Exception {
        scene.calcBoundsAndTransform();
        scene.root.update(scene);
        scene.calcBoundsAndTransform();

        traverse(scene, scene.root);

        lights.sort((a, b) -> {
            float d1 = a.absolutePosition.distance(scene.target);
            float d2 = b.absolutePosition.distance(scene.target);

            return Float.compare(d1, d2);
        });

        renderables.sort((a, b) -> {
            if(a.zOrder == b.zOrder) {
                float d1 = a.absolutePosition.distance(scene.eye);
                float d2 = b.absolutePosition.distance(scene.eye);

                return Float.compare(d2, d1);
            } else {
                return Integer.compare(a.zOrder, b.zOrder);
            }
        });

        int count = Math.min(BasicRenderer.MAX_LIGHTS, lights.size());
        DepthState lastDepthState = null;
        BlendState lastBlendState = null;
        CullState lastCullState = null;

        renderer.begin(width, height, scene.backgroundColor);
        renderer.setProjection(scene.projection);
        renderer.setView(scene.view);
        renderer.setLightCount(count);
        for(int i = 0; i != count; i++) {
            SceneNode light = lights.get(i);

            renderer.setLightPosition(i, light.absolutePosition);
            renderer.setLightColor(i, light.lightColor);
            renderer.setLightRadius(i, light.lightRadius);
        }
        for(SceneNode renderable : renderables) {
            if(lastDepthState != renderable.depthState) {
                GFX.setDepthState(lastDepthState = renderable.depthState);
            }
            if(lastBlendState != renderable.blendState) {
                GFX.setBlendState(lastBlendState = renderable.blendState);
            }
            if(lastCullState != renderable.cullState) {
                GFX.setCullState(lastCullState = renderable.cullState);
            }
            renderer.setModel(renderable.model);
            renderer.setModelIT(renderable.modelIT);
            renderer.setLightingEnabled(renderable.lightingEnabled);
            renderer.setAmbientColor(renderable.ambientColor);
            renderer.setDiffuseColor(renderable.diffuseColor);
            renderer.setWarp(
                renderable.warpEnabled, 
                Game.getInstance().getTotalTime() * 
                renderable.warpSpeed, 
                renderable.warpAmplitude, 
                renderable.warpFrequency, 
                renderable.warpY
            );
            renderable.renderable.render(scene, renderable, renderer);
        }
        renderer.end();

        lights.clear();
        renderables.clear();
    }

    @Override
    public void destroy() {
        renderer.destroy();

        super.destroy();
    }

    private void traverse(Scene scene, SceneNode node) {
        if(node.visible) {
            if(scene.frustum.testAab(node.bounds)) {
                if(node.isLight) {
                    lights.add(node);
                }
                if(node.renderable != null) {
                    renderables.add(node);
                }
                for(SceneNode child : node) {
                    traverse(scene, child);
                }
            }
        }
    }
}
