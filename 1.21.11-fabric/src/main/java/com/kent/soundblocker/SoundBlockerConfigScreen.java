package com.kent.soundblocker;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;

public class SoundBlockerConfigScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget inputField;
    private ButtonWidget enabledButton;

    public SoundBlockerConfigScreen(Screen parent) {
        super(Text.translatable("soundblocker.config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;

        // Кнопка Вкл/Выкл
        this.enabledButton = this.addDrawableChild(ButtonWidget.builder(
                getEnabledText(), button -> {
                    SoundBlockerConfig.enabled = !SoundBlockerConfig.enabled;
                    SoundBlockerConfig.save();
                    button.setMessage(getEnabledText());
                }).dimensions(centerX - 100, 30, 200, 20).build());

        // Поле ввода
        this.inputField = new TextFieldWidget(this.textRenderer, centerX - 100, 60, 150, 20,
                Text.translatable("soundblocker.config.hint"));
        this.inputField.setMaxLength(100);
        this.addDrawableChild(this.inputField);

        // Кнопка Добавить
        this.addDrawableChild(ButtonWidget.builder(
                Text.translatable("soundblocker.config.add"),
                button -> {
                    String val = inputField.getText().trim();
                    if (!val.isEmpty()) {
                        SoundBlockerConfig.blockedSounds.add(val);
                        SoundBlockerConfig.save();
                        inputField.setText("");
                        this.clearAndInit(); // Перерисовка, чтобы сразу обновить список
                    }
                }).dimensions(centerX + 60, 60, 40, 20).build());

        // Список звуков (рисуем как кнопки для удаления)
        int y = 90;
        List<String> sounds = new ArrayList<>(SoundBlockerConfig.blockedSounds);
        for (String sound : sounds) {
            this.addDrawableChild(ButtonWidget.builder(
                    Text.literal("- " + sound).formatted(Formatting.RED),
                    button -> {
                        SoundBlockerConfig.blockedSounds.remove(sound);
                        SoundBlockerConfig.save();
                        this.clearAndInit(); // Перерисовка
                    }).dimensions(centerX - 100, y, 200, 18).build());
            y += 22;
        }

        // Кнопка Назад
        this.addDrawableChild(ButtonWidget.builder(
                Text.translatable("gui.done"),
                button -> this.client.setScreen(parent))
                .dimensions(centerX - 50, this.height - 30, 100, 20).build());
    }

    private Text getEnabledText() {
        return Text.translatable("soundblocker.config.enabled")
                .append(": ")
                .append(SoundBlockerConfig.enabled
                        ? Text.literal("ON").formatted(Formatting.GREEN)
                        : Text.literal("OFF").formatted(Formatting.RED));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Убрали this.renderBackground, так как в 1.21.11 он вызывает двойной blur
        // super.render сам отрисует фон и виджеты
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 10, 0xFFFFFF);
    }
}