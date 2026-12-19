package dev.deathly.client.forge;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.opengl.GL11;

/**
 * Deathly Client GUI. Visual only: it has no modules and no gameplay logic.
 * All drawing is plain colored rectangles and the vanilla font, so the mod stays light.
 */
public class DeathlyGuiScreen extends GuiScreen {
	private static final int C_DESKTOP_DIM = 0xB4171527;
	private static final int C_APP = 0xFF090A19;
	private static final int C_APP_BORDER = 0xFF1A1930;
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
	private static final int C_DIVIDER = 0xFF232242;
	private static final int C_NAV_TEXT = 0xFFA1A2B6;
	private static final int C_NAV_ICON = 0xFF9295AD;
	private static final int C_NAV_HOVER = 0xFF15172E;
	private static final int C_SELECTED = 0xFF29234F;
	private static final int C_SEL_TEXT = 0xFFF1EDFF;
	private static final int C_SEL_ICON = 0xFFA68BFF;
	private static final int C_ACCENT = 0xFF9573FF;
	private static final int C_ACCENT_BAR = 0xFF9B76FF;
	private static final int C_CATEGORY = 0xFF171A31;
	private static final int C_CATEGORY_TEXT = 0xFFC0BDD7;
	private static final int C_DESC = 0xFF8588A3;
	private static final int C_CHEVRON = 0xFF9B9BB4;
	private static final int C_SEARCH_BG = 0xFF0C0E20;
	private static final int C_SEARCH_BORDER = 0xFF272A43;
	private static final int C_PLACEHOLDER = 0xFF85869C;
	private static final int C_TOGGLE_OFF = 0xFF23263F;
	private static final int C_TOGGLE_OFF_BORDER = 0xFF3A3D60;
	private static final int C_BRAND = 0xFFF0EDF9;
	private static final int C_RELEASE = 0xFF77748F;
	private static final int C_TITLE_ACCENT = 0xFFB8B0FF;
	private static final int C_VIEW_ACTIVE = 0xFFD4D1E8;
	private static final int C_VIEW_IDLE = 0xFF6C6E88;
	private static final int C_BUTTON_BG = 0xFF141730;
	private static final int C_BUTTON_HOVER = 0xFF1A1D3A;

	private static final int WIN_W = 915, WIN_H = 580;
	private static final int NAV_X = 24, NAV_W = 167, NAV_H = 33;
	private static final int[] NAV_Y = {82, 118, 203, 239, 275, 311};
	private static final String[] NAV = {"Mace", "Combat", "Settings", "Theme", "Configs", "Keybinds"};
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
	private static final int CARD_X = 219, CARD_W = 682, CARD_H = 58, CARD_GAP = 13, LIST_Y = 116;
	private static final int SEARCH_X = 641, SEARCH_Y = 32, SEARCH_W = 260, SEARCH_H = 33;

	private int page;
	private float offX, offY;
	private boolean dragging;
	private double dragMouseX, dragMouseY;
	private float dragOffX, dragOffY;

	public DeathlyGuiScreen() {
	}

	@Override
	public boolean func_73868_f() {
		return false;
	}

	/* ---------- layout helpers ---------- */

	private float scale() {
		return Math.min(1f, Math.min((field_146294_l - 16) / (float) WIN_W, (field_146295_m - 16) / (float) WIN_H));
	}

	private float originX() {
		return (field_146294_l - WIN_W * scale()) / 2f + offX;
	}

	private float originY() {
		return (field_146295_m - WIN_H * scale()) / 2f + offY;
	}

	private void clampOffsets() {
		float s = scale();
		float maxX = Math.max(0f, (field_146294_l - WIN_W * s) / 2f);
		float maxY = Math.max(0f, (field_146295_m - WIN_H * s) / 2f);
		offX = Math.max(-maxX, Math.min(maxX, offX));
		offY = Math.max(-maxY, Math.min(maxY, offY));
	}

	private static boolean inside(int mx, int my, int x, int y, int w, int h) {
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}

	/* ---------- primitives ---------- */

	private static int cornerInset(int r, int i) {
		double dy = r - i - 0.5;
		return (int) Math.round(r - Math.sqrt(Math.max(0, r * r - dy * dy)));
	}

	private void rr(int x, int y, int w, int h, int r, int color) {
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
			fill(x + inset, y + i, x + w - inset, y + i + 1, color);
		}
	}

	private void panel(int x, int y, int w, int h, int r, int bg, int border) {
		rr(x, y, w, h, r, border);
		rr(x + 1, y + 1, w - 2, h - 2, Math.max(0, r - 1), bg);
	}

	private void circ(int cx, int cy, int r, int color) {
		for (int dy = -r; dy <= r; dy++) {
			int half = (int) Math.sqrt(r * r - dy * dy);
			fill(cx - half, cy + dy, cx + half + 1, cy + dy + 1, color);
		}
	}

	private int tw(String s) {
		return field_146289_q.func_78256_a(s);
	}

	private void txt(String s, int x, int y, int color, float ts, boolean shadow) {
		boolean scaled = ts != 1f;
		if (scaled) {
			GL11.glPushMatrix();
			GL11.glTranslatef(x, y, 0f);
			GL11.glScalef(ts, ts, 1f);
			x = 0;
			y = 0;
		}
		if (shadow) field_146289_q.func_78276_b(s, x + 1, y + 1, (color & 0xFF000000) | ((color & 0xFCFCFC) >> 2));
		field_146289_q.func_78276_b(s, x, y, color);
		if (scaled) GL11.glPopMatrix();
	}

	private void fill(int x1, int y1, int x2, int y2, int color) {
		Gui.func_73734_a(x1, y1, x2, y2, color);
	}

	/* ---------- icons (pixel art drawn with fills) ---------- */

	private void crown(int x, int y, int c) {
		fill(x, y + 8, x + 14, y + 11, c);
		fill(x, y + 3, x + 3, y + 8, c);
		fill(x + 5, y, x + 9, y + 8, c);
		fill(x + 11, y + 3, x + 14, y + 8, c);
	}

	private void icon(int type, int x, int y, int c) {
		switch (type) {
			case 0: // mace
				for (int i = 0; i < 6; i++) fill(x + 1 + i, y + 11 - i, x + 3 + i, y + 13 - i, c);
				fill(x + 6, y + 1, x + 12, y + 7, c);
				fill(x + 7, y, x + 11, y + 1, c);
				break;
			case 1: // combat
				for (int i = 0; i < 10; i++) {
					fill(x + 1 + i, y + 1 + i, x + 3 + i, y + 3 + i, c);
					fill(x + 10 - i, y + 1 + i, x + 12 - i, y + 3 + i, c);
				}
				break;
			case 2: // settings
				fill(x + 1, y + 2, x + 12, y + 3, c);
				fill(x + 1, y + 6, x + 12, y + 7, c);
				fill(x + 1, y + 10, x + 12, y + 11, c);
				fill(x + 3, y + 1, x + 5, y + 4, c);
				fill(x + 8, y + 5, x + 10, y + 8, c);
				fill(x + 5, y + 9, x + 7, y + 12, c);
				break;
			case 3: // theme
				circ(x + 6, y + 6, 6, c);
				circ(x + 6, y + 6, 3, C_SIDEBAR);
				break;
			case 4: // configs (folder)
				fill(x + 1, y + 2, x + 6, y + 4, c);
				fill(x + 1, y + 4, x + 12, y + 11, c);
				fill(x + 3, y + 6, x + 10, y + 9, C_SIDEBAR);
				break;
			default: // keybinds (keyboard)
				fill(x + 1, y + 3, x + 12, y + 10, c);
				for (int i = 0; i < 4; i++) fill(x + 3 + i * 2, y + 5, x + 4 + i * 2, y + 6, C_SIDEBAR);
				fill(x + 4, y + 8, x + 9, y + 9, C_SIDEBAR);
				break;
		}
	}

	private void searchIcon(int x, int y, int c) {
		circ(x + 3, y + 3, 4, c);
		circ(x + 3, y + 3, 2, C_SEARCH_BG);
		fill(x + 6, y + 6, x + 10, y + 8, c);
	}

	private void listIcon(int x, int y, int c) {
		for (int i = 0; i < 3; i++) {
			fill(x, y + i * 4, x + 2, y + i * 4 + 2, c);
			fill(x + 4, y + i * 4, x + 12, y + i * 4 + 2, c);
		}
	}

	private void gridIcon(int x, int y, int c) {
		fill(x, y, x + 5, y + 5, c);
		fill(x + 7, y, x + 12, y + 5, c);
		fill(x, y + 7, x + 5, y + 12, c);
		fill(x + 7, y + 7, x + 12, y + 12, c);
	}

	private void chevron(int x, int y, int c) {
		for (int i = 0; i < 6; i++) {
			fill(x + i * 2, y + i, x + i * 2 + 2, y + i + 2, c);
			fill(x + i * 2, y + 12 - i, x + i * 2 + 2, y + 14 - i, c);
		}
	}

	private void toggle(int x, int y, boolean on) {
		if (on) {
			rr(x, y, 32, 19, 9, C_ACCENT);
			rr(x + 1, y + 1, 30, 17, 8, C_ACCENT);
			circ(x + 23, y + 9, 7, 0xFFFFFFFF);
		} else {
			rr(x, y, 32, 19, 9, C_TOGGLE_OFF_BORDER);
			rr(x + 1, y + 1, 30, 17, 8, C_TOGGLE_OFF);
			circ(x + 9, y + 9, 7, 0xFFFFFFFF);
		}
	}

	/* ---------- drawing ---------- */

	private void drawAll(int mx, int my) {
		// window
		rr(0, 0, WIN_W, WIN_H, 22, C_APP_BORDER);
		rr(1, 1, WIN_W - 2, WIN_H - 2, 21, C_APP);
		// main content background
		rr(205, 0, WIN_W - 205, WIN_H, 22, C_CONTENT);
		// sidebar
		panel(10, 10, 195, 560, 15, C_SIDEBAR, C_SIDEBAR_BORDER);

		// brand
		crown(24, 24, C_SEL_ICON);
		txt("Deathly \u00A7oClient", 45, 24, C_BRAND, 1.5f, true);
		txt("R E L E A S E", 45, 44, C_RELEASE, 1f, false);

		// navigation
		txt("MODULES", 33, 68, C_MUTED, 1f, false);
		for (int i = 0; i < NAV.length; i++) {
			int y = NAV_Y[i];
			boolean sel = i == page;
			boolean hov = !sel && inside(mx, my, NAV_X, y, NAV_W, NAV_H);
			if (sel) rr(NAV_X, y, NAV_W, NAV_H, 8, C_SELECTED);
			else if (hov) rr(NAV_X, y, NAV_W, NAV_H, 8, C_NAV_HOVER);
			icon(i, NAV_X + 9, y + 10, sel ? C_SEL_ICON : (hov ? 0xFFB4B6CB : C_NAV_ICON));
			txt(NAV[i], NAV_X + 30, y + 12, sel ? C_SEL_TEXT : (hov ? 0xFFC9C8DB : C_NAV_TEXT), 1f, false);
			if (i == 1) {
				rr(28, 168, 159, 1, 0, C_DIVIDER);
				txt("GENERAL", 33, 185, C_MUTED, 1f, false);
			}
		}

		// header
		if (page == 0) {
			title("Mace", "Modules");
			txt("12 modules \u00B7 2 enabled", 219, 56, C_SECONDARY, 1f, false);
			pill("Gamemodes");
		} else if (page == 1) {
			title("Combat", "Modules");
			txt("0 modules \u00B7 0 enabled", 219, 56, C_SECONDARY, 1f, false);
			pill("Gamemodes");
		} else {
			txt(NAV[page], 219, 30, C_PRIMARY, 2f, true);
		}

		// search field
		panel(SEARCH_X, SEARCH_Y, SEARCH_W, SEARCH_H, 9, C_SEARCH_BG, C_SEARCH_BORDER);
		searchIcon(SEARCH_X + 13, SEARCH_Y + 11, C_NAV_ICON);
		txt("Search modules", SEARCH_X + 27, SEARCH_Y + 12, C_PLACEHOLDER, 1f, false);

		// view buttons
		boolean hov1 = inside(mx, my, 849, 74, 24, 24);
		boolean hov2 = inside(mx, my, 877, 74, 24, 24);
		rr(849, 74, 24, 24, 6, hov1 ? C_BUTTON_HOVER : C_BUTTON_BG);
		listIcon(855, 80, C_VIEW_ACTIVE);
		rr(877, 74, 24, 24, 6, hov2 ? C_BUTTON_HOVER : C_BUTTON_BG);
		gridIcon(883, 80, C_VIEW_IDLE);

		// module cards (Mace page only, visual only)
		if (page == 0) {
			for (int i = 0; i < CARD_TITLE.length; i++) {
				int y = LIST_Y + i * (CARD_H + CARD_GAP);
				drawCard(y, i == 2, inside(mx, my, CARD_X, y, CARD_W, CARD_H), i);
			}
		}
	}

	private void title(String first, String rest) {
		txt("\u00A7o" + first, 219, 30, C_TITLE_ACCENT, 2f, true);
		txt(rest, 219 + tw(first) * 2 + 5, 30, C_PRIMARY, 2f, true);
	}

	private void pill(String label) {
		int w = tw(label) + 20;
		rr(219, 74, w, 20, 10, C_CATEGORY);
		txt(label, 229, 80, C_CATEGORY_TEXT, 1f, false);
	}

	private void drawCard(int y, boolean on, boolean hov, int idx) {
		int h = Math.min(CARD_H, WIN_H - y);
		if (h <= 0) return;
		int border = on ? C_CARD_ON_BORDER : (hov ? C_CARD_HOVER_BORDER : C_CARD_BORDER);
		int bg = on ? C_CARD_ON : (hov ? C_CARD_HOVER : C_CARD);
		rr(CARD_X, y, CARD_W, h, 11, border);
		rr(CARD_X + 1, y + 1, CARD_W - 2, h - 2, 10, on || hov ? bg : C_CARD);
		if (on) rr(CARD_X - 1, y + 9, 2, 40, 1, C_ACCENT_BAR);
		txt(CARD_TITLE[idx], CARD_X + 14, y + 14, C_PRIMARY, 1f, true);
		if (CARD_DESC[idx].length() > 0 && y + 30 < WIN_H) {
			txt(CARD_DESC[idx], CARD_X + 14, y + 30, C_DESC, 1f, false);
		}
		chevron(CARD_X + CARD_W - 14 - 32 - 15 - 13, y + 21, C_CHEVRON);
		toggle(CARD_X + CARD_W - 14 - 32, y + 19, on);
	}

	@Override
	public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
		float s = scale();
		float ox = originX(), oy = originY();
		int mx = (int) ((mouseX - ox) / s);
		int my = (int) ((mouseY - oy) / s);
		fill(0, 0, field_146294_l, field_146295_m, C_DESKTOP_DIM);
		GL11.glPushMatrix();
		GL11.glTranslatef(ox, oy, 0f);
		GL11.glScalef(s, s, 1f);
		drawAll(mx, my);
		GL11.glPopMatrix();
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
		boolean onViews = inside(dx, dy, 849, 74, 52, 24);
		boolean onCard = page == 0 && dy >= LIST_Y && dx >= CARD_X && dx < CARD_X + CARD_W;
		boolean dragRegion = (dx < 205 && dy >= 10 && dy < 570) || (dx >= 205 && dy < 112);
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
	protected void func_73864_a(int mouseX, int mouseY, int button) {
		if (button == 0) onClick(mouseX, mouseY);
	}

	@Override
	protected void func_146273_a(int mouseX, int mouseY, int button, long timeSinceLastClick) {
		onDrag(mouseX, mouseY);
	}

	@Override
	protected void func_146286_b(int mouseX, int mouseY, int button) {
		dragging = false;
	}
}
