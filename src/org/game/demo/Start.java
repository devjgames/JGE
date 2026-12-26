package org.game.demo;

import java.io.File;

import org.game.Game;
import org.game.SpriteRenderer;
import org.game.Texture;
import org.game.scene.GameComponent;
import org.game.scene.GameSystem;
import org.game.scene.MeshRenderable;
import org.game.scene.SceneNode;

public class Start extends GameComponent {

    @Override
    public void init(GameSystem gs, SceneNode node) throws Exception {
        node.data.put(DataKeys.MOUSE_CLICK, false);

        if(!gs.inDesign()) {
            gs.getScene().backgroundColor.set(0, 0, 0, 1);

            Game.getInstance().setMouseGrabbed(true);

            return;
        }

        node.renderable = new MeshRenderable(Game.getInstance().getResources().load(new File("axis.obj")));
        node.ambientColor.set(1, 1, 1, 1);
        node.diffuseColor.set(0, 0, 0, 1);
    }

    @Override
    public void update(GameSystem gs, SceneNode node) throws Exception {
        if(gs.inDesign()) {
            return ;
        }
        
        if(Game.getInstance().isMouseButtonDown(0)) {
            node.data.put(DataKeys.MOUSE_CLICK, true);
        }
    }

    @Override
    public void renderSprites(GameSystem gs, SceneNode node, int x, int y, SpriteRenderer renderer) throws Exception {
        if(gs.inDesign()) {
            return ;
        }

        Game game = Game.getInstance();
        int s = game.getScale();
        int w = game.getFrameWidth();
        int h = game.getFrameHeight();
        Texture font = game.getResources().load(new File("sprites.png"));

        renderer.begin(font);
        renderer.push(
            "click to start", 16, 10, 12, 
            s * 2, 0, w / 2 - 7 * 10 * s * 2, h / 2 - 6 * s * 2, 
            1, 1, 1, 1, 1, 1, 1, 1
        );
        renderer.end();
    }
    
    @Override
    public String loadFile(GameSystem gs, SceneNode node) throws Exception {
        if((Boolean)node.data.get(DataKeys.MOUSE_CLICK)) {
            return "scene2.scene";
        }
        return null;
    }
}
