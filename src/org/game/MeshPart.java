package org.game;

public class MeshPart extends TaggedResource {

    public final VertexArrayBuffer vertexBuffer;
    public final VertexElementBuffer vertexElementBuffer;
    public final AABB bounds = new AABB();

    public MeshPart(int vertexBufferCountAdder, int vertexElementBufferCountAdder) {
        vertexBuffer = new VertexArrayBuffer(vertexBufferCountAdder);
        vertexElementBuffer = new VertexElementBuffer(vertexElementBufferCountAdder);
    }

    public void calcBounds() throws Exception {
        vertexBuffer.calcBounds(bounds, BasicRenderer.getVertexAttributes());
    }

    public int getTriangleCount() {
        return vertexElementBuffer.getCount() / 3;
    }

    public Triangle getTriangle(int i, Triangle triangle) {     
        try {
            int i1 = vertexElementBuffer.get(i * 3 + 0);
            int i2 = vertexElementBuffer.get(i * 3 + 1);
            int i3 = vertexElementBuffer.get(i * 3 + 2);
            float x1 = vertexBuffer.get(i1 * BasicRenderer.VERTEX_STRIDE + 0);
            float y1 = vertexBuffer.get(i1 * BasicRenderer.VERTEX_STRIDE + 1);
            float z1 = vertexBuffer.get(i1 * BasicRenderer.VERTEX_STRIDE + 2);
            float x2 = vertexBuffer.get(i2 * BasicRenderer.VERTEX_STRIDE + 0);
            float y2 = vertexBuffer.get(i2 * BasicRenderer.VERTEX_STRIDE + 1);
            float z2 = vertexBuffer.get(i2 * BasicRenderer.VERTEX_STRIDE + 2);
            float x3 = vertexBuffer.get(i3 * BasicRenderer.VERTEX_STRIDE + 0);
            float y3 = vertexBuffer.get(i3 * BasicRenderer.VERTEX_STRIDE + 1);
            float z3 = vertexBuffer.get(i3 * BasicRenderer.VERTEX_STRIDE + 2);

            triangle.p1.set(x1, y1, z1);
            triangle.p2.set(x2, y2, z2);
            triangle.p3.set(x3, y3, z3);
            triangle.calcPlane();
        } catch(Exception ex) {
            Log.getInstance().put(0, ex);
        }
        return triangle;
    }

    @Override
    public void destroy() {
        vertexBuffer.destroy();
        vertexElementBuffer.destroy();
        super.destroy();
    }
}
