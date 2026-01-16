package com.dataexport;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup("dataexport")
public interface DataExportConfig extends Config
{
    @ConfigItem(
        keyName = "exportFormat",
        name = "Export Format",
        description = "The format to export data in"
    )
    default ExportFormat exportFormat()
    {
        return ExportFormat.JSON;
    }

    @ConfigItem(
        keyName = "autoUpdateSkills",
        name = "Auto-update Skills",
        description = "Automatically update skills data when they change"
    )
    default boolean autoUpdateSkills()
    {
        return true;
    }

    @ConfigItem(
        keyName = "autoUpdateBank",
        name = "Auto-update Bank",
        description = "Automatically update bank data when it changes"
    )
    default boolean autoUpdateBank()
    {
        return true;
    }

    @ConfigItem(
        keyName = "autoUpdateQuests",
        name = "Auto-update Quests",
        description = "Automatically update quest data when it changes"
    )
    default boolean autoUpdateQuests()
    {
        return true;
    }

    @ConfigItem(
        keyName = "exportPath",
        name = "Export Path",
        description = "Path where exported files will be saved"
    )
    default String exportPath()
    {
        return System.getProperty("user.home") + "/RuneLiteExports/";
    }

    @ConfigItem(
        keyName = "includeTimestamp",
        name = "Include Timestamp",
        description = "Include timestamp in exported filenames"
    )
    default boolean includeTimestamp()
    {
        return true;
    }

    enum ExportFormat
    {
        JSON,
        CSV,
        XML
    }
}
