<#
.SYNOPSIS
    Fissionworks v0.5.0 — True HBM RBMK Edition Asset Generator:
    - 32x32 HD textures for Outgasser, Cryo Cooler, Auto-Control Rod, Shield Lid, Translucent Lead-Glass Lid & Polonium-210.
    - Shared 3D models for stacked shafts (rbmk_shaft) & removable lids (rbmk_lid_concrete, rbmk_lid_glass).
    - Multipart blockstates for ALL 9 RBMK columns supporting 1..5 vertical stacking + 3 lid states!
    - Recipes, loot tables, pickaxe tags, and full EN/RU translations.
#>
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing

$root = Split-Path -Parent $PSScriptRoot
$assets = Join-Path $root "src\main\resources\assets\fissionworks"
$data = Join-Path $root "src\main\resources\data\fissionworks"
$mcData = Join-Path $root "src\main\resources\data\minecraft"
$texBlock = Join-Path $assets "textures\block"
$texItem  = Join-Path $assets "textures\item"
$utf8NoBom = New-Object System.Text.UTF8Encoding $false

function Ensure-Dir($p) { New-Item -ItemType Directory -Force -Path $p | Out-Null }
function Write-Json($path, $obj) {
    Ensure-Dir (Split-Path -Parent $path)
    [System.IO.File]::WriteAllText($path, ($obj | ConvertTo-Json -Depth 16), $utf8NoBom)
}
function Clamp($v) { [math]::Min(255, [math]::Max(0, [int][math]::Round($v))) }
function Col($r, $g, $b, $a = 255) { [System.Drawing.Color]::FromArgb((Clamp $a), (Clamp $r), (Clamp $g), (Clamp $b)) }
function Shift($c, $d) { Col ($c.R + $d) ($c.G + $d) ($c.B + $d) $c.A }
function LerpCol($c1, $c2, $t) {
    $u = [math]::Max(0.0, [math]::Min(1.0, [double]$t))
    Col ($c1.R + ($c2.R - $c1.R)*$u) ($c1.G + ($c2.G - $c1.G)*$u) ($c1.B + ($c2.B - $c1.B)*$u) 255
}
function HashNoise($x, $y, $seed) {
    $n = ($x * 374761393 + $y * 668265263 + $seed * 1442695041) -band 0x7fffffff
    $n = ($n -bxor ($n -shr 13)) * 1274126177
    $n = ($n -bxor ($n -shr 16)) -band 255
    return ($n / 255.0) - 0.5
}
function Save-Png($bmp, $path) {
    Ensure-Dir (Split-Path -Parent $path)
    $bmp.Save($path, [System.Drawing.Imaging.ImageFormat]::Png)
    $bmp.Dispose()
}
function Draw-SteelPlate($bmp, $baseCol, $seed, $stripeCol = $null) {
    for ($y = 0; $y -lt 32; $y++) {
        for ($x = 0; $x -lt 32; $x++) {
            $g = [int]((HashNoise ($x/2) $y $seed) * 14 + (HashNoise $x $y ($seed + 17)) * 8)
            $c = Shift $baseCol $g
            if ($x -eq 0 -or $y -eq 0 -or $x -eq 31 -or $y -eq 31) { $c = Shift $baseCol -34 }
            elseif ($x -eq 1 -or $y -eq 1) { $c = Shift $baseCol 22 }
            elseif ($x -eq 30 -or $y -eq 30) { $c = Shift $baseCol -20 }
            if ($stripeCol -and $y -ge 25 -and $y -le 29 -and $x -ge 2 -and $x -le 29) {
                $st = (($x + $y) % 8) -lt 4
                $c = if ($st) { Shift $stripeCol $g } else { Col 24 28 34 }
            }
            $bmp.SetPixel($x, $y, $c)
        }
    }
    foreach ($p in @(@(4,4), @(26,4), @(4,22), @(26,22))) {
        $bmp.SetPixel($p[0], $p[1], (Shift $baseCol 40))
        $bmp.SetPixel($p[0]+1, $p[1]+1, (Shift $baseCol -38))
    }
}

# =========================================================================
# 1. NEW 32x32 HD BLOCK TEXTURES (OUTGASSER, COOLER, AUTO-ROD, LIDS!)
# =========================================================================

# RBMK Outgasser Top (Bolted purple neutron-irradiation port)
$bmp = New-Object System.Drawing.Bitmap 32, 32
Draw-SteelPlate $bmp (Col 62 56 82) 701 $null
for ($y = 4; $y -le 27; $y++) {
    for ($x = 4; $x -le 27; $x++) {
        $d = [math]::Sqrt(($x - 15.5)*($x - 15.5) + ($y - 15.5)*($y - 15.5))
        if ($d -le 10.5 -and $d -ge 7.2) {
            $bmp.SetPixel($x, $y, (Shift (Col 96 86 126) $(if ($x + $y -lt 31) { 16 } else { -16 })))
        } elseif ($d -lt 7.2) {
            $t = 1.0 - ($d / 7.2)
            $bmp.SetPixel($x, $y, (LerpCol (Col 118 36 196) (Col 238 164 255) $t))
        }
    }
}
Save-Png $bmp "$texBlock\rbmk_outgasser_top.png"

# RBMK Cryo Cooler Top (4-blade cryo fan + icy cyan rings)
$bmp = New-Object System.Drawing.Bitmap 32, 32
Draw-SteelPlate $bmp (Col 54 74 90) 702 $null
for ($y = 4; $y -le 27; $y++) {
    for ($x = 4; $x -le 27; $x++) {
        $dx = $x - 15.5; $dy = $y - 15.5
        $d = [math]::Sqrt($dx*$dx + $dy*$dy)
        if ($d -le 10.8 -and $d -ge 8.2) {
            $bmp.SetPixel($x, $y, (Shift (Col 88 134 158) $(if ($dx + $dy -lt 0) { 18 } else { -18 })))
        } elseif ($d -lt 8.2) {
            $a = [math]::Atan2($dy, $dx)
            $blade = ([math]::Sin($a * 4.0) -gt 0.1)
            $c = if ($d -lt 2.4) { Col 186 244 255 }
                 elseif ($blade) { LerpCol (Col 18 148 186) (Col 148 242 255) (1.0 - $d / 8.2) }
                 else { Col 22 36 48 }
            $bmp.SetPixel($x, $y, $c)
        }
    }
}
Save-Png $bmp "$texBlock\rbmk_cooler_top.png"

# RBMK Auto-Governor Control Rod Top + Emerald-Striped Hydraulic Piston
$bmp = New-Object System.Drawing.Bitmap 32, 32
Draw-SteelPlate $bmp (Col 54 72 64) 703 $null
for ($y = 4; $y -le 27; $y++) {
    for ($x = 4; $x -le 27; $x++) {
        $d = [math]::Sqrt(($x - 15.5)*($x - 15.5) + ($y - 15.5)*($y - 15.5))
        if ($d -le 9.8 -and $d -ge 5.0) {
            $st = (($x + $y) % 4) -lt 2
            $bmp.SetPixel($x, $y, $(if ($st) { Col 34 206 108 } else { Col 24 30 32 }))
        } elseif ($d -lt 5.0) {
            $bmp.SetPixel($x, $y, (Col 26 36 32))
        }
    }
}
Save-Png $bmp "$texBlock\rbmk_control_rod_auto_top.png"

$bmp = New-Object System.Drawing.Bitmap 32, 32
Draw-SteelPlate $bmp (Col 64 78 72) 704 (Col 34 212 112)
for ($y = 4; $y -le 21; $y += 4) {
    for ($x = 2; $x -le 29; $x++) {
        $bmp.SetPixel($x, $y, (Col 36 46 42))
        $bmp.SetPixel($x, $y+1, (Col 92 112 104))
    }
}
Save-Png $bmp "$texBlock\rbmk_control_piston_auto.png"

# Heavy Bolted Concrete/Lead Radiation Shield Lid (32x32)
$bmp = New-Object System.Drawing.Bitmap 32, 32
Draw-SteelPlate $bmp (Col 104 108 114) 705 $null
for ($y = 6; $y -le 25; $y++) {
    for ($x = 6; $x -le 25; $x++) {
        $n = [int]((HashNoise $x $y 706) * 18)
        $c = Shift (Col 124 128 134) $n
        if ($x -eq 6 -or $y -eq 6 -or $x -eq 25 -or $y -eq 25) { $c = Col 66 70 76 }
        elseif ($y -ge 14 -and $y -le 17 -and $x -ge 10 -and $x -le 21) { $c = Col 74 78 86 } # recessed lifting handle slot
        $bmp.SetPixel($x, $y, $c)
    }
}
Save-Png $bmp "$texBlock\rbmk_lid_concrete.png"

# Translucent Armored Lead-Glass Viewing Lid (32x32 with alpha transparency!)
$bmp = New-Object System.Drawing.Bitmap 32, 32
for ($y = 0; $y -lt 32; $y++) {
    for ($x = 0; $x -lt 32; $x++) {
        $frame = ($x -le 4 -or $x -ge 27 -or $y -le 4 -or $y -ge 27)
        if ($frame) {
            $c = if ($x -eq 0 -or $y -eq 0 -or $x -eq 31 -or $y -eq 31) { Col 36 42 52 255 }
                 elseif ($x -eq 4 -or $y -eq 4 -or $x -eq 27 -or $y -eq 27) { Col 112 124 140 255 }
                 else { Col 68 76 90 255 }
            $bmp.SetPixel($x, $y, $c)
        } else {
            # Translucent slightly cyan-amber leaded radiation glass with crisp diagonal specular glare!
            $glint = ([math]::Abs(($x - $y) + 6) -le 1) -or ([math]::Abs(($x - $y) - 8) -le 0)
            $c = if ($glint) { Col 214 246 255 155 } else { Col 118 196 226 88 }
            $bmp.SetPixel($x, $y, $c)
        }
    }
}
Save-Png $bmp "$texBlock\rbmk_lid_glass.png"

# =========================================================================
# 2. NEW 32x32 HD ITEM ICONS (RBMK LID, LEAD-GLASS LID, POLONIUM-210!)
# =========================================================================
Copy-Item "$texBlock\rbmk_lid_concrete.png" "$texItem\rbmk_lid.png" -Force
Copy-Item "$texBlock\rbmk_lid_glass.png"    "$texItem\rbmk_glass_lid.png" -Force

# Polonium-210 glowing eerie cyan-blue alpha dust
$bmp = New-Object System.Drawing.Bitmap 32, 32
for ($y = 0; $y -lt 32; $y++) { for ($x = 0; $x -lt 32; $x++) { $bmp.SetPixel($x, $y, (Col 0 0 0 0)) } }
for ($y = 8; $y -le 26; $y++) {
    for ($x = 4; $x -le 27; $x++) {
        $dx = ($x - 15.5) / 10.8; $dy = ($y - 18.5) / 7.8
        $d = $dx*$dx + $dy*$dy + (HashNoise $x $y 711) * 0.24
        if ($d -le 0.92) {
            $l = [math]::Max(0.0, 1.0 - [math]::Sqrt([math]::Max(0.0, $d))) * (1.0 - ($y - 10) / 26.0)
            $bmp.SetPixel($x, $y, (Shift (LerpCol (Col 20 132 198) (Col 148 252 255) $l) ([int]((HashNoise $x $y 712)*24))))
        }
    }
}
Save-Png $bmp "$texItem\polonium_210_dust.png"

foreach ($it in @("rbmk_lid","rbmk_glass_lid","polonium_210_dust")) {
    Write-Json "$assets\models\item\$it.json" @{ parent = "minecraft:item/generated"; textures = @{ layer0 = "fissionworks:item/$it" } }
}

# =========================================================================
# 3. SHARED HBM SHAFT + LID 3D MODELS & NEW COLUMN 3D MODELS
# =========================================================================
function Box-Elem($f, $t, $texSide, $texTop, $texBot = $null) {
    if (-not $texBot) { $texBot = $texSide }
    return @{
        from = $f; to = $t
        faces = @{
            north = @{ texture = "#$texSide" }; south = @{ texture = "#$texSide" }
            east  = @{ texture = "#$texSide" }; west  = @{ texture = "#$texSide" }
            up    = @{ texture = "#$texTop"  }; down  = @{ texture = "#$texBot"  }
        }
    }
}

# Shared seamless lower vertical shaft for stacked 2..5-high RBMK columns
Write-Json "$assets\models\block\rbmk_shaft.json" @{
    parent = "minecraft:block/cube_all"
    textures = @{ all = "fissionworks:block/rbmk_side" }
}

# Shared bolted Radiation Shield Lid overlay
Write-Json "$assets\models\block\rbmk_lid_concrete.json" @{
    parent = "minecraft:block/block"
    textures = @{ lid = "fissionworks:block/rbmk_lid_concrete"; side = "fissionworks:block/rbmk_side"; particle = "fissionworks:block/rbmk_lid_concrete" }
    elements = @(
        (Box-Elem @(0.3,15.6,0.3) @(15.7,17.4,15.7) "side" "lid" "side")
    )
}

# Shared translucent Lead-Glass Viewing Lid overlay (see glowing Cherenkov core right through it!)
Write-Json "$assets\models\block\rbmk_lid_glass.json" @{
    parent = "minecraft:block/block"
    render_type = "minecraft:translucent"
    textures = @{ glass = "fissionworks:block/rbmk_lid_glass"; side = "fissionworks:block/rbmk_side"; particle = "fissionworks:block/rbmk_lid_glass" }
    elements = @(
        (Box-Elem @(0.3,15.6,0.3) @(15.7,17.2,15.7) "side" "glass" "glass")
    )
}

# 3D models for Outgasser, Cryo Cooler, and Auto-Control Rod (levels 0..2)
Write-Json "$assets\models\block\rbmk_outgasser.json" @{
    parent = "minecraft:block/block"
    textures = @{ side = "fissionworks:block/rbmk_side"; top = "fissionworks:block/rbmk_outgasser_top"; particle = "fissionworks:block/rbmk_side" }
    elements = @(
        (Box-Elem @(0,0,0) @(16,14,16) "side" "top" "side"),
        (Box-Elem @(0.5,14,0.5) @(15.5,15.6,15.5) "side" "top" "side"),
        (Box-Elem @(4.5,15.6,4.5) @(11.5,16.6,11.5) "side" "top" "side")
    )
}
Write-Json "$assets\models\block\rbmk_cooler.json" @{
    parent = "minecraft:block/block"
    textures = @{ side = "fissionworks:block/rbmk_side"; top = "fissionworks:block/rbmk_cooler_top"; particle = "fissionworks:block/rbmk_side" }
    elements = @(
        (Box-Elem @(0,0,0) @(16,14,16) "side" "top" "side"),
        (Box-Elem @(0.5,14,0.5) @(15.5,15.6,15.5) "side" "top" "side")
    )
}
$rodHeights = @{ 0 = 22.5; 1 = 19.5; 2 = 16.6 }
foreach ($lvl in @(0,1,2)) {
    $h = $rodHeights[$lvl]
    Write-Json "$assets\models\block\rbmk_control_rod_auto_$lvl.json" @{
        parent = "minecraft:block/block"
        textures = @{ side = "fissionworks:block/rbmk_side"; top = "fissionworks:block/rbmk_control_rod_auto_top"; piston = "fissionworks:block/rbmk_control_piston_auto"; particle = "fissionworks:block/rbmk_side" }
        elements = @(
            (Box-Elem @(0,0,0) @(16,14,16) "side" "top" "side"),
            (Box-Elem @(0.5,14,0.5) @(15.5,15.5,15.5) "side" "top" "side"),
            (Box-Elem @(4,15.5,4) @(12,16.4,12) "side" "top" "side"),
            (Box-Elem @(5.8,15.5,5.8) @(10.2,$h,10.2) "piston" "side" "piston"),
            (Box-Elem @(5.2,($h - 0.8),5.2) @(10.8,($h + 0.3),10.8) "side" "side" "side")
        )
    }
}
Write-Json "$assets\models\item\rbmk_outgasser.json"        @{ parent = "fissionworks:block/rbmk_outgasser" }
Write-Json "$assets\models\item\rbmk_cooler.json"           @{ parent = "fissionworks:block/rbmk_cooler" }
Write-Json "$assets\models\item\rbmk_control_rod_auto.json" @{ parent = "fissionworks:block/rbmk_control_rod_auto_1" }

# =========================================================================
# 4. MULTIPART BLOCKSTATES FOR ALL 9 RBMK COLUMNS (STACKING + 3 LIDS!)
# =========================================================================
function Write-SimpleRbmkMultipart($name) {
    Write-Json "$assets\blockstates\$name.json" @{
        multipart = @(
            @{ when = @{ stacked = "true"  }; apply = @{ model = "fissionworks:block/rbmk_shaft" } },
            @{ when = @{ stacked = "false" }; apply = @{ model = "fissionworks:block/$name" } },
            @{ when = @{ stacked = "false"; lid = "1" }; apply = @{ model = "fissionworks:block/rbmk_lid_concrete" } },
            @{ when = @{ stacked = "false"; lid = "2" }; apply = @{ model = "fissionworks:block/rbmk_lid_glass" } }
        )
    }
}
foreach ($c in @("rbmk_moderator","rbmk_reflector","rbmk_boiler","rbmk_absorber","rbmk_outgasser","rbmk_cooler")) {
    Write-SimpleRbmkMultipart $c
}

# Fuel Rod multipart (stacked + active + lids!)
Write-Json "$assets\blockstates\rbmk_fuel_rod.json" @{
    multipart = @(
        @{ when = @{ stacked = "true" }; apply = @{ model = "fissionworks:block/rbmk_shaft" } },
        @{ when = @{ stacked = "false"; active = "false" }; apply = @{ model = "fissionworks:block/rbmk_fuel_rod" } },
        @{ when = @{ stacked = "false"; active = "true"  }; apply = @{ model = "fissionworks:block/rbmk_fuel_rod_active" } },
        @{ when = @{ stacked = "false"; lid = "1" }; apply = @{ model = "fissionworks:block/rbmk_lid_concrete" } },
        @{ when = @{ stacked = "false"; lid = "2" }; apply = @{ model = "fissionworks:block/rbmk_lid_glass" } }
    )
}

# Manual & Auto Control Rods multipart (stacked + piston levels 0..2 + lids!)
foreach ($rod in @("rbmk_control_rod","rbmk_control_rod_auto")) {
    Write-Json "$assets\blockstates\$rod.json" @{
        multipart = @(
            @{ when = @{ stacked = "true" }; apply = @{ model = "fissionworks:block/rbmk_shaft" } },
            @{ when = @{ stacked = "false"; level = "0" }; apply = @{ model = "fissionworks:block/${rod}_0" } },
            @{ when = @{ stacked = "false"; level = "1" }; apply = @{ model = "fissionworks:block/${rod}_1" } },
            @{ when = @{ stacked = "false"; level = "2" }; apply = @{ model = "fissionworks:block/${rod}_2" } },
            @{ when = @{ stacked = "false"; lid = "1" }; apply = @{ model = "fissionworks:block/rbmk_lid_concrete" } },
            @{ when = @{ stacked = "false"; lid = "2" }; apply = @{ model = "fissionworks:block/rbmk_lid_glass" } }
        )
    }
}

# =========================================================================
# 5. LOOT TABLES, PICKAXE TAGS & CRAFTING RECIPES
# =========================================================================
$newBlocks = @("rbmk_outgasser","rbmk_cooler","rbmk_control_rod_auto")
foreach ($b in $newBlocks) {
    Write-Json "$data\loot_table\blocks\$b.json" @{
        type = "minecraft:block"
        pools = @(@{ rolls = 1; entries = @(@{ type = "minecraft:item"; name = "fissionworks:$b" }); conditions = @(@{ condition = "minecraft:survives_explosion" }) })
    }
}
foreach ($tagFile in @("$mcData\tags\block\mineable\pickaxe.json", "$mcData\tags\block\needs_iron_tool.json")) {
    $j = [System.IO.File]::ReadAllText($tagFile, $utf8NoBom) | ConvertFrom-Json
    $vals = [System.Collections.Generic.List[string]]::new()
    foreach ($v in $j.values) { $vals.Add($v) }
    foreach ($b in $newBlocks) {
        $id = "fissionworks:$b"
        if (-not $vals.Contains($id)) { $vals.Add($id) }
    }
    Write-Json $tagFile @{ replace = $false; values = $vals.ToArray() }
}

function Add-Shaped($name, $pattern, $key, $outId, $count = 1) {
    Write-Json "$data\recipe\$name.json" @{
        type = "minecraft:crafting_shaped"; category = "misc"
        pattern = $pattern; key = $key; result = @{ id = $outId; count = $count }
    }
}
Add-Shaped "rbmk_lid"              @("LLL","CCC","LLL") @{ L=@{item="fissionworks:lead_plate"}; C=@{item="fissionworks:radiation_shield_concrete"} } "fissionworks:rbmk_lid" 4
Add-Shaped "rbmk_glass_lid"        @("LGL","GGG","LGL") @{ L=@{item="fissionworks:lead_plate"}; G=@{item="minecraft:glass"} } "fissionworks:rbmk_glass_lid" 4
Add-Shaped "rbmk_outgasser"        @("ZLZ","BFB","ZLZ") @{ Z=@{item="fissionworks:zircaloy_plate"}; L=@{item="fissionworks:lead_plate"}; B=@{item="fissionworks:beryllium_ingot"}; F=@{item="minecraft:hopper"} } "fissionworks:rbmk_outgasser" 1
Add-Shaped "rbmk_cooler"           @("ZIZ","IWI","ZIZ") @{ Z=@{item="fissionworks:zircaloy_plate"}; I=@{item="minecraft:packed_ice"}; W=@{item="minecraft:water_bucket"} } "fissionworks:rbmk_cooler" 1
Add-Shaped "rbmk_control_rod_auto" @("RCR","BMB","RCR") @{ R=@{item="minecraft:redstone"}; C=@{item="minecraft:comparator"}; B=@{item="fissionworks:rbmk_control_rod"}; M=@{item="fissionworks:zircaloy_plate"} } "fissionworks:rbmk_control_rod_auto" 1

# =========================================================================
# 6. MERGE v0.5.0 EN + RU TRANSLATIONS
# =========================================================================
$enPath = Join-Path $assets "lang\en_us.json"
$ruPath = Join-Path $assets "lang\ru_ru.json"
$enObj = [System.IO.File]::ReadAllText($enPath, $utf8NoBom) | ConvertFrom-Json
$ruObj = [System.IO.File]::ReadAllText($ruPath, $utf8NoBom) | ConvertFrom-Json

$en = [ordered]@{}; foreach ($p in $enObj.PSObject.Properties) { $en[$p.Name] = $p.Value }
$ru = [ordered]@{}; foreach ($p in $ruObj.PSObject.Properties) { $ru[$p.Name] = $p.Value }

$enAdd = [ordered]@{
    "block.fissionworks.rbmk_outgasser"         = "RBMK Irradiation Outgasser"
    "block.fissionworks.rbmk_cooler"            = "RBMK Active Cryo Cooler"
    "block.fissionworks.rbmk_control_rod_auto"  = "RBMK Auto-Governor Control Rod"
    "item.fissionworks.rbmk_lid"                = "RBMK Radiation Shield Lid"
    "item.fissionworks.rbmk_glass_lid"          = "RBMK Lead-Glass Viewing Lid"
    "item.fissionworks.polonium_210_dust"       = "Polonium-210 Dust"
    "tooltip.fissionworks.rbmk_stackable"       = "Stack up to 5 blocks tall for up to 3.6x output! Cover top with Shield/Glass Lid."
    "tooltip.fissionworks.rbmk_outgasser"       = "HBM Irradiation Chamber: absorbs RBMK neutron flux to breed Tritium, Pu-239, U-233 & Po-210!"
    "tooltip.fissionworks.rbmk_cooler"          = "Active water/cryo heat exchanger: rapidly strips extreme heat from adjacent columns."
    "tooltip.fissionworks.rbmk_control_rod_auto"= "Automatically regulates boron rod insertion to hold target temperature (RMB to cycle setpoint)."
    "message.fissionworks.rbmk.lid_installed"   = "Installed Heavy Radiation Shield Lid (100% upward shielding)."
    "message.fissionworks.rbmk.glass_lid_installed" = "Installed Lead-Glass Viewing Lid (90% shielding, Cherenkov window)."
    "message.fissionworks.rbmk.lid_removed"     = "Removed RBMK Column Lid — WARNING: Open active fuel channels leak RADs!"
    "message.fissionworks.rbmk.auto_rod_set"    = "Auto-Governor Target: %s°C (Current Insertion: %s%%)"
    "message.fissionworks.rbmk.az5_tip_spike"   = "CHERNOBYL WARNING: AZ-5 Graphite-Tip Reactivity Spike on %s hot Xenon-poisoned channel(s)!"
    "hologram.fissionworks.rbmk_7x7.title"      = "Hologram: 7x7 Full HBM RBMK Core"
    "hologram.fissionworks.rbmk_7x7.hint"       = "49x HBM Columns (Auto-Rods, Outgassers, Coolers, Boilers) + Console"
    "gui.fissionworks.console.hologram_7x7"     = "7x7"
}

$ruAdd = [ordered]@{
    "block.fissionworks.rbmk_outgasser"         = "Камера облучения РБМК (Дегазатор)"
    "block.fissionworks.rbmk_cooler"            = "Крио-охладитель РБМК"
    "block.fissionworks.rbmk_control_rod_auto"  = "Автоматический стержень СУЗ"
    "item.fissionworks.rbmk_lid"                = "Защитная крышка РБМК"
    "item.fissionworks.rbmk_glass_lid"          = "Свинцово-стеклянная крышка РБМК"
    "item.fissionworks.polonium_210_dust"       = "Пыль полония-210"
    "tooltip.fissionworks.rbmk_stackable"       = "Стакается до 5 блоков вверх (до 3.6x мощности)! Закрой верх защитной/стеклянной крышкой."
    "tooltip.fissionworks.rbmk_outgasser"       = "Камера облучения HBM: поглощает нейтроны РБМК, создавая Тритий, Pu-239, U-233 и Po-210!"
    "tooltip.fissionworks.rbmk_cooler"          = "Активный водяной/крио теплообменник: мощно снимает перегрев с соседних колонн."
    "tooltip.fissionworks.rbmk_control_rod_auto"= "Сам регулирует погружение стержня, удерживая целевую температуру (ПКМ — сменить порог)."
    "message.fissionworks.rbmk.lid_installed"   = "Установлена защитная крышка РБМК (100% экранирование)."
    "message.fissionworks.rbmk.glass_lid_installed" = "Установлена свинцово-стеклянная крышка (90% защиты, видно черенковское свечение)."
    "message.fissionworks.rbmk.lid_removed"     = "Крышка колонны снята — ВНИМАНИЕ: открытый активный канал фонит вверх!"
    "message.fissionworks.rbmk.auto_rod_set"    = "Авто-регулятор СУЗ: цель %s°C (текущее погружение: %s%%)"
    "message.fissionworks.rbmk.az5_tip_spike"   = "ОПАСНОСТЬ: Концевой эффект АЗ-5! Скачок реактивности на %s перегретых каналах с Xe-135!"
    "hologram.fissionworks.rbmk_7x7.title"      = "Проекция: Полный HBM РБМК 7x7"
    "hologram.fissionworks.rbmk_7x7.hint"       = "49 колонн HBM (Авто-СУЗ, Дегазаторы, Охладители, Бойлеры) + Пульт"
    "gui.fissionworks.console.hologram_7x7"     = "7x7"
}

foreach ($k in $enAdd.Keys) { $en[$k] = $enAdd[$k] }
foreach ($k in $ruAdd.Keys) { $ru[$k] = $ruAdd[$k] }

[System.IO.File]::WriteAllText($enPath, ($en | ConvertTo-Json -Depth 4), $utf8NoBom)
[System.IO.File]::WriteAllText($ruPath, ($ru | ConvertTo-Json -Depth 4), $utf8NoBom)

Write-Host "Fissionworks v0.5.0 HBM RBMK assets generated! ($($en.Count) EN / $($ru.Count) RU keys)" -ForegroundColor Green
