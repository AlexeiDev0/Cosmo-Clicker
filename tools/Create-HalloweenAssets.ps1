param(
    [Parameter(Mandatory = $true)][string]$IconSource
)

$ErrorActionPreference = 'Stop'
$project = Split-Path $PSScriptRoot -Parent
$drawable = Join-Path $project 'app/src/main/res/drawable'

for ($frame = 1; $frame -le 8; $frame++) {
    $lift = [int](($frame - 1) * -3)
    $glow = if ($frame -ge 6) { '#FFDB79' } else { '#8DF6D5' }
    $rays = if ($frame -ge 5) {
        '<path android:fillColor="#FFAE4C" android:pathData="M80,46 L84,23 L88,48Z M51,56 L35,37 L59,52Z M109,56 L125,37 L101,52Z"/>'
    } else { '' }
    $xml = @"
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="160dp" android:height="160dp"
    android:viewportWidth="160" android:viewportHeight="160">
    <path android:fillColor="#251631" android:pathData="M27,62 L41,48 L119,48 L133,62 L133,128 L119,142 L41,142 L27,128Z"/>
    <path android:fillColor="#70449A" android:pathData="M33,64 L44,54 L116,54 L127,64 L127,124 L115,136 L45,136 L33,124Z"/>
    <path android:fillColor="#1E203F" android:pathData="M40,66 L48,60 L112,60 L120,66 L120,119 L112,129 L48,129 L40,119Z"/>
    <path android:fillColor="$glow" android:pathData="M49,65 L111,65 L109,78 L51,78Z"/>
    <path android:fillColor="#F68B38" android:pathData="M38,114 L122,114 L122,123 L38,123Z M43,59 L49,59 L49,111 L43,111Z M111,59 L117,59 L117,111 L111,111Z"/>
    $rays
    <path android:fillColor="#F28B31" android:pathData="M80,81 C98,81 108,89 108,101 C108,113 96,120 80,120 C64,120 52,113 52,101 C52,89 62,81 80,81Z"/>
    <path android:fillColor="#FFBE55" android:pathData="M80,82 C92,83 96,91 96,101 C96,111 91,118 80,120 C69,118 64,111 64,101 C64,91 68,83 80,82Z"/>
    <path android:fillColor="#21172B" android:pathData="M61,98 L74,100 L67,107Z M99,98 L86,100 L93,107Z M69,112 L80,108 L91,112 L86,117 L74,117Z"/>
    <group android:translateY="$lift">
        <path android:fillColor="#241630" android:pathData="M25,42 L40,20 L120,20 L135,42 L128,59 L32,59Z"/>
        <path android:fillColor="#75449F" android:pathData="M32,42 L43,26 L117,26 L128,42 L121,53 L39,53Z"/>
        <path android:fillColor="#F99D45" android:pathData="M40,43 L120,43 L116,50 L44,50Z"/>
        <path android:fillColor="#74EACD" android:pathData="M80,29 L88,38 L80,45 L72,38Z"/>
    </group>
</vector>
"@
    $path = Join-Path $drawable "case_halloween_2026_$frame.xml"
    [System.IO.File]::WriteAllText($path, $xml, [System.Text.UTF8Encoding]::new($false))
}

Add-Type -AssemblyName System.Drawing
$source = [System.Drawing.Image]::FromFile($IconSource)
try {
    $destinations = @(
        @{ Path = 'app/src/main/res/drawable-nodpi/launcher_foreground_art_halloween_2026.png'; Size = 1024 },
        @{ Path = 'app/src/main/res/drawable-nodpi/launcher_legacy_halloween_2026.png'; Size = 512 },
        @{ Path = 'app/src/main/res/mipmap-mdpi/ic_launcher.png'; Size = 48 },
        @{ Path = 'app/src/main/res/mipmap-hdpi/ic_launcher.png'; Size = 72 },
        @{ Path = 'app/src/main/res/mipmap-xhdpi/ic_launcher.png'; Size = 96 },
        @{ Path = 'app/src/main/res/mipmap-xxhdpi/ic_launcher.png'; Size = 144 },
        @{ Path = 'app/src/main/res/mipmap-xxxhdpi/ic_launcher.png'; Size = 192 },
        @{ Path = 'Google-Play-Upload/store-icon-512-halloween-2026.png'; Size = 512 },
        @{ Path = 'play-store-listing/icon-512-halloween-2026.png'; Size = 512 }
    )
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
    foreach ($density in 'mdpi', 'hdpi', 'xhdpi', 'xxhdpi', 'xxxhdpi') {
        $icon = Join-Path $project "app/src/main/res/mipmap-$density/ic_launcher.png"
        Copy-Item -LiteralPath $icon -Destination (Join-Path $project "app/src/main/res/mipmap-$density/ic_launcher_round.png") -Force
    }
} finally { $source.Dispose() }
