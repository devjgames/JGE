package org.game.demo;

import java.io.File;

import org.game.Game;
import org.game.scene.GameComponent;
import org.game.scene.GameSystem;
import org.game.scene.MeshRenderable;
import org.game.scene.SceneNode;

public class Tile extends GameComponent {

    private String meshName;

    public Tile(String meshName) {
        this.meshName = meshName;
    }
    
    @Override
    public void init(GameSystem gs, SceneNode node) throws Exception {
        Game game = Game.getInstance();

        node.renderable = new MeshRenderable(game.getResources().load(new File(meshName)));
        if(meshName.equals("coins.obj")) {
            node.ambientColor.set(1, 1, 1, 1);
            node.diffuseColor.set(0, 0, 0, 1);
        } else {
            node.ambientColor.set(0.7f, 0.7f, 0.7f, 1);
            node.data.put(DataKeys.COLLIDABLE, true);
        }
    }

    @Override
    public String toString() {
        return meshName;
    }
}
