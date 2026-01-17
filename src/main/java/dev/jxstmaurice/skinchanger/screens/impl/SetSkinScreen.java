package dev.jxstmaurice.skinchanger.screens.impl;

import dev.jxstmaurice.skinchanger.SkinChangeManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

import java.io.File;

public class SetSkinScreen extends Screen {
    private final Screen parent;
    private static File skinFile;
    private boolean isSlim = false;
    private final String sessionId;
    private Component statusMessage;

    public SetSkinScreen(Component component, Screen parent) {
        super(component);
        this.parent = parent;
        skinFile = null;

        this.sessionId = Minecraft.getInstance().getUser().getAccessToken();
    }

    @Override
    protected void init() {

        this.addRenderableWidget(Button.builder(Component.literal("Choose Skin"), button -> {
            File_Chooser_Window();
        }).size(100, 20).pos(this.width / 2 - 100 - 2, this.height / 2 - 30).build());
        this.addRenderableWidget(Button.builder(Component.literal("Type: Normal"), button -> {
            if (!isSlim) {
                button.setMessage(Component.literal("Type: Slim"));
                isSlim = true;
            } else {
                button.setMessage(Component.literal("Type: Normal"));
                isSlim = false;
            }
        }).size(100, 20).pos(this.width / 2 + 2, this.height / 2 - 30).build());

        this.addRenderableWidget(Button.builder(Component.literal("Change"), button -> {
            String skinType = isSlim ? "slim" : "classic";

            boolean changeStatus = SkinChangeManager.setSkin(skinFile, skinType, sessionId);

            if (changeStatus) {
                this.statusMessage = Component.literal("successful loaded Skin");
            } else {
                this.statusMessage = Component.literal("Failed to load Skin").withStyle(net.minecraft.ChatFormatting.RED);
            }
        }).size(100, 20).pos(this.width / 2 - 100 - 2, this.height / 2).build());

        this.addRenderableWidget(Button.builder(Component.literal("Back"), button -> {
            this.minecraft.setScreen(this.parent);
        }).size(100, 20).pos(this.width / 2 + 2, this.height / 2).build());
    }

    @Override
    public void render(net.minecraft.client.gui.GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        if (this.statusMessage != null) {
            guiGraphics.drawCenteredString(this.font, this.statusMessage, this.width / 2, this.height / 2 + 30, 0x00FF00);
        }
    }

    private void File_Chooser_Window() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            PointerBuffer aFilterPatterns = stack.mallocPointer(1);
            aFilterPatterns.put(stack.UTF8("*.png"));
            aFilterPatterns.flip();

            String result = TinyFileDialogs.tinyfd_openFileDialog(
                    "Choose Skin",
                    null,
                    aFilterPatterns,
                    "PNG Files",
                    false
            );

            if (result != null) {
                skinFile = new File(result);
            }
        }
    }
}
