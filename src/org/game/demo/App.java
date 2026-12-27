package org.game.demo;

import org.game.Game;
import org.game.KeyFrameMesh;
import org.game.UIHelper;

import org.game.Game.VidMode;
import org.game.scene.GameSystem;

import org.game.ThreadHelper;

public class App {

    public static void main(String[] args) throws Exception {
        ThreadHelper.startOnFirstThread(args, "JGE.jar");

        VidMode mode = UIHelper.menu();

        GameSystem gs = null;

        try {
            gs = new GameSystem(mode, 23, 1000, 550, true, null,
                new Tile("coins.obj"),
                new Tile("corner.obj"),
                new Tile("door-way.obj"),
                new Tile("flats.obj"),
                new Tile("hall-corner.obj"),
                new Tile("hall-end.obj"),
                new Tile("hall-ramp.obj"),
                new Tile("hall-short.obj"),
                new Tile("hall-side.obj"),
                new Tile("side.obj"),
                new Torch(),
                new Axis(),
                new Orb(),
                new Player(),
                new Door(),
                new Portal(),
                new Start(),
                new Monster()
            );
            Game.getInstance().getResources().setLoader((file, extension) -> {
                if(file.isDirectory()) {
                    return KeyFrameMesh.load(file);
                }
                return null;
            });
            gs.run();
        } finally {
            if(gs != null) {
                gs.destroy();
            }
        }
    }
}