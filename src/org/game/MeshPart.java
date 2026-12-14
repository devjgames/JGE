package org.game;

public class MeshPart extends TaggedResource implements TriangleSelector {

    public final VertexArrayBuffer vertexBuffer;
    public final VertexElementBuffer vertexElementBuffer;
    public final AABB bounds = new AABB();
    public final Mesh parent;

    private final AABB iBounds = new AABB();

    private Triangle triangle = new Triangle();

    public MeshPart(int vertexBufferCountAdder, int vertexElementBufferCountAdder, Mesh parent) {
        vertexBuffer = new VertexArrayBuffer(vertexBufferCountAdder);
        vertexElementBuffer = new VertexElementBuffer(vertexElementBufferCountAdder);
        this.parent = parent;
    }

    public AABB getIBounds() {
        return iBounds;
    }

    public void calcBounds() throws Exception {
        bounds.set(iBounds).transform(parent.model);
        bounds.buffer(1, 1, 1);
    }

    @Override
    public void select(AABB bounds, Object userData, Visitor visitor) {
        if(this.bounds.touches(bounds)) {
            for(int i = 0; i != vertexElementBuffer.getCount(); i += 3) {
                try {
                    int i1 = vertexElementBuffer.get(i + 0);
                    int i2 = vertexElementBuffer.get(i + 1);
                    int i3 = vertexElementBuffer.get(i + 2);
                    float x1 = vertexBuffer.get(i1 * BasicRenderer.VERTEX_STRIDE + 0);
                    float y1 = vertexBuffer.get(i1 * BasicRenderer.VERTEX_STRIDE + 1);
                    float z1 = vertexBuffer.get(i1 * BasicRenderer.VERTEX_STRIDE + 2);
                    float x2 = vertexBuffer.get(i2 * BasicRenderer.VERTEX_STRIDE + 0);
                    float y2 = vertexBuffer.get(i2 * BasicRenderer.VERTEX_STRIDE + 1);
                    float z2 = vertexBuffer.get(i2 * BasicRenderer.VERTEX_STRIDE + 2);
                    float x3 = vertexBuffer.get(i3 * BasicRenderer.VERTEX_STRIDE + 0);
                    float y3 = vertexBuffer.get(i3 * BasicRenderer.VERTEX_STRIDE + 1);
                    float z3 = vertexBuffer.get(i3 * BasicRenderer.VERTEX_STRIDE + 2);

                    triangle.p1.set(x1, y1, z1).mulPosition(parent.model);
                    triangle.p2.set(x2, y2, z2).mulPosition(parent.model);
                    triangle.p3.set(x3, y3, z3).mulPosition(parent.model);
                    triangle.calcPlane();

                    visitor.visit(triangle, userData);
                } catch(Exception ex) {
                    Log.getInstance().put(0, ex);
                }
            }
        }
    }

    @Override
    public void destroy() {
        vertexBuffer.destroy();
        vertexElementBuffer.destroy();
        super.destroy();
    }
}
