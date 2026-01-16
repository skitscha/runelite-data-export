package com.dataexport;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.*;

import net.runelite.client.callback.ClientThread;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Singleton
public class DataExportService
{
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private volatile Map<String, Object> cachedBankData;
    private volatile long cachedBankUpdatedAt;

    @Inject
    private Client client;

    @Inject
    private DataExportConfig config;

    @Inject
    private ClientThread clientThread;

    /**
     * Export all player data to a file
     * This method collects data on the client thread, then exports it in the background
     */
    public CompletableFuture<String> exportAllData()
    {
        CompletableFuture<String> future = new CompletableFuture<>();
        
        // Collect data on client thread
        clientThread.invokeLater(() -> {
            try
            {
                Map<String, Object> allData = new HashMap<>();
                
                allData.put("playerInfo", getPlayerInfo());
                allData.put("skills", getSkillsData());
                allData.put("quests", getQuestsData());
                allData.put("bank", getBankData());
                allData.put("inventory", getInventoryData());
                allData.put("achievementDiaries", getAchievementDiaryData());
                allData.put("exportTimestamp", LocalDateTime.now().toString());

                // Export in background thread
                String result = exportData(allData, "complete_export");
                future.complete(result);
            }
            catch (Exception e)
            {
                log.error("Error collecting data for export", e);
                future.complete("Error: " + e.getMessage());
            }
        });
        
        return future;
    }

    /**
     * Export skills data
     * This method collects data on the client thread, then exports it in the background
     */
    public CompletableFuture<String> exportSkillsData()
    {
        CompletableFuture<String> future = new CompletableFuture<>();
        
        clientThread.invokeLater(() -> {
            try
            {
                Map<String, Object> data = new HashMap<>();
                data.put("skills", getSkillsData());
                data.put("exportTimestamp", LocalDateTime.now().toString());
                
                String result = exportData(data, "skills_export");
                future.complete(result);
            }
            catch (Exception e)
            {
                log.error("Error collecting skills data for export", e);
                future.complete("Error: " + e.getMessage());
            }
        });
        
        return future;
    }

    /**
     * Export quest data
     * This method collects data on the client thread, then exports it in the background
     */
    public CompletableFuture<String> exportQuestsData()
    {
        CompletableFuture<String> future = new CompletableFuture<>();
        
        clientThread.invokeLater(() -> {
            try
            {
                Map<String, Object> data = new HashMap<>();
                data.put("quests", getQuestsData());
                data.put("exportTimestamp", LocalDateTime.now().toString());
                
                String result = exportData(data, "quests_export");
                future.complete(result);
            }
            catch (Exception e)
            {
                log.error("Error collecting quest data for export", e);
                future.complete("Error: " + e.getMessage());
            }
        });
        
        return future;
    }

    /**
     * Export bank data
     * This method collects data on the client thread, then exports it in the background
     */
    public CompletableFuture<String> exportBankData()
    {
        CompletableFuture<String> future = new CompletableFuture<>();
        
        clientThread.invokeLater(() -> {
            try
            {
                Map<String, Object> data = new HashMap<>();
                data.put("bank", getBankData());
                data.put("exportTimestamp", LocalDateTime.now().toString());
                
                String result = exportData(data, "bank_export");
                future.complete(result);
            }
            catch (Exception e)
            {
                log.error("Error collecting bank data for export", e);
                future.complete("Error: " + e.getMessage());
            }
        });
        
        return future;
    }

    /**
     * Export inventory data
     * This method collects data on the client thread, then exports it in the background
     */
    public CompletableFuture<String> exportInventoryData()
    {
        CompletableFuture<String> future = new CompletableFuture<>();

        clientThread.invokeLater(() -> {
            try
            {
                Map<String, Object> data = new HashMap<>();
                data.put("inventory", getInventoryData());
                data.put("exportTimestamp", LocalDateTime.now().toString());

                String result = exportData(data, "inventory_export");
                future.complete(result);
            }
            catch (Exception e)
            {
                log.error("Error collecting inventory data for export", e);
                future.complete("Error: " + e.getMessage());
            }
        });

        return future;
    }

    /**
     * Export achievement diary completion data
     * This method collects data on the client thread, then exports it in the background
     */
    public CompletableFuture<String> exportAchievementDiaryData()
    {
        CompletableFuture<String> future = new CompletableFuture<>();

        clientThread.invokeLater(() -> {
            try
            {
                Map<String, Object> data = new HashMap<>();
                data.put("achievementDiaries", getAchievementDiaryData());
                data.put("exportTimestamp", LocalDateTime.now().toString());

                String result = exportData(data, "achievement_diaries_export");
                future.complete(result);
            }
            catch (Exception e)
            {
                log.error("Error collecting achievement diary data for export", e);
                future.complete("Error: " + e.getMessage());
            }
        });

        return future;
    }

    /**
     * Get player information
     */
    public Map<String, Object> getPlayerInfo()
    {
        Map<String, Object> playerInfo = new HashMap<>();
        
        Player localPlayer = client.getLocalPlayer();
        if (localPlayer != null)
        {
            playerInfo.put("username", localPlayer.getName());
            playerInfo.put("combatLevel", client.getLocalPlayer().getCombatLevel());
        }

        playerInfo.put("accountType", getAccountType());
        playerInfo.put("worldType", getWorldTypes());
        
        return playerInfo;
    }

    /**
     * Get all skills data
     */
    public List<Map<String, Object>> getSkillsData()
    {
        List<Map<String, Object>> skillsList = new ArrayList<>();

        for (Skill skill : Skill.values())
        {
            Map<String, Object> skillData = new HashMap<>();
            skillData.put("name", skill.getName());
            skillData.put("level", client.getRealSkillLevel(skill));
            skillData.put("boostedLevel", client.getBoostedSkillLevel(skill));
            skillData.put("experience", client.getSkillExperience(skill));
            
            skillsList.add(skillData);
        }

        return skillsList;
    }

    /**
     * Get quest completion data
     */
    public List<Map<String, Object>> getQuestsData()
    {
        List<Map<String, Object>> questsList = new ArrayList<>();

        for (Quest quest : Quest.values())
        {
            Map<String, Object> questData = new HashMap<>();
            QuestState state = quest.getState(client);
            
            questData.put("id", quest.getId());
            questData.put("name", quest.getName());
            questData.put("state", state.toString());
            questData.put("isCompleted", state == QuestState.FINISHED);
            questData.put("isInProgress", state == QuestState.IN_PROGRESS);
            
            questsList.add(questData);
        }

        // Sort by name
        questsList.sort(Comparator.comparing(q -> (String) q.get("name")));

        return questsList;
    }

    /**
     * Get bank data
     */
    public Map<String, Object> getBankData()
    {
        ItemContainer bankContainer = client.getItemContainer(InventoryID.BANK);
        
        if (bankContainer == null)
        {
            if (cachedBankData != null)
            {
                return cachedBankData;
            }

            Map<String, Object> emptyBank = new HashMap<>();
            emptyBank.put("items", Collections.emptyList());
            emptyBank.put("totalItems", 0);
            emptyBank.put("estimatedValue", 0L);
            return emptyBank;
        }

        return buildBankDataFromContainer(bankContainer);
    }

    /**
     * Get inventory data
     */
    public Map<String, Object> getInventoryData()
    {
        ItemContainer inventoryContainer = client.getItemContainer(InventoryID.INVENTORY);
        if (inventoryContainer == null)
        {
            Map<String, Object> emptyInventory = new HashMap<>();
            emptyInventory.put("items", Collections.emptyList());
            emptyInventory.put("totalItems", 0);
            emptyInventory.put("estimatedValue", 0L);
            return emptyInventory;
        }

        return buildBankDataFromContainer(inventoryContainer);
    }

    /**
     * Get achievement diary completion data
     */
    public List<Map<String, Object>> getAchievementDiaryData()
    {
        List<Map<String, Object>> diaries = new ArrayList<>();

        addDiaryCompletion(diaries, "Ardougne", "Easy", 4458);
        addDiaryCompletion(diaries, "Ardougne", "Medium", 4459);
        addDiaryCompletion(diaries, "Ardougne", "Hard", 4460);
        addDiaryCompletion(diaries, "Ardougne", "Elite", 4461);

        addDiaryCompletion(diaries, "Falador", "Easy", 4462);
        addDiaryCompletion(diaries, "Falador", "Medium", 4463);
        addDiaryCompletion(diaries, "Falador", "Hard", 4464);
        addDiaryCompletion(diaries, "Falador", "Elite", 4465);

        addDiaryCompletion(diaries, "Wilderness", "Easy", 4466);
        addDiaryCompletion(diaries, "Wilderness", "Medium", 4467);
        addDiaryCompletion(diaries, "Wilderness", "Hard", 4468);
        addDiaryCompletion(diaries, "Wilderness", "Elite", 4469);

        addDiaryCompletion(diaries, "Western Provinces", "Easy", 4471);
        addDiaryCompletion(diaries, "Western Provinces", "Medium", 4472);
        addDiaryCompletion(diaries, "Western Provinces", "Hard", 4473);
        addDiaryCompletion(diaries, "Western Provinces", "Elite", 4474);

        addDiaryCompletion(diaries, "Kandarin", "Easy", 4475);
        addDiaryCompletion(diaries, "Kandarin", "Medium", 4476);
        addDiaryCompletion(diaries, "Kandarin", "Hard", 4477);
        addDiaryCompletion(diaries, "Kandarin", "Elite", 4478);

        addDiaryCompletion(diaries, "Varrock", "Easy", 4479);
        addDiaryCompletion(diaries, "Varrock", "Medium", 4480);
        addDiaryCompletion(diaries, "Varrock", "Hard", 4481);
        addDiaryCompletion(diaries, "Varrock", "Elite", 4482);

        addDiaryCompletion(diaries, "Desert", "Easy", 4483);
        addDiaryCompletion(diaries, "Desert", "Medium", 4484);
        addDiaryCompletion(diaries, "Desert", "Hard", 4485);
        addDiaryCompletion(diaries, "Desert", "Elite", 4486);

        addDiaryCompletion(diaries, "Morytania", "Easy", 4487);
        addDiaryCompletion(diaries, "Morytania", "Medium", 4488);
        addDiaryCompletion(diaries, "Morytania", "Hard", 4489);
        addDiaryCompletion(diaries, "Morytania", "Elite", 4490);

        addDiaryCompletion(diaries, "Fremennik", "Easy", 4491);
        addDiaryCompletion(diaries, "Fremennik", "Medium", 4492);
        addDiaryCompletion(diaries, "Fremennik", "Hard", 4493);
        addDiaryCompletion(diaries, "Fremennik", "Elite", 4494);

        addDiaryCompletion(diaries, "Lumbridge & Draynor", "Easy", 4495);
        addDiaryCompletion(diaries, "Lumbridge & Draynor", "Medium", 4496);
        addDiaryCompletion(diaries, "Lumbridge & Draynor", "Hard", 4497);
        addDiaryCompletion(diaries, "Lumbridge & Draynor", "Elite", 4498);

        addDiaryCompletion(diaries, "Karamja", "Easy", 3578);
        addDiaryCompletion(diaries, "Karamja", "Medium", 3599);
        addDiaryCompletion(diaries, "Karamja", "Hard", 3611);

        return diaries;
    }

    private void addDiaryCompletion(List<Map<String, Object>> diaries, String region, String tier, int varbitId)
    {
        int value = client.getVarbitValue(varbitId);
        Map<String, Object> entry = new HashMap<>();
        entry.put("region", region);
        entry.put("tier", tier);
        entry.put("completed", value == 1);
        entry.put("varbitId", varbitId);
        entry.put("value", value);
        diaries.add(entry);
    }

    public void refreshBankCache()
    {
        ItemContainer bankContainer = client.getItemContainer(InventoryID.BANK);
        if (bankContainer == null)
        {
            return;
        }

        cachedBankData = buildBankDataFromContainer(bankContainer);
        cachedBankUpdatedAt = System.currentTimeMillis();
    }

    public long getCachedBankUpdatedAt()
    {
        return cachedBankUpdatedAt;
    }

    private Map<String, Object> buildBankDataFromContainer(ItemContainer bankContainer)
    {
        Map<String, Object> bankData = new HashMap<>();
        List<Map<String, Object>> itemsList = new ArrayList<>();

        Item[] items = bankContainer.getItems();
        for (int i = 0; i < items.length; i++)
        {
            Item item = items[i];
            if (item.getId() != -1 && item.getQuantity() > 0)
            {
                Map<String, Object> itemData = new HashMap<>();
                ItemComposition itemComposition = client.getItemDefinition(item.getId());
                itemData.put("id", item.getId());
                itemData.put("name", itemComposition.getName());
                itemData.put("quantity", item.getQuantity());
                itemData.put("slot", i);
                itemData.put("noted", itemComposition.getNote() != -1);
                itemData.put("tradeable", itemComposition.isTradeable());
                itemData.put("members", itemComposition.isMembers());
                itemsList.add(itemData);
            }
        }

        bankData.put("items", itemsList);
        bankData.put("totalItems", itemsList.size());

        long totalValue = itemsList.stream()
            .mapToLong(item -> {
                int id = (int) item.get("id");
                int quantity = (int) item.get("quantity");
                return (long) client.getItemDefinition(id).getPrice() * quantity;
            })
            .sum();

        bankData.put("estimatedValue", totalValue);

        return bankData;
    }

    /**
     * Get world types
     */
    private List<String> getWorldTypes()
    {
        List<String> types = new ArrayList<>();
        
        if (client.getWorldType() != null)
        {
            for (WorldType type : client.getWorldType())
            {
                types.add(type.toString());
            }
        }
        
        return types;
    }

    /**
     * Get account type string
     */
    private String getAccountType()
    {
        @SuppressWarnings("deprecation")
        String accountType = client.getAccountType().toString();
        return accountType;
    }

    /**
     * Export data to file
     */
    private String exportData(Object data, String filePrefix)
    {
        try
        {
            // Create export directory if it doesn't exist
            String exportPath = config.exportPath();
            Path path = Paths.get(exportPath);
            if (!Files.exists(path))
            {
                Files.createDirectories(path);
            }

            // Generate filename
            String timestamp = "";
            if (config.includeTimestamp())
            {
                timestamp = "_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            }

            String filename = filePrefix + timestamp;
            String fullPath;
            String extension = getExportExtension();

            deletePreviousExports(path, filePrefix, extension);

            switch (config.exportFormat())
            {
                case JSON:
                    fullPath = exportPath + filename + extension;
                    exportJson(data, fullPath);
                    break;
                case CSV:
                    fullPath = exportPath + filename + extension;
                    exportCsv(data, fullPath);
                    break;
                case XML:
                    fullPath = exportPath + filename + extension;
                    exportXml(data, fullPath);
                    break;
                default:
                    fullPath = exportPath + filename + extension;
                    exportJson(data, fullPath);
            }

            log.info("Exported data to: {}", fullPath);
            return fullPath;
        }
        catch (Exception e)
        {
            log.error("Error exporting data", e);
            return "Error: " + e.getMessage();
        }
    }

    private String getExportExtension()
    {
        switch (config.exportFormat())
        {
            case CSV:
                return ".csv";
            case XML:
                return ".xml";
            case JSON:
            default:
                return ".json";
        }
    }

    private void deletePreviousExports(Path path, String filePrefix, String extension)
    {
        try
        {
            try (java.util.stream.Stream<Path> stream = Files.list(path))
            {
                stream
                    .filter(p -> {
                        String name = p.getFileName().toString();
                        return name.startsWith(filePrefix) && name.endsWith(extension);
                    })
                    .forEach(p -> {
                        try
                        {
                            Files.deleteIfExists(p);
                        }
                        catch (IOException e)
                        {
                            log.warn("Failed to delete previous export {}", p, e);
                        }
                    });
            }
        }
        catch (IOException e)
        {
            log.warn("Failed to cleanup previous exports for {}", filePrefix, e);
        }
    }

    /**
     * Export as JSON
     */
    private void exportJson(Object data, String filepath) throws IOException
    {
        try (FileWriter writer = new FileWriter(filepath))
        {
            gson.toJson(data, writer);
        }
    }

    /**
     * Export as CSV (simplified for skills and quests)
     */
    private void exportCsv(Object data, String filepath) throws IOException
    {
        try (FileWriter writer = new FileWriter(filepath))
        {
            if (data instanceof Map)
            {
                Map<?, ?> map = (Map<?, ?>) data;
                
                // Handle skills export
                if (map.containsKey("skills"))
                {
                    List<?> skills = (List<?>) map.get("skills");
                    writer.write("Skill Name,Level,Boosted Level,Experience\n");
                    
                    for (Object skillObj : skills)
                    {
                        Map<?, ?> skill = (Map<?, ?>) skillObj;
                        writer.write(String.format("%s,%s,%s,%s\n",
                            skill.get("name"),
                            skill.get("level"),
                            skill.get("boostedLevel"),
                            skill.get("experience")
                        ));
                    }
                }
                
                // Handle quests export
                if (map.containsKey("quests"))
                {
                    List<?> quests = (List<?>) map.get("quests");
                    writer.write("\nQuest ID,Quest Name,State,Completed,In Progress\n");
                    
                    for (Object questObj : quests)
                    {
                        Map<?, ?> quest = (Map<?, ?>) questObj;
                        writer.write(String.format("%s,%s,%s,%s,%s\n",
                            quest.get("id"),
                            quest.get("name"),
                            quest.get("state"),
                            quest.get("isCompleted"),
                            quest.get("isInProgress")
                        ));
                    }
                }
                
                // Handle bank export
                if (map.containsKey("bank"))
                {
                    Map<?, ?> bank = (Map<?, ?>) map.get("bank");
                    List<?> items = (List<?>) bank.get("items");
                    writer.write("\nItem ID,Item Name,Quantity,Slot,Noted,Tradeable,Members\n");
                    
                    for (Object itemObj : items)
                    {
                        Map<?, ?> item = (Map<?, ?>) itemObj;
                        writer.write(String.format("%s,%s,%s,%s,%s,%s,%s\n",
                            item.get("id"),
                            item.get("name"),
                            item.get("quantity"),
                            item.get("slot"),
                            item.get("noted"),
                            item.get("tradeable"),
                            item.get("members")
                        ));
                    }
                }

                // Handle inventory export
                if (map.containsKey("inventory"))
                {
                    Map<?, ?> inventory = (Map<?, ?>) map.get("inventory");
                    List<?> items = (List<?>) inventory.get("items");
                    writer.write("\nItem ID,Item Name,Quantity,Slot,Noted,Tradeable,Members\n");

                    for (Object itemObj : items)
                    {
                        Map<?, ?> item = (Map<?, ?>) itemObj;
                        writer.write(String.format("%s,%s,%s,%s,%s,%s,%s\n",
                            item.get("id"),
                            item.get("name"),
                            item.get("quantity"),
                            item.get("slot"),
                            item.get("noted"),
                            item.get("tradeable"),
                            item.get("members")
                        ));
                    }
                }

                // Handle achievement diary export
                if (map.containsKey("achievementDiaries"))
                {
                    List<?> diaries = (List<?>) map.get("achievementDiaries");
                    writer.write("\nRegion,Tier,Completed,VarbitId,Value\n");

                    for (Object diaryObj : diaries)
                    {
                        Map<?, ?> diary = (Map<?, ?>) diaryObj;
                        writer.write(String.format("%s,%s,%s,%s,%s\n",
                            diary.get("region"),
                            diary.get("tier"),
                            diary.get("completed"),
                            diary.get("varbitId"),
                            diary.get("value")
                        ));
                    }
                }
            }
        }
    }

    /**
     * Export as XML
     */
    private void exportXml(Object data, String filepath) throws IOException
    {
        try (FileWriter writer = new FileWriter(filepath))
        {
            writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            writer.write("<data>\n");
            writeXml(data, writer, 1);
            writer.write("</data>");
        }
    }

    private void writeXml(Object obj, FileWriter writer, int indent) throws IOException
    {
        String indentStr = "  ".repeat(indent);
        
        if (obj instanceof Map)
        {
            Map<?, ?> map = (Map<?, ?>) obj;
            for (Map.Entry<?, ?> entry : map.entrySet())
            {
                String key = entry.getKey().toString();
                Object value = entry.getValue();
                
                writer.write(indentStr + "<" + key + ">\n");
                writeXml(value, writer, indent + 1);
                writer.write(indentStr + "</" + key + ">\n");
            }
        }
        else if (obj instanceof List)
        {
            List<?> list = (List<?>) obj;
            for (Object item : list)
            {
                writer.write(indentStr + "<item>\n");
                writeXml(item, writer, indent + 1);
                writer.write(indentStr + "</item>\n");
            }
        }
        else
        {
            writer.write(indentStr + escapeXml(obj.toString()) + "\n");
        }
    }

    private String escapeXml(String str)
    {
        return str.replace("&", "&amp;")
                  .replace("<", "&lt;")
                  .replace(">", "&gt;")
                  .replace("\"", "&quot;")
                  .replace("'", "&apos;");
    }
}
