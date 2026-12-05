# Package the generated masters at the sizes required by Google Play.
Add-Type -AssemblyName System.Drawing
$projectRoot = Split-Path -Parent $PSScriptRoot
$sourceDir = Join-Path $projectRoot 'docs/visual/redesign-v5'
$outputDir = Join-Path $projectRoot 'Google-Play-Upload'

function Export-Png([string]$source, [string]$target, [int]$width, [int]$height) {
    $inputBitmap = [System.Drawing.Bitmap]::new($source)
    $outputBitmap = [System.Drawing.Bitmap]::new($width, $height)
    $graphics = [System.Drawing.Graphics]::FromImage($outputBitmap)
    try {
        $graphics.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
        $graphics.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::HighQuality
        $graphics.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
        $sourceRatio = $inputBitmap.Width / $inputBitmap.Height
        $targetRatio = $width / $height
        if ($sourceRatio -gt $targetRatio) {
            $cropWidth = [int]($inputBitmap.Height * $targetRatio)
            $crop = [System.Drawing.Rectangle]::new([int](($inputBitmap.Width - $cropWidth) / 2), 0, $cropWidth, $inputBitmap.Height)
        } else {
            $cropHeight = [int]($inputBitmap.Width / $targetRatio)
            $crop = [System.Drawing.Rectangle]::new(0, [int](($inputBitmap.Height - $cropHeight) / 2), $inputBitmap.Width, $cropHeight)
        }
        $graphics.DrawImage($inputBitmap, [System.Drawing.Rectangle]::new(0, 0, $width, $height), $crop, [System.Drawing.GraphicsUnit]::Pixel)
        $outputBitmap.Save($target, [System.Drawing.Imaging.ImageFormat]::Png)
    } finally {
        $graphics.Dispose()
        $outputBitmap.Dispose()
        $inputBitmap.Dispose()
    }
}

Export-Png (Join-Path $sourceDir 'feature-master.png') (Join-Path $outputDir 'feature-graphic-1024x500-redesign.png') 1024 500
Export-Png (Join-Path $sourceDir 'icon-master.png') (Join-Path $outputDir 'store-icon-512-redesign.png') 512 512
Export-Png (Join-Path $sourceDir 'icon-new-year-master.png') (Join-Path $outputDir 'store-icon-512-new-year-redesign.png') 512 512

$resDir = Join-Path $projectRoot 'app/src/main/res'
Export-Png (Join-Path $sourceDir 'icon-master.png') (Join-Path $resDir 'drawable-nodpi/launcher_legacy_v6.png') 512 512

# Adaptive icons show only the central safe area. Place the new art inside it.
$foreground = [System.Drawing.Bitmap]::new(1024, 1024)
$icon = [System.Drawing.Bitmap]::new((Join-Path $sourceDir 'icon-master.png'))
$canvas = [System.Drawing.Graphics]::FromImage($foreground)
try {
    $canvas.Clear([System.Drawing.Color]::FromArgb(5, 22, 38))
    $canvas.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $canvas.DrawImage($icon, [System.Drawing.Rectangle]::new(150, 150, 724, 724))
    $foreground.Save((Join-Path $resDir 'drawable-nodpi/launcher_foreground_art_v6.png'), [System.Drawing.Imaging.ImageFormat]::Png)
} finally {
    $canvas.Dispose()
    $foreground.Dispose()
    $icon.Dispose()
}
