package org.game.scene;

import org.game.AABB;
import org.game.BasicRenderer;
import org.game.Game;
import org.game.ParticleSystem;
import org.game.Triangle;
import org.game.VertexArrayBuffer;
import org.game.TriangleSelector.Visitor;

public class ParticleSystemRenderable implements Renderable {

    private ParticleSystem particles = null;
    private Triangle triangle = new Triangle();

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
        if(bounds.touches(node.bounds) || bounds.isEmpty()) {
            VertexArrayBuffer vertexBuffer = particles.vertexBuffer;

            for(int i = 0; i != vertexBuffer.getCount(); i += BasicRenderer.VERTEX_STRIDE * 3) {
                float x1 = vertexBuffer.get(i + 0);
                float y1 = vertexBuffer.get(i + 1);
                float z1 = vertexBuffer.get(i + 2);
                float x2 = vertexBuffer.get(i + BasicRenderer.VERTEX_STRIDE + 0);
                float y2 = vertexBuffer.get(i + BasicRenderer.VERTEX_STRIDE + 1);
                float z2 = vertexBuffer.get(i + BasicRenderer.VERTEX_STRIDE + 2);
                float x3 = vertexBuffer.get(i + BasicRenderer.VERTEX_STRIDE * 2 + 0);
                float y3 = vertexBuffer.get(i + BasicRenderer.VERTEX_STRIDE * 2 + 1);
                float z3 = vertexBuffer.get(i + BasicRenderer.VERTEX_STRIDE * 2 + 2);

                triangle.p1.set(x1, y1, z1).mulPosition(node.model);
                triangle.p2.set(x2, y2, z2).mulPosition(node.model);
                triangle.p3.set(x3, y3, z3).mulPosition(node.model);
                triangle.calcPlane();

                visitor.visit(triangle);
            }
        }
    }
    
}
