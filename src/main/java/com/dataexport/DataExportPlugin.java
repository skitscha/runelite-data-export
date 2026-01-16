package com.dataexport;

import com.google.inject.Provides;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.*;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.StatChanged;
import net.runelite.api.events.VarbitChanged;
import net.runelite.api.events.WidgetClosed;
import net.runelite.api.events.WidgetLoaded;
import net.runelite.api.widgets.InterfaceID;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.util.ImageUtil;

import javax.inject.Inject;
import java.awt.image.BufferedImage;

@Slf4j
@PluginDescriptor(
    name = "Data Export",
    description = "Exports player data including skills, quests, and bank information",
    tags = {"data", "export", "skills", "quests", "bank"}
)
public class DataExportPlugin extends Plugin
{
    @Inject
    private Client client;

    @Inject
    private ClientToolbar clientToolbar;

    @Inject
    private DataExportConfig config;

    @Inject
    private DataExportService dataExportService;

    @Inject
    private ConfigManager configManager;

    @Inject
    private net.runelite.client.callback.ClientThread clientThread;

    private DataExportPanel panel;
    private NavigationButton navButton;
    private boolean pendingLoginRefresh;
    private boolean bankOpen;
    private boolean wasLoggedIn;

    @Override
    protected void startUp() throws Exception
    {
        log.info("Data Export plugin started!");
        
        panel = new DataExportPanel(client, clientThread, dataExportService, config, configManager);
        
        // Try to load custom icon, fall back to built-in icon if not found
        BufferedImage icon;
        try
        {
            icon = ImageUtil.loadImageResource(getClass(), "/panel_icon.png");
        }
        catch (Exception e)
        {
            log.warn("Could not load panel_icon.png, using fallback icon");
            // Use a built-in RuneLite icon as fallback (arrow or similar)
            icon = ImageUtil.loadImageResource(getClass(), "/util/arrow_right.png");
        }

        navButton = NavigationButton.builder()
            .tooltip("Data Export")
            .icon(icon)
            .priority(10)
            .panel(panel)
            .build();

        clientToolbar.addNavigation(navButton);
        
        // Check if player is already logged in when plugin starts
        if (client.getGameState() == GameState.LOGGED_IN)
        {
            log.debug("Player already logged in, updating data");
            pendingLoginRefresh = true;
        }
    }

    @Override
    protected void shutDown() throws Exception
    {
        log.info("Data Export plugin stopped!");
        clientToolbar.removeNavigation(navButton);
    }

    @Subscribe
    public void onGameStateChanged(GameStateChanged gameStateChanged)
    {
        GameState state = gameStateChanged.getGameState();
        if (state == GameState.LOGGED_IN)
        {
            log.debug("Player logged in, updating all data");
            pendingLoginRefresh = true;
            wasLoggedIn = true;
        }
        else
        {
            pendingLoginRefresh = false;
            if (wasLoggedIn && (state == GameState.LOGIN_SCREEN || state == GameState.HOPPING || state == GameState.CONNECTION_LOST))
            {
                wasLoggedIn = false;
                dataExportService.exportAllData().thenAccept(result -> {
                    if (result.startsWith("Error"))
                    {
                        log.warn("Logout export failed: {}", result);
                    }
                    else
                    {
                        log.info("Logout export saved to {}", result);
                    }
                }).exceptionally(e -> {
                    log.warn("Logout export failed", e);
                    return null;
                });
            }
        }
    }

    @Subscribe
    public void onGameTick(GameTick event)
    {
        if (pendingLoginRefresh && client.getLocalPlayer() != null)
        {
            pendingLoginRefresh = false;
            panel.refreshAllData();
        }
    }

    @Subscribe
    public void onStatChanged(StatChanged statChanged)
    {
        // Disabled: onStatChanged fires extremely frequently (multiple times per second)
        // This causes UI flickering even with debouncing
        // Users can use the Refresh Data button to update manually
    }

    @Subscribe
    public void onItemContainerChanged(ItemContainerChanged event)
    {
        int containerId = event.getContainerId();
        if (containerId == InventoryID.BANK.getId()
            || (bankOpen && containerId == InventoryID.INVENTORY.getId()))
        {
            dataExportService.refreshBankCache();
            panel.updateBankDataImmediate();
        }
    }

    @Subscribe
    public void onVarbitChanged(VarbitChanged varbitChanged)
    {
        // Disabled: VarbitChanged fires very frequently
        // Users can use the Refresh Data button to update manually
    }

    @Subscribe
    public void onWidgetLoaded(WidgetLoaded event)
    {
        if (event.getGroupId() == InterfaceID.BANK)
        {
            bankOpen = true;
            clientThread.invokeLater(() -> {
                dataExportService.refreshBankCache();
                panel.updateBankDataImmediate();
            });
        }
    }

    @Subscribe
    public void onWidgetClosed(WidgetClosed event)
    {
        if (event.getGroupId() == InterfaceID.BANK)
        {
            bankOpen = false;
        }
    }

    @Provides
    DataExportConfig provideConfig(ConfigManager configManager)
    {
        return configManager.getConfig(DataExportConfig.class);
    }
}
