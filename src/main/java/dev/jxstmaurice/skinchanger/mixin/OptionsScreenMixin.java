package dev.jxstmaurice.skinchanger.mixin;

import dev.jxstmaurice.skinchanger.screens.impl.SetSkinScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(OptionsScreen.class)
public class OptionsScreenMixin extends Screen {
    protected OptionsScreenMixin(Component component) {
        super(component);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void init(CallbackInfo info) {
        Button btn = Button.builder(Component.literal("Change Skin"), button -> this.minecraft.setScreen(new SetSkinScreen(Component.literal("Change Skin"), this))).size(100, 20).build();
        btn.setPosition(5, 5);
        this.addRenderableWidget(btn);
    }

}
