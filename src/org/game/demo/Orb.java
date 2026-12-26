package org.game.demo;

import java.io.File;

import org.game.Game;
import org.game.scene.GameComponent;
import org.game.scene.GameSystem;
import org.game.scene.MeshRenderable;
import org.game.scene.SceneNode;

public class Orb extends GameComponent {
    
    @Override
    public void init(GameSystem gs, SceneNode node) throws Exception {
        Game game = Game.getInstance();
        
        node.renderable = new MeshRenderable(game.getResources().load(new File("orb.obj")));
        node.lightingEnabled = false;
        node.warpAmplitude = 2;
        node.warpFrequency = 0.25f;
        node.warpSpeed = 2;
        node.warpEnabled = true;

        node.addChild(new SceneNode());
        node.getChild(0).isLight = true;
        node.getChild(0).lightRadius = 100;
        node.getChild(0).lightColor.set(2, 3, 4, 1);
    }
}
