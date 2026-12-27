package sk.streamgive;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Menu: Connect tlacidla, nastavenie giveawayu a cela obrazovka s hrou. */
public class GiveScreen extends Screen {
    private enum View { MENU, SETUP, ROUND }
    private View view = View.MENU;

    public GiveScreen() { super(Component.literal("Stream Giveaway")); }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    protected void init() {
        int cx = width / 2;
        if (view == View.ROUND) return;

        if (view == View.MENU) {
            // pripojenia na platformy
            for (int i = 0; i < Round.PLATFORMS.length; i++) {
                final int index = i;
                String label = "Connect " + Round.PLATFORMS[i];
                button(label, cx - 160, 30 + i * 24, 156, () -> {
                    Round.platform = index;
                    Round.status = "Connected: " + Round.PLATFORMS[index]
                            + (Round.channel.isBlank() ? "" : " / " + Round.channel);
                    Store.save();
                });
            }
            button("Disconnect", cx + 4, 30, 156, () -> {
                Round.status = "Not connected";
                Store.save();
            });
            if (Round.gameIndex > -1) {
                button("> " + Round.game(), cx + 4, 54, 156, () -> { view = View.SETUP; rebuildWidgets(); });
            }
            button("Open round screen", cx - 160, 106, 156, () -> { view = View.ROUND; rebuildWidgets(); });
            button("Close", cx + 4, 106, 156, this::onClose);
            return;
        }

        // SETUP
        field(cx, 40, 300, Round.prize, v -> Round.prize = v);
        field(cx, 64, 300, Round.channel, v -> Round.channel = v);
        field(cx, 88, 300, Round.joinCommand, v -> Round.joinCommand = v);
        button("Time: " + Round.duration + "s", cx - 160, 116, 104, () -> {
            Round.duration = Round.duration >= 600 ? 30 : Round.duration + 30;
            Store.save();
            rebuildWidgets();
        });
        button("Test entry", cx - 52, 116, 104, () -> Round.join("test_player"));
        button("START", cx + 56, 116, 104, () -> {
            Round.begin();
            view = View.ROUND;
            rebuildWidgets();
        });
        button("Back", cx - 160, height - 32, 104, () -> { view = View.MENU; rebuildWidgets(); });
        button("New round", cx + 56, height - 32, 104, Round::reset);
        return;
    }

    private void button(String label, int x, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> action.run()).bounds(x, y, w, 20).build());
    }

    private void field(int cx, int y, int w, String value, java.util.function.Consumer<String> save) {
        EditBox box = new EditBox(font, cx - w / 2, y, w, 20, Component.empty());
        box.setMaxLength(40);
        box.setValue(value);
        box.setResponder(save);
        addRenderableWidget(box);
    }

    @Override
    public void tick() {
        Round.tick();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        int cx = width / 2;
        switch (view) {
            case MENU -> {
                g.centeredText(font, "STREAM GIVEAWAY", cx, 12, 0xFFFFD700);
                g.centeredText(font, Round.status, cx, 136, 0xFFAAAAAA);
                g.centeredText(font, "Game: " + Round.game(), cx, 152, 0xFFFFFFFF);
            }
            case SETUP -> {
                g.centeredText(font, "SETUP", cx, 12, 0xFFFFD700);
                g.text(font, "Prize", cx - 150, 44, 0xFFFFFFFF);
                g.text(font, "Channel", cx - 150, 68, 0xFFFFFFFF);
                g.text(font, "Join command", cx - 150, 92, 0xFFFFFFFF);
                g.centeredText(font, "Entries: " + Round.entries(), cx, 146, 0xFFAAAAAA);
            }
            case ROUND -> {
                g.fill(0, 0, width, height, 0xCC101018);
                GameArt.render(g, font, width, height);
                HudPanel.render(g, font, width);
                Fx.banner(g, font, width, height, Round.winner);
            }
        }
    }
}
