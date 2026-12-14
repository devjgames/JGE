package org.game.demo;

import java.io.File;
import java.util.Vector;

import org.game.BasicRenderer;
import org.game.BlendState;
import org.game.CameraHelper;
import org.game.Collider;
import org.game.CullState;
import org.game.DepthState;
import org.game.GFX;
import org.game.Game;
import org.game.ThreadHelper;
import org.game.Keys;
import org.game.Log;
import org.game.Mat4;
import org.game.Mesh;
import org.game.MeshLoader;
import org.game.MeshPart;
import org.game.Resource;
import org.game.SpriteRenderer;
import org.game.Texture;
import org.game.UI;
import org.game.UIColors;
import org.game.Vec3;
import org.game.Game.VidMode;
import org.game.SoundEngine.Sound;

public class Main {

    private static VidMode mode = null;

    private static void menu() throws Exception {
        Game game = null;
        boolean quit = true;

        try {
            game = new Game(248, 250, "Menu", false);

            SpriteRenderer renderer = game.getResources().manage(new SpriteRenderer());
            Texture font = game.getResources().load(new File("sprites.png"));
            UI ui = new UI(renderer, font, 16, 10, 12, 14, 5);
            Vector<Object> modes = game.getPrimaryMonitorVideoModes();
            int selectedIndex = -1;
            int index = -1;

            while (game.beginFrame()) {
                GFX.clear(UIColors.BACKGROUND);
                GFX.setBlendState(BlendState.ALPHA);
                GFX.setDepthState(DepthState.NONE);
                GFX.setCullState(CullState.NONE);
                ui.begin();
                ui.moveTo(10, 10);
                index = ui.list("mode.list", modes, 6, 20, selectedIndex, 0);
                ui.addRow(5);
                if(ui.button("play.button", "Play", false, 0)) {
                    quit = false;
                    break;
                }
                ui.addRow(5);
                if(index != -1) {
                    ui.label("mode.label", modes.get(index).toString(), 20, 0);
                }
                ui.end(game);
                game.endFrame();

                selectedIndex = -2;
            }

            if(index != -1) {
                mode = (VidMode)modes.get(index);
                Log.getInstance().put(1, "\n\n" + mode + "\n\n");
            }

        } finally {
            if(game != null) {
                game.destroy();
            }
        }
        if(quit) {
            System.exit(0);
        }
    }

    public static void main(String[] args) throws Exception {
        ThreadHelper.startOnFirstThread(args, "JGE.jar");

        menu();

        Game game = null;

        try {
            game = new Game(1000, 600, "JGE - Press ESC to Quit", false);

            if(mode != null) {
                Log.getInstance().put(1, "\n\n" + mode + "\n\n");
                game.setWindowMonitor(mode);
            }

            SpriteRenderer spriteRenderer = game.getResources().manage(new SpriteRenderer());
            BasicRenderer basicRenderer = game.getResources().manage(new BasicRenderer());
            Texture font = game.getResources().load(new File("sprites.png"));
            Mesh map = game.getResources().load(new File("pf", "map.obj"));
            Mat4 projection = new Mat4();
            Mat4 view = new Mat4();
            Vec3 eye = new Vec3(128, 128, -128);
            Vec3 target = (Vec3)eye.add(1, 0, 1, new Vec3());
            Vec3 up = new Vec3(0, 1, 0);
            Vec3 d = new Vec3();
            Vec3 f = new Vec3();
            Collider collider = new Collider();

            collider.selectors.add(map);

            game.setMouseGrabbed(true);
            game.resetTimer();

            while(game.beginFrame()) {
                basicRenderer.begin(game.getFrameWidth(), game.getFrameHeight(), 0, 0, 0, 1);
                basicRenderer.setProjection(
                    (Mat4)projection.identity().perspective(
                        (float)Math.toRadians(60), game.getFrameWidth() / (float)game.getFrameHeight(), 1, 25000)
                    );
                basicRenderer.setView((Mat4)view.identity().lookAt(eye, target, up));
                basicRenderer.setLightCount(3);
                basicRenderer.setLightColor(0, 0, 2, 4, 1);
                basicRenderer.setLightRadius(0, 250);
                basicRenderer.setLightPosition(0, 128, 128, -128);
                basicRenderer.setLightColor(1, 0, 2, 4, 1);
                basicRenderer.setLightRadius(1, 250);
                basicRenderer.setLightPosition(1, 640, 128, -512);
                basicRenderer.setLightColor(2, 4, 2, 0, 1);
                basicRenderer.setLightRadius(2, 150);
                basicRenderer.setLightPosition(2, 576, 192, -192);
                basicRenderer.setModel(map.model);
                basicRenderer.setModelIT(map.modelIT);
                for(int i = 0; i != map.getPartCount(); i++) {
                    MeshPart part = map.getPart(i);

                    basicRenderer.setTexture(part.get(MeshLoader.TEXTURE));
                    basicRenderer.setAmbientColor(map.get(MeshLoader.AMBIENT_COLOR));
                    basicRenderer.setDiffuseColor(map.get(MeshLoader.DIFFUSE_COLOR));

                    basicRenderer.draw(part.vertexBuffer, part.vertexElementBuffer);
                }
                basicRenderer.end();

                GFX.clear(0, 0, 0, 1);
                GFX.setDepthState(DepthState.NONE);
                GFX.setBlendState(BlendState.ALPHA);
                GFX.setCullState(CullState.NONE);
                spriteRenderer.setProjection(game.getFrameWidth(), game.getFrameHeight());
                spriteRenderer.begin(basicRenderer.getRenderTarget().getTexture(0));
                spriteRenderer.push(
                    0, 0, game.getFrameWidth(), game.getFrameHeight(), 
                    0, 0, game.getFrameWidth(), game.getFrameHeight(), 
                    1, 1, 1, 1, 1, 1, 1, 1, true
                );
                spriteRenderer.end();
                spriteRenderer.begin(font);
                spriteRenderer.push(
                    "FPS = " + game.getFPS() + "\n" +
                    "RES = " + Resource.getInstances() + "\n" + 
                    "TRI = " + basicRenderer.getTrianglesRendered() + "\n" +
                    "TST = " + collider.getTested() + "\n" +
                    "EYE = " + (int)eye.x + ", " + (int)eye.y + ", " + (int)eye.z,
                    16, 10, 12, 
                    game.getScale() * 2, 5, 10 * game.getScale(), 10 * game.getScale(), 
                    1, 1, 0, 1, 1, 0.5f, 0, 1
                );
                spriteRenderer.end();
                game.endFrame();

                CameraHelper.rotateAroundEye(eye, target, up, game.getDeltaX() * 0.025f, game.getDeltaY() * 0.025f);

                target.sub(eye, d).normalize();
                f.set(d);
                f.y = 0;

                collider.velocity.mul(0, 1, 0);
                if(f.length() > 0.0000001f) {
                    if(game.isMouseButtonDown(0)) {
                        f.mul(100);
                    } else if(game.isMouseButtonDown(1)) {
                        f.mul(-100);
                    } else {
                        f.zero();
                    }
                    collider.velocity.add(f);
                }
                if(game.isKeyDown(Keys.KEY_SPACE) && collider.isOnGround()) {
                    Sound sound = game.getResources().load(new File("jump.wav"));

                    sound.setVolume(0.05f);
                    sound.play(false);

                    collider.velocity.y = 1000;
                }
                collider.velocity.y -= 2000 * game.getElapsedTime();
                collider.resolve(eye);
                eye.add(d, target);

                if(game.isKeyDown(Keys.KEY_ESCAPE)) {
                    break;
                }
            }
        } finally {
            if(game != null) {
                game.destroy();
            }
        }
    }
}