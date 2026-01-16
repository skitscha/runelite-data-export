# RuneLite Data Export Plugin

A comprehensive RuneLite plugin that allows you to export all your player data including skills, quests, and bank information to various file formats.

## Features

- **Skills Export**: Export all skill levels, boosted levels, and experience points
- **Quests Export**: Export quest completion status, quest points, and quest types
- **Bank Export**: Export complete bank inventory with item details, quantities, and estimated values
- **Player Information**: Export player name, combat level, account type, and world information
- **Multiple Export Formats**: Support for JSON, CSV, and XML formats
- **Auto-Update**: Automatically track changes to skills, quests, and bank (configurable)
- **Customizable Export Path**: Choose where to save your exported files
- **Timestamp Support**: Optional timestamps in filenames for versioning

## Installation

1. Clone or download this repository
2. Build the plugin using Gradle:
   ```bash
   ./gradlew build
   ```
3. Copy the generated JAR file from `build/libs/` to your RuneLite plugins folder
4. Restart RuneLite
5. Enable the "Data Export" plugin in the plugin hub

## Usage

### Using the Panel

1. Click on the Data Export icon in the RuneLite sidebar
2. The panel will display your current player information including:
   - Player name
   - Combat level
   - Total level
   - Quest points
   - Bank items count
3. Click any of the export buttons to export specific data:
   - **Export All Data**: Exports everything in one file
   - **Export Skills**: Exports only skills data
   - **Export Quests**: Exports only quest data
   - **Export Bank**: Exports only bank data
4. Click "Open Export Folder" to view your exported files
5. Use "Refresh Data" to update all displayed information

### Configuration

Access the plugin configuration in RuneLite settings:

- **Export Format**: Choose between JSON, CSV, or XML
- **Auto-update Skills**: Automatically refresh skills data when they change
- **Auto-update Bank**: Automatically refresh bank data when it changes
- **Auto-update Quests**: Automatically refresh quest data when it changes
- **Export Path**: Set the directory where files will be saved (default: ~/RuneLiteExports/)
- **Include Timestamp**: Add timestamps to exported filenames

## Export Examples

### JSON Format (default)
```json
{
  "playerInfo": {
    "username": "YourName",
    "combatLevel": 126,
    "accountType": "NORMAL"
  },
  "skills": [
    {
      "name": "Attack",
      "level": 99,
      "boostedLevel": 99,
      "experience": 13034431
    }
  ],
  "quests": [
    {
      "name": "Cook's Assistant",
      "state": "FINISHED",
      "questPoints": 1,
      "isCompleted": true
    }
  ],
  "bank": {
    "items": [
      {
        "id": 4151,
        "name": "Abyssal whip",
        "quantity": 1,
        "slot": 0,
        "tradeable": true
      }
    ],
    "totalItems": 150,
    "estimatedValue": 1000000
  }
}
```

### CSV Format
Exports data in CSV format with separate sections for skills, quests, and bank items.

### XML Format
Exports data in structured XML format for easy parsing.

## Data Exported

### Player Information
- Username
- Combat level
- Account type (Normal, Ironman, etc.)
- World types

### Skills Data
- Skill name
- Current level
- Boosted level
- Total experience

### Quest Data
- Quest name
- Completion state
- Quest points
- Member/Free-to-play status

### Bank Data
- Item ID
- Item name
- Quantity
- Slot position
- Noted status
- Tradeable status
- Members status
- Estimated total bank value

## Building from Source

### Prerequisites
- Java 11 or higher
- Gradle 6.x or higher

### Build Steps
```bash
# Clone the repository
git clone https://github.com/yourusername/runelite-data-export.git
cd runelite-data-export

# (Optional) Add a custom icon - see src/main/resources/ICON_INSTRUCTIONS.md
# The plugin will use a fallback icon if none is provided

# Build the plugin
./gradlew build

# The JAR file will be in build/libs/
```

### Custom Icon (Optional)
The plugin uses a fallback icon by default. To add your own 16x16 pixel icon:
1. Create or download a 16x16 PNG image
2. Save it as `src/main/resources/panel_icon.png`
3. Rebuild the plugin

See `src/main/resources/ICON_INSTRUCTIONS.md` for detailed instructions.

## Development

### Project Structure
```
runelite-data-export/
├── src/main/java/com/dataexport/
│   ├── DataExportPlugin.java      # Main plugin class
│   ├── DataExportConfig.java      # Configuration interface
│   ├── DataExportService.java     # Data collection and export service
│   └── DataExportPanel.java       # UI panel
├── src/main/resources/
│   └── panel_icon.png             # Panel icon
├── build.gradle                    # Gradle build file
└── README.md                       # This file
```

### Key Classes

- **DataExportPlugin**: Main plugin class that initializes the plugin and handles events
- **DataExportService**: Handles data collection from the game client and export functionality
- **DataExportPanel**: UI panel with buttons and status display
- **DataExportConfig**: Configuration options for the plugin

## Troubleshooting

### Bank data not exporting
- Make sure you have opened your bank at least once during your session
- The bank data is only available when the bank interface is open or has been opened

### Export folder not found
- The plugin will automatically create the export folder if it doesn't exist
- Check the plugin configuration to verify the correct export path

### Empty or incomplete data
- Make sure you're logged into the game
- Use the "Refresh Data" button to update all information
- Some data (like bank) may require specific game states to be available

## License

This project is open source and available under the MIT License.

## Contributing

Contributions are welcome! Please feel free to submit pull requests or open issues for bugs and feature requests.

## Acknowledgments

- RuneLite team for the excellent client and plugin API
- OSRS community for feedback and suggestions

## Support

For issues, questions, or suggestions, please open an issue on the GitHub repository.
