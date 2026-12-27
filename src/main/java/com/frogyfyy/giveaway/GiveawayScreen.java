package com.frogyfyy.giveaway;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * Client-side visual prototype. Keeps the supplied frame layout:
 * header, narrow scrollable left rail and one large right workspace.
 */
public final class GiveawayScreen extends Screen {
    private static final int BG = 0xE8050B18;
    private static final int PANEL = 0xF0061428;
    private static final int PANEL2 = 0xF00A1D36;
    private static final int EDGE = 0xFF078FE8;
    private static final int CYAN = 0xFF19C9FF;
    private static final int WHITE = 0xFFF0F7FF;
    private static final int MUTED = 0xFF9AB8D5;
    private static final int GREEN = 0xFF18E875;
    private static final int GOLD = 0xFFFFC42E;
    private static final int PURPLE = 0xFFB64BFF;

    private final String[] tabs = {
        "Розыгрыш", "Pay Confirm", "Трансляция", "Переводчик",
        "HUD", "Настройки", "Язык", "О моде"
    };
    private int activeTab = 0;
    private int scroll = 0;
    private int selectedGame = 0;
    private boolean collecting = false;
    private boolean stakeDone = false;
    private boolean showTranslation = false;
    private boolean awaitingConfirmation = false;
    private long threshold = 10_000_000_000L;
    private long payment = 500_000_000L;
    private int prizeMillions = 100;
    private int durationMinutes = 5;
    private String joinCode = "!bubbleblo";
    private String translatorInput = "";
    private String translatorOutput = "Перевод появится здесь";
    private String fromLanguage = "Автоопределение";
    private String toLanguage = "Русский";
    private final List<String> participants = new ArrayList<>(List.of(
        "PixelFox", "FroggyFan", "GreenTurtle", "SkyPlayer", "BlockMaster", "MangoMC"
    ));
    private static final String[] BUTTONS = {
        "[Начать набор]", "[Завершить набор]", "[Добавить тестового участника]"
    };
    private final String[] games = {
        "Гонки", "Кто лопнет?", "Лучший пирог", "Двери 50/50",
        "Lucky Block", "Паркур", "Красный / зелёный свет", "Стеклянный мост", "Сундуки удачи"
    };

    private int frameX, frameY, frameW, frameH, headerH, railW, contentX, contentY, contentW, contentH;
    private int railTop, railBottom;
    private int statsX = 0, statsY = 0;
    private boolean draggingStats = false;
    private double dragOffsetX, dragOffsetY;

    public GiveawayScreen() {
        super(Component.literal("FrogyFyy Giveaway mod"));
    }

    private void layout() {
        frameW = Math.min(1240, width - 28);
        frameH = Math.min(760, height - 28);
        frameX = (width - frameW) / 2;
        frameY = (height - frameH) / 2;
        headerH = Math.max(54, frameH / 12);
        railW = Math.max(170, frameW / 5);
        contentX = frameX + railW + 14;
        contentY = frameY + headerH + 14;
        contentW = frameW - railW - 28;
        contentH = frameH - headerH - 28;
        railTop = frameY + headerH + 14;
        railBottom = frameY + frameH - 14;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        layout();
        g.fill(0, 0, width, height, BG);
        // Original silhouette: one header, slim left rail, one large workspace.
        panel(g, frameX, frameY, frameW, frameH, PANEL, EDGE);
        panel(g, frameX + 8, frameY + 8, frameW - 16, headerH - 12, PANEL2, EDGE);
        panel(g, frameX + 8, frameY + headerH, railW - 2, frameH - headerH - 8, PANEL2, EDGE);
        panel(g, contentX, contentY, contentW, contentH, PANEL2, EDGE);

        // Header: live player name followed by the exact mod title. No window icons.
        String playerName = minecraft != null ? minecraft.getUser().getName() : "PlayerName";
        g.drawString(font, playerName, frameX + 24, frameY + 23, WHITE);
        g.fill(frameX + 126, frameY + 21, frameX + 134, frameY + 29, GREEN);
        g.drawString(font, "|", frameX + 148, frameY + 22, CYAN);
        g.drawString(font, "FrogyFyy Giveaway mod", frameX + 170, frameY + 22, CYAN);
        String twitch = "Twitch: не подключён";
        g.drawString(font, twitch, frameX + frameW - font.width(twitch) - 24, frameY + 23, MUTED);

        // Scrollable navigation rail; no "Главная" page.
        g.enableScissor(frameX + 10, railTop + 8, frameX + railW - 10, railBottom - 48);
        int rowY = railTop + 14 - scroll;
        for (int i = 0; i < tabs.length; i++) {
            int yy = rowY + i * 42;
            if (yy + 36 < railTop || yy > railBottom) continue;
            boolean selected = i == activeTab;
            panel(g, frameX + 14, yy, railW - 34, 36,
                selected ? 0xFF073B70 : 0xFF07182D, selected ? CYAN : 0xFF07528A);
            g.drawString(font, tabs[i], frameX + 28, yy + 13, selected ? CYAN : WHITE);
        }
        g.disableScissor();
        g.drawString(font, "Колесо мыши — прокрутка", frameX + 18, railBottom - 34, MUTED);
        g.drawString(font, "B — меню", frameX + 18, railBottom - 18, PURPLE);

        // Compact movable player stats card (drag it with the left mouse button).
        if (statsX == 0) { statsX = frameX + frameW - 238; statsY = frameY + headerH + 12; }
        int sx = statsX, sy = statsY;
        panel(g, sx, sy, 220, 112, 0xF006142B, CYAN);
        String statsName = minecraft != null ? minecraft.getUser().getName() : "PlayerName";
        g.drawString(font, statsName, sx + 10, sy + 8, WHITE);
        g.drawString(font, "Баланс: " + PlayerStats.compact(PlayerStats.balance), sx + 10, sy + 27, GREEN);
        g.drawString(font, "Профит за день: " + (PlayerStats.dailyProfit >= 0 ? "+" : "") + PlayerStats.compact(PlayerStats.dailyProfit), sx + 10, sy + 45, GREEN);
        g.drawString(font, "Текущая серия: " + (PlayerStats.currentStreak > 0 ? "+" : "") + PlayerStats.currentStreak, sx + 10, sy + 63, CYAN);
        g.drawString(font, "Лучшая серия: " + PlayerStats.bestStreak, sx + 10, sy + 81, GOLD);

        // Right workspace content switches by section.
        int x = contentX + 22, y = contentY + 20;
        g.drawString(font, tabs[activeTab], x, y, CYAN);
        y += 28;
        switch (activeTab) {
            case 0 -> renderGiveaway(g, x, y);
            case 1 -> renderPay(g, x, y);
            case 2 -> renderStream(g, x, y);
            case 3 -> renderTranslator(g, x, y);
            case 4 -> renderHud(g, x, y);
            case 5 -> renderSettings(g, x, y);
            case 6 -> renderLanguages(g, x, y);
            default -> renderAbout(g, x, y);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    private void renderGiveaway(GuiGraphics g, int x, int y) {
        int half = Math.max(210, (contentW - 72) / 2);
        panel(g, x, y, half, 156, 0xFF06162B, EDGE);
        g.drawString(font, "ТЕКУЩИЙ ПРИЗ", x + 14, y + 14, MUTED);
        g.drawString(font, String.format("%,d 000 000 $", prizeMillions), x + 14, y + 40, GOLD);
        g.drawString(font, "Набор: " + durationMinutes + " минут", x + 14, y + 76, WHITE);
        g.drawString(font, "Код Twitch: " + joinCode, x + 14, y + 98, WHITE);
        g.drawString(font, "Статус: " + (collecting ? "НАБОР ОТКРЫТ" : "ОЖИДАНИЕ"),
            x + 14, y + 124, collecting ? GREEN : MUTED);

        int rx = x + half + 14;
        panel(g, rx, y, contentW - half - 58, 156, 0xFF06162B, EDGE);
        g.drawString(font, "УЧАСТНИКИ: " + participants.size(), rx + 14, y + 14, CYAN);
        for (int i = 0; i < participants.size() && i < 6; i++) {
            int ax = rx + 14 + (i % 3) * 86;
            int ay = y + 42 + (i / 3) * 42;
            panel(g, ax, ay, 76, 32, 0xFF0B3154, 0xFF0865A5);
            g.drawString(font, participants.get(i), ax + 5, ay + 12, WHITE);
        }

        int gameY = y + 170;
        panel(g, x, gameY, contentW - 44, Math.min(220, contentH - 270), 0xFF06162B, EDGE);
        g.drawString(font, "ВЫБЕРИ МИНИ-ИГРУ ДО НАЧАЛА НАБОРА", x + 14, gameY + 12, CYAN);
        int cols = 3;
        for (int i = 0; i < games.length; i++) {
            int gx = x + 14 + (i % cols) * Math.max(125, (contentW - 100) / cols);
            int gy = gameY + 38 + (i / cols) * 38;
            int gw = Math.max(112, (contentW - 130) / cols);
            panel(g, gx, gy, gw, 31, selectedGame == i ? 0xFF26316D : 0xFF0A2541,
                selectedGame == i ? PURPLE : 0xFF0865A5);
            g.drawString(font, games[i], gx + 7, gy + 11, WHITE);
        }
        g.drawString(font, "Выбрано: " + games[selectedGame], x + 14, gameY + 166, PURPLE);
        g.drawString(font, "После завершения таймера запускается выбранная игра.", x + 14, gameY + 188, MUTED);
        g.drawString(font, "Зрители участвуют через Twitch; вход на сервер не требуется.", x + 14, gameY + 208, MUTED);
        g.drawString(font, "Клавиши/кнопки управления: нажми на игру, затем используй действия ниже.", x, gameY + 238, MUTED);
        int bx = x;
        for (String label : BUTTONS) {
            g.drawString(font, label, bx, gameY + 258, GREEN);
            bx += font.width(label) + 12;
        }
    }

    private void renderPay(GuiGraphics g, int x, int y) {
        panel(g, x, y, contentW - 44, 104, 0xFF06162B, EDGE);
        g.drawString(font, "PixelFox     " + String.format("%,d", payment) + " $", x + 16, y + 16, GREEN);
        g.drawString(font, "×2       ✓ Ставка сделана       Баланс", x + 16, y + 43, CYAN);
        g.drawString(font, "Цвет текста платежа настраивается отдельно в разделе «Настройки».", x + 16, y + 72, MUTED);
        panel(g, x, y + 118, contentW - 44, 130, 0xFF06162B, EDGE);
        g.drawString(font, "ЗАЩИТА ОТ СЛУЧАЙНОГО ПЕРЕВОДА", x + 16, y + 134, CYAN);
        g.drawString(font, "Порог: " + String.format("%,d", threshold), x + 16, y + 160, WHITE);
        g.drawString(font, "При сумме равной порогу или выше требуется второе подтверждение.", x + 16, y + 188, MUTED);
        if (awaitingConfirmation) {
            g.drawString(font, "ПОДТВЕРЖДЕНИЕ: " + String.format("%,d", payment * 2) + " $  |  Подтвердить / Отмена", x + 16, y + 220, GOLD);
        }
        g.drawString(font, "Демо-данные. Реальные платежи и баланс ещё не подключены.", x, y + 272, MUTED);
    }

    private void renderStream(GuiGraphics g, int x, int y) {
        panel(g, x, y, contentW - 44, 210, 0xFF06162B, EDGE);
        g.drawString(font, "ПРЯМАЯ ТРАНСЛЯЦИЯ TWITCH", x + 16, y + 16, CYAN);
        g.drawString(font, "Статус: не подключено", x + 16, y + 52, MUTED);
        g.drawString(font, "После настройки Twitch OAuth здесь появится предпросмотр стрима.", x + 16, y + 82, WHITE);
        g.drawString(font, "Чат и команды участников будут обрабатываться отдельным безопасным подключением.", x + 16, y + 110, MUTED);
    }

    private void renderTranslator(GuiGraphics g, int x, int y) {
        panel(g, x, y, contentW - 44, 220, 0xFF06162B, EDGE);
        g.drawString(font, "ИСХОДНЫЙ ТЕКСТ: " + (translatorInput.isBlank() ? "(пока пусто)" : translatorInput), x + 16, y + 20, WHITE);
        g.drawString(font, fromLanguage + "  →  " + toLanguage, x + 16, y + 58, CYAN);
        g.drawString(font, "РЕЗУЛЬТАТ: " + translatorOutput, x + 16, y + 96, GREEN);
        g.drawString(font, "Языки интерфейса: Русский / Беларуская / Українська / English / Polski", x + 16, y + 144, MUTED);
        g.drawString(font, "Онлайн-перевод требует подключения к сервису перевода; пока это UI-заготовка.", x + 16, y + 180, MUTED);
    }

    private void renderHud(GuiGraphics g, int x, int y) {
        panel(g, x, y, contentW - 44, 180, 0xFF06162B, EDGE);
        g.drawString(font, "HUD-ЭЛЕМЕНТЫ", x + 16, y + 18, CYAN);
        g.drawString(font, "Таймер розыгрыша   •   Приз   •   Участники   •   Twitch-команда", x + 16, y + 54, WHITE);
        g.drawString(font, "Положение, размер и видимость элементов будут настраиваться здесь.", x + 16, y + 92, MUTED);
        g.drawString(font, "Режим слабого ПК: упрощённые анимации и кэш аватаров (планируется).", x + 16, y + 128, MUTED);
    }

    private void renderSettings(GuiGraphics g, int x, int y) {
        panel(g, x, y, contentW - 44, 220, 0xFF06162B, EDGE);
        g.drawString(font, "ОФОРМЛЕНИЕ И ПОВЕДЕНИЕ", x + 16, y + 18, CYAN);
        g.drawString(font, "Цвета: HEX-палитра и отдельный цвет текста платежей", x + 16, y + 54, WHITE);
        g.drawString(font, "Шрифты: выбор гарнитуры и размера", x + 16, y + 82, WHITE);
        g.drawString(font, "Анимации: движение, пульсация, дрожание, смена цветов", x + 16, y + 110, WHITE);
        g.drawString(font, "Порог Pay Confirm: " + String.format("%,d", threshold), x + 16, y + 138, WHITE);
        g.drawString(font, "Настройки сохраняются в конфиг (сохранение будет добавлено).", x + 16, y + 176, MUTED);
    }

    private void renderLanguages(GuiGraphics g, int x, int y) {
        panel(g, x, y, contentW - 44, 180, 0xFF06162B, EDGE);
        g.drawString(font, "ЯЗЫК ИНТЕРФЕЙСА", x + 16, y + 18, CYAN);
        g.drawString(font, "Русский  •  Беларуская  •  Українська  •  English  •  Polski", x + 16, y + 56, WHITE);
        g.drawString(font, "Deutsch  •  Français  •  Español  •  другие языки", x + 16, y + 86, WHITE);
        g.drawString(font, "Полная локализация интерфейса будет подключена на следующем этапе.", x + 16, y + 128, MUTED);
    }

    private void renderAbout(GuiGraphics g, int x, int y) {
        panel(g, x, y, contentW - 44, 150, 0xFF06162B, EDGE);
        g.drawString(font, "FrogyFyy_ Giveaway mod", x + 16, y + 18, CYAN);
        g.drawString(font, "Клиентский Fabric-мод для Minecraft 1.21.11 / Java 21.", x + 16, y + 54, WHITE);
        g.drawString(font, "Это исходная заготовка интерфейса. Twitch, перевод, платежи и мини-игры", x + 16, y + 84, MUTED);
        g.drawString(font, "пока не являются подключёнными рабочими сервисами.", x + 16, y + 104, MUTED);
    }

    private void panel(GuiGraphics g, int x, int y, int w, int h, int fill, int border) {
        g.fill(x, y, x + w, y + h, border);
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, fill);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x(), mouseY = event.y();
        int button = event.button();
        layout();
        if (button == 0) {
            if (statsX != 0 && mouseX >= statsX && mouseX <= statsX + 220 && mouseY >= statsY && mouseY <= statsY + 112) {
                draggingStats = true; dragOffsetX = mouseX - statsX; dragOffsetY = mouseY - statsY; return true;
            }
            if (mouseX >= frameX + 12 && mouseX <= frameX + railW - 12 &&
                mouseY >= railTop + 8 && mouseY <= railBottom - 48) {
                int index = (int) ((mouseY - (railTop + 14 - scroll)) / 42);
                if (index >= 0 && index < tabs.length) activeTab = index;
                return true;
            }
            if (activeTab == 0) {
                int gx = contentX + 22;
                int gy = contentY + 20 + 28 + 170 + 38;
                int cols = 3;
                for (int i = 0; i < games.length; i++) {
                    int xx = gx + 14 + (i % cols) * Math.max(125, (contentW - 100) / cols);
                    int yy = gy + (i / cols) * 38;
                    int ww = Math.max(112, (contentW - 130) / cols);
                    if (mouseX >= xx && mouseX <= xx + ww && mouseY >= yy && mouseY <= yy + 31) {
                        selectedGame = i;
                        return true;
                    }
                }
                int bx = gx;
                int by = contentY + 20 + 28 + 170 + 258;
                for (int i = 0; i < BUTTONS.length; i++) {
                    int bw = font.width(BUTTONS[i]);
                    if (mouseX >= bx && mouseX <= bx + bw && mouseY >= by - 2 && mouseY <= by + 11) {
                        if (i == 0) collecting = true;
                        else if (i == 1) collecting = false;
                        else participants.add("Test" + (participants.size() + 1));
                        return true;
                    }
                    bx += bw + 12;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        double mouseX = event.x(), mouseY = event.y();
        int button = event.button();
        if (draggingStats && button == 0) {
            statsX = Math.max(0, Math.min(width - 220, (int)(mouseX - dragOffsetX)));
            statsY = Math.max(0, Math.min(height - 112, (int)(mouseY - dragOffsetY)));
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() == 0 && draggingStats) { draggingStats = false; return true; }
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        layout();
        if (mouseX <= frameX + railW && mouseY >= railTop && mouseY <= railBottom) {
            int max = Math.max(0, tabs.length * 42 - (railBottom - railTop - 65));
            scroll = Math.max(0, Math.min(max, scroll - (int) (verticalAmount * 32)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public void onClose() {
        if (minecraft != null) minecraft.setScreen(null);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
