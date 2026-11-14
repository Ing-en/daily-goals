package com.dailygoals;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.annotation.Nullable;
import net.runelite.client.ui.overlay.components.TextComponent;

/**
 * Infobox images the plugin draws itself, at the full infobox size so RuneLite doesn't rescale them:
 * a box that fills up green, or the goal's icon with its number in a chosen text size.
 * RuneLite still draws the box's background and border underneath.
 */
final class InfoBoxArt
{
	static final Color FILL = new Color(30, 190, 30, 210);
	/** Keeps RuneLite's border around the box visible. */
	private static final int INSET = 2;
	/** Gap between the text and the bottom of the box, as in RuneLite's own infoboxes. */
	private static final int TEXT_BOTTOM_GAP = 3;

	private InfoBoxArt()
	{
	}

	/**
	 * A box filled green {@code fraction} (0 to 1) of the way: up from the bottom, or across from
	 * the left if {@code horizontal}.
	 */
	static BufferedImage fill(int boxSize, double fraction, boolean horizontal, boolean checked)
	{
		int size = Math.max(1, boxSize);
		BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = image.createGraphics();
		try
		{
			int inner = Math.max(0, size - 2 * INSET);
			int filled = (int) Math.round(inner * Math.max(0, Math.min(1, fraction)));
			if (filled > 0)
			{
				g.setColor(FILL);
				if (horizontal)
				{
					g.fillRect(INSET, INSET, filled, inner);
				}
				else
				{
					g.fillRect(INSET, INSET + inner - filled, inner, filled);
				}
			}
			if (checked)
			{
				Checkmark.draw(g, size, size);
			}
		}
		finally
		{
			g.dispose();
		}
		return image;
	}

	/**
	 * The icon in the middle of the box (and a checkmark over it if {@code checked}), with
	 * {@code text} along the bottom in {@code font}.
	 */
	static BufferedImage iconWithText(BufferedImage icon, int boxSize, boolean checked, @Nullable String text,
		Color color, Font font, boolean outline)
	{
		int size = Math.max(1, boxSize);
		BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = image.createGraphics();
		try
		{
			// Shrink the icon if it's bigger than the box, keeping its shape
			double scale = Math.min(1, Math.min((double) size / icon.getWidth(), (double) size / icon.getHeight()));
			int width = (int) Math.round(icon.getWidth() * scale);
			int height = (int) Math.round(icon.getHeight() * scale);
			int x = (size - width) / 2;
			int y = (size - height) / 2;
			g.drawImage(checked ? Checkmark.over(icon) : icon, x, y, width, height, null);

			if (text != null && !text.isEmpty())
			{
				g.setFont(font);
				TextComponent component = new TextComponent();
				component.setText(text);
				component.setColor(color);
				component.setOutline(outline);
				component.setFont(font);
				component.setPosition((size - g.getFontMetrics().stringWidth(text)) / 2, size - TEXT_BOTTOM_GAP);
				component.render(g);
			}
		}
		finally
		{
			g.dispose();
		}
		return image;
	}
}
