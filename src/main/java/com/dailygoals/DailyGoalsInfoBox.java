package com.dailygoals;

import java.awt.Color;
import java.awt.Font;
import java.awt.image.BufferedImage;
import javax.annotation.Nullable;
import net.runelite.client.ui.overlay.infobox.InfoBox;

/**
 * Shows the XP or count left for one goal (or the percent done), or how far past it you are ("+10K").
 * Once it's reached it can show just the icon, or a checkmark over it; see {@link DailyGoalsConfig#completedInfobox()}.
 * <p>
 * With the Green fill style or a text size set, the plugin draws the whole box itself
 * ({@link InfoBoxArt}), since RuneLite's infobox text has one font and size for every plugin.
 */
class DailyGoalsInfoBox extends InfoBox
{
	private final DailyGoalsPlugin plugin;
	private final DailyGoalsConfig config;
	private final String goalId;

	/** Everything the current image was drawn from, so it's only redrawn when something changes. */
	private String drawnFrom;

	DailyGoalsInfoBox(BufferedImage icon, DailyGoalsPlugin plugin, DailyGoalsConfig config, String goalId)
	{
		super(icon, plugin);
		this.plugin = plugin;
		this.config = config;
		this.goalId = goalId;
	}

	/**
	 * Redraw the image if the icon, settings or progress it shows changed.
	 *
	 * @param boxSize RuneLite's infobox size
	 * @param font    RuneLite's infobox font
	 * @param outline whether RuneLite outlines infobox text
	 * @return whether the image changed, so the infobox manager has to rescale it
	 */
	boolean redraw(BufferedImage icon, int boxSize, Font font, boolean outline)
	{
		GoalStatus status = plugin.status(goalId);
		boolean fill = config.infoboxStyle() == DailyGoalsConfig.InfoboxStyle.FILL;
		int textSize = customTextSize();
		boolean horizontal = config.fillDirection() == DailyGoalsConfig.FillDirection.LEFT_TO_RIGHT;
		boolean checked = status != null && status.isComplete()
			&& config.completedInfobox() == DailyGoalsConfig.CompletedInfobox.CHECKMARK;
		// Fill height in whole percent, so it isn't redrawn on every XP drop
		int fillPercent = fill && status != null ? (int) Math.min(100, Math.floor(status.percent())) : 0;
		String text = fill || textSize == 0 ? null : text(status);
		Color textColor = getTextColor();

		String from = System.identityHashCode(icon) + "|" + fill + "|" + horizontal + "|" + textSize + "|" + checked + "|" + fillPercent
			+ "|" + text + "|" + textColor + "|" + boxSize + "|" + font + "|" + outline;
		if (from.equals(drawnFrom))
		{
			return false;
		}
		drawnFrom = from;

		if (fill)
		{
			setImage(InfoBoxArt.fill(boxSize, fillPercent / 100.0, horizontal, checked));
		}
		else if (textSize != 0)
		{
			setImage(InfoBoxArt.iconWithText(icon, boxSize, checked, text, textColor, font.deriveFont((float) textSize), outline));
		}
		else
		{
			setImage(checked ? Checkmark.over(icon) : icon);
		}
		return true;
	}

	@Override
	public String getText()
	{
		// Drawn into the image instead, or left out in the Green fill style
		if (config.infoboxStyle() == DailyGoalsConfig.InfoboxStyle.FILL || customTextSize() != 0)
		{
			return null;
		}
		return text(plugin.status(goalId));
	}

	/**
	 * The infobox text size setting, or 0 at the normal size, where RuneLite draws the text itself.
	 */
	private int customTextSize()
	{
		int size = config.infoboxFontSize();
		return size <= 0 || size == DailyGoalsConfig.NORMAL_TEXT_SIZE ? 0 : size;
	}

	@Nullable
	private String text(@Nullable GoalStatus status)
	{
		if (status == null)
		{
			return null;
		}
		if (status.isComplete() && config.completedInfobox() != DailyGoalsConfig.CompletedInfobox.TEXT)
		{
			return null;
		}
		// The Values setting: XP / count left, or percent done
		boolean percent = config.valueFormat() == DailyGoalsConfig.ValueFormat.PERCENT;
		if (status.getOver() > 0)
		{
			return "+" + (percent ? Formats.shortPercent(status.getOver(), status.getTarget()) : Formats.shortNumber(status.getOver()));
		}
		if (status.isComplete())
		{
			return "Done";
		}
		return percent ? Formats.shortPercent(status.getDone(), status.getTarget()) : Formats.shortNumber(status.getLeft());
	}

	@Override
	public Color getTextColor()
	{
		GoalStatus status = plugin.status(goalId);
		return status != null && status.isComplete() ? Color.GREEN : Color.WHITE;
	}

	@Override
	public String getTooltip()
	{
		GoalStatus status = plugin.status(goalId);
		if (status == null)
		{
			return null;
		}

		Goal goal = status.getGoal();
		StringBuilder tooltip = new StringBuilder(goal.isWeekly() ? "Weekly goal: " : "Daily goal: ").append(goal.name())
			.append("</br>Done: ").append(Formats.number(status.getDone()))
			.append(" / ").append(Formats.number(status.getTarget()));
		if (status.getOver() > 0)
		{
			tooltip.append("</br>Over by: ").append(Formats.number(status.getOver()));
		}
		else
		{
			tooltip.append("</br>Left: ").append(Formats.number(status.getLeft()))
				.append("</br>Done in: ").append(Formats.duration(status.getEtaMillis()))
				.append("</br>Pace: ").append(Formats.pace(status.getPace()));
		}
		tooltip.append("</br>").append(goal.rateLabel()).append(": ").append(Formats.number(status.getRate()));
		if (status.getStreak() > 0)
		{
			tooltip.append("</br>Streak: ").append(status.getStreak());
		}

		GoalProgress progress = status.getProgress();
		if (progress.extra > 0)
		{
			tooltip.append("</br>Carried over: ").append(Formats.number(progress.extra));
		}
		if (progress.missed > 0)
		{
			tooltip.append("</br>Missed last time: ").append(Formats.number(progress.missed));
		}
		return tooltip.toString();
	}

	@Override
	public boolean render()
	{
		GoalStatus status = plugin.status(goalId);
		return status != null && status.isActive()
			&& !(config.hideWhenComplete().isInfoboxes() && status.isComplete());
	}

	@Override
	public String getName()
	{
		return super.getName() + goalId;
	}
}
