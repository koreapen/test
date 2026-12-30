package com.deemo.fantasyclass.client;

import com.deemo.fantasyclass.ClassType;
import com.deemo.fantasyclass.ModPackets;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class ClassSelectScreen extends Screen {
    private static final Identifier BOOK =
            new Identifier("fantasyclass", "textures/gui/book.png");

    private static final ClassType[] CLASSES = ClassType.values();
    private int index = 0;

    private static final int BOOK_W = 512;
    private static final int BOOK_H = 360;

    public ClassSelectScreen() {
        super(Text.literal("운명의 서 - 직업 선택"));
    }

    private ClassType selected() {
        return CLASSES[index];
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);

        int x = (width - BOOK_W) / 2;
        int y = (height - BOOK_H) / 2;

        context.getMatrices().push();
        context.drawTexture(BOOK, x, y, 0, 0, BOOK_W, BOOK_H, BOOK_W, BOOK_H);

        ClassType type = selected();

        // Left-page emblem: render the class item as a large illustration stand-in.
        context.drawItem(new ItemStack(type.icon), x + 105, y + 100);
        context.drawItem(new ItemStack(type.icon), x + 135, y + 125);

        // Left page title and subtitle.
        centered(context, type.displayName, x + 140, y + 264, 0xFF3B2414);
        centered(context, "— " + type.subtitle + " —", x + 140, y + 286, 0xFF4B301B);

        // Right page header and description.
        context.drawText(textRenderer, type.displayName + " - " + type.name(),
                x + 285, y + 55, 0xFF3B2414, false);
        context.drawText(textRenderer, type.description,
                x + 285, y + 91, 0xFF3B2414, false);

        context.drawText(textRenderer, "◆ 패시브 능력",
                x + 285, y + 135, 0xFF55351C, false);
        context.drawText(textRenderer, "· " + type.passive,
                x + 295, y + 157, 0xFF3B2414, false);

        context.drawText(textRenderer, "◆ 액티브 스킬",
                x + 285, y + 196, 0xFF55351C, false);
        context.drawText(textRenderer, "· " + type.active,
                x + 295, y + 218, 0xFF3B2414, false);

        context.drawText(textRenderer, "체력    " + stars(type.healthStars),
                x + 285, y + 263, 0xFF3B2414, false);
        context.drawText(textRenderer, "공격력  " + stars(type.attackStars),
                x + 285, y + 282, 0xFF3B2414, false);
        context.drawText(textRenderer, "이동 속도 " + stars(type.speedStars),
                x + 285, y + 301, 0xFF3B2414, false);

        centered(context, "SPACE : 직업 선택", width / 2, y + 337, 0xFFFFE2B0);

        context.getMatrices().pop();
        super.render(context, mouseX, mouseY, delta);
    }

    private String stars(int count) {
        return "★".repeat(count) + "☆".repeat(5 - count);
    }

    private void centered(DrawContext context, String text, int centerX, int y, int color) {
        context.drawCenteredTextWithShadow(textRenderer, text, centerX, y, color);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int x = (width - BOOK_W) / 2;
            int y = (height - BOOK_H) / 2;

            if (mouseY >= y + 145 && mouseY <= y + 216) {
                if (mouseX >= x && mouseX <= x + 40) {
                    index = (index - 1 + CLASSES.length) % CLASSES.length;
                    return true;
                }
                if (mouseX >= x + 472 && mouseX <= x + 512) {
                    index = (index + 1) % CLASSES.length;
                    return true;
                }
            }

            if (mouseX >= x + 170 && mouseX <= x + 342
                    && mouseY >= y + 319 && mouseY <= y + 360) {
                ModPackets.sendClassSelection(selected());
                close();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 263) { // GLFW_KEY_LEFT
            index = (index - 1 + CLASSES.length) % CLASSES.length;
            return true;
        }
        if (keyCode == 262) { // GLFW_KEY_RIGHT
            index = (index + 1) % CLASSES.length;
            return true;
        }
        if (keyCode == 32) { // SPACE
            ModPackets.sendClassSelection(selected());
            close();
            return true;
        }
        if (keyCode == 256) { // ESC
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
