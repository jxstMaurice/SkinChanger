package dev.jxstmaurice.skinchanger.mixin;

import net.minecraft.client.Options;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Options.class)
public class MainMenuMixin extends Screen{
    protected MainMenuMixin(Component component) {
        super(component);
    }

    @Inject(method = "init",at = @At("TAIL"))
    private void init(CallbackInfo info) {
        Button btn = Button.builder(Component.literal("test"), button -> {
        }).size(100, 20).build();
        btn.setPosition(this.width - 207,5+20);
        this.addRenderableWidget(btn);
    }

}
