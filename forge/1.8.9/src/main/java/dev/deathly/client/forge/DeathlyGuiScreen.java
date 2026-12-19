package dev.deathly.client.forge;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.opengl.GL11;

/**
 * Deathly Client GUI, ported one-to-one from gui/index.html.
 * Text is drawn from a pre-rendered atlas that uses the same fonts as the web page
 * (Inter and Playfair Display). Visual only: no modules and no gameplay logic.
 */
public class DeathlyGuiScreen extends GuiScreen {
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
	private static int atlasTex = -1;
	private final int[] sprQueue = new int[128 * 3];
	private int sprCount;

	public DeathlyGuiScreen() {
	}

	@Override
	public boolean func_73868_f() {
		return false;
	}

	/* ---------- layout helpers ---------- */

	private float scale() {
		return Math.max(0.1f, Math.min(1f, Math.min((field_146294_l - 38) / (float) WIN_W, (field_146295_m - 28) / (float) WIN_H)));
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

	/* ---------- text sprites ---------- */

	private void spr(int id, int x, int y) {
		if (sprCount * 3 + 3 > sprQueue.length) return;
		sprQueue[sprCount * 3] = id;
		sprQueue[sprCount * 3 + 1] = x;
		sprQueue[sprCount * 3 + 2] = y;
		sprCount++;
	}

	private void sprRight(int id, int rightX, int y) {
		int w = DeathlyAtlas.RECTS[id][2];
		spr(id, Math.round(rightX - w / 2f), y);
	}

	private static int pageTitle(int p) {
		switch (p) {
			case 2: return DeathlyAtlas.SPR_TITLE_PAGE_2;
			case 3: return DeathlyAtlas.SPR_TITLE_PAGE_3;
			case 4: return DeathlyAtlas.SPR_TITLE_PAGE_4;
			case 5: return DeathlyAtlas.SPR_TITLE_PAGE_5;
			case 6: return DeathlyAtlas.SPR_TITLE_PAGE_6;
			case 7: return DeathlyAtlas.SPR_TITLE_PAGE_7;
			case 8: return DeathlyAtlas.SPR_TITLE_PAGE_8;
			case 9: return DeathlyAtlas.SPR_TITLE_PAGE_9;
			case 10: return DeathlyAtlas.SPR_TITLE_PAGE_10;
			default: return DeathlyAtlas.SPR_TITLE_PAGE_2;
		}
	}

	private static int loadAtlas() {
		try {
			java.io.InputStream in = DeathlyGuiScreen.class.getResourceAsStream("/assets/deathly_client/textures/gui/deathly_atlas.png");
			if (in == null) return 0;
			java.awt.image.BufferedImage img;
			try {
				img = javax.imageio.ImageIO.read(in);
			} finally {
				in.close();
			}
			if (img == null) return 0;
			int w = img.getWidth(), h = img.getHeight();
			int[] px = new int[w * h];
			img.getRGB(0, 0, w, h, px, 0, w);
			java.nio.ByteBuffer buf = java.nio.ByteBuffer.allocateDirect(w * h * 4).order(java.nio.ByteOrder.nativeOrder());
			for (int argb : px) {
				buf.put((byte) (argb >> 16));
				buf.put((byte) (argb >> 8));
				buf.put((byte) argb);
				buf.put((byte) (argb >>> 24));
			}
			buf.flip();
			int id = GL11.glGenTextures();
			GL11.glBindTexture(GL11.GL_TEXTURE_2D, id);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_CLAMP);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_CLAMP);
			GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, w, h, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buf);
			return id;
		} catch (Throwable t) {
			return 0;
		}
	}

	private void flushSprites() {
		if (sprCount == 0) return;
		if (atlasTex < 0) atlasTex = loadAtlas();
		if (atlasTex > 0) {
			GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_TEXTURE_BIT);
			GL11.glEnable(GL11.GL_TEXTURE_2D);
			GL11.glEnable(GL11.GL_BLEND);
			GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
			GL11.glColor4f(1f, 1f, 1f, 1f);
			GL11.glBindTexture(GL11.GL_TEXTURE_2D, atlasTex);
			float aw = DeathlyAtlas.ATLAS_W, ah = DeathlyAtlas.ATLAS_H;
			GL11.glBegin(GL11.GL_QUADS);
			for (int i = 0; i < sprCount; i++) {
				int id = sprQueue[i * 3];
				int[] r = DeathlyAtlas.RECTS[id];
				float x1 = sprQueue[i * 3 + 1];
				float y1 = sprQueue[i * 3 + 2] - r[4] * 0.5f;
				float x2 = x1 + r[2] * 0.5f;
				float y2 = y1 + r[3] * 0.5f;
				float u1 = r[0] / aw, v1 = r[1] / ah;
				float u2 = (r[0] + r[2]) / aw, v2 = (r[1] + r[3]) / ah;
				GL11.glTexCoord2f(u1, v1);
				GL11.glVertex2f(x1, y1);
				GL11.glTexCoord2f(u1, v2);
				GL11.glVertex2f(x1, y2);
				GL11.glTexCoord2f(u2, v2);
				GL11.glVertex2f(x2, y2);
				GL11.glTexCoord2f(u2, v1);
				GL11.glVertex2f(x2, y1);
			}
			GL11.glEnd();
			GL11.glPopAttrib();
		}
		sprCount = 0;
	}

	private void rect(int x1, int y1, int x2, int y2, int color) {
		Gui.func_73734_a(x1, y1, x2, y2, color);
	}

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
			rect( x + inset, y + i, x + w - inset, y + i + 1, color);
		}
	}

	// rounded on the right side only (content panel inside the window)
	private void rrRight(int x, int y, int w, int h, int r, int color) {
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
			rect( x, y + i, x + w - inset, y + i + 1, color);
		}
	}

	// card cut flat at cutY; corner insets still follow the full card height
	private void rrCut(int x, int y, int w, int h, int r, int color, int cutY) {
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
			rect( x + inset, y + i, x + w - inset, y + i + 1, color);
		}
	}

	private void panel(int x, int y, int w, int h, int r, int bg, int border) {
		rr( x, y, w, h, r, border);
		rr( x + 1, y + 1, w - 2, h - 2, Math.max(0, r - 1), bg);
	}

	private void circ(int cx, int cy, int r, int color) {
		for (int dy = -r; dy <= r; dy++) {
			int half = (int) Math.sqrt(r * r - dy * dy);
			rect( cx - half, cy + dy, cx + half + 1, cy + dy + 1, color);
		}
	}


	private void crown(int x, int y, int c) {
		rect( x, y + 9, x + 14, y + 12, c);
		rect( x, y + 3, x + 3, y + 9, c);
		rect( x + 5, y, x + 9, y + 9, c);
		rect( x + 11, y + 3, x + 14, y + 9, c);
	}

	private void icon(int type, int x, int y, int c, int bg) {
		switch (type) {
			case 0: // combat: crossed swords
				for (int i = 0; i < 9; i++) {
					rect( x + 1 + i, y + 11 - i, x + 3 + i, y + 13 - i, c);
					rect( x + 10 - i, y + 11 - i, x + 12 - i, y + 13 - i, c);
				}
				break;
			case 1: // mace
				for (int i = 0; i < 6; i++) rect( x + 1 + i, y + 11 - i, x + 3 + i, y + 13 - i, c);
				rect( x + 6, y + 1, x + 12, y + 7, c);
				rect( x + 7, y, x + 11, y + 1, c);
				break;
			case 2: // misc: wrench
				for (int i = 0; i < 7; i++) rect( x + 1 + i, y + 10 - i, x + 4 + i, y + 13 - i, c);
				rect( x + 8, y + 1, x + 13, y + 6, c);
				rect( x + 9, y + 2, x + 11, y + 4, bg);
				break;
			case 3: // movement: runner
				circ( x + 9, y + 2, 2, c);
				rect( x + 7, y + 5, x + 9, y + 9, c);
				rect( x + 4, y + 6, x + 8, y + 8, c);
				rect( x + 3, y + 11, x + 8, y + 13, c);
				rect( x + 8, y + 9, x + 12, y + 11, c);
				break;
			case 4: // spear
				for (int i = 0; i < 8; i++) rect( x + 1 + i, y + 10 - i, x + 3 + i, y + 12 - i, c);
				rect( x + 9, y + 1, x + 13, y + 5, c);
				break;
			case 5: // visual: eye
				rect( x + 4, y + 3, x + 9, y + 4, c);
				rect( x + 2, y + 4, x + 11, y + 5, c);
				rect( x + 1, y + 5, x + 12, y + 8, c);
				rect( x + 2, y + 8, x + 11, y + 9, c);
				rect( x + 4, y + 9, x + 9, y + 10, c);
				circ( x + 6, y + 6, 2, bg);
				break;
			case 6: // settings: sliders
				rect( x + 1, y + 2, x + 12, y + 3, c);
				rect( x + 1, y + 6, x + 12, y + 7, c);
				rect( x + 1, y + 10, x + 12, y + 11, c);
				rect( x + 3, y + 1, x + 5, y + 4, c);
				rect( x + 8, y + 5, x + 10, y + 8, c);
				rect( x + 5, y + 9, x + 7, y + 12, c);
				break;
			case 7: // theme: palette
				circ( x + 6, y + 6, 6, c);
				circ( x + 8, y + 4, 2, bg);
				rect( x + 3, y + 6, x + 5, y + 8, bg);
				break;
			case 8: // configs: folder
				rect( x + 1, y + 2, x + 6, y + 4, c);
				rect( x + 1, y + 4, x + 12, y + 11, c);
				rect( x + 3, y + 6, x + 10, y + 9, bg);
				break;
			case 9: // socials: people
				circ( x + 4, y + 4, 2, c);
				rect( x + 1, y + 8, x + 7, y + 12, c);
				circ( x + 9, y + 5, 2, c);
				rect( x + 7, y + 9, x + 13, y + 12, c);
				break;
			default: // keybinds: keyboard
				rect( x + 1, y + 3, x + 12, y + 10, c);
				for (int i = 0; i < 4; i++) rect( x + 3 + i * 2, y + 5, x + 4 + i * 2, y + 6, bg);
				rect( x + 4, y + 8, x + 9, y + 9, bg);
				break;
		}
	}

	private void searchIcon(int x, int y, int c) {
		circ( x + 5, y + 5, 4, c);
		circ( x + 5, y + 5, 2, C_SEARCH_BG);
		for (int i = 0; i < 3; i++) rect( x + 8 + i, y + 8 + i, x + 11 + i, y + 11 + i, c);
	}

	private void listIcon(int x, int y, int c) {
		for (int i = 0; i < 3; i++) {
			int r = i * 4;
			rect( x, y + 1 + r, x + 2, y + 3 + r, c);
			rect( x + 4, y + 1 + r, x + 13, y + 3 + r, c);
		}
	}

	private void gridIcon(int x, int y, int c) {
		rect( x, y, x + 5, y + 5, c);
		rect( x + 8, y, x + 13, y + 5, c);
		rect( x, y + 8, x + 5, y + 13, c);
		rect( x + 8, y + 8, x + 13, y + 13, c);
	}

	private void chevron(int x, int y, int c) {
		for (int i = 0; i < 3; i++) {
			rect( x + 4 + i * 2, y + 2 + i * 2, x + 6 + i * 2, y + 4 + i * 2, c);
			rect( x + 4 + i * 2, y + 11 - i * 2, x + 6 + i * 2, y + 13 - i * 2, c);
		}
	}

	private void toggle(int x, int y, boolean on) {
		if (on) {
			rr(x - 4, y - 4, 40, 27, 13, C_TOGGLE_GLOW);
			rr(x, y, 32, 19, 9, C_ACCENT);
			circ( x + 23, y + 9, 7, 0xFFFFFFFF);
		} else {
			rr( x, y, 32, 19, 9, C_TOGGLE_OFF_BORDER);
			rr( x + 1, y + 1, 30, 17, 8, C_TOGGLE_OFF);
			circ( x + 9, y + 9, 7, 0xFFFFFFFF);
		}
	}


	/* ---------- drawing ---------- */

	private void drawAll(int mx, int my) {
		// soft shadow + window
		rr( -8, 4, WIN_W + 16, WIN_H + 16, 28, C_SHADOW);
		rr( 0, 0, WIN_W, WIN_H, 22, C_APP_BORDER);
		rr( 1, 1, WIN_W - 2, WIN_H - 2, 21, C_APP);
		// main content (right corners follow the window radius)
		rrRight( 205, 1, WIN_W - 206, WIN_H - 2, 21, C_CONTENT);
		// sidebar
		panel( 10, 10, 195, 560, 15, C_SIDEBAR, C_SIDEBAR_BORDER);

		// brand
		crown( 27, 25, C_SEL_ICON);
		spr(DeathlyAtlas.SPR_BRAND, 48, 25);
		spr(DeathlyAtlas.SPR_RELEASE, 48, 44);

		// navigation
		spr(DeathlyAtlas.SPR_H_MODULES, 34, 75);
		for (int i = 0; i < NAV.length; i++) {
			int y = NAV_Y[i];
			boolean sel = i == page;
			boolean hov = !sel && inside(mx, my, NAV_X, y, NAV_W, NAV_H);
			int bg = sel ? C_SELECTED : (hov ? C_NAV_HOVER : C_SIDEBAR);
			if (sel) {
				rr(NAV_X - 2, y - 2, NAV_W + 4, NAV_H + 4, 10, C_SEL_GLOW);
				rr( NAV_X, y, NAV_W, NAV_H, 8, C_SEL_BORDER);
				rr( NAV_X + 1, y + 1, NAV_W - 2, NAV_H - 2, 7, C_SELECTED);
			} else if (hov) {
				rr( NAV_X, y, NAV_W, NAV_H, 8, C_NAV_HOVER);
			}
			icon( i, NAV_X + 9, y + 10, sel ? C_SEL_ICON : (hov ? C_NAV_HOVER_ICON : C_NAV_ICON), bg);
			spr(DeathlyAtlas.SPR_NAV_0_N + i * 3 + (sel ? 2 : (hov ? 1 : 0)), 57, y + 10);
			if (i < 6) {
				sprRight((sel ? DeathlyAtlas.SPR_CNT_0_S : DeathlyAtlas.SPR_CNT_0_N) + i * 2, 181, y + 10);
			}
			if (i == LAST_MODULE_ROW) {
				rect( 29, LIST_DIVIDER_Y, 186, LIST_DIVIDER_Y + 1, C_DIVIDER);
				spr(DeathlyAtlas.SPR_H_GENERAL, 34, GENERAL_HEADING_Y);
			}
		}

		// header
		if (page == MACE_PAGE) {
			spr(DeathlyAtlas.SPR_TITLE_MACE, 219, 18);
			spr(DeathlyAtlas.SPR_SUB_MACE, 219, 47);
			pill();
		} else if (page == COMBAT_PAGE) {
			spr(DeathlyAtlas.SPR_TITLE_COMBAT, 219, 18);
			spr(DeathlyAtlas.SPR_SUB_COMBAT, 219, 47);
			pill();
		} else {
			spr(pageTitle(page), 219, 18);
		}

		// search field
		panel( SEARCH_X, SEARCH_Y, SEARCH_W, SEARCH_H, 9, C_SEARCH_BG, C_SEARCH_BORDER);
		searchIcon( SEARCH_X + 12, SEARCH_Y + 10, C_SEARCH_ICON);
		spr(DeathlyAtlas.SPR_SEARCH, 673, 28);

		// view buttons
		boolean hov1 = inside(mx, my, VIEW_X1, VIEW_Y, 24, 24);
		boolean hov2 = inside(mx, my, VIEW_X2, VIEW_Y, 24, 24);
		rr( VIEW_X1, VIEW_Y, 24, 24, 6, hov1 ? C_BUTTON_HOVER : C_BUTTON_BG);
		listIcon( VIEW_X1 + 6, VIEW_Y + 6, C_VIEW_ACTIVE);
		if (hov2) rr( VIEW_X2, VIEW_Y, 24, 24, 6, C_BUTTON_HOVER);
		gridIcon( VIEW_X2 + 6, VIEW_Y + 6, hov2 ? C_VIEW_HOVER : C_VIEW_IDLE);

		// module cards (Mace page only, visual only)
		if (page == MACE_PAGE) {
			for (int i = 0; i < CARD_TITLE.length; i++) {
				int y = LIST_Y + i * (CARD_H + CARD_GAP);
				drawCard( y, i == 2, inside(mx, my, CARD_X, y, CARD_W, CARD_H), i);
			}
		}
		flushSprites();
	}

	private void pill() {
		int w = Math.round(DeathlyAtlas.RECTS[DeathlyAtlas.SPR_PILL][2] / 2f) + 24;
		rr( 219, 73, w, 24, 12, C_CATEGORY);
		spr(DeathlyAtlas.SPR_PILL, 231, 78);
	}

	private void drawCard(int y, boolean on, boolean hov, int idx) {
		int border = on ? C_CARD_ON_BORDER : (hov ? C_CARD_HOVER_BORDER : C_CARD_BORDER);
		int bg = on ? C_CARD_ON : (hov ? C_CARD_HOVER : C_CARD);
		rrCut( CARD_X, y, CARD_W, CARD_H, 11, border, WIN_H);
		rrCut( CARD_X + 1, y + 1, CARD_W - 2, CARD_H - 2, 10, bg, WIN_H);
		if (on) {
			rr(CARD_X - 4, y + 8, 7, 42, 3, C_BAR_GLOW);
			rr(CARD_X - 1, y + 9, 2, 40, 1, C_ACCENT_BAR);
		}
		spr(DeathlyAtlas.SPR_CARD_TITLE_0 + idx, 233, y + 13);
		if (CARD_DESC[idx].length() > 0 && y + 44 <= WIN_H) {
			spr(DeathlyAtlas.SPR_CARD_DESC_0 + idx, 233, y + 33);
		}
		chevron( CARD_X + CARD_W - 14 - 32 - 12 - 13, y + 22, C_CHEVRON);
		toggle( CARD_X + CARD_W - 14 - 32, y + 19, on);
	}

	private void glow() {
		int cx = field_146294_l / 2;
		int cy = (int) (field_146295_m * 0.46f);
		int rx = (int) (field_146294_l * 0.31f);
		int ry = (int) (field_146295_m * 0.29f);
		for (int layer = 0; layer < 3; layer++) {
			float f = 1f - layer * 0.34f;
			int erx = (int) (rx * f), ery = (int) (ry * f);
			if (ery <= 0 || erx <= 0) continue;
			for (int dy = -ery; dy <= ery; dy++) {
				int half = (int) (erx * Math.sqrt(Math.max(0f, 1f - (float) (dy * dy) / (float) (ery * ery))));
				if (half > 0) rect(cx - half, cy + dy, cx + half, cy + dy + 1, C_GLOW);
			}
		}
	}

	@Override
	public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
		float s = scale();
		float ox = originX(), oy = originY();
		int mx = (int) ((mouseX - ox) / s);
		int my = (int) ((mouseY - oy) / s);
		rect(0, 0, field_146294_l, field_146295_m, C_DESKTOP);
		glow();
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
