<#
.SYNOPSIS
    Generates all Fissionworks 16x16 industrial pixel-art textures, armor layers,
    blockstates, models, loot tables, tags (#c:* + #c:steam), worldgen, recipes,
    and full EN + RU localization files.
#>
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing

$root = Split-Path -Parent $PSScriptRoot
$res = Join-Path $root "src\main\resources"
$assets = Join-Path $res "assets\fissionworks"
$data = Join-Path $res "data\fissionworks"
$cData = Join-Path $res "data\c"
$mcData = Join-Path $res "data\minecraft"
$utf8NoBom = New-Object System.Text.UTF8Encoding $false

function Ensure-Dir($p) { New-Item -ItemType Directory -Force -Path $p | Out-Null }
function Write-Json($path, $obj) {
    Ensure-Dir (Split-Path -Parent $path)
    $json = $obj | ConvertTo-Json -Depth 12
    [System.IO.File]::WriteAllText($path, $json, $utf8NoBom)
}
function Col($r, $g, $b, $a = 255) { [System.Drawing.Color]::FromArgb($a, [math]::Min(255,[math]::Max(0,$r)), [math]::Min(255,[math]::Max(0,$g)), [math]::Min(255,[math]::Max(0,$b))) }
function Shift($c, $d) { Col ($c.R + $d) ($c.G + $d) ($c.B + $d) $c.A }
function Save-Png($bmp, $path) {
    Ensure-Dir (Split-Path -Parent $path)
    $bmp.Save($path, [System.Drawing.Imaging.ImageFormat]::Png)
    $bmp.Dispose()
}

# =========================================================================
# 1. PROCEDURAL 16x16 INDUSTRIAL PIXEL-ART TEXTURE PAINTERS
# =========================================================================
$texBlock = Join-Path $assets "textures\block"
$texItem  = Join-Path $assets "textures\item"
$texArmor = Join-Path $assets "textures\models\armor"
Ensure-Dir $texBlock; Ensure-Dir $texItem; Ensure-Dir $texArmor

function Make-OreTex($name, $baseCol, $veinCol, $seed) {
    $bmp = New-Object System.Drawing.Bitmap 16, 16
    $rng = New-Object System.Random $seed
    for ($y = 0; $y -lt 16; $y++) {
        for ($x = 0; $x -lt 16; $x++) {
            $n = $rng.Next(-14, 15)
            $bmp.SetPixel($x, $y, (Shift $baseCol $n))
        }
    }
    $spots = @(@(3,3),@(4,3),@(3,4),@(10,4),@(11,4),@(11,5),@(6,9),@(7,9),@(7,10),@(12,11),@(13,11),@(4,12),@(5,12),@(5,13),@(9,7))
    foreach ($pt in $spots) {
        $d = $rng.Next(-18, 22)
        $bmp.SetPixel($pt[0], $pt[1], (Shift $veinCol $d))
    }
    Save-Png $bmp (Join-Path $texBlock "$name.png")
}

function Make-MetalBlockTex($name, $col, $hazard = $false, $glowCol = $null) {
    $bmp = New-Object System.Drawing.Bitmap 16, 16
    for ($y = 0; $y -lt 16; $y++) {
        for ($x = 0; $x -lt 16; $x++) {
            $edge = ($x -eq 0 -or $y -eq 0 -or $x -eq 15 -or $y -eq 15)
            $inner = ($x -eq 1 -or $y -eq 1 -or $x -eq 14 -or $y -eq 14)
            $c = if ($edge) { Shift $col -32 } elseif ($inner) { Shift $col 16 } else { Shift $col ((($x * 7 + $y * 13) % 13) - 6) }
            if ($hazard -and ($y -eq 13 -or $y -eq 14)) {
                $c = if ((($x + $y) % 4) -lt 2) { Col 235 179 8 } else { Col 24 24 27 }
            }
            $bmp.SetPixel($x, $y, $c)
        }
    }
    # Corner rivets
    foreach ($r in @(@(2,2),@(13,2),@(2,13),@(13,13))) {
        $bmp.SetPixel($r[0], $r[1], (Shift $col 36))
    }
    if ($glowCol) {
        for ($y = 5; $y -le 10; $y++) {
            for ($x = 5; $x -le 10; $x++) {
                $d = if ($x -eq 5 -or $x -eq 10 -or $y -eq 5 -or $y -eq 10) { -35 } else { 15 }
                $bmp.SetPixel($x, $y, (Shift $glowCol $d))
            }
        }
    }
    Save-Png $bmp (Join-Path $texBlock "$name.png")
}

function Make-RBMKTopTex($name, $rimCol, $coreCol, $ring = $true) {
    $bmp = New-Object System.Drawing.Bitmap 16, 16
    for ($y = 0; $y -lt 16; $y++) {
        for ($x = 0; $x -lt 16; $x++) {
            $dx = $x - 7.5; $dy = $y - 7.5; $dist = [math]::Sqrt($dx*$dx + $dy*$dy)
            $c = if ($x -eq 0 -or $y -eq 0 -or $x -eq 15 -or $y -eq 15) { Shift $rimCol -30 }
                 elseif ($dist -lt 3.2) { $coreCol }
                 elseif ($ring -and $dist -lt 5.2) { Shift $rimCol 24 }
                 else { Shift $rimCol ((($x + $y) % 3) * 5 - 5) }
            $bmp.SetPixel($x, $y, $c)
        }
    }
    Save-Png $bmp (Join-Path $texBlock "$name.png")
}

function Make-ItemTex($name, $shape, $col1, $col2) {
    $bmp = New-Object System.Drawing.Bitmap 16, 16
    for ($y = 0; $y -lt 16; $y++) {
        for ($x = 0; $x -lt 16; $x++) { $bmp.SetPixel($x, $y, (Col 0 0 0 0)) }
    }
    switch ($shape) {
        "ingot" {
            for ($y = 5; $y -le 11; $y++) {
                for ($x = 2; $x -le 13; $x++) {
                    if (($y -eq 5 -or $y -eq 11) -and ($x -eq 2 -or $x -eq 13)) { continue }
                    $d = if ($y -le 6) { 26 } elseif ($y -ge 10) { -28 } else { 0 }
                    $bmp.SetPixel($x, $y, (Shift $col1 $d))
                }
            }
        }
        "plate" {
            for ($y = 2; $y -le 13; $y++) {
                for ($x = 2; $x -le 13; $x++) {
                    $d = if ($x -eq 2 -or $y -eq 2) { 25 } elseif ($x -eq 13 -or $y -eq 13) { -30 } else { 0 }
                    $bmp.SetPixel($x, $y, (Shift $col1 $d))
                }
            }
            foreach ($r in @(@(4,4),@(11,4),@(4,11),@(11,11))) { $bmp.SetPixel($r[0], $r[1], $col2) }
        }
        "dust" {
            $rng = New-Object System.Random ($name.GetHashCode())
            for ($y = 5; $y -le 12; $y++) {
                for ($x = 3; $x -le 12; $x++) {
                    $dx = $x - 7.5; $dy = ($y - 9.0) * 1.3
                    if ($dx*$dx + $dy*$dy -lt 19) {
                        $bmp.SetPixel($x, $y, (Shift $col1 ($rng.Next(-22, 24))))
                    }
                }
            }
        }
        "pellet" {
            for ($y = 4; $y -le 11; $y++) {
                for ($x = 5; $x -le 10; $x++) {
                    $c = if ($y -eq 4 -or $y -eq 11) { Shift $col1 -25 } elseif ($x -eq 6) { Shift $col1 32 } else { $col1 }
                    $bmp.SetPixel($x, $y, $c)
                }
            }
            for ($x = 6; $x -le 9; $x++) { $bmp.SetPixel($x, 7, $col2); $bmp.SetPixel($x, 8, $col2) }
        }
        "rod" {
            for ($y = 1; $y -le 14; $y++) {
                for ($x = 6; $x -le 9; $x++) {
                    $c = if ($y -le 2 -or $y -ge 13) { $col2 }
                         elseif ($y % 3 -eq 0) { Shift $col2 -20 }
                         elseif ($x -eq 7) { Shift $col1 28 }
                         else { $col1 }
                    $bmp.SetPixel($x, $y, $c)
                }
            }
        }
        "raw" {
            $rng = New-Object System.Random ($name.GetHashCode())
            for ($y = 3; $y -le 12; $y++) {
                for ($x = 3; $x -le 12; $x++) {
                    $dx = $x - 7.5; $dy = $y - 7.5
                    if ($dx*$dx + $dy*$dy -lt 20 + $rng.Next(-4, 5)) {
                        $c = if ($rng.Next(0, 4) -eq 0) { $col2 } else { Shift $col1 ($rng.Next(-20, 20)) }
                        $bmp.SetPixel($x, $y, $c)
                    }
                }
            }
        }
        "tool" {
            for ($i = 2; $i -le 13; $i++) {
                $bmp.SetPixel($i, 15 - $i, $col1)
                if ($i -lt 13) { $bmp.SetPixel($i + 1, 15 - $i, (Shift $col1 -20)) }
            }
            for ($y = 2; $y -le 6; $y++) {
                for ($x = 9; $x -le 13; $x++) {
                    if (($x + $y) % 2 -eq 0) { $bmp.SetPixel($x, $y, $col2) }
                }
            }
        }
        "device" {
            for ($y = 3; $y -le 13; $y++) {
                for ($x = 4; $x -le 11; $x++) {
                    $c = if ($y -ge 5 -and $y -le 8 -and $x -ge 5 -and $x -le 10) { $col2 } else { $col1 }
                    $bmp.SetPixel($x, $y, $c)
                }
            }
            $bmp.SetPixel(10, 1, $col1); $bmp.SetPixel(10, 2, $col1)
        }
        "bucket" {
            for ($y = 5; $y -le 13; $y++) {
                for ($x = 4; $x -le 11; $x++) {
                    $c = if ($x -eq 4 -or $x -eq 11 -or $y -eq 13) { Col 148 163 184 }
                         elseif ($y -le 7) { $col1 }
                         else { Col 100 116 139 }
                    $bmp.SetPixel($x, $y, $c)
                }
            }
            for ($x = 5; $x -le 10; $x++) { $bmp.SetPixel($x, 4, (Col 203 213 225)) }
        }
        "armor" {
            for ($y = 3; $y -le 13; $y++) {
                for ($x = 3; $x -le 12; $x++) {
                    if ($y -le 5 -and ($x -eq 7 -or $x -eq 8)) { continue }
                    $c = if ($x -eq 3 -or $x -eq 12 -or $y -eq 13) { Shift $col1 -28 }
                         elseif ($y -eq 8 -or $y -eq 9) { $col2 }
                         else { $col1 }
                    $bmp.SetPixel($x, $y, $c)
                }
            }
        }
    }
    Save-Png $bmp (Join-Path $texItem "$name.png")
}

function Make-ArmorLayers($prefix, $mainCol, $trimCol) {
    foreach ($layer in @(1, 2)) {
        $bmp = New-Object System.Drawing.Bitmap 64, 32
        for ($y = 0; $y -lt 32; $y++) {
            for ($x = 0; $x -lt 64; $x++) {
                $stripe = (($x + $y) % 8 -eq 0)
                $c = if ($stripe) { $trimCol } else { Shift $mainCol ((($x * 3 + $y * 5) % 9) - 4) }
                $bmp.SetPixel($x, $y, $c)
            }
        }
        Save-Png $bmp (Join-Path $texArmor "${prefix}_layer_${layer}.png")
    }
}

# Paint Ores (stone + deepslate)
$stone = Col 128 128 128; $deep = Col 74 74 82
Make-OreTex "uraninite_ore"           $stone (Col 74 222 128)  101
Make-OreTex "deepslate_uraninite_ore" $deep  (Col 74 222 128)  102
Make-OreTex "thorium_ore"             $stone (Col 148 163 184) 103
Make-OreTex "deepslate_thorium_ore"   $deep  (Col 148 163 184) 104
Make-OreTex "fluorite_ore"            $stone (Col 56 189 248)  105
Make-OreTex "deepslate_fluorite_ore"  $deep  (Col 56 189 248)  106
Make-OreTex "zircon_ore"              $stone (Col 244 114 182) 107
Make-OreTex "deepslate_zircon_ore"    $deep  (Col 244 114 182) 108
Make-OreTex "lead_ore"                $stone (Col 99 102 126)  109
Make-OreTex "deepslate_lead_ore"      $deep  (Col 99 102 126)  110
Make-OreTex "boron_ore"               $stone (Col 163 177 138) 111
Make-OreTex "deepslate_boron_ore"     $deep  (Col 163 177 138) 112

# Paint Structural & Storage Blocks
Make-MetalBlockTex "lead_block"                (Col 82 88 108)   $false $null
Make-MetalBlockTex "zircaloy_block"            (Col 156 168 184) $false $null
Make-MetalBlockTex "nuclear_graphite_block"    (Col 42 46 54)    $false $null
Make-MetalBlockTex "depleted_uranium_block"    (Col 68 94 74)    $true  $null
Make-MetalBlockTex "radiation_shield_concrete" (Col 110 115 120) $true  $null
Make-MetalBlockTex "corium_block"              (Col 70 28 18)    $false (Col 255 118 20)

# Paint RBMK Columns (side + distinctive top cap!)
Make-MetalBlockTex "rbmk_side"           (Col 58 64 76)    $true  $null
Make-RBMKTopTex    "rbmk_fuel_rod_top"   (Col 64 72 86)    (Col 34 211 238) $true
Make-RBMKTopTex    "rbmk_moderator_top"  (Col 48 52 60)    (Col 24 26 30)   $true
Make-RBMKTopTex    "rbmk_control_rod_top"(Col 64 72 86)    (Col 245 158 11) $true
Make-RBMKTopTex    "rbmk_reflector_top"  (Col 120 130 155) (Col 199 210 254)$true
Make-RBMKTopTex    "rbmk_boiler_top"     (Col 72 82 96)    (Col 20 184 166) $true
Make-RBMKTopTex    "rbmk_absorber_top"   (Col 62 72 64)    (Col 101 163 13) $true
Make-MetalBlockTex "rbmk_console"        (Col 46 54 68)    $true  (Col 220 38 38)

# Paint Machines
Make-MetalBlockTex "chemical_converter"  (Col 64 76 92)    $true  (Col 132 204 22)
Make-MetalBlockTex "gas_centrifuge"      (Col 72 80 96)    $true  (Col 163 230 53)
Make-MetalBlockTex "fuel_assembler"      (Col 68 74 88)    $true  (Col 56 189 248)
Make-MetalBlockTex "steam_turbine"       (Col 78 86 98)    $true  (Col 245 158 11)
Make-MetalBlockTex "cooling_tower"       (Col 135 142 150) $false (Col 226 232 240)
Make-MetalBlockTex "decontaminator"      (Col 66 86 78)    $true  (Col 74 222 128)
Make-MetalBlockTex "waste_cask"          (Col 82 88 102)   $true  (Col 234 179 8)
Make-MetalBlockTex "lead_crate"          (Col 76 82 98)    $false (Col 148 163 184)

# Paint Items
Make-ItemTex "raw_uraninite"          "raw"    (Col 56 84 62)   (Col 74 222 128)
Make-ItemTex "raw_thorium"            "raw"    (Col 96 108 122) (Col 148 163 184)
Make-ItemTex "raw_lead"               "raw"    (Col 72 78 96)   (Col 118 126 150)
Make-ItemTex "raw_zircon"             "raw"    (Col 160 88 122) (Col 244 114 182)
Make-ItemTex "raw_boron"              "raw"    (Col 98 114 86)  (Col 163 177 138)
Make-ItemTex "fluorite_gem"           "pellet" (Col 56 189 248) (Col 186 230 253)

Make-ItemTex "lead_ingot"             "ingot"  (Col 94 102 126) (Col 148 163 184)
Make-ItemTex "lead_plate"             "plate"  (Col 94 102 126) (Col 51 65 85)
Make-ItemTex "zircaloy_ingot"         "ingot"  (Col 166 178 194)(Col 226 232 240)
Make-ItemTex "zircaloy_plate"         "plate"  (Col 166 178 194)(Col 71 85 105)
Make-ItemTex "nuclear_graphite_ingot" "ingot"  (Col 48 52 60)   (Col 100 116 139)
Make-ItemTex "boron_ingot"            "ingot"  (Col 128 144 112)(Col 180 198 160)
Make-ItemTex "beryllium_ingot"        "ingot"  (Col 112 168 152)(Col 186 238 220)
Make-ItemTex "empty_fuel_rod"         "rod"    (Col 166 178 194)(Col 71 85 105)

Make-ItemTex "yellowcake_dust"        "dust"   (Col 234 179 8)  (Col 254 240 138)
Make-ItemTex "uranium_238_dust"       "dust"   (Col 76 124 84)  (Col 134 239 172)
Make-ItemTex "uranium_235_dust"       "dust"   (Col 74 222 128) (Col 187 247 208)
Make-ItemTex "thorium_232_dust"       "dust"   (Col 148 163 184)(Col 203 213 225)
Make-ItemTex "uranium_233_dust"       "dust"   (Col 45 212 191) (Col 153 246 228)
Make-ItemTex "plutonium_239_dust"     "dust"   (Col 244 63 94)  (Col 253 164 175)
Make-ItemTex "neptunium_237_dust"     "dust"   (Col 96 165 250) (Col 191 219 254)
Make-ItemTex "americium_241_dust"     "dust"   (Col 192 132 252)(Col 233 213 255)
Make-ItemTex "nuclear_waste"          "dust"   (Col 132 204 22) (Col 250 204 21)

Make-ItemTex "leu_235_pellet"         "pellet" (Col 74 222 128) (Col 22 101 52)
Make-ItemTex "meu_235_pellet"         "pellet" (Col 34 211 238) (Col 14 116 144)
Make-ItemTex "heu_235_pellet"         "pellet" (Col 250 204 21) (Col 161 98 7)
Make-ItemTex "mox_pellet"             "pellet" (Col 249 115 22) (Col 154 52 18)
Make-ItemTex "th_232_pellet"          "pellet" (Col 148 163 184)(Col 71 85 105)
Make-ItemTex "pu_239_pellet"          "pellet" (Col 239 68 68)  (Col 127 29 29)

Make-ItemTex "fuel_rod_leu_235"       "rod"    (Col 74 222 128) (Col 148 163 184)
Make-ItemTex "fuel_rod_meu_235"       "rod"    (Col 34 211 238) (Col 148 163 184)
Make-ItemTex "fuel_rod_heu_235"       "rod"    (Col 250 204 21) (Col 148 163 184)
Make-ItemTex "fuel_rod_mox"           "rod"    (Col 249 115 22) (Col 148 163 184)
Make-ItemTex "fuel_rod_th_232"        "rod"    (Col 148 163 184)(Col 71 85 105)
Make-ItemTex "fuel_rod_pu_239"        "rod"    (Col 239 68 68)  (Col 148 163 184)

Make-ItemTex "spent_fuel_rod_leu"     "rod"    (Col 68 82 72)   (Col 163 230 53)
Make-ItemTex "spent_fuel_rod_meu"     "rod"    (Col 64 80 86)   (Col 163 230 53)
Make-ItemTex "spent_fuel_rod_heu"     "rod"    (Col 86 78 58)   (Col 250 204 21)
Make-ItemTex "spent_fuel_rod_mox"     "rod"    (Col 88 64 56)   (Col 249 115 22)
Make-ItemTex "spent_fuel_rod_th"      "rod"    (Col 72 78 86)   (Col 45 212 191)
Make-ItemTex "spent_fuel_rod_pu"      "rod"    (Col 84 54 60)   (Col 239 68 68)

Make-ItemTex "reactor_wrench"         "tool"   (Col 148 163 184)(Col 245 158 11)
Make-ItemTex "geiger_counter"         "device" (Col 234 179 8)  (Col 34 197 94)
Make-ItemTex "radiation_dosimeter"    "device" (Col 51 65 85)   (Col 56 189 248)
Make-ItemTex "radaway"                "device" (Col 239 68 68)  (Col 254 226 226)
Make-ItemTex "iodine_pills"           "pellet" (Col 226 232 240)(Col 147 51 234)

foreach ($p in @("helmet","chestplate","leggings","boots")) {
    Make-ItemTex "hazmat_$p"      "armor" (Col 234 179 8)  (Col 30 41 59)
    Make-ItemTex "lead_hazmat_$p" "armor" (Col 71 85 105)  (Col 245 158 11)
}
Make-ArmorLayers "hazmat"      (Col 234 179 8) (Col 30 41 59)
Make-ArmorLayers "lead_hazmat" (Col 71 85 105) (Col 245 158 11)

Make-ItemTex "hydrofluoric_acid_bucket" "bucket" (Col 152 251 152) (Col 148 163 184)
Make-ItemTex "uf6_gas_bucket"           "bucket" (Col 217 249 157) (Col 148 163 184)
Make-ItemTex "hp_steam_bucket"          "bucket" (Col 241 245 249) (Col 148 163 184)
Make-ItemTex "superheated_steam_bucket" "bucket" (Col 186 230 253) (Col 148 163 184)
Make-ItemTex "exhaust_steam_bucket"     "bucket" (Col 148 163 184) (Col 100 116 139)
Make-ItemTex "molten_corium_bucket"     "bucket" (Col 255 107 0)   (Col 127 29 29)

# =========================================================================
# 2. BLOCKSTATES, MODELS & LOOT TABLES
# =========================================================================
$simpleBlocks = @(
    "uraninite_ore","deepslate_uraninite_ore","thorium_ore","deepslate_thorium_ore",
    "fluorite_ore","deepslate_fluorite_ore","zircon_ore","deepslate_zircon_ore",
    "lead_ore","deepslate_lead_ore","boron_ore","deepslate_boron_ore",
    "lead_block","zircaloy_block","nuclear_graphite_block","depleted_uranium_block",
    "radiation_shield_concrete","corium_block","rbmk_console","waste_cask","lead_crate"
)
$rbmkColumns = @("rbmk_fuel_rod","rbmk_moderator","rbmk_control_rod","rbmk_reflector","rbmk_boiler","rbmk_absorber")
$facingMachines = @("chemical_converter","gas_centrifuge","fuel_assembler","steam_turbine","cooling_tower","decontaminator")

foreach ($b in $simpleBlocks) {
    Write-Json "$assets\blockstates\$b.json" @{ variants = @{ "" = @{ model = "fissionworks:block/$b" } } }
    Write-Json "$assets\models\block\$b.json" @{ parent = "minecraft:block/cube_all"; textures = @{ all = "fissionworks:block/$b" } }
    Write-Json "$assets\models\item\$b.json" @{ parent = "fissionworks:block/$b" }
}
foreach ($b in $rbmkColumns) {
    Write-Json "$assets\blockstates\$b.json" @{ variants = @{ "" = @{ model = "fissionworks:block/$b" } } }
    Write-Json "$assets\models\block\$b.json" @{
        parent = "minecraft:block/cube_column"
        textures = @{ end = "fissionworks:block/${b}_top"; side = "fissionworks:block/rbmk_side" }
    }
    Write-Json "$assets\models\item\$b.json" @{ parent = "fissionworks:block/$b" }
}
foreach ($b in $facingMachines) {
    Write-Json "$assets\blockstates\$b.json" @{
        variants = @{
            "facing=north" = @{ model = "fissionworks:block/$b" }
            "facing=east"  = @{ model = "fissionworks:block/$b"; y = 90 }
            "facing=south" = @{ model = "fissionworks:block/$b"; y = 180 }
            "facing=west"  = @{ model = "fissionworks:block/$b"; y = 270 }
        }
    }
    Write-Json "$assets\models\block\$b.json" @{ parent = "minecraft:block/cube_all"; textures = @{ all = "fissionworks:block/$b" } }
    Write-Json "$assets\models\item\$b.json" @{ parent = "fissionworks:block/$b" }
}

$allItems = @(
    "raw_uraninite","raw_thorium","raw_lead","raw_zircon","raw_boron","fluorite_gem",
    "lead_ingot","lead_plate","zircaloy_ingot","zircaloy_plate","nuclear_graphite_ingot","boron_ingot","beryllium_ingot","empty_fuel_rod",
    "yellowcake_dust","uranium_238_dust","uranium_235_dust","thorium_232_dust","uranium_233_dust","plutonium_239_dust","neptunium_237_dust","americium_241_dust","nuclear_waste",
    "leu_235_pellet","meu_235_pellet","heu_235_pellet","mox_pellet","th_232_pellet","pu_239_pellet",
    "fuel_rod_leu_235","fuel_rod_meu_235","fuel_rod_heu_235","fuel_rod_mox","fuel_rod_th_232","fuel_rod_pu_239",
    "spent_fuel_rod_leu","spent_fuel_rod_meu","spent_fuel_rod_heu","spent_fuel_rod_mox","spent_fuel_rod_th","spent_fuel_rod_pu",
    "reactor_wrench","geiger_counter","radiation_dosimeter","radaway","iodine_pills",
    "hazmat_helmet","hazmat_chestplate","hazmat_leggings","hazmat_boots",
    "lead_hazmat_helmet","lead_hazmat_chestplate","lead_hazmat_leggings","lead_hazmat_boots",
    "hydrofluoric_acid_bucket","uf6_gas_bucket","hp_steam_bucket","superheated_steam_bucket","exhaust_steam_bucket","molten_corium_bucket"
)
foreach ($it in $allItems) {
    Write-Json "$assets\models\item\$it.json" @{ parent = "minecraft:item/generated"; textures = @{ layer0 = "fissionworks:item/$it" } }
}

# Loot tables
$oreDrops = @{
    uraninite_ore = "fissionworks:raw_uraninite"; deepslate_uraninite_ore = "fissionworks:raw_uraninite"
    thorium_ore = "fissionworks:raw_thorium"; deepslate_thorium_ore = "fissionworks:raw_thorium"
    fluorite_ore = "fissionworks:fluorite_gem"; deepslate_fluorite_ore = "fissionworks:fluorite_gem"
    zircon_ore = "fissionworks:raw_zircon"; deepslate_zircon_ore = "fissionworks:raw_zircon"
    lead_ore = "fissionworks:raw_lead"; deepslate_lead_ore = "fissionworks:raw_lead"
    boron_ore = "fissionworks:raw_boron"; deepslate_boron_ore = "fissionworks:raw_boron"
}
foreach ($b in ($simpleBlocks + $rbmkColumns + $facingMachines)) {
    $drop = if ($oreDrops.ContainsKey($b)) { $oreDrops[$b] } else { "fissionworks:$b" }
    Write-Json "$data\loot_table\blocks\$b.json" @{
        type = "minecraft:block"
        pools = @(@{
            rolls = 1
            entries = @(@{ type = "minecraft:item"; name = $drop })
            conditions = @(@{ condition = "minecraft:survives_explosion" })
        })
    }
}

# =========================================================================
# 3. TAGS (#minecraft:mineable/pickaxe, #c:* HYBRID GTCEu COMPAT, #c:steam)
# =========================================================================
$allBlocks = $simpleBlocks + $rbmkColumns + $facingMachines
Write-Json "$mcData\tags\block\mineable\pickaxe.json" @{ replace = $false; values = @($allBlocks | ForEach-Object { "fissionworks:$_" }) }
Write-Json "$mcData\tags\block\needs_iron_tool.json"  @{ replace = $false; values = @($allBlocks | ForEach-Object { "fissionworks:$_" }) }

# Hybrid #c:* Fluid Tags (GregTech CEu Modern Steam compatibility!)
Write-Json "$cData\tags\fluid\steam.json" @{ replace = $false; values = @("fissionworks:hp_steam", "fissionworks:superheated_steam") }
Write-Json "$cData\tags\fluid\hydrofluoric_acid.json" @{ replace = $false; values = @("fissionworks:hydrofluoric_acid") }
Write-Json "$cData\tags\fluid\uranium_hexafluoride.json" @{ replace = $false; values = @("fissionworks:uf6_gas") }

# Hybrid #c:* Item Tags
$itemTags = @{
    "ingots/lead"      = @("fissionworks:lead_ingot")
    "plates/lead"      = @("fissionworks:lead_plate")
    "ingots/zircaloy"  = @("fissionworks:zircaloy_ingot")
    "plates/zircaloy"  = @("fissionworks:zircaloy_plate")
    "ingots/graphite"  = @("fissionworks:nuclear_graphite_ingot")
    "ingots/boron"     = @("fissionworks:boron_ingot")
    "ingots/beryllium" = @("fissionworks:beryllium_ingot")
    "gems/fluorite"    = @("fissionworks:fluorite_gem")
    "raw_materials/uranium"  = @("fissionworks:raw_uraninite")
    "raw_materials/thorium"  = @("fissionworks:raw_thorium")
    "raw_materials/lead"     = @("fissionworks:raw_lead")
    "raw_materials/boron"    = @("fissionworks:raw_boron")
    "dusts/uranium_235"      = @("fissionworks:uranium_235_dust")
    "dusts/uranium_238"      = @("fissionworks:uranium_238_dust")
    "dusts/thorium"          = @("fissionworks:thorium_232_dust")
    "dusts/plutonium"        = @("fissionworks:plutonium_239_dust")
    "dusts/neptunium"        = @("fissionworks:neptunium_237_dust")
    "dusts/americium"        = @("fissionworks:americium_241_dust")
    "ores/uranium"     = @("fissionworks:uraninite_ore","fissionworks:deepslate_uraninite_ore")
    "ores/thorium"     = @("fissionworks:thorium_ore","fissionworks:deepslate_thorium_ore")
    "ores/fluorite"    = @("fissionworks:fluorite_ore","fissionworks:deepslate_fluorite_ore")
    "ores/lead"        = @("fissionworks:lead_ore","fissionworks:deepslate_lead_ore")
    "ores/boron"       = @("fissionworks:boron_ore","fissionworks:deepslate_boron_ore")
}
foreach ($kv in $itemTags.GetEnumerator()) {
    Write-Json "$cData\tags\item\$($kv.Key).json" @{ replace = $false; values = $kv.Value }
}

# =========================================================================
# 4. OVERWORLD ORE WORLDGEN (NeoForge 1.21.1 biome_modifier)
# =========================================================================
$oreGen = @(
    @{ id="uraninite"; stone="fissionworks:uraninite_ore"; deep="fissionworks:deepslate_uraninite_ore"; size=6; count=5; minY=-56; maxY=16 },
    @{ id="thorium";   stone="fissionworks:thorium_ore";   deep="fissionworks:deepslate_thorium_ore";   size=6; count=5; minY=-56; maxY=24 },
    @{ id="fluorite";  stone="fissionworks:fluorite_ore";  deep="fissionworks:deepslate_fluorite_ore";  size=8; count=7; minY=-48; maxY=40 },
    @{ id="zircon";    stone="fissionworks:zircon_ore";    deep="fissionworks:deepslate_zircon_ore";    size=7; count=6; minY=-48; maxY=32 },
    @{ id="lead";      stone="fissionworks:lead_ore";      deep="fissionworks:deepslate_lead_ore";      size=8; count=8; minY=-32; maxY=48 },
    @{ id="boron";     stone="fissionworks:boron_ore";     deep="fissionworks:deepslate_boron_ore";     size=7; count=6; minY=-40; maxY=36 }
)
$placedList = @()
foreach ($o in $oreGen) {
    $fid = "ore_$($o.id)"
    $placedList += "fissionworks:$fid"
    Write-Json "$data\worldgen\configured_feature\$fid.json" @{
        type = "minecraft:ore"
        config = @{
            size = $o.size
            discard_chance_on_air_exposure = 0.0
            targets = @(
                @{ target = @{ predicate_type = "minecraft:tag_match"; tag = "minecraft:stone_ore_replaceables" }; state = @{ Name = $o.stone } },
                @{ target = @{ predicate_type = "minecraft:tag_match"; tag = "minecraft:deepslate_ore_replaceables" }; state = @{ Name = $o.deep } }
            )
        }
    }
    Write-Json "$data\worldgen\placed_feature\$fid.json" @{
        feature = "fissionworks:$fid"
        placement = @(
            @{ type = "minecraft:count"; count = $o.count },
            @{ type = "minecraft:in_square" },
            @{ type = "minecraft:height_range"; height = @{ type = "minecraft:trapezoid"; min_inclusive = @{ absolute = $o.minY }; max_inclusive = @{ absolute = $o.maxY } } },
            @{ type = "minecraft:biome" }
        )
    }
}
Write-Json "$data\neoforge\biome_modifier\add_overworld_ores.json" @{
    type = "neoforge:add_features"
    biomes = "#minecraft:is_overworld"
    features = $placedList
    step = "underground_ores"
}

# =========================================================================
# 5. CRAFTING & SMELTING RECIPES (FULL PLAYABLE PROGRESSION!)
# =========================================================================
function Add-Smelt($name, $inItem, $outItem) {
    Write-Json "$data\recipe\smelt_$name.json" @{
        type = "minecraft:smelting"; category = "misc"; cookingtime = 200; experience = 0.7
        ingredient = @{ item = $inItem }; result = @{ id = $outItem; count = 1 }
    }
    Write-Json "$data\recipe\blast_$name.json" @{
        type = "minecraft:blasting"; category = "misc"; cookingtime = 100; experience = 0.7
        ingredient = @{ item = $inItem }; result = @{ id = $outItem; count = 1 }
    }
}
function Add-Shaped($name, $pattern, $key, $outId, $count = 1) {
    Write-Json "$data\recipe\$name.json" @{
        type = "minecraft:crafting_shaped"; category = "misc"
        pattern = $pattern; key = $key; result = @{ id = $outId; count = $count }
    }
}
function Add-Shapeless($name, $ings, $outId, $count = 1) {
    Write-Json "$data\recipe\$name.json" @{
        type = "minecraft:crafting_shapeless"; category = "misc"
        ingredients = $ings; result = @{ id = $outId; count = $count }
    }
}

Add-Smelt "lead_ingot"        "fissionworks:raw_lead"   "fissionworks:lead_ingot"
Add-Smelt "zircaloy_ingot"    "fissionworks:raw_zircon" "fissionworks:zircaloy_ingot"
Add-Smelt "boron_ingot"       "fissionworks:raw_boron"  "fissionworks:boron_ingot"
Add-Smelt "nuclear_graphite"  "minecraft:coal_block"    "fissionworks:nuclear_graphite_ingot"

Add-Shaped "lead_plate"       @("LL","LL") @{ L=@{tag="c:ingots/lead"} } "fissionworks:lead_plate" 2
Add-Shaped "zircaloy_plate"   @("ZZ","ZZ") @{ Z=@{item="fissionworks:zircaloy_ingot"} } "fissionworks:zircaloy_plate" 2
Add-Shaped "beryllium_ingot"  @("EFE","FBF","EFE") @{ E=@{item="minecraft:emerald"}; F=@{item="fissionworks:fluorite_gem"}; B=@{item="fissionworks:boron_ingot"} } "fissionworks:beryllium_ingot" 2
Add-Shaped "empty_fuel_rod"   @(" Z "," Z "," Z ") @{ Z=@{item="fissionworks:zircaloy_plate"} } "fissionworks:empty_fuel_rod" 2
Add-Shaped "radiation_shield_concrete" @("SLS","LCL","SLS") @{ S=@{item="minecraft:stone"}; L=@{tag="c:ingots/lead"}; C=@{item="minecraft:gravel"} } "fissionworks:radiation_shield_concrete" 4

# Storage blocks
Add-Shaped "lead_block"             @("XXX","XXX","XXX") @{ X=@{item="fissionworks:lead_ingot"} }             "fissionworks:lead_block" 1
Add-Shaped "zircaloy_block"         @("XXX","XXX","XXX") @{ X=@{item="fissionworks:zircaloy_ingot"} }         "fissionworks:zircaloy_block" 1
Add-Shaped "nuclear_graphite_block" @("XXX","XXX","XXX") @{ X=@{item="fissionworks:nuclear_graphite_ingot"} } "fissionworks:nuclear_graphite_block" 1
Add-Shaped "depleted_uranium_block" @("XXX","XXX","XXX") @{ X=@{item="fissionworks:uranium_238_dust"} }       "fissionworks:depleted_uranium_block" 1

# Pellets from dusts
Add-Shapeless "mox_pellet"    @(@{item="fissionworks:plutonium_239_dust"}, @{item="fissionworks:uranium_238_dust"}, @{item="fissionworks:uranium_238_dust"}) "fissionworks:mox_pellet" 2
Add-Shapeless "th_232_pellet" @(@{item="fissionworks:thorium_232_dust"}, @{item="fissionworks:thorium_232_dust"}) "fissionworks:th_232_pellet" 2
Add-Shapeless "pu_239_pellet" @(@{item="fissionworks:plutonium_239_dust"}, @{item="fissionworks:plutonium_239_dust"}) "fissionworks:pu_239_pellet" 2
Add-Shapeless "u233_to_meu"   @(@{item="fissionworks:uranium_233_dust"}, @{item="fissionworks:uranium_233_dust"}) "fissionworks:meu_235_pellet" 2

# RBMK Columns & Console
Add-Shaped "rbmk_fuel_rod"    @("LZL","ZRZ","LZL") @{ L=@{item="fissionworks:lead_plate"}; Z=@{item="fissionworks:zircaloy_plate"}; R=@{item="fissionworks:empty_fuel_rod"} } "fissionworks:rbmk_fuel_rod" 1
Add-Shaped "rbmk_moderator"   @("LGL","GGG","LGL") @{ L=@{item="fissionworks:lead_plate"}; G=@{item="fissionworks:nuclear_graphite_ingot"} } "fissionworks:rbmk_moderator" 1
Add-Shaped "rbmk_control_rod" @("LBL","BPB","LRL") @{ L=@{item="fissionworks:lead_plate"}; B=@{item="fissionworks:boron_ingot"}; P=@{item="minecraft:piston"}; R=@{item="minecraft:redstone"} } "fissionworks:rbmk_control_rod" 1
Add-Shaped "rbmk_reflector"   @("LKL","KBK","LKL") @{ L=@{item="fissionworks:lead_plate"}; K=@{item="fissionworks:beryllium_ingot"}; B=@{item="fissionworks:zircaloy_block"} } "fissionworks:rbmk_reflector" 1
Add-Shaped "rbmk_boiler"      @("LCL","CWC","LCL") @{ L=@{item="fissionworks:lead_plate"}; C=@{item="minecraft:copper_ingot"}; W=@{item="minecraft:bucket"} } "fissionworks:rbmk_boiler" 1
Add-Shaped "rbmk_absorber"    @("LBL","BBB","LBL") @{ L=@{item="fissionworks:lead_plate"}; B=@{item="fissionworks:boron_ingot"} } "fissionworks:rbmk_absorber" 1
Add-Shaped "rbmk_console"     @("GGG","RCR","LRL") @{ G=@{item="minecraft:glass_pane"}; R=@{item="minecraft:redstone"}; C=@{item="minecraft:comparator"}; L=@{item="fissionworks:lead_plate"} } "fissionworks:rbmk_console" 1

# Fuel Cycle & Steam Machines
Add-Shaped "chemical_converter" @("ZCZ","IBI","ZLZ") @{ Z=@{item="fissionworks:zircaloy_plate"}; C=@{item="minecraft:cauldron"}; I=@{item="minecraft:iron_block"}; B=@{item="minecraft:bucket"}; L=@{item="fissionworks:lead_plate"} } "fissionworks:chemical_converter" 1
Add-Shaped "gas_centrifuge"     @("ZIZ","ERE","ZLZ") @{ Z=@{item="fissionworks:zircaloy_plate"}; I=@{item="minecraft:iron_bars"}; E=@{item="fissionworks:empty_fuel_rod"}; R=@{item="minecraft:redstone_block"}; L=@{item="fissionworks:lead_plate"} } "fissionworks:gas_centrifuge" 1
Add-Shaped "fuel_assembler"     @("ZCZ","PTP","ZLZ") @{ Z=@{item="fissionworks:zircaloy_plate"}; C=@{item="minecraft:crafting_table"}; P=@{item="minecraft:piston"}; T=@{item="fissionworks:empty_fuel_rod"}; L=@{item="fissionworks:lead_plate"} } "fissionworks:fuel_assembler" 1
Add-Shaped "steam_turbine"      @("CCC","RIR","LLL") @{ C=@{item="minecraft:copper_block"}; R=@{item="minecraft:redstone_block"}; I=@{item="fissionworks:zircaloy_block"}; L=@{item="fissionworks:lead_plate"} } "fissionworks:steam_turbine" 1
Add-Shaped "cooling_tower"      @("C C","CWC","CCC") @{ C=@{item="fissionworks:radiation_shield_concrete"}; W=@{item="minecraft:water_bucket"} } "fissionworks:cooling_tower" 1
Add-Shaped "decontaminator"     @("LFL","FBF","LRL") @{ L=@{item="fissionworks:lead_plate"}; F=@{item="fissionworks:fluorite_gem"}; B=@{item="minecraft:beacon"}; R=@{item="minecraft:redstone_block"} } "fissionworks:decontaminator" 1
Add-Shaped "waste_cask"         @("LLL","LCL","LLL") @{ L=@{item="fissionworks:lead_plate"}; C=@{item="minecraft:chest"} } "fissionworks:waste_cask" 1
Add-Shaped "lead_crate"         @("LLL","LCL","LLL") @{ L=@{tag="c:ingots/lead"}; C=@{item="minecraft:barrel"} } "fissionworks:lead_crate" 1

# Tools, Medical & Hazmat Suits
Add-Shaped "reactor_wrench"     @(" Z "," ZZ","L  ") @{ Z=@{item="fissionworks:zircaloy_ingot"}; L=@{item="fissionworks:lead_ingot"} } "fissionworks:reactor_wrench" 1
Add-Shaped "geiger_counter"     @("IRI","IGI","ILI") @{ I=@{item="minecraft:iron_ingot"}; R=@{item="minecraft:redstone"}; G=@{item="minecraft:glass_pane"}; L=@{item="fissionworks:lead_plate"} } "fissionworks:geiger_counter" 1
Add-Shaped "radiation_dosimeter"@(" L ","RGR"," L ") @{ L=@{item="fissionworks:lead_plate"}; R=@{item="minecraft:redstone"}; G=@{item="minecraft:gold_ingot"} } "fissionworks:radiation_dosimeter" 1
Add-Shapeless "radaway"         @(@{item="minecraft:glass_bottle"}, @{item="minecraft:golden_apple"}, @{item="fissionworks:fluorite_gem"}) "fissionworks:radaway" 2
Add-Shapeless "iodine_pills"    @(@{item="minecraft:sugar"}, @{item="minecraft:kelp"}, @{item="fissionworks:fluorite_gem"}) "fissionworks:iodine_pills" 4

Add-Shaped "hazmat_helmet"      @("YYY","YGY") @{ Y=@{item="minecraft:yellow_wool"}; G=@{item="minecraft:glass_pane"} } "fissionworks:hazmat_helmet" 1
Add-Shaped "hazmat_chestplate"  @("Y Y","YLY","YYY") @{ Y=@{item="minecraft:yellow_wool"}; L=@{item="minecraft:leather"} } "fissionworks:hazmat_chestplate" 1
Add-Shaped "hazmat_leggings"    @("YYY","Y Y","L L") @{ Y=@{item="minecraft:yellow_wool"}; L=@{item="minecraft:leather"} } "fissionworks:hazmat_leggings" 1
Add-Shaped "hazmat_boots"       @("Y Y","L L") @{ Y=@{item="minecraft:yellow_wool"}; L=@{item="minecraft:leather"} } "fissionworks:hazmat_boots" 1

Add-Shaped "lead_hazmat_helmet"     @("LLL","LHL") @{ L=@{item="fissionworks:lead_plate"}; H=@{item="fissionworks:hazmat_helmet"} } "fissionworks:lead_hazmat_helmet" 1
Add-Shaped "lead_hazmat_chestplate" @("L L","LHL","LLL") @{ L=@{item="fissionworks:lead_plate"}; H=@{item="fissionworks:hazmat_chestplate"} } "fissionworks:lead_hazmat_chestplate" 1
Add-Shaped "lead_hazmat_leggings"   @("LLL","LHL","L L") @{ L=@{item="fissionworks:lead_plate"}; H=@{item="fissionworks:hazmat_leggings"} } "fissionworks:lead_hazmat_leggings" 1
Add-Shaped "lead_hazmat_boots"      @("LHL","L L") @{ L=@{item="fissionworks:lead_plate"}; H=@{item="fissionworks:hazmat_boots"} } "fissionworks:lead_hazmat_boots" 1

# =========================================================================
# 6. FULL BILINGUAL LOCALIZATION (EN + RU, 100% KEY PARITY)
# =========================================================================
$en = [ordered]@{
    "itemGroup.fissionworks" = "Fissionworks"

    # Blocks
    "block.fissionworks.uraninite_ore" = "Uraninite Ore"
    "block.fissionworks.deepslate_uraninite_ore" = "Deepslate Uraninite Ore"
    "block.fissionworks.thorium_ore" = "Thorium Ore"
    "block.fissionworks.deepslate_thorium_ore" = "Deepslate Thorium Ore"
    "block.fissionworks.fluorite_ore" = "Fluorite Ore"
    "block.fissionworks.deepslate_fluorite_ore" = "Deepslate Fluorite Ore"
    "block.fissionworks.zircon_ore" = "Zircon Ore"
    "block.fissionworks.deepslate_zircon_ore" = "Deepslate Zircon Ore"
    "block.fissionworks.lead_ore" = "Lead Ore"
    "block.fissionworks.deepslate_lead_ore" = "Deepslate Lead Ore"
    "block.fissionworks.boron_ore" = "Boron Ore"
    "block.fissionworks.deepslate_boron_ore" = "Deepslate Boron Ore"
    "block.fissionworks.lead_block" = "Block of Lead"
    "block.fissionworks.zircaloy_block" = "Block of Zircaloy"
    "block.fissionworks.nuclear_graphite_block" = "Nuclear Graphite Block"
    "block.fissionworks.depleted_uranium_block" = "Depleted Uranium Block"
    "block.fissionworks.radiation_shield_concrete" = "Radiation-Shielded Concrete"
    "block.fissionworks.corium_block" = "Solidified Corium"
    "block.fissionworks.rbmk_fuel_rod" = "RBMK Fuel Channel"
    "block.fissionworks.rbmk_moderator" = "RBMK Graphite Moderator"
    "block.fissionworks.rbmk_control_rod" = "RBMK Control Rod Column"
    "block.fissionworks.rbmk_reflector" = "RBMK Neutron Reflector"
    "block.fissionworks.rbmk_boiler" = "RBMK Steam Boiler Channel"
    "block.fissionworks.rbmk_absorber" = "RBMK Boron Absorber"
    "block.fissionworks.rbmk_console" = "RBMK Control Console"
    "block.fissionworks.chemical_converter" = "Nuclear Chemical Converter"
    "block.fissionworks.gas_centrifuge" = "Isotopic Gas Centrifuge"
    "block.fissionworks.fuel_assembler" = "Fuel Rod Assembler"
    "block.fissionworks.steam_turbine" = "Industrial Steam Turbine"
    "block.fissionworks.cooling_tower" = "Hyperbolic Cooling Tower"
    "block.fissionworks.decontaminator" = "Radiation Decontaminator"
    "block.fissionworks.waste_cask" = "Spent Fuel Waste Cask"
    "block.fissionworks.lead_crate" = "Lead-Lined Storage Crate"

    # Items
    "item.fissionworks.raw_uraninite" = "Raw Uraninite"
    "item.fissionworks.raw_thorium" = "Raw Thorium"
    "item.fissionworks.raw_lead" = "Raw Lead"
    "item.fissionworks.raw_zircon" = "Raw Zircon"
    "item.fissionworks.raw_boron" = "Raw Boron"
    "item.fissionworks.fluorite_gem" = "Fluorite Crystal"
    "item.fissionworks.lead_ingot" = "Lead Ingot"
    "item.fissionworks.lead_plate" = "Lead Plate"
    "item.fissionworks.zircaloy_ingot" = "Zircaloy Ingot"
    "item.fissionworks.zircaloy_plate" = "Zircaloy Plate"
    "item.fissionworks.nuclear_graphite_ingot" = "Nuclear Graphite Bar"
    "item.fissionworks.boron_ingot" = "Boron Ingot"
    "item.fissionworks.beryllium_ingot" = "Beryllium Ingot"
    "item.fissionworks.empty_fuel_rod" = "Empty Zircaloy Fuel Rod"
    "item.fissionworks.yellowcake_dust" = "Yellowcake Dust (U3O8)"
    "item.fissionworks.uranium_238_dust" = "Depleted Uranium-238 Dust"
    "item.fissionworks.uranium_235_dust" = "Enriched Uranium-235 Dust"
    "item.fissionworks.thorium_232_dust" = "Thorium-232 Dust"
    "item.fissionworks.uranium_233_dust" = "Uranium-233 Dust"
    "item.fissionworks.plutonium_239_dust" = "Plutonium-239 Dust"
    "item.fissionworks.neptunium_237_dust" = "Neptunium-237 Dust"
    "item.fissionworks.americium_241_dust" = "Americium-241 Dust"
    "item.fissionworks.nuclear_waste" = "High-Level Nuclear Waste"
    "item.fissionworks.leu_235_pellet" = "LEU-235 Fuel Pellet"
    "item.fissionworks.meu_235_pellet" = "MEU-235 Fuel Pellet"
    "item.fissionworks.heu_235_pellet" = "HEU-235 Fuel Pellet"
    "item.fissionworks.mox_pellet" = "MOX Fuel Pellet"
    "item.fissionworks.th_232_pellet" = "Thorium-232 Breeder Pellet"
    "item.fissionworks.pu_239_pellet" = "Plutonium-239 Fuel Pellet"
    "item.fissionworks.fuel_rod_leu_235" = "RBMK Fuel Rod (LEU-235)"
    "item.fissionworks.fuel_rod_meu_235" = "RBMK Fuel Rod (MEU-235)"
    "item.fissionworks.fuel_rod_heu_235" = "RBMK Fuel Rod (HEU-235)"
    "item.fissionworks.fuel_rod_mox" = "RBMK Fuel Rod (MOX)"
    "item.fissionworks.fuel_rod_th_232" = "RBMK Fuel Rod (Th-232 Breeder)"
    "item.fissionworks.fuel_rod_pu_239" = "RBMK Fuel Rod (Pu-239)"
    "item.fissionworks.spent_fuel_rod_leu" = "Spent Fuel Rod (LEU-235)"
    "item.fissionworks.spent_fuel_rod_meu" = "Spent Fuel Rod (MEU-235)"
    "item.fissionworks.spent_fuel_rod_heu" = "Spent Fuel Rod (HEU-235)"
    "item.fissionworks.spent_fuel_rod_mox" = "Spent Fuel Rod (MOX)"
    "item.fissionworks.spent_fuel_rod_th" = "Spent Fuel Rod (Th-232 -> U-233)"
    "item.fissionworks.spent_fuel_rod_pu" = "Spent Fuel Rod (Pu-239)"
    "item.fissionworks.reactor_wrench" = "Reactor Engineering Wrench"
    "item.fissionworks.geiger_counter" = "Geiger Counter"
    "item.fissionworks.radiation_dosimeter" = "Personal Radiation Dosimeter"
    "item.fissionworks.radaway" = "RadAway IV Pack"
    "item.fissionworks.iodine_pills" = "Potassium Iodide Pills"
    "item.fissionworks.hazmat_helmet" = "Hazmat Helmet"
    "item.fissionworks.hazmat_chestplate" = "Hazmat Suit"
    "item.fissionworks.hazmat_leggings" = "Hazmat Leggings"
    "item.fissionworks.hazmat_boots" = "Hazmat Boots"
    "item.fissionworks.lead_hazmat_helmet" = "Lead-Lined Hazmat Helmet"
    "item.fissionworks.lead_hazmat_chestplate" = "Lead-Lined Hazmat Suit"
    "item.fissionworks.lead_hazmat_leggings" = "Lead-Lined Hazmat Leggings"
    "item.fissionworks.lead_hazmat_boots" = "Lead-Lined Hazmat Boots"
    "item.fissionworks.hydrofluoric_acid_bucket" = "Hydrofluoric Acid Bucket"
    "item.fissionworks.uf6_gas_bucket" = "Uranium Hexafluoride (UF6) Bucket"
    "item.fissionworks.hp_steam_bucket" = "High-Pressure Steam Bucket"
    "item.fissionworks.superheated_steam_bucket" = "Superheated Steam Bucket"
    "item.fissionworks.exhaust_steam_bucket" = "Exhaust Steam Bucket"
    "item.fissionworks.molten_corium_bucket" = "Molten Corium Bucket"

    # Fluids
    "fluid_type.fissionworks.hydrofluoric_acid" = "Hydrofluoric Acid (HF)"
    "fluid_type.fissionworks.uf6_gas" = "Uranium Hexafluoride Gas (UF6)"
    "fluid_type.fissionworks.hp_steam" = "High-Pressure Steam"
    "fluid_type.fissionworks.superheated_steam" = "Superheated Steam"
    "fluid_type.fissionworks.exhaust_steam" = "Exhaust Steam"
    "fluid_type.fissionworks.molten_corium" = "Molten Corium"

    # GUI & Tooltips & Messages
    "gui.fissionworks.console.withdraw" = "Rods -10% (Power+)"
    "gui.fissionworks.console.insert" = "Rods +10% (Power-)"
    "gui.fissionworks.console.full_open" = "Withdraw All (0%)"
    "gui.fissionworks.console.az5" = "AZ-5 SCRAM"
    "tooltip.fissionworks.radiation_rate" = "[☢ %s RAD/s]"
    "tooltip.fissionworks.fuel.enrichment" = "Remaining Fuel: %s"
    "tooltip.fissionworks.fuel.flux" = "Neutron Yield: %s"
    "tooltip.fissionworks.fuel.melting" = "Core Melting Point: %s"
    "tooltip.fissionworks.fuel.xenon" = "Xe-135 Poisoning: %s"
    "tooltip.fissionworks.fuel.mox_hint" = "MOX: Reactivity rises sharply above 650°C!"
    "tooltip.fissionworks.fuel.thorium_hint" = "Breeder: Reprocess spent rod in PUREX for U-233."
    "tooltip.fissionworks.geiger_counter" = "Right-click for full radiation diagnostics. Clicks passively in inventory."
    "tooltip.fissionworks.medicine" = "Reduces accumulated radiation dose (%s)."
    "tooltip.fissionworks.reactor_wrench" = "Right-click RBMK column for telemetry. Shift+Right-click to link to Console."
    "tooltip.fissionworks.reactor_wrench.linked" = "Linked Core Anchor: %s, %s, %s"
    "tooltip.fissionworks.rbmk_fuel_rod" = "Houses a Nuclear Fuel Rod. Emits fast neutrons in 4 directions. Melts >1500°C!"
    "tooltip.fissionworks.rbmk_moderator" = "Graphite core: thermalizes fast neutrons to dramatically boost fission."
    "tooltip.fissionworks.rbmk_control_rod" = "Absorbs passing neutrons (0-100%). Right-click, use Redstone, or AZ-5 Console."
    "tooltip.fissionworks.rbmk_reflector" = "Reflects escaping neutron flux back into fuel channels."
    "tooltip.fissionworks.rbmk_boiler" = "Absorbs core heat to boil Water into HP & Superheated Steam (#c:steam)."
    "tooltip.fissionworks.rbmk_absorber" = "Safely terminates stray peripheral neutrons along core borders."
    "tooltip.fissionworks.rbmk_console" = "Live 7x7 RBMK core heatmap, group rod control & AZ-5 Emergency SCRAM."
    "tooltip.fissionworks.chemical_converter" = "Converts Uraninite -> Yellowcake -> UF6 and runs PUREX Spent Fuel reprocessing."
    "tooltip.fissionworks.gas_centrifuge" = "Enriches UF6 -> LEU -> MEU -> HEU. Adjacent centrifuges grant Cascade speed bonus!"
    "tooltip.fissionworks.fuel_assembler" = "Loads 4x Fuel Pellets into an Empty Zircaloy Fuel Rod."
    "tooltip.fissionworks.steam_turbine" = "Converts HP/Superheated/#c:steam (incl. GregTech Steam!) into FE + Exhaust Steam."
    "tooltip.fissionworks.cooling_tower" = "Condenses Exhaust Steam back into Water for closed-loop RBMK cooling."
    "tooltip.fissionworks.decontaminator" = "Powered scrubber: cleans ambient chunk radiation in a 3x3 chunk area."
    "tooltip.fissionworks.waste_cask" = "Shielded 27-slot containment for Spent Fuel & High-Level Waste (0 RAD leak)."
    "tooltip.fissionworks.lead_crate" = "Lead-lined 27-slot storage crate blocking item radioactivity."
    "message.fissionworks.geiger.header" = "=== GEIGER COUNTER DIAGNOSTICS ==="
    "message.fissionworks.geiger.chunk" = "Chunk Ambient: %s RAD/s"
    "message.fissionworks.geiger.inventory" = "Inventory Sources: %s RAD/s"
    "message.fissionworks.geiger.shielding" = "Hazmat Shielding: %s (Absorbed: %s RAD/s)"
    "message.fissionworks.geiger.dose" = "Accumulated Dose: %s / 1000 RAD"
    "message.fissionworks.medicine_used" = "Cleared %s RAD (Current Dose: %s RAD)"
    "message.fissionworks.wrench.saved" = "Saved RBMK Core Anchor: %s, %s, %s"
    "message.fissionworks.wrench.linked" = "Console linked to RBMK Core at %s, %s, %s"
    "message.fissionworks.wrench.no_target" = "Shift+Right-click an RBMK column first to set the core anchor!"
    "message.fissionworks.rbmk.control_rod_set" = "Control Rod Insertion: %s%%"
    "message.fissionworks.rbmk.az5_triggered" = "AZ-5 SCRAM ENGAGED! Dropped %s control rods to 100%%."
    "message.fissionworks.rbmk.meltdown" = "CRITICAL ALERT: RBMK CORE MELTDOWN AT [%s, %s, %s]!"
}

$ru = [ordered]@{
    "itemGroup.fissionworks" = "Fissionworks"

    # Blocks
    "block.fissionworks.uraninite_ore" = "Уранинитовая руда"
    "block.fissionworks.deepslate_uraninite_ore" = "Глубинная уранинитовая руда"
    "block.fissionworks.thorium_ore" = "Ториевая руда"
    "block.fissionworks.deepslate_thorium_ore" = "Глубинная ториевая руда"
    "block.fissionworks.fluorite_ore" = "Флюоритовая руда"
    "block.fissionworks.deepslate_fluorite_ore" = "Глубинная флюоритовая руда"
    "block.fissionworks.zircon_ore" = "Цирконовая руда"
    "block.fissionworks.deepslate_zircon_ore" = "Глубинная цирконовая руда"
    "block.fissionworks.lead_ore" = "Свинцовая руда"
    "block.fissionworks.deepslate_lead_ore" = "Глубинная свинцовая руда"
    "block.fissionworks.boron_ore" = "Борная руда"
    "block.fissionworks.deepslate_boron_ore" = "Глубинная борная руда"
    "block.fissionworks.lead_block" = "Свинцовый блок"
    "block.fissionworks.zircaloy_block" = "Блок циркалоя"
    "block.fissionworks.nuclear_graphite_block" = "Блок ядерного графита"
    "block.fissionworks.depleted_uranium_block" = "Блок обеднённого урана"
    "block.fissionworks.radiation_shield_concrete" = "Радиационно-защитный бетон"
    "block.fissionworks.corium_block" = "Застывший кориум"
    "block.fissionworks.rbmk_fuel_rod" = "Топливный канал РБМК"
    "block.fissionworks.rbmk_moderator" = "Графитовый замедлитель РБМК"
    "block.fissionworks.rbmk_control_rod" = "Колонна стержня управления РБМК"
    "block.fissionworks.rbmk_reflector" = "Отражатель нейтронов РБМК"
    "block.fissionworks.rbmk_boiler" = "Паровой бойлер РБМК"
    "block.fissionworks.rbmk_absorber" = "Борный поглотитель РБМК"
    "block.fissionworks.rbmk_console" = "Пульт управления РБМК"
    "block.fissionworks.chemical_converter" = "Ядерный химический конвертер"
    "block.fissionworks.gas_centrifuge" = "Изотопная газовая центрифуга"
    "block.fissionworks.fuel_assembler" = "Сборщик ТВЭЛов"
    "block.fissionworks.steam_turbine" = "Промышленная паровая турбина"
    "block.fissionworks.cooling_tower" = "Гиперболическая градирня"
    "block.fissionworks.decontaminator" = "Радиационный деконтаминатор"
    "block.fissionworks.waste_cask" = "Контейнер для ОЯТ и отходов"
    "block.fissionworks.lead_crate" = "Свинцовый экранированный ящик"

    # Items
    "item.fissionworks.raw_uraninite" = "Сырой уранинит"
    "item.fissionworks.raw_thorium" = "Сырой торий"
    "item.fissionworks.raw_lead" = "Сырой свинец"
    "item.fissionworks.raw_zircon" = "Сырой циркон"
    "item.fissionworks.raw_boron" = "Сырой бор"
    "item.fissionworks.fluorite_gem" = "Кристалл флюорита"
    "item.fissionworks.lead_ingot" = "Свинцовый слиток"
    "item.fissionworks.lead_plate" = "Свинцовая пластина"
    "item.fissionworks.zircaloy_ingot" = "Слиток циркалоя"
    "item.fissionworks.zircaloy_plate" = "Пластина циркалоя"
    "item.fissionworks.nuclear_graphite_ingot" = "Брусок ядерного графита"
    "item.fissionworks.boron_ingot" = "Слиток бора"
    "item.fissionworks.beryllium_ingot" = "Слиток бериллия"
    "item.fissionworks.empty_fuel_rod" = "Пустая оболочка ТВЭЛ (циркалой)"
    "item.fissionworks.yellowcake_dust" = "Жёлтый кек (U3O8)"
    "item.fissionworks.uranium_238_dust" = "Пыль обеднённого урана-238"
    "item.fissionworks.uranium_235_dust" = "Пыль обогащённого урана-235"
    "item.fissionworks.thorium_232_dust" = "Пыль тория-232"
    "item.fissionworks.uranium_233_dust" = "Пыль урана-233"
    "item.fissionworks.plutonium_239_dust" = "Пыль плутония-239"
    "item.fissionworks.neptunium_237_dust" = "Пыль нептуния-237"
    "item.fissionworks.americium_241_dust" = "Пыль америция-241"
    "item.fissionworks.nuclear_waste" = "Высокоактивные ядерные отходы"
    "item.fissionworks.leu_235_pellet" = "Топливная таблетка НОУ-235"
    "item.fissionworks.meu_235_pellet" = "Топливная таблетка СОУ-235"
    "item.fissionworks.heu_235_pellet" = "Топливная таблетка ВОУ-235"
    "item.fissionworks.mox_pellet" = "Топливная таблетка МОКС"
    "item.fissionworks.th_232_pellet" = "Ториевая таблетка-бридер (Th-232)"
    "item.fissionworks.pu_239_pellet" = "Топливная таблетка Pu-239"
    "item.fissionworks.fuel_rod_leu_235" = "ТВЭЛ РБМК (НОУ-235)"
    "item.fissionworks.fuel_rod_meu_235" = "ТВЭЛ РБМК (СОУ-235)"
    "item.fissionworks.fuel_rod_heu_235" = "ТВЭЛ РБМК (ВОУ-235)"
    "item.fissionworks.fuel_rod_mox" = "ТВЭЛ РБМК (МОКС)"
    "item.fissionworks.fuel_rod_th_232" = "ТВЭЛ РБМК (Торий-232 бридер)"
    "item.fissionworks.fuel_rod_pu_239" = "ТВЭЛ РБМК (Плутоний-239)"
    "item.fissionworks.spent_fuel_rod_leu" = "ОЯТ РБМК (НОУ-235)"
    "item.fissionworks.spent_fuel_rod_meu" = "ОЯТ РБМК (СОУ-235)"
    "item.fissionworks.spent_fuel_rod_heu" = "ОЯТ РБМК (ВОУ-235)"
    "item.fissionworks.spent_fuel_rod_mox" = "ОЯТ РБМК (МОКС)"
    "item.fissionworks.spent_fuel_rod_th" = "ОЯТ РБМК (Th-232 → U-233)"
    "item.fissionworks.spent_fuel_rod_pu" = "ОЯТ РБМК (Pu-239)"
    "item.fissionworks.reactor_wrench" = "Инженерный ключ реактора"
    "item.fissionworks.geiger_counter" = "Счётчик Гейгера"
    "item.fissionworks.radiation_dosimeter" = "Персональный дозиметр"
    "item.fissionworks.radaway" = "Антирад (внутривенный)"
    "item.fissionworks.iodine_pills" = "Таблетки йодида калия"
    "item.fissionworks.hazmat_helmet" = "Шлем химзащиты"
    "item.fissionworks.hazmat_chestplate" = "Костюм химзащиты"
    "item.fissionworks.hazmat_leggings" = "Штаны химзащиты"
    "item.fissionworks.hazmat_boots" = "Ботинки химзащиты"
    "item.fissionworks.lead_hazmat_helmet" = "Свинцовый шлем химзащиты"
    "item.fissionworks.lead_hazmat_chestplate" = "Свинцовый костюм химзащиты"
    "item.fissionworks.lead_hazmat_leggings" = "Свинцовые штаны химзащиты"
    "item.fissionworks.lead_hazmat_boots" = "Свинцовые ботинки химзащиты"
    "item.fissionworks.hydrofluoric_acid_bucket" = "Ведро плавиковой кислоты (HF)"
    "item.fissionworks.uf6_gas_bucket" = "Ведро гексафторида урана (UF6)"
    "item.fissionworks.hp_steam_bucket" = "Ведро пара высокого давления"
    "item.fissionworks.superheated_steam_bucket" = "Ведро перегретого пара"
    "item.fissionworks.exhaust_steam_bucket" = "Ведро отработанного пара"
    "item.fissionworks.molten_corium_bucket" = "Ведро расплавленного кориума"

    # Fluids
    "fluid_type.fissionworks.hydrofluoric_acid" = "Плавиковая кислота (HF)"
    "fluid_type.fissionworks.uf6_gas" = "Гексафторид урана (UF6)"
    "fluid_type.fissionworks.hp_steam" = "Пар высокого давления"
    "fluid_type.fissionworks.superheated_steam" = "Перегретый пар"
    "fluid_type.fissionworks.exhaust_steam" = "Отработанный пар"
    "fluid_type.fissionworks.molten_corium" = "Расплавленный кориум"

    # GUI & Tooltips & Messages
    "gui.fissionworks.console.withdraw" = "Стержни -10% (+)"
    "gui.fissionworks.console.insert" = "Стержни +10% (-)"
    "gui.fissionworks.console.full_open" = "Поднять все (0%)"
    "gui.fissionworks.console.az5" = "АЗ-5 (СБРОС)"
    "tooltip.fissionworks.radiation_rate" = "[☢ %s РАД/с]"
    "tooltip.fissionworks.fuel.enrichment" = "Остаток топлива: %s"
    "tooltip.fissionworks.fuel.flux" = "Выход нейтронов: %s"
    "tooltip.fissionworks.fuel.melting" = "Температура плавления: %s"
    "tooltip.fissionworks.fuel.xenon" = "Отравление Xe-135: %s"
    "tooltip.fissionworks.fuel.mox_hint" = "МОКС: реактивность резко растёт выше 650°C!"
    "tooltip.fissionworks.fuel.thorium_hint" = "Бридер: переработай ОЯТ в PUREX ради U-233."
    "tooltip.fissionworks.geiger_counter" = "ПКМ — полная диагностика радиации. Пассивно трещит в инвентаре."
    "tooltip.fissionworks.medicine" = "Снижает накопленную дозу радиации (%s)."
    "tooltip.fissionworks.reactor_wrench" = "ПКМ по колонне РБМК — телеметрия. Shift+ПКМ — привязка к Пульту."
    "tooltip.fissionworks.reactor_wrench.linked" = "Привязанный центр зоны: %s, %s, %s"
    "tooltip.fissionworks.rbmk_fuel_rod" = "Принимает ТВЭЛ. Излучает быстрые нейтроны в 4 стороны. Плавится >1500°C!"
    "tooltip.fissionworks.rbmk_moderator" = "Графит: замедляет быстрые нейтроны, резко повышая мощность деления."
    "tooltip.fissionworks.rbmk_control_rod" = "Поглощает нейтроны (0-100%). ПКМ, редстоун или кнопка АЗ-5 на пульте."
    "tooltip.fissionworks.rbmk_reflector" = "Отражает уходящий нейтронный поток обратно в топливные каналы."
    "tooltip.fissionworks.rbmk_boiler" = "Забирает тепло активной зоны, превращая воду в пар ВД и перегретый пар (#c:steam)."
    "tooltip.fissionworks.rbmk_absorber" = "Безопасно гасит лишние нейтроны по периметру реактора."
    "tooltip.fissionworks.rbmk_console" = "Живая 7x7 теплокарта РБМК, управление стержнями и аварийная кнопка АЗ-5."
    "tooltip.fissionworks.chemical_converter" = "Уранинит → Жёлтый кек → UF6, а также PUREX-переработка ОЯТ."
    "tooltip.fissionworks.gas_centrifuge" = "Обогащает UF6 → НОУ → СОУ → ВОУ. Соседние центрифуги дают каскадный бонус скорости!"
    "tooltip.fissionworks.fuel_assembler" = "Собирает 4 топливные таблетки в пустую циркалоевую оболочку ТВЭЛ."
    "tooltip.fissionworks.steam_turbine" = "Преобразует пар ВД / перегретый / #c:steam (включая пар GregTech!) в FE + отработанный пар."
    "tooltip.fissionworks.cooling_tower" = "Конденсирует отработанный пар обратно в воду для замкнутого цикла РБМК."
    "tooltip.fissionworks.decontaminator" = "Электрический очиститель: снижает фоновую радиацию в зоне 3x3 чанка."
    "tooltip.fissionworks.waste_cask" = "Экранированный контейнер (27 слотов) для ОЯТ и отходов (0 РАД утечки)."
    "tooltip.fissionworks.lead_crate" = "Свинцовый ящик (27 слотов), полностью блокирующий радиацию предметов."
    "message.fissionworks.geiger.header" = "=== ПОКАЗАНИЯ СЧЁТЧИКА ГЕЙГЕРА ==="
    "message.fissionworks.geiger.chunk" = "Фон чанка: %s РАД/с"
    "message.fissionworks.geiger.inventory" = "Источники в инвентаре: %s РАД/с"
    "message.fissionworks.geiger.shielding" = "Защита костюма: %s (Поглощается: %s РАД/с)"
    "message.fissionworks.geiger.dose" = "Накопленная доза: %s / 1000 РАД"
    "message.fissionworks.medicine_used" = "Выведено %s РАД (Текущая доза: %s РАД)"
    "message.fissionworks.wrench.saved" = "Сохранён центр РБМК: %s, %s, %s"
    "message.fissionworks.wrench.linked" = "Пульт привязан к РБМК в точке %s, %s, %s"
    "message.fissionworks.wrench.no_target" = "Сначала нажми Shift+ПКМ ключом по любой колонне РБМК!"
    "message.fissionworks.rbmk.control_rod_set" = "Погружение стержней управления: %s%%"
    "message.fissionworks.rbmk.az5_triggered" = "АЗ-5 АКТИВИРОВАНА! Сброшено %s стержней управления на 100%%."
    "message.fissionworks.rbmk.meltdown" = "КРИТИЧЕСКАЯ АВАРИЯ: РАСПЛАВЛЕНИЕ АКТИВНОЙ ЗОНЫ РБМК В [%s, %s, %s]!"
}

Write-Json "$assets\lang\en_us.json" $en
Write-Json "$assets\lang\ru_ru.json" $ru

Write-Host "Generated Fissionworks resources: $($allBlocks.Count) blocks, $($allItems.Count) items, EN=$($en.Count)/RU=$($ru.Count) lang keys." -ForegroundColor Green
