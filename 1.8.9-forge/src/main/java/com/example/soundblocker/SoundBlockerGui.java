package com.example.soundblocker;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.io.IOException;

public class SoundBlockerGui extends GuiScreen {
    private GuiTextField soundInput;
    private int scrollOffset = 0;
    private int maxScroll = 0;
    private final GuiScreen parentScreen;

    public SoundBlockerGui(GuiScreen parentScreen) {
        this.parentScreen = parentScreen;
    }

    public SoundBlockerGui() {
        this(null);
    }

    @Override
    public void initGui() {
        this.buttonList.clear();
        Keyboard.enableRepeatEvents(true);

        // Поле ввода (y = 30)
        this.soundInput = new GuiTextField(0, this.fontRendererObj, this.width / 2 - 100, 30, 200, 20);
        this.soundInput.setMaxStringLength(100);
        this.soundInput.setFocused(true);

        // Кнопка добавления (y = 55)
        this.buttonList.add(new GuiButton(1, this.width / 2 - 100, 55, 200, 20, "Add Sound"));
        
        // Кнопка Done всегда внизу (y = height - 30)
        this.buttonList.add(new GuiButton(0, this.width / 2 - 100, this.height - 30, 200, 20, "Done"));

        // Начало списка звуков (y = 95, чтобы не налезать на текст)
        int startY = 95;
        
        // Вычисляем скролл (оставляем место до кнопки Done)
        int totalHeight = SoundBlockerMod.blockedSounds.size() * 22;
        int visibleHeight = (this.height - 30) - startY; 
        maxScroll = Math.max(0, totalHeight - visibleHeight);

        // Создаем кнопки для звуков
        int id = 2;
        for (String sound : SoundBlockerMod.blockedSounds) {
            GuiButton btn = new GuiButton(id, this.width / 2 - 100, startY + ((id - 2) * 22) + scrollOffset, 200, 20, sound);
            this.buttonList.add(btn);
            id++;
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        this.drawCenteredString(this.fontRendererObj, "Sound Blocker", this.width / 2, 15, 0xFFFFFF);
        // Подсказку перенесли повыше, чтобы не налезала на кнопки
        this.drawCenteredString(this.fontRendererObj, "Click a sound to remove it", this.width / 2, 80, 0xAAAAAA);
        
        this.soundInput.drawTextBox();
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 0) { // Done
            this.mc.displayGuiScreen(this.parentScreen);
            SoundBlockerMod.saveConfig();
        } else if (button.id == 1) { // Add Sound
            String text = this.soundInput.getText().trim();
            if (!text.isEmpty() && !SoundBlockerMod.blockedSounds.contains(text)) {
                SoundBlockerMod.blockedSounds.add(text);
                SoundBlockerMod.saveConfig();
                this.soundInput.setText("");
                this.scrollOffset = 0;
                this.initGui(); 
            }
        } else if (button.id >= 2) { // Удаление
            String soundName = button.displayString;
            SoundBlockerMod.blockedSounds.remove(soundName);
            SoundBlockerMod.saveConfig();
            this.initGui();
        }
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) {
            scrollOffset += (wheel > 0 ? 22 : -22);
            if (scrollOffset > 0) scrollOffset = 0;
            if (scrollOffset < -maxScroll) scrollOffset = -maxScroll;

            int startY = 95;
            int id = 2;
            for (GuiButton button : this.buttonList) {
                if (button.id >= 2) {
                    button.yPosition = startY + ((id - 2) * 22) + scrollOffset;
                    id++;
                }
            }
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        this.soundInput.textboxKeyTyped(typedChar, keyCode);

        if (keyCode == Keyboard.KEY_RETURN && this.soundInput.isFocused()) {
            actionPerformed(this.buttonList.get(1));
        } else if (keyCode == Keyboard.KEY_ESCAPE) {
            this.mc.displayGuiScreen(this.parentScreen);
            SoundBlockerMod.saveConfig();
        } else {
            super.keyTyped(typedChar, keyCode);
        }
    }

    @Override
    public void updateScreen() {
        this.soundInput.updateCursorCounter();
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        SoundBlockerMod.saveConfig();
    }
}