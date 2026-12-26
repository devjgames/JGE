package org.game.demo;

import java.io.File;

import org.game.Game;
import org.game.scene.GameComponent;
import org.game.scene.GameSystem;
import org.game.scene.MeshRenderable;
import org.game.scene.SceneNode;

public class Axis extends GameComponent {
    
    @Override
    public void init(GameSystem gs, SceneNode node) throws Exception {
        if(gs.inDesign()) {
            Game game = Game.getInstance();

            node.renderable = new MeshRenderable(game.getResources().load(new File("axis.obj")));
            node.ambientColor.set(1, 1, 1, 1);
        }
    }

    @Override
    public void update(GameSystem gs, SceneNode node) throws Exception {
        node.position.set(gs.getScene().target);
    }
}
