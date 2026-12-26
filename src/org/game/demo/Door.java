package org.game.demo;

import java.io.File;

import org.game.Game;
import org.game.Mesh;
import org.game.MeshLoader;
import org.game.Vec2;
import org.game.SoundEngine.Sound;
import org.game.scene.GameComponent;
import org.game.scene.GameSystem;
import org.game.scene.MeshRenderable;
import org.game.scene.SceneNode;

public class Door extends GameComponent {

    @Override
    public void init(GameSystem gs, SceneNode node) throws Exception {
        Game game = Game.getInstance();
        Mesh mesh = game.getResources().load(new File("door.obj"));

        mesh.getPart(0).put(MeshLoader.DECAL, game.getResources().load(new File("door-glow.png")));

        node.renderable = new MeshRenderable(mesh);
        node.ambientColor.set(0.25f, 0.25f, 0.25f, 1);

        node.data.put(DataKeys.DOOR_Y, node.position.y);
        node.data.put(DataKeys.DOOR_CAPTURE, false);
    }
    
    @Override
    public void update(GameSystem gs, SceneNode node) throws Exception {
        if(gs.inDesign()) {
            return ;
        }

        float dx = gs.getScene().eye.x - node.position.x;
        float dz = gs.getScene().eye.z - node.position.z;
        float atten = 1 - Math.min(Vec2.length(dx, dz) / 75, 1);
        boolean captured = (Boolean)node.data.get(DataKeys.DOOR_CAPTURE);

        if(atten >= 0.1 && atten < 0.2) {
            if(!captured) {
                Sound sound = Game.getInstance().getResources().load(new File("door.wav"));

                if(!sound.isPlaying()) {
                    sound.setVolume(0.1f);
                    sound.play(false);
                }
                captured = true;
            }
        } else {
            captured = false;
        }
        node.data.put(DataKeys.DOOR_CAPTURE, captured);

        node.position.y = (Float)node.data.get(DataKeys.DOOR_Y) - atten * 150;
    }
}
