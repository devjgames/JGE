package org.game.demo;

import java.io.File;

import org.game.BasicRenderer;
import org.game.CameraHelper;
import org.game.Collider;
import org.game.Game;
import org.game.IOHelper;
import org.game.Log;
import org.game.PostProcess;
import org.game.Resource;
import org.game.Shader;
import org.game.SpriteFont;
import org.game.SpriteRenderer;
import org.game.Vec3;
import org.game.scene.GameComponent;
import org.game.scene.GameSystem;
import org.game.scene.MeshRenderable;
import org.game.scene.SceneNode;

public class Player extends GameComponent {

    private Collider collider = new Collider();
    private Vec3 f = new Vec3();
    private Vec3 d = new Vec3();
    private PostProcess post;

    @Override
    public void init(GameSystem gs, SceneNode node) throws Exception {
        Game game = Game.getInstance();

        post = game.getResources().manage(
            new PostProcess(new String(
                IOHelper.readAllBytes(new File(game.getResources().getRoot(), "Toon.glsl"))
                ), "vTexCoord"
            )
        );

        if(gs.inDesign()) {

            node.renderable = new MeshRenderable(game.getResources().load(new File("axis.obj")));
            node.scale.mul(0.5f);
            node.ambientColor.set(1, 1, 1, 1);

            return ;
        }   

        gs.getScene().eye.set(node.position);
        gs.getScene().eye.add(node.r, gs.getScene().target);
        gs.getScene().up.set(node.u);

        collider.selectors.clear();
        addColliders(gs.getScene().root);

        game.setMouseGrabbed(true);
    }
    
    @Override
    public void update(GameSystem gs, SceneNode node) throws Exception {
        if(node.value.trim().equals("toon")) {
            gs.setPostProcess((texture) -> {
                try {
                    Shader shader = post.begin(texture, gs.getScene().backgroundColor);

                    shader.set("uColorTex", texture, 0);
                    shader.set("uTexelSize", 1.0f / texture.width, 1.0f / texture.height);
                    shader.set("uBands", 26);
                    shader.set("uBandSoftness", 0.0f);
                    shader.set("uSaturation", 1.0f);
                    shader.set("uEdgeWidth", (float)Game.getInstance().getScale());
                    shader.set("uEdgeThreshold", 0.3f);
                    shader.set("uOutlineColor", 0, 0, 0);

                    texture = post.end();
                } catch(Exception ex) {
                    Log.getInstance().put(0, ex);
                }
                return texture;
            });
        } else {
            gs.setPostProcess(null);
        }

        if(gs.inDesign()) {
            return;
        }

        Game game = Game.getInstance();

        CameraHelper.rotateAroundEye(
            gs.getScene().eye, gs.getScene().target, gs.getScene().up, 
            game.getDeltaX() * 0.025f, game.getDeltaY() * 0.025f
        );

        gs.getScene().target.sub(gs.getScene().eye, d).normalize();
        f.set(d).mul(1, 0, 1);

        collider.velocity.mul(0, 1, 0);
        if(f.length() > 0.0000001f) {
            f.normalize();
            if(game.isMouseButtonDown(0)) {
                f.mul(100);
            } else if(game.isMouseButtonDown(1)) {
                f.mul(-100);
            } else {
                f.zero();
            }
            collider.velocity.add(f);
        }
        collider.velocity.y -= 1000 * game.getElapsedTime();
        collider.resolve(gs.getScene().eye);
        gs.getScene().eye.add(d, gs.getScene().target);
    }

    @Override
    public void renderSprites(GameSystem gs, SceneNode node, int x, int y, SpriteRenderer renderer) throws Exception {
        Game game = Game.getInstance();
        int s = game.getScale();
        BasicRenderer basicRenderer = gs.getRenderer();
        SpriteFont font = game.getResources().load(new File("ui.font"));

        renderer.begin(font);
        renderer.push( 
            "FPS = " + game.getFPS() + "\n" +
            "RES = " + Resource.getInstances() + "\n" +
            "TRI = " + basicRenderer.getTrianglesRendered() + "\n" +
            "TST = " + collider.getTested(),
            font, s * 2, 5, x + 10 * s, y + 10 * s, 
            1, 1, 0, 1, 1, 0.5f, 0, 1
        );
        renderer.end();
    }

    private void addColliders(SceneNode node) {
        if(node.data.containsKey(DataKeys.COLLIDABLE))  {
            boolean collidable = (Boolean)node.data.get(DataKeys.COLLIDABLE);

            if(collidable) {
                collider.selectors.add(node);
            }
        }
        for(SceneNode child : node) {
            addColliders(child);
        }
    }
}
