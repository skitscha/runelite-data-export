# PowerShell script to copy Data Export plugin to RuneLite client directory
# and update package declarations

$sourceBase = "c:\Users\15kit\OneDrive\Documents\GitHub\runelite-data-export"
$targetBase = "C:\projects\runelite\runelite-client\src\main\java\net\runelite\client\plugins\dataexport"
$targetResources = "C:\projects\runelite\runelite-client\src\main\resources\net\runelite\client\plugins\dataexport"

# Source files
$javaFiles = @(
    "src\main\java\com\dataexport\DataExportConfig.java",
    "src\main\java\com\dataexport\DataExportPanel.java",
    "src\main\java\com\dataexport\DataExportPlugin.java",
    "src\main\java\com\dataexport\DataExportService.java"
)

$resourceFiles = @(
    "src\main\resources\panel_icon.png"
)

Write-Host "====================================" -ForegroundColor Cyan
Write-Host "Data Export Plugin - Copy to RuneLite" -ForegroundColor Cyan
Write-Host "====================================" -ForegroundColor Cyan
Write-Host ""

# Check if source directory exists
if (-not (Test-Path $sourceBase)) {
    Write-Host "ERROR: Source directory does not exist: $sourceBase" -ForegroundColor Red
    exit 1
}

# Create target directories if they don't exist
Write-Host "Creating target directories..." -ForegroundColor Yellow
if (-not (Test-Path $targetBase)) {
    New-Item -ItemType Directory -Path $targetBase -Force | Out-Null
    Write-Host "  Created: $targetBase" -ForegroundColor Green
} else {
    Write-Host "  Already exists: $targetBase" -ForegroundColor Gray
}

if (-not (Test-Path $targetResources)) {
    New-Item -ItemType Directory -Path $targetResources -Force | Out-Null
    Write-Host "  Created: $targetResources" -ForegroundColor Green
} else {
    Write-Host "  Already exists: $targetResources" -ForegroundColor Gray
}

Write-Host ""

# Copy and update Java files
Write-Host "Copying and updating Java files..." -ForegroundColor Yellow
foreach ($file in $javaFiles) {
    $sourcePath = Join-Path $sourceBase $file
    $fileName = Split-Path $file -Leaf
    $targetPath = Join-Path $targetBase $fileName
    
    if (Test-Path $sourcePath) {
        # Read the file content
        $content = Get-Content $sourcePath -Raw
        
        # Update package declaration
        $content = $content -replace "package com\.dataexport;", "package net.runelite.client.plugins.dataexport;"
        
        # Write to target location
        Set-Content -Path $targetPath -Value $content -NoNewline
        
        Write-Host "  Copied and updated: $fileName" -ForegroundColor Green
    } else {
        Write-Host "  WARNING: Source file not found: $sourcePath" -ForegroundColor Red
    }
}

Write-Host ""

# Copy resource files
Write-Host "Copying resource files..." -ForegroundColor Yellow
foreach ($file in $resourceFiles) {
    $sourcePath = Join-Path $sourceBase $file
    $fileName = Split-Path $file -Leaf
    $targetPath = Join-Path $targetResources $fileName
    
    if (Test-Path $sourcePath) {
        Copy-Item -Path $sourcePath -Destination $targetPath -Force
        Write-Host "  Copied: $fileName" -ForegroundColor Green
    } else {
        Write-Host "  WARNING: Resource file not found: $sourcePath" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "====================================" -ForegroundColor Cyan
Write-Host "Copy completed successfully!" -ForegroundColor Green
Write-Host "====================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Files copied to:" -ForegroundColor Cyan
Write-Host "  Java: $targetBase" -ForegroundColor White
Write-Host "  Resources: $targetResources" -ForegroundColor White
Write-Host ""
Write-Host "Package updated to: net.runelite.client.plugins.dataexport" -ForegroundColor Cyan
Write-Host ""
Write-Host "Next steps:" -ForegroundColor Yellow
Write-Host "  1. Navigate to your RuneLite client directory" -ForegroundColor White
Write-Host "  2. Build the project with: gradlew build" -ForegroundColor White
Write-Host "  3. Run RuneLite to test the plugin" -ForegroundColor White
Write-Host ""
