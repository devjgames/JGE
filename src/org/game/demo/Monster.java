package org.game.demo;

import java.io.File;

import org.game.Game;
import org.game.KeyFrameMesh;
import org.game.MeshLoader;
import org.game.scene.GameComponent;
import org.game.scene.GameSystem;
import org.game.scene.KeyFrameMeshRenderable;
import org.game.scene.SceneNode;

public class Monster extends GameComponent {

    @Override
    public void init(GameSystem gs, SceneNode node) throws Exception {
        Game game = Game.getInstance();
        KeyFrameMesh mesh = game.getResources().load(new File("Monster"));
        
        mesh = game.getResources().manage(new KeyFrameMesh(mesh));
        mesh.getMesh().getPart(0).put(
            MeshLoader.DECAL, 
            game.getResources().load(new File("Monster", "MonsterDecal.png"))
        );
        mesh.setSequence(0, mesh.getCount() - 1, 9, true);

        node.renderable = new KeyFrameMeshRenderable(mesh);
        node.data.put(DataKeys.COLLIDABLE, true);
        node.ambientColor.set(0.4f, 0.4f, 0.4f, 1);
    }
    
}
