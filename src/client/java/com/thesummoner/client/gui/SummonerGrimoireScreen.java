package com.thesummoner.client.gui;

import com.thesummoner.client.ClientSummonerCache;
import com.thesummoner.data.DemonSpeciesRegistry;
import com.thesummoner.data.DemonSpeciesRegistry.DemonAttack;
import com.thesummoner.data.DemonSpeciesRegistry.DemonEntry;
import com.thesummoner.entity.SalamanderEntity;
import com.thesummoner.registry.ModEntities;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SummonerGrimoireScreen extends Screen {

    private static final int PANEL_WIDTH = 340;
    private static final int PANEL_HEIGHT = 216;

    private int activeTab = 0;
    private int selectedDexIndex = 1;

    @Nullable
    private SalamanderEntity previewSalamander;

    public SummonerGrimoireScreen() {
        super(Component.literal("Grimório do Invocador"));
    }

    @Override
    protected void init() {
        super.init();
        rebuildWidgets();
    }

    private void switchTab(int tab) {
        this.activeTab = tab;
        this.clearWidgets();
        this.rebuildWidgets();
    }

    private void rebuildWidgets() {
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;

        this.addRenderableWidget(
                Button.builder(
                        Component.literal(activeTab == 0 ? "§6[Invocador]" : "Invocador"),
                        btn -> switchTab(0)
                ).bounds(left + 8, top + 24, 96, 18).build()
        );

        this.addRenderableWidget(
                Button.builder(
                        Component.literal(activeTab == 1 ? "§6[Conjurações]" : "Conjurações"),
                        btn -> switchTab(1)
                ).bounds(left + 108, top + 24, 102, 18).build()
        );

        this.addRenderableWidget(
                Button.builder(
                        Component.literal(activeTab == 2 ? "§6[Demonólogo]" : "Demonólogo"),
                        btn -> switchTab(2)
                ).bounds(left + 214, top + 24, 96, 18).build()
        );

        this.addRenderableWidget(
                Button.builder(Component.literal("§cX"), btn -> this.onClose())
                        .bounds(left + PANEL_WIDTH - 24, top + 5, 18, 16)
                        .build()
        );

        if (activeTab == 2) {
            List<DemonEntry> entries = DemonSpeciesRegistry.getAll();
            int gridX = left + 12;
            int gridY = top + 58;
            int cardW = 44;
            int cardH = 34;
            int gap = 4;

            for (int i = 0; i < entries.size(); i++) {
                final int idx = i;
                int col = i % 4;
                int row = i / 4;
                int bx = gridX + col * (cardW + gap);
                int by = gridY + row * (cardH + gap);

                this.addRenderableWidget(
                        Button.builder(Component.literal(""), btn -> {
                            this.selectedDexIndex = idx;
                        }).bounds(bx, by, cardW, cardH).build()
                );
            }
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        guiGraphics.fill(0, 0, this.width, this.height, 0x9908060C);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;

        guiGraphics.fill(0, 0, this.width, this.height, 0x9908060C);

        guiGraphics.fill(left - 2, top - 2, left + PANEL_WIDTH + 2, top + PANEL_HEIGHT + 2, 0xFF6D28D9);
        guiGraphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xF216111D);
        drawBoxBorder(guiGraphics, left + 2, top + 2, PANEL_WIDTH - 4, PANEL_HEIGHT - 4, 0x88D97706);

        guiGraphics.text(this.font, "§6✦ GRIMÓRIO DO INVOCADOR", left + 10, top + 8, 0xFFFBBF24, true);
        guiGraphics.text(this.font, "§7[Tecla F]", left + PANEL_WIDTH - 76, top + 9, 0xFF9CA3AF, false);

        super.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);

        int contentTop = top + 46;
        guiGraphics.fill(left + 8, contentTop, left + PANEL_WIDTH - 8, top + PANEL_HEIGHT - 8, 0xCC0E0B14);
        drawBoxBorder(guiGraphics, left + 8, contentTop, PANEL_WIDTH - 16, PANEL_HEIGHT - 54, 0x667C3AED);

        if (activeTab == 0) {
            renderCharacterTab(guiGraphics, left, contentTop, mouseX, mouseY);
        } else if (activeTab == 1) {
            renderSummonsTab(guiGraphics, left, contentTop, mouseX, mouseY);
        } else {
            renderDemonologistTab(guiGraphics, left, contentTop, mouseX, mouseY);
        }
    }

    private void renderCharacterTab(GuiGraphicsExtractor guiGraphics, int left, int contentTop, int mouseX, int mouseY) {
        int boxX1 = left + 14;
        int boxY1 = contentTop + 8;
        int boxX2 = left + 106;
        int boxY2 = contentTop + 126;

        guiGraphics.fill(boxX1, boxY1, boxX2, boxY2, 0xFF1A1426);
        drawBoxBorder(guiGraphics, boxX1, boxY1, boxX2 - boxX1, boxY2 - boxY1, 0xAA9333EA);

        Player player = this.minecraft != null ? this.minecraft.player : null;
        if (player != null) {
            InventoryScreen.extractEntityInInventoryFollowsMouse(
                    guiGraphics,
                    boxX1 + 4,
                    boxY1 + 4,
                    boxX2 - 4,
                    boxY2 - 4,
                    34,
                    0.0625F,
                    (float) mouseX,
                    (float) mouseY,
                    player
            );

            int armorValue = player.getArmorValue();
            int hp = (int) Math.ceil(player.getHealth());
            int maxHp = (int) Math.ceil(player.getMaxHealth());
            guiGraphics.text(this.font, "§c❤ " + hp + "/" + maxHp + "  §9🛡 " + armorValue, boxX1 + 2, boxY2 + 6, 0xFFFFFFFF, false);

            EquipmentSlot[] armorSlots = {
                    EquipmentSlot.HEAD,
                    EquipmentSlot.CHEST,
                    EquipmentSlot.LEGS,
                    EquipmentSlot.FEET
            };
            for (int i = 0; i < armorSlots.length; i++) {
                ItemStack stack = player.getItemBySlot(armorSlots[i]);
                int sx = boxX1 + 2 + (i * 22);
                int sy = boxY2 + 18;
                guiGraphics.fill(sx, sy, sx + 18, sy + 18, 0xFF231B33);
                drawBoxBorder(guiGraphics, sx, sy, 18, 18, 0x66A855F7);
                if (!stack.isEmpty()) {
                    guiGraphics.item(stack, sx + 1, sy + 1);
                }
            }
        }

        int infoX = left + 116;
        int y = contentTop + 10;

        String playerName = player != null ? player.getName().getString() : "Invocador";
        int fulfilment = ClientSummonerCache.getFulfilmentLevel();
        String rank = getSummonerRank(fulfilment);

        guiGraphics.text(this.font, "§f" + playerName + " §7— §d" + rank, infoX, y, 0xFFFFFFFF, true);
        y += 16;

        int usedCap = ClientSummonerCache.hasDemon() ? ClientSummonerCache.getDemonClass() : 0;
        guiGraphics.text(
                this.font,
                "§dNível de Invocador (Plenitude): §f" + fulfilment + " §7(Cap: " + usedCap + "/" + fulfilment + ")",
                infoX,
                y,
                0xFFE9D5FF,
                false
        );
        y += 11;
        drawProgressBar(guiGraphics, infoX, y, 206, 8, ClientSummonerCache.getXpPoints(), 100, 0xFF9333EA, "XP Arcano: " + ClientSummonerCache.getXpPoints() + "/100");
        y += 16;

        int mana = ClientSummonerCache.getMana();
        int maxMana = ClientSummonerCache.getMaxMana();
        guiGraphics.text(
                this.font,
                "§bReserva de Mana: §f" + mana + " / " + maxMana,
                infoX,
                y,
                0xFFBAE6FD,
                false
        );
        y += 11;
        drawProgressBar(guiGraphics, infoX, y, 206, 8, mana, Math.max(1, maxMana), 0xFF0284C7, maxMana > 0 ? (mana * 100 / maxMana) + "%" : "Sem vínculo");
        y += 18;

        guiGraphics.fill(infoX, y, left + PANEL_WIDTH - 16, y + 1, 0x44A855F7);
        y += 6;

        if (ClientSummonerCache.hasDemon()) {
            String stateText = ClientSummonerCache.isInfused() ? "§bInfuso (Regenerando)" : "§aMaterializado no Mundo";
            guiGraphics.text(
                    this.font,
                    "§6Demônio Vinculado: §f" + ClientSummonerCache.getDemonName() + " §7(Nv." + ClientSummonerCache.getDemonLevel() + ")",
                    infoX,
                    y,
                    0xFFFDE68A,
                    false
            );
            y += 12;
            guiGraphics.text(this.font, "§7Estado: " + stateText, infoX, y, 0xFFD1D5DB, false);
        } else {
            guiGraphics.text(this.font, "§6Demônio Vinculado: §cNenhum", infoX, y, 0xFFFCA5A5, false);
            y += 12;
            guiGraphics.text(this.font, "§7Use um Pergaminho de Invocação Orc para vincular.", infoX, y, 0xFF9CA3AF, false);
        }

        y += 16;
        guiGraphics.text(this.font, "§eFeitiços do Diário de Baker:", infoX, y, 0xFFFEF08A, false);
        y += 11;
        guiGraphics.text(this.font, "§7• §bWyrdlight §8(5 Mana)   §7• §3Escudo de Mana §8(15 Mana)", infoX, y, 0xFFE5E7EB, false);
    }

    private void renderSummonsTab(GuiGraphicsExtractor guiGraphics, int left, int contentTop, int mouseX, int mouseY) {
        if (!ClientSummonerCache.hasDemon()) {
            guiGraphics.centeredText(
                    this.font,
                    Component.literal("§eVocê ainda não possui nenhuma conjuração vinculada."),
                    left + PANEL_WIDTH / 2,
                    contentTop + 56,
                    0xFFFDE047
            );
            guiGraphics.centeredText(
                    this.font,
                    Component.literal("§7Use um §6Pergaminho de Invocação Orc §7para invocar sua Salamandra."),
                    left + PANEL_WIDTH / 2,
                    contentTop + 72,
                    0xFF9CA3AF
            );
            return;
        }

        int boxX1 = left + 14;
        int boxY1 = contentTop + 8;
        int boxX2 = left + 106;
        int boxY2 = contentTop + 126;

        guiGraphics.fill(boxX1, boxY1, boxX2, boxY2, 0xFF1F131B);
        drawBoxBorder(guiGraphics, boxX1, boxY1, boxX2 - boxX1, boxY2 - boxY1, 0xAAF97316);

        SalamanderEntity preview = getPreviewSalamander();
        if (preview != null) {
            InventoryScreen.extractEntityInInventoryFollowsMouse(
                    guiGraphics,
                    boxX1 + 4,
                    boxY1 + 4,
                    boxX2 - 4,
                    boxY2 - 4,
                    44,
                    0.0625F,
                    (float) mouseX,
                    (float) mouseY,
                    preview
            );
        }

        int dLevel = ClientSummonerCache.getDemonLevel();
        int dClass = ClientSummonerCache.getDemonClass();
        guiGraphics.text(this.font, "§6" + ClientSummonerCache.getDemonName(), boxX1 + 2, boxY2 + 6, 0xFFFBBF24, true);
        guiGraphics.text(this.font, "§eNível " + dLevel + " §7• Classe " + dClass, boxX1 + 2, boxY2 + 18, 0xFFE5E7EB, false);

        int infoX = left + 116;
        int y = contentTop + 10;

        DemonEntry entry = DemonSpeciesRegistry.getById(ClientSummonerCache.getDemonSpecies());
        String speciesTitle = entry != null ? entry.name() : "Salamandra";
        guiGraphics.text(this.font, "§fEspécie: §6" + speciesTitle + " §7(" + (entry != null ? entry.element() : "Fogo") + ")", infoX, y, 0xFFFFFFFF, false);
        y += 13;

        int curHp = (int) Math.ceil(ClientSummonerCache.getDemonHealth());
        int maxHp = (int) Math.ceil(ClientSummonerCache.getDemonMaxHealth());
        drawProgressBar(guiGraphics, infoX, y, 206, 8, curHp, Math.max(1, maxHp), 0xFFDC2626, "Vida: " + curHp + "/" + maxHp + " HP");
        y += 12;

        int dXp = ClientSummonerCache.getDemonXp();
        drawProgressBar(guiGraphics, infoX, y, 206, 8, dXp, 100, 0xFFD97706, "Nível " + dLevel + " — XP: " + dXp + "/100");
        y += 15;

        guiGraphics.text(this.font, "§6Ataques & Habilidades da Conjuração:", infoX, y, 0xFFFBBF24, false);
        y += 12;

        if (entry != null) {
            for (DemonAttack atk : entry.attacks()) {
                boolean unlocked = dLevel >= atk.unlockLevel();
                guiGraphics.fill(infoX, y, left + PANEL_WIDTH - 16, y + 21, unlocked ? 0xFF1D1829 : 0xFF120F18);
                drawBoxBorder(guiGraphics, infoX, y, PANEL_WIDTH - 132, 21, unlocked ? 0x66F59E0B : 0x336B7280);

                if (unlocked) {
                    guiGraphics.text(this.font, "§a✦ " + atk.name() + " §8[" + atk.typeLabel() + "]", infoX + 4, y + 2, 0xFFFFFFFF, false);
                    guiGraphics.text(this.font, "§7" + truncate(atk.description(), 42), infoX + 4, y + 11, 0xFF9CA3AF, false);
                } else {
                    guiGraphics.text(this.font, "§8🔒 " + atk.name() + " §7(Desbloqueia no Nv." + atk.unlockLevel() + ")", infoX + 4, y + 6, 0xFF6B7280, false);
                }
                y += 23;
            }
        }
    }

    private void renderDemonologistTab(GuiGraphicsExtractor guiGraphics, int left, int contentTop, int mouseX, int mouseY) {
        List<DemonEntry> entries = DemonSpeciesRegistry.getAll();
        int discoveredCount = 0;
        for (DemonEntry e : entries) {
            if (ClientSummonerCache.isDiscovered(e.id())) {
                discoveredCount++;
            }
        }

        guiGraphics.text(
                this.font,
                "§dDemonólogo (Catálogo): §f" + discoveredCount + "/" + entries.size() + " Descobertos",
                left + 14,
                contentTop + 3,
                0xFFE9D5FF,
                false
        );

        int gridX = left + 12;
        int gridY = contentTop + 12;
        int cardW = 44;
        int cardH = 34;
        int gap = 4;

        for (int i = 0; i < entries.size(); i++) {
            DemonEntry entry = entries.get(i);
            boolean discovered = ClientSummonerCache.isDiscovered(entry.id());
            boolean selected = (i == selectedDexIndex);

            int col = i % 4;
            int row = i / 4;
            int cx = gridX + col * (cardW + gap);
            int cy = gridY + row * (cardH + gap);
            boolean hovered = mouseX >= cx && mouseX < cx + cardW && mouseY >= cy && mouseY < cy + cardH;

            guiGraphics.fill(cx + 1, cy + 1, cx + cardW - 1, cy + cardH - 1,
                    selected ? 0xFF281D3D : (hovered ? 0xFF1F1730 : 0xFF14101C));
            drawBoxBorder(guiGraphics, cx, cy, cardW, cardH,
                    selected ? 0xFFFBBF24 : (hovered ? 0xFFA855F7 : (discovered ? 0xFF7C3AED : 0xFF374151)));

            renderPixelSprite(guiGraphics, entry, cx + 14, cy + 4, 1, !discovered);

            String label = discovered ? ("#" + String.format("%02d", entry.number())) : "???";
            guiGraphics.centeredText(
                    this.font,
                    Component.literal(discovered ? "§f" + label : "§8" + label),
                    cx + cardW / 2,
                    cy + 23,
                    discovered ? 0xFFFFFFFF : 0xFF4B5563
            );
        }

        guiGraphics.text(this.font, "§7Clique em um card para", left + 14, gridY + 80, 0xFF9CA3AF, false);
        guiGraphics.text(this.font, "§7inspecionar a espécie.", left + 14, gridY + 90, 0xFF9CA3AF, false);
        guiGraphics.text(this.font, "§8■ Preto = Não encontrado", left + 14, gridY + 106, 0xFF6B7280, false);
        guiGraphics.text(this.font, "§a■ Colorido = Catalogado", left + 14, gridY + 116, 0xFF34D399, false);

        int detailX = left + 206;
        int detailY = contentTop + 12;
        int detailW = 120;
        int detailH = 142;

        guiGraphics.fill(detailX, detailY, detailX + detailW, detailY + detailH, 0xFF161122);
        drawBoxBorder(guiGraphics, detailX, detailY, detailW, detailH, 0x88D97706);

        DemonEntry selected = entries.get(Math.max(0, Math.min(entries.size() - 1, selectedDexIndex)));
        boolean isUnlocked = ClientSummonerCache.isDiscovered(selected.id());

        int portraitX = detailX + 8;
        int portraitY = detailY + 8;
        guiGraphics.fill(portraitX, portraitY, portraitX + 44, portraitY + 44, 0xFF0C0912);
        drawBoxBorder(guiGraphics, portraitX, portraitY, 44, 44, isUnlocked ? 0xFFF59E0B : 0xFF1F2937);

        if (isUnlocked && selected.id().equals("the_summoner:salamander") && getPreviewSalamander() != null) {
            InventoryScreen.extractEntityInInventoryFollowsMouse(
                    guiGraphics,
                    portraitX + 2,
                    portraitY + 2,
                    portraitX + 42,
                    portraitY + 42,
                    22,
                    0.0625F,
                    (float) mouseX,
                    (float) mouseY,
                    getPreviewSalamander()
            );
        } else {
            renderPixelSprite(guiGraphics, selected, portraitX + 6, portraitY + 6, 2, !isUnlocked);
        }

        if (isUnlocked) {
            guiGraphics.text(this.font, "§6#" + String.format("%02d", selected.number()), portraitX + 48, portraitY + 4, 0xFFFBBF24, false);
            guiGraphics.text(this.font, "§f" + truncate(selected.name(), 11), portraitX + 48, portraitY + 15, 0xFFFFFFFF, true);
            guiGraphics.text(this.font, "§dClasse " + selected.demonClass(), portraitX + 48, portraitY + 27, 0xFFE9D5FF, false);

            int textY = portraitY + 50;
            guiGraphics.text(this.font, "§bElem.: §f" + selected.element(), detailX + 8, textY, 0xFFBAE6FD, false);
            textY += 12;

            List<String> lines = wrapText(selected.description(), 20);
            for (int l = 0; l < Math.min(4, lines.size()); l++) {
                guiGraphics.text(this.font, "§7" + lines.get(l), detailX + 8, textY, 0xFFD1D5DB, false);
                textY += 10;
            }

            textY += 4;
            guiGraphics.text(this.font, "§eAtaque Principal:", detailX + 8, textY, 0xFFFEF08A, false);
            textY += 10;
            if (!selected.attacks().isEmpty()) {
                guiGraphics.text(this.font, "§a• " + truncate(selected.attacks().get(0).name(), 18), detailX + 8, textY, 0xFF6EE7B7, false);
            }
        } else {
            guiGraphics.text(this.font, "§8#" + String.format("%02d", selected.number()), portraitX + 48, portraitY + 4, 0xFF6B7280, false);
            guiGraphics.text(this.font, "§8???", portraitX + 48, portraitY + 16, 0xFF4B5563, true);
            guiGraphics.text(this.font, "§8Classe ?", portraitX + 48, portraitY + 28, 0xFF4B5563, false);

            int textY = portraitY + 52;
            guiGraphics.text(this.font, "§8Espécie Oculta", detailX + 8, textY, 0xFF6B7280, false);
            textY += 14;
            guiGraphics.text(this.font, "§7Encontre ou vincule", detailX + 8, textY, 0xFF9CA3AF, false);
            textY += 10;
            guiGraphics.text(this.font, "§7esta conjuração para", detailX + 8, textY, 0xFF9CA3AF, false);
            textY += 10;
            guiGraphics.text(this.font, "§7revelar suas cores", detailX + 8, textY, 0xFF9CA3AF, false);
            textY += 10;
            guiGraphics.text(this.font, "§7e habilidades.", detailX + 8, textY, 0xFF9CA3AF, false);
        }
    }

    private void renderPixelSprite(GuiGraphicsExtractor guiGraphics, DemonEntry entry, int startX, int startY, int scale, boolean silhouetteBlack) {
        String[] rows = entry.spriteRows();
        for (int r = 0; r < rows.length; r++) {
            String row = rows[r];
            for (int c = 0; c < row.length(); c++) {
                char ch = row.charAt(c);
                if (ch == '.') continue;
                int color = silhouetteBlack
                        ? 0xFF060609
                        : entry.palette().getOrDefault(ch, 0xFFFFFFFF);
                int px = startX + c * scale;
                int py = startY + r * scale;
                guiGraphics.fill(px, py, px + scale, py + scale, color);
            }
        }
    }

    private void drawProgressBar(GuiGraphicsExtractor g, int x, int y, int width, int height, int value, int max, int fillColor, String label) {
        g.fill(x, y, x + width, y + height, 0xFF1F192E);
        float ratio = max > 0 ? Math.max(0.0F, Math.min(1.0F, (float) value / (float) max)) : 0.0F;
        int filledW = (int) ((width - 2) * ratio);
        if (filledW > 0) {
            g.fill(x + 1, y + 1, x + 1 + filledW, y + height - 1, fillColor);
        }
        drawBoxBorder(g, x, y, width, height, 0x55FFFFFF);
        g.text(this.font, "§f" + label, x + 4, y, 0xFFFFFFFF, true);
    }

    private void drawBoxBorder(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y, x + 1, y + h, color);
        g.fill(x + w - 1, y, x + w, y + h, color);
    }

    @Nullable
    private SalamanderEntity getPreviewSalamander() {
        if (this.previewSalamander == null && this.minecraft != null && this.minecraft.level != null) {
            this.previewSalamander = new SalamanderEntity(ModEntities.SALAMANDER, this.minecraft.level);
        }
        return this.previewSalamander;
    }

    private static String getSummonerRank(int fulfilment) {
        if (fulfilment >= 50) return "Mestre Invocador";
        if (fulfilment >= 25) return "Mago de Guerra";
        if (fulfilment >= 10) return "Aprendiz de Vocans";
        return "Novato";
    }

    private static String truncate(String text, int maxLen) {
        if (text.length() <= maxLen) return text;
        return text.substring(0, Math.max(0, maxLen - 2)) + "..";
    }

    private static List<String> wrapText(String text, int maxCharsPerLine) {
        java.util.ArrayList<String> lines = new java.util.ArrayList<>();
        String[] words = text.split(" ");
        StringBuilder current = new StringBuilder();
        for (String w : words) {
            if (current.length() + w.length() + 1 > maxCharsPerLine) {
                lines.add(current.toString());
                current = new StringBuilder(w);
            } else {
                if (!current.isEmpty()) current.append(" ");
                current.append(w);
            }
        }
        if (!current.isEmpty()) {
            lines.add(current.toString());
        }
        return lines;
    }
}
