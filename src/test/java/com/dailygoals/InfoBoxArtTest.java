package com.dailygoals;

import java.awt.Color;
import java.awt.Font;
import java.awt.image.BufferedImage;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class InfoBoxArtTest
{
	private static final int BOX = 35;

	@Test
	public void fillsFromTheBottom()
	{
		BufferedImage half = InfoBoxArt.fill(BOX, 0.5, false, false);
		assertEquals(BOX, half.getWidth());
		assertEquals(BOX, half.getHeight());
		// Bottom half green, top half clear, border left alone
		assertTrue(isFill(half.getRGB(BOX / 2, BOX - 4)));
		assertEquals(0, half.getRGB(BOX / 2, 4));
		assertEquals(0, half.getRGB(0, BOX - 1));

		BufferedImage empty = InfoBoxArt.fill(BOX, 0, false, false);
		assertEquals(0, empty.getRGB(BOX / 2, BOX - 4));

		// Over the goal it's simply full
		BufferedImage full = InfoBoxArt.fill(BOX, 1.7, false, false);
		assertTrue(isFill(full.getRGB(BOX / 2, 3)));
	}

	@Test
	public void fillsFromTheLeft()
	{
		BufferedImage half = InfoBoxArt.fill(BOX, 0.5, true, false);
		// Left half green, right half clear, top to bottom
		assertTrue(isFill(half.getRGB(4, 4)));
		assertTrue(isFill(half.getRGB(4, BOX - 4)));
		assertEquals(0, half.getRGB(BOX - 4, BOX / 2));
	}

	@Test
	public void iconWithText()
	{
		BufferedImage icon = new BufferedImage(20, 20, BufferedImage.TYPE_INT_ARGB);
		icon.setRGB(10, 10, Color.RED.getRGB());

		BufferedImage image = InfoBoxArt.iconWithText(icon, BOX, false, "12K", Color.WHITE,
			new Font(Font.SANS_SERIF, Font.PLAIN, 14), true);
		assertEquals(BOX, image.getWidth());
		// The icon sits in the middle of the box
		assertEquals(Color.RED.getRGB(), image.getRGB(10 + (BOX - 20) / 2, 10 + (BOX - 20) / 2));

		// Some text was drawn along the bottom
		boolean drawn = false;
		for (int x = 0; x < BOX && !drawn; x++)
		{
			for (int y = BOX - 14; y < BOX; y++)
			{
				if (image.getRGB(x, y) == Color.WHITE.getRGB())
				{
					drawn = true;
					break;
				}
			}
		}
		assertTrue(drawn);
	}

	/** The fill colour, give or take rounding from its transparency. */
	private static boolean isFill(int argb)
	{
		Color c = new Color(argb, true);
		Color f = InfoBoxArt.FILL;
		return Math.abs(c.getRed() - f.getRed()) <= 2 && Math.abs(c.getGreen() - f.getGreen()) <= 2
			&& Math.abs(c.getBlue() - f.getBlue()) <= 2 && Math.abs(c.getAlpha() - f.getAlpha()) <= 2;
	}
}
