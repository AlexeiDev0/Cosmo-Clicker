param([string]$IconSource = 'docs/launcher-source-new-year-2026.png')

$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing
$project = Split-Path $PSScriptRoot -Parent
$source = [System.Drawing.Image]::FromFile((Join-Path $project $IconSource))
try {
    $destinations = @(
        @{ Path = 'app/src/main/res/drawable-nodpi/launcher_foreground_art_v5.png'; Size = 1024 },
        @{ Path = 'app/src/main/res/drawable-nodpi/launcher_legacy_v5.png'; Size = 512 },
        @{ Path = 'Google-Play-Upload/store-icon-512.png'; Size = 512 },
        @{ Path = 'play-store-listing/icon-512.png'; Size = 512 }
    )
    foreach ($density in @{Name='mdpi';Size=48}, @{Name='hdpi';Size=72}, @{Name='xhdpi';Size=96}, @{Name='xxhdpi';Size=144}, @{Name='xxxhdpi';Size=192}) {
        $destinations += @{ Path = "app/src/main/res/mipmap-$($density.Name)/ic_launcher.png"; Size = $density.Size }
        $destinations += @{ Path = "app/src/main/res/mipmap-$($density.Name)/ic_launcher_round.png"; Size = $density.Size }
    }
    foreach ($entry in $destinations) {
        $bitmap = [System.Drawing.Bitmap]::new($entry.Size, $entry.Size)
        try {
            $graphics = [System.Drawing.Graphics]::FromImage($bitmap)
            try {
                $graphics.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
                $graphics.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::HighQuality
                $graphics.DrawImage($source, 0, 0, $entry.Size, $entry.Size)
            } finally { $graphics.Dispose() }
            $bitmap.Save((Join-Path $project $entry.Path), [System.Drawing.Imaging.ImageFormat]::Png)
        } finally { $bitmap.Dispose() }
    }
} finally { $source.Dispose() }
