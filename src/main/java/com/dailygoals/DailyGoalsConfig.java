package com.dailygoals;

import java.time.DayOfWeek;
import java.time.ZoneId;
import java.time.ZoneOffset;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Notification;
import net.runelite.client.config.Range;
import net.runelite.client.config.Units;

/**
 * The settings page: when goals reset, carry-over, and display options. The goals themselves
 * are edited in the sidebar and stored by {@link GoalStore}.
 */
@ConfigGroup(DailyGoalsConfig.GROUP)
public interface DailyGoalsConfig extends Config
{
	String GROUP = "dailygoals";

	@RequiredArgsConstructor
	enum WeekDay
	{
		MONDAY(DayOfWeek.MONDAY),
		TUESDAY(DayOfWeek.TUESDAY),
		WEDNESDAY(DayOfWeek.WEDNESDAY),
		THURSDAY(DayOfWeek.THURSDAY),
		FRIDAY(DayOfWeek.FRIDAY),
		SATURDAY(DayOfWeek.SATURDAY),
		SUNDAY(DayOfWeek.SUNDAY);

		@Getter
		private final DayOfWeek dayOfWeek;

		@Override
		public String toString()
		{
			String name = name();
			return name.charAt(0) + name.substring(1).toLowerCase();
		}
	}

	@RequiredArgsConstructor
	enum CarryOver
	{
		OFF("Off", false, false),
		EXTRA("Extra progress", true, false),
		MISSED("Missed amount", false, true),
		BOTH("Both", true, true);

		private final String label;
		@Getter
		private final boolean carryExtra;
		@Getter
		private final boolean carryMissed;

		@Override
		public String toString()
		{
			return label;
		}
	}

	@RequiredArgsConstructor
	enum TimeZoneMode
	{
		LOCAL("Local time"),
		UTC("UTC (game reset)");

		private final String label;

		ZoneId zone()
		{
			return this == UTC ? ZoneOffset.UTC : ZoneId.systemDefault();
		}

		@Override
		public String toString()
		{
			return label;
		}
	}

	@RequiredArgsConstructor
	enum DisplayLine
	{
		DONE("Done"),
		LEFT("Left"),
		GOAL("Goal"),
		PERCENT("Progress"),
		RATE("XP/h"),
		ETA("Done in"),
		PACE("Pace");

		private final String label;

		/**
		 * Label for a goal's line: per hour reads "Kills/h" and so on for count goals.
		 */
		String label(Goal goal)
		{
			return this == RATE ? goal.rateLabel() : label;
		}

		@Override
		public String toString()
		{
			return this == RATE ? "XP/h (kills/h)" : label;
		}
	}

	@RequiredArgsConstructor
	enum Show
	{
		INFOBOXES("Infoboxes", true, false),
		OVERLAYS("Overlays", false, true),
		BOTH("Both", true, true);

		private final String label;
		@Getter
		private final boolean infoboxes;
		@Getter
		private final boolean overlays;

		@Override
		public String toString()
		{
			return label;
		}
	}

	@RequiredArgsConstructor
	enum HideWhenComplete
	{
		NOTHING("Nothing", false, false),
		OVERLAYS("Overlays", false, true),
		INFOBOXES("Infoboxes", true, false),
		BOTH("Both", true, true);

		private final String label;
		@Getter
		private final boolean infoboxes;
		@Getter
		private final boolean overlays;

		@Override
		public String toString()
		{
			return label;
		}
	}

	@RequiredArgsConstructor
	enum ValueFormat
	{
		AMOUNT("XP / count"),
		PERCENT("Percent");

		private final String label;

		@Override
		public String toString()
		{
			return label;
		}
	}

	@RequiredArgsConstructor
	enum InfoboxStyle
	{
		ICON("Icon and number"),
		FILL("Green fill");

		private final String label;

		@Override
		public String toString()
		{
			return label;
		}
	}

	@RequiredArgsConstructor
	enum FillDirection
	{
		BOTTOM_TO_TOP("Bottom to top"),
		LEFT_TO_RIGHT("Left to right");

		private final String label;

		@Override
		public String toString()
		{
			return label;
		}
	}

	@RequiredArgsConstructor
	enum CompletedInfobox
	{
		TEXT("Done text"),
		NO_TEXT("No text"),
		CHECKMARK("Checkmark");

		private final String label;

		@Override
		public String toString()
		{
			return label;
		}
	}

	/** Point size of RuneLite's fonts; the text size settings leave the text alone at this size. */
	int NORMAL_TEXT_SIZE = 16;

	@ConfigSection(
		name = "Reset",
		description = "When goals start over and what carries over",
		position = 0
	)
	String resetSection = "reset";

	@ConfigSection(
		name = "Display",
		description = "What shows for each goal, and how amounts are written",
		position = 1
	)
	String displaySection = "display";

	@ConfigSection(
		name = "Infoboxes",
		description = "How goal infoboxes look",
		position = 2
	)
	String infoboxSection = "infoboxes";

	@ConfigSection(
		name = "Overlays",
		description = "What goal overlays show and how big their text is",
		position = 3
	)
	String overlaySection = "overlays";

	@ConfigSection(
		name = "Notifications",
		description = "Notifications and chat messages for goals",
		position = 4
	)
	String notificationSection = "notifications";

	@ConfigItem(
		keyName = "resetTime",
		section = resetSection,
		name = "Reset time",
		description = "Time of day goals start over, as HH:MM in 24-hour time (e.g. 04:00 or 06:30)",
		position = 0
	)
	default String resetTime()
	{
		return "04:00";
	}

	@ConfigItem(
		keyName = "weeklyResetDay",
		section = resetSection,
		name = "Weekly reset day",
		description = "Day weekly goals start over, at the reset time. (The OSRS weekly reset is Wednesday)",
		position = 1
	)
	default WeekDay weeklyResetDay()
	{
		return WeekDay.MONDAY;
	}

	@ConfigItem(
		keyName = "timeZone",
		section = resetSection,
		name = "Time zone",
		description = "Whether the reset time is your computer's local time or UTC. The OSRS daily reset is 00:00 UTC",
		position = 2
	)
	default TimeZoneMode timeZone()
	{
		return TimeZoneMode.LOCAL;
	}

	@ConfigItem(
		keyName = "carryOver",
		section = resetSection,
		name = "Carry over",
		description = "Extra progress: XP/kills above the goal count toward the next day or week."
			+ " Missed amount: what you didn't finish is added to the next goal."
			+ " Only the last day you played carries over; rest days pass it on",
		position = 3
	)
	default CarryOver carryOver()
	{
		return CarryOver.OFF;
	}

	@Range(min = 10, max = 1000)
	@Units(Units.PERCENT)
	@ConfigItem(
		keyName = "weekendMultiplier",
		section = resetSection,
		name = "Weekend multiplier",
		description = "Daily goals on Saturday and Sunday are this much of the normal amount:"
			+ " 150% makes a 100K goal 150K, 50% halves it. 100% turns it off. Level and weekly goals aren't changed",
		position = 4
	)
	default int weekendMultiplier()
	{
		return 100;
	}

	@ConfigItem(
		keyName = "show",
		name = "Show",
		description = "Show infoboxes, overlays or both, for goals that have them ticked in the sidebar",
		section = displaySection,
		position = 0
	)
	default Show show()
	{
		return Show.BOTH;
	}

	@ConfigItem(
		keyName = "valueFormat",
		name = "Values",
		description = "Show amounts as XP / count or as a percentage of the goal,"
			+ " on infoboxes and the overlay's Done, Left and Pace lines",
		section = displaySection,
		position = 1
	)
	default ValueFormat valueFormat()
	{
		return ValueFormat.AMOUNT;
	}

	@ConfigItem(
		keyName = "hideWhenComplete",
		name = "Hide when complete",
		description = "Hide a goal's overlay, infobox or both once it's reached for the day (or week)."
			+ " Its card in the sidebar stays",
		section = displaySection,
		position = 2
	)
	default HideWhenComplete hideWhenComplete()
	{
		return HideWhenComplete.NOTHING;
	}

	@ConfigItem(
		keyName = "paceColors",
		name = "Pace colours",
		description = "Turn the progress bar amber when you're behind the pace needed to finish by the reset",
		section = displaySection,
		position = 3
	)
	default boolean paceColors()
	{
		return true;
	}

	@ConfigItem(
		keyName = "infoboxStyle",
		name = "Style",
		description = "Icon and number: the goal's icon with the amount left (or percent done)."
			+ " Green fill: no icon or number, the box fills up green as you get closer to the goal."
			+ " The tooltip has the numbers either way",
		section = infoboxSection,
		position = 0
	)
	default InfoboxStyle infoboxStyle()
	{
		return InfoboxStyle.ICON;
	}

	@ConfigItem(
		keyName = "fillDirection",
		name = "Fill direction",
		description = "Which way the Green fill style fills the box",
		section = infoboxSection,
		position = 1
	)
	default FillDirection fillDirection()
	{
		return FillDirection.BOTTOM_TO_TOP;
	}

	@ConfigItem(
		keyName = "completedInfobox",
		name = "When complete",
		description = "What a goal's infobox shows once it's reached: the green Done (or +10K over) text,"
			+ " just the icon, or a checkmark over the icon. The tooltip still has the numbers",
		section = infoboxSection,
		position = 2
	)
	default CompletedInfobox completedInfobox()
	{
		return CompletedInfobox.TEXT;
	}

	@Range(min = 8, max = 32)
	@Units(Units.PIXELS)
	@ConfigItem(
		keyName = "infoboxFontSize",
		name = "Text size",
		description = "Size of the number on infoboxes. 16 is RuneLite's normal size",
		section = infoboxSection,
		position = 3
	)
	default int infoboxFontSize()
	{
		return NORMAL_TEXT_SIZE;
	}

	@ConfigItem(
		keyName = "overlayTopLine",
		name = "Top line",
		description = "What the top line of each goal's overlay shows",
		section = overlaySection,
		position = 0
	)
	default DisplayLine overlayTopLine()
	{
		return DisplayLine.DONE;
	}

	@ConfigItem(
		keyName = "overlayBottomLine",
		name = "Bottom line",
		description = "What the bottom line of each goal's overlay shows",
		section = overlaySection,
		position = 1
	)
	default DisplayLine overlayBottomLine()
	{
		return DisplayLine.LEFT;
	}

	@Range(min = 8, max = 32)
	@Units(Units.PIXELS)
	@ConfigItem(
		keyName = "overlayFontSize",
		name = "Text size",
		description = "Size of the text on overlays. 16 is the normal size, like the XP Tracker",
		section = overlaySection,
		position = 2
	)
	default int overlayFontSize()
	{
		return NORMAL_TEXT_SIZE;
	}

	@ConfigItem(
		keyName = "notifyComplete",
		name = "Notify when done",
		description = "Send a notification when a goal is reached",
		section = notificationSection,
		position = 0
	)
	default Notification notifyComplete()
	{
		return Notification.ON;
	}

	@ConfigItem(
		keyName = "notifyMilestones",
		name = "Notify at 50% / 75%",
		description = "Send a notification when a goal is half and three quarters done"
			+ " (a chat message is posted either way when chat messages are on)",
		section = notificationSection,
		position = 1
	)
	default Notification notifyMilestones()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "chatMessages",
		name = "Chat messages",
		description = "Post a chat message at 50% / 75%, when a goal is reached and when goals reset",
		section = notificationSection,
		position = 2
	)
	default boolean chatMessages()
	{
		return true;
	}
}
