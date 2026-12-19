package dev.deathly.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

/**
 * Deathly Client GUI, ported one-to-one from gui/index.html.
 * Text uses the same fonts as the web page (Inter and Playfair Display) through
 * Minecraft font resources. Visual only: no modules and no gameplay logic.
 */
public class DeathlyClientGui extends Screen {
	private static final int C_DESKTOP = 0xFF171527;
	private static final int C_APP = 0xFF090A19;
	private static final int C_APP_BORDER = 0xFF221F38;
	private static final int C_SHADOW = 0x40040310;
	private static final int C_SIDEBAR = 0xFF101226;
	private static final int C_SIDEBAR_BORDER = 0xFF252740;
	private static final int C_CONTENT = 0xFF0B0D20;
	private static final int C_CARD = 0xFF111429;
	private static final int C_CARD_HOVER = 0xFF13162C;
	private static final int C_CARD_BORDER = 0xFF252944;
	private static final int C_CARD_HOVER_BORDER = 0xFF30355A;
	private static final int C_CARD_ON = 0xFF121530;
	private static final int C_CARD_ON_BORDER = 0xFF2B2E5E;
	private static final int C_PRIMARY = 0xFFF0EFFA;
	private static final int C_SECONDARY = 0xFF9292AA;
	private static final int C_MUTED = 0xFF777B95;
	private static final int C_DIVIDER = 0xFF202139;
	private static final int C_NAV_TEXT = 0xFFA1A2B6;
	private static final int C_NAV_HOVER_TEXT = 0xFFC9C8DB;
	private static final int C_NAV_ICON = 0xFF9295AD;
	private static final int C_NAV_HOVER_ICON = 0xFFB4B6CB;
	private static final int C_NAV_HOVER = 0xFF181A2E;
	private static final int C_SELECTED = 0xFF29234F;
	private static final int C_SEL_BORDER = 0xFF3E356B;
	private static final int C_SEL_TEXT = 0xFFF1EDFF;
	private static final int C_SEL_ICON = 0xFFA68BFF;
	private static final int C_SEL_COUNT = 0xFFB5A6F7;
	private static final int C_COUNT = 0xFF74768C;
	private static final int C_ACCENT = 0xFF9573FF;
	private static final int C_ACCENT_BAR = 0xFF9B76FF;
	private static final int C_SEARCH_ICON = 0xFF9294AD;
	private static final int C_GLOW = 0x098260FF;
	private static final int C_SEL_GLOW = 0x179573FF;
	private static final int C_TOGGLE_GLOW = 0x339573FF;
	private static final int C_BAR_GLOW = 0x389B76FF;
	private static final int C_CATEGORY = 0xFF171A31;
	private static final int C_CATEGORY_TEXT = 0xFFC0BDD7;
	private static final int C_DESC = 0xFF8588A3;
	private static final int C_CHEVRON = 0xFF9B9BB4;
	private static final int C_SEARCH_BG = 0xFF0C0E20;
	private static final int C_SEARCH_BORDER = 0xFF272A43;
	private static final int C_PLACEHOLDER = 0xFF85869C;
	private static final int C_TOGGLE_OFF = 0xFF23263F;
	private static final int C_TOGGLE_OFF_BORDER = 0xFF3B3E5D;
	private static final int C_BRAND = 0xFFF0EDF9;
	private static final int C_RELEASE = 0xFF77748F;
	private static final int C_TITLE_ACCENT = 0xFFB8B0FF;
	private static final int C_VIEW_ACTIVE = 0xFFD4D1E8;
	private static final int C_VIEW_HOVER = 0xFFC9C7DC;
	private static final int C_VIEW_IDLE = 0xFF6C6E88;
	private static final int C_BUTTON_BG = 0xFF141528;
	private static final int C_BUTTON_HOVER = 0xFF181A2C;

	private static final int WIN_W = 915, WIN_H = 580;
	private static final int NAV_X = 25, NAV_W = 165, NAV_H = 33;
	private static final int[] NAV_Y = {92, 128, 164, 200, 236, 272, 357, 393, 429, 465, 501};
	private static final String[] NAV = {
		"Combat", "Mace", "Misc", "Movement", "Spear", "Visual",
		"Settings", "Theme", "Configs", "Socials", "Keybinds"
	};
	private static final String[] NAV_COUNT = {"35", "12", "25", "11", "4", "24", null, null, null, null, null};
	private static final int COMBAT_PAGE = 0, MACE_PAGE = 1, LAST_MODULE_ROW = 5;
	private static final int LIST_DIVIDER_Y = 322, GENERAL_HEADING_Y = 340;
	private static final String[] CARD_TITLE = {
		"Elytra Wind Charge", "Key Wind Charge", "Mace Pot", "Mace Prediction",
		"Pearl Wind Charge", "Shield Drain", "Short Wind Charge"
	};
	private static final String[] CARD_DESC = {
		"Goes on elytra and windcharges underneath you when you approach the ground to go up rapidly.",
		"Throws a windcharge upon enabling",
		"Throws speed and strength pots from your inventory when needed",
		"Shows your opponents reach and predicts their falling/flying path when macing",
		"Throws a pearl and instantly windcharge when the pearl lands",
		"Repeatedly hits a target's shield to drain its durability during mace combat",
		""
	};
	private static final int CARD_X = 219, CARD_W = 681, CARD_H = 58, CARD_GAP = 13, LIST_Y = 115;
	private static final int SEARCH_X = 640, SEARCH_Y = 18, SEARCH_W = 260, SEARCH_H = 33;
	private static final int VIEW_X1 = 848, VIEW_X2 = 876, VIEW_Y = 61;


	private int page = MACE_PAGE;
	private float offX, offY;
	private boolean dragging;
	private double dragMouseX, dragMouseY;
	private float dragOffX, dragOffY;
	private double mouseCX, mouseCY;

	public DeathlyClientGui() {
		super(Component.literal("Deathly Client"));
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	/* ---------- layout helpers ---------- */

	private float scale() {
		return Math.max(0.1f, Math.min(1f, Math.min((width - 38) / (float) WIN_W, (height - 28) / (float) WIN_H)));
	}

	private float originX() {
		return (width - WIN_W * scale()) / 2f + offX;
	}

	private float originY() {
		return (height - WIN_H * scale()) / 2f + offY;
	}

	private void clampOffsets() {
		float s = scale();
		float maxX = Math.max(0f, (width - WIN_W * s) / 2f);
		float maxY = Math.max(0f, (height - WIN_H * s) / 2f);
		offX = Math.max(-maxX, Math.min(maxX, offX));
		offY = Math.max(-maxY, Math.min(maxY, offY));
	}

	private static boolean inside(int mx, int my, int x, int y, int w, int h) {
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}

	private Component text(String id, String s) {
		return Component.literal(s).withStyle(Style.EMPTY.withFont(new FontDescription.Resource(Identifier.fromNamespaceAndPath("deathly_client", id))));
	}

	private int tw(String id, String s) {
		return font.width(text(id, s));
	}

	private void draw(GuiGraphicsExtractor gg, String id, String s, int x, int y, int color) {
		gg.text(font, text(id, s), x, y, color, false);
	}

	private void caption(GuiGraphicsExtractor gg, String id, String s, int x, int y, int color, float spacing) {
		float cx = x;
		for (int i = 0; i < s.length(); i++) {
			String ch = s.substring(i, i + 1);
			draw(gg, id, ch, Math.round(cx), y, color);
			cx += tw(id, ch) + spacing;
		}
	}

	private void rect(GuiGraphicsExtractor gg, int x1, int y1, int x2, int y2, int color) {
		gg.fill(x1, y1, x2, y2, color);
	}

	private static int cornerInset(int r, int i) {
		double dy = r - i - 0.5;
		return (int) Math.round(r - Math.sqrt(Math.max(0, r * r - dy * dy)));
	}

	private void rr(GuiGraphicsExtractor gg, int x, int y, int w, int h, int r, int color) {
		if (w <= 0 || h <= 0) return;
		if (r > w / 2) r = w / 2;
		if (r > h / 2) r = h / 2;
		for (int i = 0; i < h; i++) {
			int inset = 0;
			if (i < r) inset = cornerInset(r, i);
			if (i >= h - r) {
				int bi = cornerInset(r, h - 1 - i);
				if (bi > inset) inset = bi;
			}
			rect(gg,  x + inset, y + i, x + w - inset, y + i + 1, color);
		}
	}

	// rounded on the right side only (content panel inside the window)
	private void rrRight(GuiGraphicsExtractor gg, int x, int y, int w, int h, int r, int color) {
		if (w <= 0 || h <= 0) return;
		if (r > w / 2) r = w / 2;
		if (r > h / 2) r = h / 2;
		for (int i = 0; i < h; i++) {
			int inset = 0;
			if (i < r) inset = cornerInset(r, i);
			if (i >= h - r) {
				int bi = cornerInset(r, h - 1 - i);
				if (bi > inset) inset = bi;
			}
			rect(gg,  x, y + i, x + w - inset, y + i + 1, color);
		}
	}

	// card cut flat at cutY; corner insets still follow the full card height
	private void rrCut(GuiGraphicsExtractor gg, int x, int y, int w, int h, int r, int color, int cutY) {
		if (w <= 0 || h <= 0) return;
		if (r > w / 2) r = w / 2;
		if (r > h / 2) r = h / 2;
		int rows = Math.min(h, cutY - y);
		for (int i = 0; i < rows; i++) {
			int inset = 0;
			if (i < r) inset = cornerInset(r, i);
			if (i >= h - r) {
				int bi = cornerInset(r, h - 1 - i);
				if (bi > inset) inset = bi;
			}
			if (inset >= w / 2) continue;
			rect(gg,  x + inset, y + i, x + w - inset, y + i + 1, color);
		}
	}

	private void panel(GuiGraphicsExtractor gg, int x, int y, int w, int h, int r, int bg, int border) {
		rr(gg,  x, y, w, h, r, border);
		rr(gg,  x + 1, y + 1, w - 2, h - 2, Math.max(0, r - 1), bg);
	}

	private void circ(GuiGraphicsExtractor gg, int cx, int cy, int r, int color) {
		for (int dy = -r; dy <= r; dy++) {
			int half = (int) Math.sqrt(r * r - dy * dy);
			rect(gg,  cx - half, cy + dy, cx + half + 1, cy + dy + 1, color);
		}
	}


	private void crown(GuiGraphicsExtractor gg, int x, int y, int c) {
		rect(gg,  x, y + 9, x + 14, y + 12, c);
		rect(gg,  x, y + 3, x + 3, y + 9, c);
		rect(gg,  x + 5, y, x + 9, y + 9, c);
		rect(gg,  x + 11, y + 3, x + 14, y + 9, c);
	}

	private void icon(GuiGraphicsExtractor gg, int type, int x, int y, int c, int bg) {
		switch (type) {
			case 0: // combat: crossed swords
				for (int i = 0; i < 9; i++) {
					rect(gg,  x + 1 + i, y + 11 - i, x + 3 + i, y + 13 - i, c);
					rect(gg,  x + 10 - i, y + 11 - i, x + 12 - i, y + 13 - i, c);
				}
				break;
			case 1: // mace
				for (int i = 0; i < 6; i++) rect(gg,  x + 1 + i, y + 11 - i, x + 3 + i, y + 13 - i, c);
				rect(gg,  x + 6, y + 1, x + 12, y + 7, c);
				rect(gg,  x + 7, y, x + 11, y + 1, c);
				break;
			case 2: // misc: wrench
				for (int i = 0; i < 7; i++) rect(gg,  x + 1 + i, y + 10 - i, x + 4 + i, y + 13 - i, c);
				rect(gg,  x + 8, y + 1, x + 13, y + 6, c);
				rect(gg,  x + 9, y + 2, x + 11, y + 4, bg);
				break;
			case 3: // movement: runner
				circ(gg,  x + 9, y + 2, 2, c);
				rect(gg,  x + 7, y + 5, x + 9, y + 9, c);
				rect(gg,  x + 4, y + 6, x + 8, y + 8, c);
				rect(gg,  x + 3, y + 11, x + 8, y + 13, c);
				rect(gg,  x + 8, y + 9, x + 12, y + 11, c);
				break;
			case 4: // spear
				for (int i = 0; i < 8; i++) rect(gg,  x + 1 + i, y + 10 - i, x + 3 + i, y + 12 - i, c);
				rect(gg,  x + 9, y + 1, x + 13, y + 5, c);
				break;
			case 5: // visual: eye
				rect(gg,  x + 4, y + 3, x + 9, y + 4, c);
				rect(gg,  x + 2, y + 4, x + 11, y + 5, c);
				rect(gg,  x + 1, y + 5, x + 12, y + 8, c);
				rect(gg,  x + 2, y + 8, x + 11, y + 9, c);
				rect(gg,  x + 4, y + 9, x + 9, y + 10, c);
				circ(gg,  x + 6, y + 6, 2, bg);
				break;
			case 6: // settings: sliders
				rect(gg,  x + 1, y + 2, x + 12, y + 3, c);
				rect(gg,  x + 1, y + 6, x + 12, y + 7, c);
				rect(gg,  x + 1, y + 10, x + 12, y + 11, c);
				rect(gg,  x + 3, y + 1, x + 5, y + 4, c);
				rect(gg,  x + 8, y + 5, x + 10, y + 8, c);
				rect(gg,  x + 5, y + 9, x + 7, y + 12, c);
				break;
			case 7: // theme: palette
				circ(gg,  x + 6, y + 6, 6, c);
				circ(gg,  x + 8, y + 4, 2, bg);
				rect(gg,  x + 3, y + 6, x + 5, y + 8, bg);
				break;
			case 8: // configs: folder
				rect(gg,  x + 1, y + 2, x + 6, y + 4, c);
				rect(gg,  x + 1, y + 4, x + 12, y + 11, c);
				rect(gg,  x + 3, y + 6, x + 10, y + 9, bg);
				break;
			case 9: // socials: people
				circ(gg,  x + 4, y + 4, 2, c);
				rect(gg,  x + 1, y + 8, x + 7, y + 12, c);
				circ(gg,  x + 9, y + 5, 2, c);
				rect(gg,  x + 7, y + 9, x + 13, y + 12, c);
				break;
			default: // keybinds: keyboard
				rect(gg,  x + 1, y + 3, x + 12, y + 10, c);
				for (int i = 0; i < 4; i++) rect(gg,  x + 3 + i * 2, y + 5, x + 4 + i * 2, y + 6, bg);
				rect(gg,  x + 4, y + 8, x + 9, y + 9, bg);
				break;
		}
	}

	private void searchIcon(GuiGraphicsExtractor gg, int x, int y, int c) {
		circ(gg,  x + 5, y + 5, 4, c);
		circ(gg,  x + 5, y + 5, 2, C_SEARCH_BG);
		for (int i = 0; i < 3; i++) rect(gg,  x + 8 + i, y + 8 + i, x + 11 + i, y + 11 + i, c);
	}

	private void listIcon(GuiGraphicsExtractor gg, int x, int y, int c) {
		for (int i = 0; i < 3; i++) {
			int r = i * 4;
			rect(gg,  x, y + 1 + r, x + 2, y + 3 + r, c);
			rect(gg,  x + 4, y + 1 + r, x + 13, y + 3 + r, c);
		}
	}

	private void gridIcon(GuiGraphicsExtractor gg, int x, int y, int c) {
		rect(gg,  x, y, x + 5, y + 5, c);
		rect(gg,  x + 8, y, x + 13, y + 5, c);
		rect(gg,  x, y + 8, x + 5, y + 13, c);
		rect(gg,  x + 8, y + 8, x + 13, y + 13, c);
	}

	private void chevron(GuiGraphicsExtractor gg, int x, int y, int c) {
		for (int i = 0; i < 3; i++) {
			rect(gg,  x + 4 + i * 2, y + 2 + i * 2, x + 6 + i * 2, y + 4 + i * 2, c);
			rect(gg,  x + 4 + i * 2, y + 11 - i * 2, x + 6 + i * 2, y + 13 - i * 2, c);
		}
	}

	private void toggle(GuiGraphicsExtractor gg, int x, int y, boolean on) {
		if (on) {
			rr(gg, x - 4, y - 4, 40, 27, 13, C_TOGGLE_GLOW);
			rr(gg, x, y, 32, 19, 9, C_ACCENT);
			circ(gg,  x + 23, y + 9, 7, 0xFFFFFFFF);
		} else {
			rr(gg,  x, y, 32, 19, 9, C_TOGGLE_OFF_BORDER);
			rr(gg,  x + 1, y + 1, 30, 17, 8, C_TOGGLE_OFF);
			circ(gg,  x + 9, y + 9, 7, 0xFFFFFFFF);
		}
	}


	/* ---------- drawing ---------- */

	private void drawAll(GuiGraphicsExtractor gg, int mx, int my) {
		// soft shadow + window
		rr(gg,  -8, 4, WIN_W + 16, WIN_H + 16, 28, C_SHADOW);
		rr(gg,  0, 0, WIN_W, WIN_H, 22, C_APP_BORDER);
		rr(gg,  1, 1, WIN_W - 2, WIN_H - 2, 21, C_APP);
		// main content (right corners follow the window radius)
		rrRight(gg,  205, 1, WIN_W - 206, WIN_H - 2, 21, C_CONTENT);
		// sidebar
		panel(gg,  10, 10, 195, 560, 15, C_SIDEBAR, C_SIDEBAR_BORDER);

		// brand
		crown(gg,  27, 25, C_SEL_ICON);
		draw(gg,  "playfair_bold_15", "Deathly ", 48, 25, C_BRAND);
		draw(gg,  "playfair_bold_italic_15", "Client", 48 + tw("playfair_bold_15", "Deathly "), 25, C_BRAND);
		caption(gg,  "inter_medium_8", "RELEASE", 48, 44, C_RELEASE, 2f);

		// navigation
		caption(gg,  "inter_medium_9", "MODULES", 34, 75, C_MUTED, 1.2f);
		for (int i = 0; i < NAV.length; i++) {
			int y = NAV_Y[i];
			boolean sel = i == page;
			boolean hov = !sel && inside(mx, my, NAV_X, y, NAV_W, NAV_H);
			int bg = sel ? C_SELECTED : (hov ? C_NAV_HOVER : C_SIDEBAR);
			if (sel) {
				rr(gg, NAV_X - 2, y - 2, NAV_W + 4, NAV_H + 4, 10, C_SEL_GLOW);
				rr(gg,  NAV_X, y, NAV_W, NAV_H, 8, C_SEL_BORDER);
				rr(gg,  NAV_X + 1, y + 1, NAV_W - 2, NAV_H - 2, 7, C_SELECTED);
			} else if (hov) {
				rr(gg,  NAV_X, y, NAV_W, NAV_H, 8, C_NAV_HOVER);
			}
			icon(gg,  i, NAV_X + 9, y + 10, sel ? C_SEL_ICON : (hov ? C_NAV_HOVER_ICON : C_NAV_ICON), bg);
			draw(gg,  "inter_medium_11", NAV[i], 57, y + 10, sel ? C_SEL_TEXT : (hov ? C_NAV_HOVER_TEXT : C_NAV_TEXT));
			if (NAV_COUNT[i] != null) {
				String count = NAV_COUNT[i];
				draw(gg,  "inter_medium_10", count, NAV_X + NAV_W - 9 - tw("inter_medium_10", count), y + 10, sel ? C_SEL_COUNT : C_COUNT);
			}
			if (i == LAST_MODULE_ROW) {
				rect(gg,  29, LIST_DIVIDER_Y, 186, LIST_DIVIDER_Y + 1, C_DIVIDER);
				caption(gg,  "inter_medium_9", "GENERAL", 34, GENERAL_HEADING_Y, C_MUTED, 1.2f);
			}
		}

		// header
		if (page == MACE_PAGE) {
			title(gg,  "Mace", "Modules");
			draw(gg,  "inter_regular_10", "12 modules \u00B7 2 enabled", 219, 47, C_SECONDARY);
			pill(gg,  "Gamemodes");
		} else if (page == COMBAT_PAGE) {
			title(gg,  "Combat", "Modules");
			draw(gg,  "inter_regular_10", "0 modules \u00B7 0 enabled", 219, 47, C_SECONDARY);
			pill(gg,  "Gamemodes");
		} else {
			title(gg,  NAV[page], "");
		}

		// search field
		panel(gg,  SEARCH_X, SEARCH_Y, SEARCH_W, SEARCH_H, 9, C_SEARCH_BG, C_SEARCH_BORDER);
		searchIcon(gg,  SEARCH_X + 12, SEARCH_Y + 10, C_SEARCH_ICON);
		draw(gg,  "inter_regular_10", "Search modules", 673, 28, C_PLACEHOLDER);

		// view buttons
		boolean hov1 = inside(mx, my, VIEW_X1, VIEW_Y, 24, 24);
		boolean hov2 = inside(mx, my, VIEW_X2, VIEW_Y, 24, 24);
		rr(gg,  VIEW_X1, VIEW_Y, 24, 24, 6, hov1 ? C_BUTTON_HOVER : C_BUTTON_BG);
		listIcon(gg,  VIEW_X1 + 6, VIEW_Y + 6, C_VIEW_ACTIVE);
		if (hov2) rr(gg,  VIEW_X2, VIEW_Y, 24, 24, 6, C_BUTTON_HOVER);
		gridIcon(gg,  VIEW_X2 + 6, VIEW_Y + 6, hov2 ? C_VIEW_HOVER : C_VIEW_IDLE);

		// module cards (Mace page only, visual only)
		if (page == MACE_PAGE) {
			for (int i = 0; i < CARD_TITLE.length; i++) {
				int y = LIST_Y + i * (CARD_H + CARD_GAP);
				drawCard(gg,  y, i == 2, inside(mx, my, CARD_X, y, CARD_W, CARD_H), i);
			}
		}
	}

	private void title(GuiGraphicsExtractor gg, String first, String rest) {
		if (rest.length() == 0) {
			draw(gg,  "playfair_semibold_italic_21", first, 219, 17, C_PRIMARY);
			return;
		}
		draw(gg,  "playfair_semibold_italic_21", first, 219, 17, C_TITLE_ACCENT);
		draw(gg,  "inter_semibold_20", rest, 219 + tw("playfair_semibold_italic_21", first) + 6, 18, C_PRIMARY);
	}

	private void pill(GuiGraphicsExtractor gg, String label) {
		int w = tw("inter_medium_10", label) + 24;
		rr(gg,  219, 73, w, 24, 12, C_CATEGORY);
		draw(gg,  "inter_medium_10", label, 231, 78, C_CATEGORY_TEXT);
	}

	private void drawCard(GuiGraphicsExtractor gg, int y, boolean on, boolean hov, int idx) {
		int border = on ? C_CARD_ON_BORDER : (hov ? C_CARD_HOVER_BORDER : C_CARD_BORDER);
		int bg = on ? C_CARD_ON : (hov ? C_CARD_HOVER : C_CARD);
		rrCut(gg,  CARD_X, y, CARD_W, CARD_H, 11, border, WIN_H);
		rrCut(gg,  CARD_X + 1, y + 1, CARD_W - 2, CARD_H - 2, 10, bg, WIN_H);
		if (on) {
			rr(gg, CARD_X - 4, y + 8, 7, 42, 3, C_BAR_GLOW);
			rr(gg, CARD_X - 1, y + 9, 2, 40, 1, C_ACCENT_BAR);
		}
		draw(gg,  "inter_semibold_13", CARD_TITLE[idx], 233, y + 13, C_PRIMARY);
		if (CARD_DESC[idx].length() > 0 && y + 44 <= WIN_H) {
			draw(gg,  "inter_regular_9", CARD_DESC[idx], 233, y + 33, C_DESC);
		}
		chevron(gg,  CARD_X + CARD_W - 14 - 32 - 12 - 13, y + 22, C_CHEVRON);
		toggle(gg,  CARD_X + CARD_W - 14 - 32, y + 19, on);
	}

	private void glow(GuiGraphicsExtractor gg) {
		int cx = width / 2;
		int cy = (int) (height * 0.46f);
		int rx = (int) (width * 0.31f);
		int ry = (int) (height * 0.29f);
		for (int layer = 0; layer < 3; layer++) {
			float f = 1f - layer * 0.34f;
			int erx = (int) (rx * f), ery = (int) (ry * f);
			if (ery <= 0 || erx <= 0) continue;
			for (int dy = -ery; dy <= ery; dy++) {
				int half = (int) (erx * Math.sqrt(Math.max(0f, 1f - (float) (dy * dy) / (float) (ery * ery))));
				if (half > 0) rect(gg, cx - half, cy + dy, cx + half, cy + dy + 1, C_GLOW);
			}
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor gg, int mouseX, int mouseY, float partialTick) {
		float s = scale();
		float ox = originX(), oy = originY();
		int mx = (int) ((mouseX - ox) / s);
		int my = (int) ((mouseY - oy) / s);
		rect(gg, 0, 0, width, height, C_DESKTOP);
		glow(gg);
		gg.pose().pushMatrix();
		gg.pose().translate(ox, oy);
		gg.pose().scale(s, s);
		drawAll(gg, mx, my);
		gg.pose().popMatrix();
	}

	/* ---------- input ---------- */

	private void onClick(double mouseX, double mouseY) {
		float s = scale();
		int dx = (int) ((mouseX - originX()) / s);
		int dy = (int) ((mouseY - originY()) / s);
		if (dx < 0 || dy < 0 || dx >= WIN_W || dy >= WIN_H) return;

		for (int i = 0; i < NAV.length; i++) {
			if (inside(dx, dy, NAV_X, NAV_Y[i], NAV_W, NAV_H)) {
				page = i;
				return;
			}
		}
		boolean onSearch = inside(dx, dy, SEARCH_X, SEARCH_Y, SEARCH_W, SEARCH_H);
		boolean onViews = inside(dx, dy, VIEW_X1, VIEW_Y, 52, 24);
		boolean onCard = page == MACE_PAGE && dy >= LIST_Y && dx >= CARD_X && dx < CARD_X + CARD_W;
		boolean dragRegion = (dx < 205 && dy >= 10 && dy < 570) || (dx >= 205 && dy < LIST_Y - 4);
		if (dragRegion && !onSearch && !onViews && !onCard) {
			dragging = true;
			dragMouseX = mouseX;
			dragMouseY = mouseY;
			dragOffX = offX;
			dragOffY = offY;
		}
	}

	private void onDrag(double mouseX, double mouseY) {
		if (!dragging) return;
		offX = dragOffX + (float) (mouseX - dragMouseX);
		offY = dragOffY + (float) (mouseY - dragMouseY);
		clampOffsets();
	}


	@Override
	public void mouseMoved(double mouseX, double mouseY) {
		mouseCX = mouseX;
		mouseCY = mouseY;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		mouseCX = event.x();
		mouseCY = event.y();
		if (event.button() == 0) onClick(event.x(), event.y());
		return true;
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
		mouseCX = event.x();
		mouseCY = event.y();
		onDrag(event.x(), event.y());
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		dragging = false;
		return true;
	}
}
