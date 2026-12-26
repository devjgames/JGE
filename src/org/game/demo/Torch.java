package org.game.demo;

import java.io.File;
import java.util.Random;

import org.game.BlendState;
import org.game.DepthState;
import org.game.Game;
import org.game.Particle;
import org.game.ParticleSystem;
import org.game.scene.GameComponent;
import org.game.scene.GameSystem;
import org.game.scene.MeshRenderable;
import org.game.scene.ParticleSystemRenderable;
import org.game.scene.SceneNode;

public class Torch extends GameComponent {
    
    @Override
    public void init(GameSystem gs, SceneNode node) throws Exception {
        Game game = Game.getInstance();

        node.addChild(new SceneNode());
        node.getChild(0).addChild(new SceneNode());
        node.getChild(0).getChild(0).position.x = 28;
        node.getChild(0).getChild(0).renderable = 
            new MeshRenderable(game.getResources().load(new File("torch.obj")));
        node.getChild(0).addChild(new SceneNode());
        node.getChild(0).getChild(1).position.y = 48;
        node.getChild(0).getChild(1).isLight = true;
        node.getChild(0).getChild(1).lightRadius = 100;
        node.getChild(0).getChild(1).lightColor.set(4, 2, 0, 1);

        node.getChild(0).getChild(0).addChild(new SceneNode());

        ParticleSystemRenderable particles = new ParticleSystemRenderable(
            game.getResources().manage(new ParticleSystem(500))
        );
        
        particles.getParticles().texture = game.getResources().load(new File("fire.png"));
        node.getChild(0).getChild(0).getChild(0).renderable = particles;
        node.getChild(0).getChild(0).getChild(0).position.y = 30;
        node.getChild(0).getChild(0).getChild(0).lightingEnabled = false;
        node.getChild(0).getChild(0).getChild(0).zOrder = 100;
        node.getChild(0).getChild(0).getChild(0).depthState = DepthState.READONLY;
        node.getChild(0).getChild(0).getChild(0).blendState = BlendState.ADDITIVE;
        node.data.put(DataKeys.RANDOM, new Random(100));
        node.data.put(DataKeys.PARTICLE, new Particle());
        node.data.put(DataKeys.ACM, 0.0f);
    }

    @Override
    public void update(GameSystem gs, SceneNode node) throws Exception {
        Game game = Game.getInstance();
        Random random = (Random)node.data.get(DataKeys.RANDOM);
        Particle p = (Particle)node.data.get(DataKeys.PARTICLE);
        ParticleSystem ps = ((ParticleSystemRenderable)node.getChild(0).getChild(0).getChild(0).renderable).getParticles();
        float acm = (Float)node.data.get(DataKeys.ACM);

        acm += game.getElapsedTime();

        while(acm >= 0) {
            p.velocityY = 5 + random.nextFloat() * 10;
            p.positionX = -2 + random.nextFloat() * 4;
            p.positionY = -2 + random.nextFloat() * 4;
            p.positionZ = -2 + random.nextFloat() * 4;
            p.startR = p.startG = p.startB = 0.1f + random.nextFloat() * 0.25f;
            p.startA = 1;
            p.endR = p.endG = p.endB = 0;
            p.endA = 1;
            p.startX = p.startY = 5 + random.nextFloat() * 10;
            p.endX = p.endY = 0.1f;
            p.lifeSpan = 0.5f + random.nextFloat() * 1.5f;

            ps.emit(p, game);

            acm -= 1 / 120.0f;
        }
        node.data.put(DataKeys.ACM, acm);
    }
}
