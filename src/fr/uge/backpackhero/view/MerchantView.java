package fr.uge.backpackhero.view;

import fr.uge.backpackhero.model.GameState;
import fr.uge.backpackhero.model.Hero;
import fr.uge.backpackhero.model.item.Item;
import fr.uge.backpackhero.model.item.misc.Gold;
import fr.uge.backpackhero.model.service.Merchant;

import java.awt.*;
import java.util.*;
import java.util.List;

/**
 * Merchant view with intuitive interface.
 * <p>
 * Allows buying and selling items with clear visual feedback.
 * </p>
 *
 * @author Backpack Hero Team
 * @version 2.0
 */
public class MerchantView implements GameView {

    /**
     * Shop item rectangles
     */
    private final Map<Item, Rectangle> shopItemRects = new HashMap<>();

    /**
     * Player item rectangles
     */
    private final Map<Item, Rectangle> playerItemRects = new HashMap<>();

    /**
     * Leave button rectangle
     */
    private Rectangle leaveButton;

    /**
     * Selected shop item
     */
    private Item selectedShopItem;

    /**
     * Selected inventory item
     */
    private Item selectedPlayerItem;

    /**
     * Feedback message
     */
    private String feedbackMessage = "";
    private Color feedbackColor = GameColors.TEXT;
    private long feedbackTime = 0;

    /**
     * Creates the merchant view.
     */
    public MerchantView() {
    }

    @Override
    public void render(Graphics2D g, GameState gameState, int width, int height) {
        RenderUtils.enableAntialiasing(g);
        shopItemRects.clear();
        playerItemRects.clear();

        // Background gradient
        var bgGradient = new GradientPaint(
                0, 0, new Color(30, 35, 30),
                0, height, GameColors.BACKGROUND
        );
        g.setPaint(bgGradient);
        g.fillRect(0, 0, width, height);

        var hero = gameState.getHero();
        var merchant = gameState.getCurrentMerchant();

        if (hero == null || merchant == null) return;

        var margin = 20;

        // Title
        RenderUtils.drawCenteredTitle(g, "MERCHANT", 45, width, 28);

        // Subtitle with gold
        g.setColor(GameColors.TEXT_TITLE);
        g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 16));
        var goldText = "Your gold: " + hero.getGoldAmount();
        var fm = g.getFontMetrics();
        g.drawString(goldText, (width - fm.stringWidth(goldText)) / 2, 75);

        // Content zone
        var contentY = 95;
        var contentHeight = height - contentY - 80;
        var panelWidth = (width - margin * 3) / 2;

        // Buy panel (left)
        drawShopPanel(g, merchant, hero, margin, contentY, panelWidth, contentHeight);

        // Sell panel (right)
        drawPlayerPanel(g, hero, merchant, margin * 2 + panelWidth, contentY, panelWidth, contentHeight);

        // Feedback message
        if (System.currentTimeMillis() - feedbackTime < 2000 && !feedbackMessage.isEmpty()) {
            g.setColor(feedbackColor);
            g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 14));
            fm = g.getFontMetrics();
            g.drawString(feedbackMessage, (width - fm.stringWidth(feedbackMessage)) / 2, height - 75);
        }

        // Leave button
        var btnWidth = 160;
        var btnHeight = 45;
        leaveButton = new Rectangle((width - btnWidth) / 2, height - 60, btnWidth, btnHeight);
        RenderUtils.drawButton(g, leaveButton, "Leave", true, false);
    }

    /**
     * Draws the shop items panel.
     */
    private void drawShopPanel(Graphics2D g, Merchant merchant, Hero hero,
                               int x, int y, int width, int height) {
        RenderUtils.drawPanel(g, x, y, width, height, 12);

        var padding = 15;

        // Panel title
        g.setColor(GameColors.TEXT_SUCCESS);
        g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 16));
        g.drawString("BUY", x + padding, y + padding + 14);

        // Instruction
        g.setColor(GameColors.TEXT_DARK);
        g.setFont(new Font(GameColors.FONT_NAME, Font.ITALIC, 11));
        g.drawString("Double-click to buy", x + padding, y + padding + 30);

        var items = merchant.getInventory();
        var itemY = y + 55;
        var itemHeight = 70;
        var itemSpacing = 8;
        var maxItems = (height - 70) / (itemHeight + itemSpacing);

        if (items.isEmpty()) {
            g.setColor(GameColors.TEXT_DARK);
            g.setFont(new Font(GameColors.FONT_NAME, Font.ITALIC, 13));
            g.drawString("No items available", x + padding, itemY + 20);
            return;
        }

        for (var i = 0; i < Math.min(items.size(), maxItems); i++) {
            var item = items.get(i);
            var rect = new Rectangle(x + padding, itemY, width - padding * 2, itemHeight);
            shopItemRects.put(item, rect);

            var isSelected = item == selectedShopItem;
            var canAfford = hero.getGoldAmount() >= item.getBuyPrice();
            drawItemCard(g, item, rect, item.getBuyPrice(), isSelected, canAfford, true);

            itemY += itemHeight + itemSpacing;
        }

        // Indication if more items
        if (items.size() > maxItems) {
            g.setColor(GameColors.TEXT_DARK);
            g.setFont(new Font(GameColors.FONT_NAME, Font.ITALIC, 10));
            g.drawString("+" + (items.size() - maxItems) + " more items...", x + padding, y + height - 10);
        }
    }

    /**
     * Draws the player items panel.
     */
    private void drawPlayerPanel(Graphics2D g, Hero hero, Merchant merchant,
                                 int x, int y, int width, int height) {
        RenderUtils.drawPanel(g, x, y, width, height, 12);

        var padding = 15;

        // Panel title
        g.setColor(GameColors.TEXT_ERROR);
        g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 16));
        g.drawString("SELL", x + padding, y + padding + 14);

        // Instruction
        g.setColor(GameColors.TEXT_DARK);
        g.setFont(new Font(GameColors.FONT_NAME, Font.ITALIC, 11));
        g.drawString("Double-click to sell", x + padding, y + padding + 30);

        // Get unique items
        Set<Item> uniqueItems = new LinkedHashSet<>();
        for (var placed : hero.getBackpack().getPlacedItems()) {
            if (!(placed.item() instanceof Gold)) {
                uniqueItems.add(placed.item());
            }
        }
        var items = new ArrayList<>(uniqueItems);

        var itemY = y + 55;
        var itemHeight = 70;
        var itemSpacing = 8;
        var maxItems = (height - 70) / (itemHeight + itemSpacing);

        if (items.isEmpty()) {
            g.setColor(GameColors.TEXT_DARK);
            g.setFont(new Font(GameColors.FONT_NAME, Font.ITALIC, 13));
            g.drawString("No items to sell", x + padding, itemY + 20);
            return;
        }

        for (var i = 0; i < Math.min(items.size(), maxItems); i++) {
            var item = items.get(i);
            var rect = new Rectangle(x + padding, itemY, width - padding * 2, itemHeight);
            playerItemRects.put(item, rect);

            var isSelected = item == selectedPlayerItem;
            drawItemCard(g, item, rect, item.getSellPrice(), isSelected, true, false);

            itemY += itemHeight + itemSpacing;
        }

        // Indication if more items
        if (items.size() > maxItems) {
            g.setColor(GameColors.TEXT_DARK);
            g.setFont(new Font(GameColors.FONT_NAME, Font.ITALIC, 10));
            g.drawString("+" + (items.size() - maxItems) + " more items...", x + padding, y + height - 10);
        }
    }

    /**
     * Draws an item card.
     */
    private void drawItemCard(Graphics2D g, Item item, Rectangle rect,
                              int price, boolean selected, boolean canAfford, boolean isBuying) {
        // Background
        Color bgColor;
        if (selected) {
            bgColor = new Color(70, 80, 100);
        } else if (!canAfford && isBuying) {
            bgColor = new Color(50, 45, 45);
        } else {
            bgColor = GameColors.BUTTON_BG;
        }
        g.setColor(bgColor);
        g.fillRoundRect(rect.x, rect.y, rect.width, rect.height, 10, 10);

        // Border
        Color borderColor;
        if (selected) {
            borderColor = GameColors.TEXT_TITLE;
        } else if (!canAfford && isBuying) {
            borderColor = new Color(100, 60, 60);
        } else {
            borderColor = GameColors.PANEL_BORDER;
        }
        g.setColor(borderColor);
        g.setStroke(new BasicStroke(selected ? 2.5f : 1.5f));
        g.drawRoundRect(rect.x, rect.y, rect.width, rect.height, 10, 10);
        g.setStroke(new BasicStroke(1));

        var padding = 12;
        var contentX = rect.x + padding;
        var contentY = rect.y + padding;

        // Rarity indicator (colored bar on the left)
        var rarityColor = RenderUtils.getItemColor(item);
        g.setColor(rarityColor);
        g.fillRoundRect(rect.x + 4, rect.y + 8, 4, rect.height - 16, 2, 2);

        contentX += 8;

        // Item name
        g.setColor(rarityColor);
        g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 14));
        var fm = g.getFontMetrics();
        var name = item.getName();
        if (fm.stringWidth(name) > rect.width - 100) {
            while (name.length() > 5 && fm.stringWidth(name + "..") > rect.width - 100) {
                name = name.substring(0, name.length() - 1);
            }
            name += "..";
        }
        g.drawString(name, contentX, contentY + fm.getAscent() - 2);

        // Rarity
        g.setColor(GameColors.TEXT_DARK);
        g.setFont(new Font(GameColors.FONT_NAME, Font.PLAIN, 11));
        var rarityText = item.getRarity().name().charAt(0) +
                item.getRarity().name().substring(1).toLowerCase();
        g.drawString(rarityText, contentX, contentY + 28);

        // Dimensions
        g.drawString(item.getWidth() + "x" + item.getHeight(), contentX, contentY + 42);

        // Price (right)
        var priceText = price + " gold";
        g.setColor(canAfford || !isBuying ? GameColors.TEXT_TITLE : GameColors.TEXT_ERROR);
        g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 15));
        fm = g.getFontMetrics();
        var priceX = rect.x + rect.width - fm.stringWidth(priceText) - padding;
        g.drawString(priceText, priceX, rect.y + 25);

        // Action label
        if (selected) {
            var actionText = isBuying ? "Click to buy" : "Click to sell";
            var actionColor = isBuying ? GameColors.TEXT_SUCCESS : GameColors.TEXT_ERROR;
            g.setColor(actionColor);
            g.setFont(new Font(GameColors.FONT_NAME, Font.BOLD, 11));
            fm = g.getFontMetrics();
            g.drawString(actionText, rect.x + rect.width - fm.stringWidth(actionText) - padding,
                    rect.y + rect.height - 12);
        } else if (!canAfford && isBuying) {
            g.setColor(GameColors.TEXT_ERROR);
            g.setFont(new Font(GameColors.FONT_NAME, Font.ITALIC, 10));
            g.drawString("Not enough gold", rect.x + rect.width - 90, rect.y + rect.height - 12);
        }
    }

    /**
     * Displays a feedback message.
     */
    public void showFeedback(String message, boolean success) {
        this.feedbackMessage = message;
        this.feedbackColor = success ? GameColors.TEXT_SUCCESS : GameColors.TEXT_ERROR;
        this.feedbackTime = System.currentTimeMillis();
    }

    // --- Getters for the controller ---

    public Item getShopItemAt(int x, int y) {
        for (var entry : shopItemRects.entrySet()) {
            if (entry.getValue().contains(x, y)) {
                return entry.getKey();
            }
        }
        return null;
    }

    public Item getPlayerItemAt(int x, int y) {
        for (var entry : playerItemRects.entrySet()) {
            if (entry.getValue().contains(x, y)) {
                return entry.getKey();
            }
        }
        return null;
    }

    public Rectangle getLeaveButton() {
        return leaveButton;
    }

    public Item getSelectedShopItem() {
        return selectedShopItem;
    }

    public void setSelectedShopItem(Item item) {
        this.selectedShopItem = item;
    }

    public Item getSelectedPlayerItem() {
        return selectedPlayerItem;
    }

    public void setSelectedPlayerItem(Item item) {
        this.selectedPlayerItem = item;
    }

    public void clearSelection() {
        selectedShopItem = null;
        selectedPlayerItem = null;
    }
}