package dev.jxstmaurice.skinchanger.screens.impl;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class SetNameScreen extends Screen {
    private final Screen parent;
    public SetNameScreen(Component component, Screen parent) {
        super(component);
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
    }
}
