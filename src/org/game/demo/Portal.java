package org.game.demo;

import java.io.File;

import org.game.BlendState;
import org.game.DepthState;
import org.game.Game;
import org.game.scene.GameComponent;
import org.game.scene.GameSystem;
import org.game.scene.MeshRenderable;
import org.game.scene.SceneNode;

public class Portal extends GameComponent {

    @Override
    public void init(GameSystem gs, SceneNode node) throws Exception {
        Game game = Game.getInstance();
        
        node.renderable = new MeshRenderable(game.getResources().load(new File("energy.obj")));
        node.zOrder = 100;
        node.depthState = DepthState.READONLY;
        node.blendState = BlendState.ALPHA;
        node.lightingEnabled = false;
    }
    
    @Override
    public void update(GameSystem gs, SceneNode node) throws Exception {
        if(gs.inDesign()) {
            return ;
        }

        node.rotate(1, Game.getInstance().getElapsedTime() * 45);
    }
}
