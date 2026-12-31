package org.game;

import java.util.Vector;

import org.game.Game.VidMode;

public class UIHelper {

    private static boolean quit = true;

    public static boolean quit() {
        return quit;
    }
    
    public static VidMode menu() throws Exception {
        Game game = null;
        VidMode mode = null;

        quit = true;

        try {
            game = new Game(1, 1, "Menu", false);

            SpriteRenderer renderer = game.getResources().manage(new SpriteRenderer());
            UI ui = new UI(renderer);
            Vector<Object> modes = game.getPrimaryMonitorVideoModes();
            int selectedIndex = -1;
            int index = -1;

            while (game.beginFrame()) {
                int x = 0;

                GFX.clear(UIColors.BACKGROUND);
                GFX.setBlendState(BlendState.ALPHA);
                GFX.setDepthState(DepthState.NONE);
                GFX.setCullState(CullState.NONE);
                ui.begin();
                ui.moveTo(10, 10);
                index = ui.list("mode.list", modes, 6, 20, selectedIndex, 0);
                x = ui.x();
                ui.addRow(5);
                if(ui.button("play.button", "Play", false, 0)) {
                    quit = false;
                    break;
                }
                ui.addRow(5);
                if(index != -1) {
                    ui.label("mode.label", modes.get(index).toString(), 20, 0);
                }
                ui.addRow(0);
                ui.end(game);
                game.endFrame();

                selectedIndex = -2;
                game.setWindowSize(x + 10, ui.y() + 10);
            }

            if(index != -1) {
                mode = (VidMode)modes.get(index);
            }

        } finally {
            if(game != null) {
                game.destroy();
            }
        }
        return mode;
    }
}
