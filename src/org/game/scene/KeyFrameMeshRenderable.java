package org.game.scene;

import org.game.AABB;
import org.game.BasicRenderer;
import org.game.KeyFrameMesh;
import org.game.MeshLoader;
import org.game.MeshPart;
import org.game.Triangle;
import org.game.TriangleSelector.Visitor;
import org.joml.GeometryUtils;

public class KeyFrameMeshRenderable implements Renderable {

    private KeyFrameMesh mesh = null;

    private Triangle triangle = new Triangle();

    public KeyFrameMeshRenderable(KeyFrameMesh mesh) {
        this.mesh = mesh;
    }

    public KeyFrameMesh getMesh() {
        return mesh;
    }

    @Override
    public void calcBounds(AABB bounds) throws Exception {
        bounds.union(mesh.getMesh().bounds);
    }

    @Override
    public void update(Scene scene, SceneNode node) throws Exception {
        mesh.update();
    }

    @Override
    public void render(Scene scene, SceneNode node, BasicRenderer renderer) throws Exception {
        for(int i = 0; i != mesh.getMesh().getPartCount(); i++) {
            MeshPart part = mesh.getMesh().getPart(i);

            renderer.setTexture(part.get(MeshLoader.TEXTURE));
            renderer.setDecal(part.get(MeshLoader.DECAL));
            renderer.draw(part.vertexBuffer, part.vertexElementBuffer);
        } 
    }

    @Override
    public void select(AABB bounds, SceneNode node, Visitor visitor) throws Exception {
        if(bounds.touches(node.bounds) || bounds.isEmpty()) {
            for(int i = 0; i != mesh.getMesh().getPartCount(); i++) {
                MeshPart part = mesh.getMesh().getPart(i);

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
    
}
