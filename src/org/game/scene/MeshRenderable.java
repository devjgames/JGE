package org.game.scene;

import org.game.AABB;
import org.game.BasicRenderer;
import org.game.Mesh;
import org.game.MeshLoader;
import org.game.MeshPart;
import org.game.Triangle;
import org.game.TriangleSelector.Visitor;
import org.joml.GeometryUtils;

public class MeshRenderable implements Renderable {

    private Mesh mesh = null;

    private Triangle triangle = new Triangle();

    public MeshRenderable(Mesh mesh) {
        this.mesh = mesh;
    }

    public Mesh getMesh() {
        return mesh;
    }

    @Override
    public void select(AABB bounds, SceneNode node, Visitor visitor) throws Exception {
        if(bounds.touches(node.bounds) || bounds.isEmpty()) {
            for(int i = 0; i != mesh.getPartCount(); i++) {
                MeshPart part = mesh.getPart(i);

                for(int j = 0; j != part.getTriangleCount(); j++) {
                    part.getTriangle(j, triangle);
                    triangle.p1.mulPosition(node.model);
                    triangle.p2.mulPosition(node.model);
                    triangle.p3.mulPosition(node.model);
                    GeometryUtils.normal(triangle.p1, triangle.p2, triangle.p3, triangle.n);
                    triangle.d = -triangle.n.dot(triangle.p1);
                    visitor.visit(triangle);
                }
            }
        }
    }

    @Override
    public void calcBounds(AABB bounds) throws Exception {
        bounds.union(mesh.bounds);
    }

    @Override
    public void update(Scene scene, SceneNode node) throws Exception {
    }

    @Override
    public void render(Scene scene, SceneNode node, BasicRenderer renderer) throws Exception {
        for(int i = 0; i != mesh.getPartCount(); i++) {
            MeshPart part = mesh.getPart(i);

            renderer.setTexture(part.get(MeshLoader.TEXTURE));
            renderer.setDecal(part.get(MeshLoader.DECAL));
            renderer.draw(part.vertexBuffer, part.vertexElementBuffer);
        }
    }
    
}
