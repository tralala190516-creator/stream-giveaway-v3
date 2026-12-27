package sk.givez;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Giveaway Zone: Options, Tools a Text, plus cela obrazovka s animaciou. */
public class ZoneScreen extends Screen {
    private boolean draggingPanel;
    private boolean draggingText;

    public ZoneScreen() { super(Component.literal("Giveaway Zone")); }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    protected void init() {
        int cx = width / 2;

        // horna lista zaloziek
        String[] tabs = {"Giveaways", "Tools", "Text"};
        for (int i = 0; i < tabs.length; i++) {
            final Zone.Tab target = Zone.Tab.values()[i];
            String label = (Zone.tab == target ? "[ " : "") + tabs[i] + (Zone.tab == target ? " ]" : "");
            button(label, cx - 170 + i * 116, 6, 110, () -> { Zone.tab = target; rebuildWidgets(); });
        }

        switch (Zone.tab) {
            case GIVEAWAYS -> {
                for (int i = 0; i < Zone.GAMES.length; i++) {
                    final int index = i;
                    String label = (i == Zone.gameIndex ? "> " : "") + Zone.GAMES[i];
                    button(label, cx - 170 + (i % 2) * 176, 34 + (i / 2) * 24, 170,
                            () -> { Zone.gameIndex = index; Store.save(); rebuildWidgets(); });
                }
                field(cx - 82, 86, 156, Zone.prize, v -> Zone.prize = v);
                button("Time: " + Zone.duration + "s", cx - 170, 112, 110, () -> {
                    Zone.duration = Zone.duration >= 600 ? 30 : Zone.duration + 30;
                    Store.save();
                    rebuildWidgets();
                });
                button("Test entry", cx - 55, 112, 110, () -> Zone.join("test_player"));
                button("START", cx + 60, 112, 110, () -> { Zone.begin(); rebuildWidgets(); });
                button("New round", cx - 170, 140, 110, Zone::reset);
                button("Stop", cx + 60, 140, 110, Zone::finish);
            }
            case TOOLS -> {
                for (int i = 0; i < Zone.PLATFORMS.length; i++) {
                    final int index = i;
                    button("Connect " + Zone.PLATFORMS[i], cx - 170, 34 + i * 24, 170, () -> {
                        Zone.platform = index;
                        Zone.status = "Connected: " + Zone.PLATFORMS[index]
                                + (Zone.channel.isBlank() ? "" : " / " + Zone.channel);
                        Store.save();
                    });
                }
                button("Disconnect", cx + 6, 34, 170, () -> {
                    Zone.status = "Not connected";
                    Store.save();
                });
                field(cx - 82, 112, 156, Zone.channel, v -> Zone.channel = v);
                field(cx - 82, 136, 156, Zone.joinCommand, v -> Zone.joinCommand = v);
                button("Move HUD: " + (Zone.movePanel ? "ON" : "OFF"), cx - 170, 162, 170, () -> {
                    Zone.movePanel = !Zone.movePanel;
                    Zone.moveText = false;
                    Store.save();
                    rebuildWidgets();
                });
            }
            case TEXT -> {
                field(cx, 34, 340, Zone.screenText, v -> Zone.screenText = v);
                button("Show text: " + (Zone.textVisible ? "ON" : "OFF"), cx - 170, 60, 170, () -> {
                    Zone.textVisible = !Zone.textVisible;
                    Store.save();
                    rebuildWidgets();
                });
                button("Move text: " + (Zone.moveText ? "ON" : "OFF"), cx + 6, 60, 170, () -> {
                    Zone.moveText = !Zone.moveText;
                    Zone.movePanel = false;
                    Store.save();
                    rebuildWidgets();
                });
                button("Reset position", cx - 170, 86, 170, () -> {
                    Zone.textX = 40;
                    Zone.textY = 40;
                    Store.save();
                });
                button("Close", cx + 6, 86, 170, this::onClose);
            }
        }
        button("Close", cx - 170, height - 30, 110, this::onClose);
    }

    private void button(String label, int x, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> action.run()).bounds(x, y, w, 20).build());
    }

    private void field(int cx, int y, int w, String value, java.util.function.Consumer<String> save) {
        EditBox box = new EditBox(font, cx - w / 2, y, w, 20, Component.empty());
        box.setMaxLength(48);
        box.setValue(value);
        box.setResponder(value2 -> { save.accept(value2); Store.save(); });
        addRenderableWidget(box);
    }

    @Override
    public void tick() {
        Zone.tick();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (super.mouseClicked(mx, my, button)) return true;
        if (Zone.movePanel && Panel.inside(mx, my, Zone.panelX == 0 && !Zone.panelPlaced ? width - Panel.W - 6 : Zone.panelX,
                Zone.panelY == 0 && !Zone.panelPlaced ? 6 : Zone.panelY)) {
            draggingPanel = true;
            return true;
        }
        if (Zone.moveText && TextHud.inside(mx, my, font)) {
            draggingText = true;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dragX, double dragY) {
        if (draggingPanel) {
            Zone.panelX = (int) mx - Panel.W / 2;
            Zone.panelY = (int) my - 10;
            Zone.panelPlaced = true;
            return true;
        }
        if (draggingText) {
            Zone.textX = (int) mx - 20;
            Zone.textY = (int) my - 6;
            return true;
        }
        return super.mouseDragged(mx, my, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        if (draggingPanel || draggingText) {
            draggingPanel = false;
            draggingText = false;
            Store.save();
            return true;
        }
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        int cx = width / 2;

        if (Zone.live || Zone.finished) {
            // hra bezi cez celu obrazovku, vsetko ostatne ide pod nu
            g.fill(0, 0, width, height, 0xF0101018);
            Art.render(g, font, width, height);
            Fx.confetti(g, width, height);
            Panel.render(g, font, width);
            TextHud.render(g, font);
            if (Zone.finished) g.centeredText(font, "ROUND OVER", cx, height - 24, 0xFFFFD700);
            return;
        }

        g.centeredText(font, "GIVEAWAY ZONE", cx, 34 + 0, 0xFFFFD700);
        switch (Zone.tab) {
            case GIVEAWAYS -> {
                g.text(font, "Prize", cx - 166, 90, 0xFFFFFFFF);
                g.centeredText(font, "Entries: " + Zone.entries(), cx, 166, 0xFFAAAAAA);
                g.centeredText(font, "Pick a game, then press START", cx, height - 50, 0xFFAAAAAA);
            }
            case TOOLS -> {
                g.text(font, "Channel", cx - 166, 116, 0xFFFFFFFF);
                g.text(font, "Join command", cx - 166, 140, 0xFFFFFFFF);
                g.centeredText(font, Zone.status, cx, 192, 0xFFAAAAAA);
                g.centeredText(font, "Turn Move HUD on, then drag the panel where you want it",
                        cx, 208, 0xFFAAAAAA);
            }
            case TEXT -> {
                g.text(font, "Type anything, for example: pp", cx - 166, 12, 0xFFFFFFFF);
                g.centeredText(font, "Turn Move text on, then drag it around the screen",
                        cx, 112, 0xFFAAAAAA);
            }
        }
        TextHud.render(g, font);
        if (Zone.moveText && !Zone.screenText.isBlank()) TextHud.ghost(g, font, Zone.textX, Zone.textY, Zone.screenText);
    }
}
