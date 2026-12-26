package org.game.scene;

import org.game.AABB;
import org.game.BasicRenderer;
import org.game.Game;
import org.game.ParticleSystem;
import org.game.TriangleSelector.Visitor;

public class ParticleSystemRenderable implements Renderable {

    private ParticleSystem particles = null;

    public ParticleSystemRenderable(ParticleSystem particles) {
        this.particles = particles;
    }

    public ParticleSystem getParticles() {
        return particles;
    }

    @Override
    public void calcBounds(AABB bounds) throws Exception {
        bounds.union(particles.getBounds());
    }

    @Override
    public void update(Scene scene, SceneNode node) throws Exception {
        particles.update(Game.getInstance(), scene.view, node.model);
    }

    @Override
    public void render(Scene scene, SceneNode node, BasicRenderer renderer) throws Exception {
        renderer.setTexture(particles.texture);
        renderer.draw(particles.vertexBuffer);
    }

    @Override
    public void select(AABB bounds, SceneNode node, Visitor visitor) throws Exception {
    }
    
}
