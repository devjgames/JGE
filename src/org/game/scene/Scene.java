package org.game.scene;

import org.game.Frustum;
import org.game.Game;
import org.game.Mat4;
import org.game.Vec3;
import org.game.Vec4;

public class Scene {
    
    public final Vec3 eye = new Vec3(100, 100, 100);
    public final Vec3 target = new Vec3();
    public final Vec3 up = new Vec3(0, 1, 0);
    public float fieldOfViewDegrees = 60;
    public float zNear = 1;
    public float zFar = 25000;
    public final Mat4 view = new Mat4();
    public final Mat4 projection = new Mat4();
    public final Frustum frustum = new Frustum();
    public final SceneNode root = new SceneNode();
    public final Vec4 backgroundColor = new Vec4(0.15f, 0.15f, 0.15f, 1);
    public final String name;

    private final Mat4 m = new Mat4();

    public Scene(String name) {
        this.name = name;
    }

    public void calcBoundsAndTransform() {
        root.calcBoundsAndTransform();
        view.identity().lookAt(eye, target, up);
        projection.identity().perspective(
            (float)Math.toRadians(fieldOfViewDegrees), 
            Game.getInstance().getFrameWidth() / (float)Game.getInstance().getFrameHeight(), 
            zNear, zFar
        );
        frustum.set(m.set(projection).mul(view));
    }
}
