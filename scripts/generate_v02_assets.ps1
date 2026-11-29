<#
.SYNOPSIS
    Generates Fissionworks v0.2.0 3D block models, dynamic RBMK blockstates,
    Tokamak Fusion assets/tags/recipes, and full bilingual EN/RU handbook text.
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
    [System.IO.File]::WriteAllText($path, ($obj | ConvertTo-Json -Depth 14), $utf8NoBom)
}
function Col($r, $g, $b, $a = 255) { [System.Drawing.Color]::FromArgb($a, [math]::Min(255,[math]::Max(0,$r)), [math]::Min(255,[math]::Max(0,$g)), [math]::Min(255,[math]::Max(0,$b))) }
function Shift($c, $d) { Col ($c.R + $d) ($c.G + $d) ($c.B + $d) $c.A }
function Save-Png($bmp, $path) { Ensure-Dir (Split-Path -Parent $path); $bmp.Save($path, [System.Drawing.Imaging.ImageFormat]::Png); $bmp.Dispose() }

$texBlock = Join-Path $assets "textures\block"
$texItem  = Join-Path $assets "textures\item"

function Make-MetalBlockTex($name, $col, $hazard = $false, $glowCol = $null) {
    $bmp = New-Object System.Drawing.Bitmap 16, 16
    for ($y = 0; $y -lt 16; $y++) {
        for ($x = 0; $x -lt 16; $x++) {
            $edge = ($x -eq 0 -or $y -eq 0 -or $x -eq 15 -or $y -eq 15)
            $inner = ($x -eq 1 -or $y -eq 1 -or $x -eq 14 -or $y -eq 14)
            $c = if ($edge) { Shift $col -32 } elseif ($inner) { Shift $col 18 } else { Shift $col ((($x * 7 + $y * 13) % 11) - 5) }
            if ($hazard -and ($y -eq 13 -or $y -eq 14)) {
                $c = if ((($x + $y) % 4) -lt 2) { Col 235 179 8 } else { Col 24 24 27 }
            }
            $bmp.SetPixel($x, $y, $c)
        }
    }
    if ($glowCol) {
        for ($y = 4; $y -le 11; $y++) {
            for ($x = 4; $x -le 11; $x++) {
                $d = if ($x -eq 4 -or $x -eq 11 -or $y -eq 4 -or $y -eq 11) { -35 } else { 20 }
                $bmp.SetPixel($x, $y, (Shift $glowCol $d))
            }
        }
    }
    Save-Png $bmp (Join-Path $texBlock "$name.png")
}

function Make-ItemTex($name, $shape, $col1, $col2) {
    $bmp = New-Object System.Drawing.Bitmap 16, 16
    for ($y = 0; $y -lt 16; $y++) { for ($x = 0; $x -lt 16; $x++) { $bmp.SetPixel($x, $y, (Col 0 0 0 0)) } }
    switch ($shape) {
        "dust" {
            $rng = New-Object System.Random ($name.GetHashCode())
            for ($y = 5; $y -le 12; $y++) {
                for ($x = 3; $x -le 12; $x++) {
                    $dx = $x - 7.5; $dy = ($y - 9.0) * 1.3
                    if ($dx*$dx + $dy*$dy -lt 19) { $bmp.SetPixel($x, $y, (Shift $col1 ($rng.Next(-20, 22)))) }
                }
            }
        }
        "rod" {
            for ($y = 1; $y -le 14; $y++) {
                for ($x = 6; $x -le 9; $x++) {
                    $c = if ($y -le 2 -or $y -ge 13) { $col2 } elseif ($x -eq 7) { Shift $col1 30 } else { $col1 }
                    $bmp.SetPixel($x, $y, $c)
                }
            }
        }
        "capsule" {
            for ($y = 3; $y -le 12; $y++) {
                for ($x = 5; $x -le 10; $x++) {
                    $c = if ($y -le 4 -or $y -ge 11) { Col 148 163 184 }
                         elseif ($x -eq 5 -or $x -eq 10) { Col 71 85 105 }
                         elseif ($x -eq 7) { Shift $col1 35 }
                         else { $col1 }
                    $bmp.SetPixel($x, $y, $c)
                }
            }
        }
        "coil" {
            for ($y = 3; $y -le 12; $y++) {
                for ($x = 3; $x -le 12; $x++) {
                    $dx = $x - 7.5; $dy = $y - 7.5; $d = [math]::Sqrt($dx*$dx + $dy*$dy)
                    if ($d -ge 2.5 -and $d -le 5.2) {
                        $c = if (($x + $y) % 2 -eq 0) { $col1 } else { $col2 }
                        $bmp.SetPixel($x, $y, $c)
                    }
                }
            }
        }
        "book" {
            for ($y = 2; $y -le 13; $y++) {
                for ($x = 3; $x -le 13; $x++) {
                    $c = if ($x -le 4) { Shift $col1 -35 }
                         elseif ($y -eq 13) { Col 226 232 240 }
                         elseif ($y -ge 5 -and $y -le 8 -and $x -ge 7 -and $x -le 10) { $col2 }
                         else { $col1 }
                    $bmp.SetPixel($x, $y, $c)
                }
            }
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
    }
    Save-Png $bmp (Join-Path $texItem "$name.png")
}

# 1. NEW TEXTURES FOR v0.2.0
Make-MetalBlockTex "fusion_casing"            (Col 54 58 84)   $true  $null
Make-MetalBlockTex "fusion_magnet"            (Col 62 56 104)  $false (Col 129 140 248)
Make-MetalBlockTex "tokamak_core"             (Col 48 36 86)   $true  (Col 232 121 249)
Make-MetalBlockTex "rbmk_fuel_rod_active_top" (Col 38 64 92)   $false (Col 56 232 255)
Make-MetalBlockTex "rbmk_control_piston"      (Col 180 120 18) $false (Col 250 204 21)
Make-MetalBlockTex "az5_red"                  (Col 200 28 28)  $false (Col 248 113 113)

Make-ItemTex "lithium_dust"         "dust"    (Col 226 232 240) (Col 186 230 253)
Make-ItemTex "target_rod_lithium"   "rod"     (Col 226 232 240) (Col 74 222 128)
Make-ItemTex "superconducting_coil" "coil"    (Col 129 140 248) (Col 56 189 248)
Make-ItemTex "deuterium_capsule"    "capsule" (Col 56 189 248)  (Col 186 230 253)
Make-ItemTex "tritium_capsule"      "capsule" (Col 74 222 128)  (Col 187 247 208)
Make-ItemTex "helium_3_capsule"     "capsule" (Col 192 132 252) (Col 240 171 252)
Make-ItemTex "nuclear_manual"       "book"    (Col 30 41 59)    (Col 245 158 11)
Make-ItemTex "deuterium_bucket"     "bucket"  (Col 56 189 248)  (Col 148 163 184)
Make-ItemTex "tritium_bucket"       "bucket"  (Col 74 222 128)  (Col 148 163 184)
Make-ItemTex "helium_3_bucket"      "bucket"  (Col 192 132 252) (Col 148 163 184)
Make-ItemTex "fusion_plasma_bucket" "bucket"  (Col 232 121 249) (Col 148 163 184)

foreach ($it in @("lithium_dust","target_rod_lithium","superconducting_coil","deuterium_capsule","tritium_capsule","helium_3_capsule","nuclear_manual","deuterium_bucket","tritium_bucket","helium_3_bucket","fusion_plasma_bucket")) {
    Write-Json "$assets\models\item\$it.json" @{ parent = "minecraft:item/generated"; textures = @{ layer0 = "fissionworks:item/$it" } }
}

# =========================================================================
# 2. TRUE CUSTOM 3D BLOCK MODELS & DYNAMIC BLOCKSTATES (HBM INDUSTRIAL STYLE!)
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

# 2A. 3D RBMK Fuel Rod (inactive vs glowing Cherenkov active!)
Write-Json "$assets\models\block\rbmk_fuel_rod.json" @{
    parent = "minecraft:block/block"
    textures = @{ side = "fissionworks:block/rbmk_side"; top = "fissionworks:block/rbmk_fuel_rod_top"; particle = "fissionworks:block/rbmk_side" }
    elements = @(
        (Box-Elem @(0,0,0) @(16,14,16) "side" "top" "side"),
        (Box-Elem @(2,14,2) @(14,16,14) "top" "top" "side")
    )
}
Write-Json "$assets\models\block\rbmk_fuel_rod_active.json" @{
    parent = "minecraft:block/block"
    textures = @{ side = "fissionworks:block/rbmk_side"; top = "fissionworks:block/rbmk_fuel_rod_active_top"; particle = "fissionworks:block/rbmk_side" }
    elements = @(
        (Box-Elem @(0,0,0) @(16,14,16) "side" "top" "side"),
        (Box-Elem @(2,14,2) @(14,16,14) "top" "top" "side"),
        (Box-Elem @(5,15,5) @(11,17,11) "top" "top" "top")
    )
}
Write-Json "$assets\blockstates\rbmk_fuel_rod.json" @{
    variants = @{
        "active=false" = @{ model = "fissionworks:block/rbmk_fuel_rod" }
        "active=true"  = @{ model = "fissionworks:block/rbmk_fuel_rod_active" }
    }
}

# 2B. 3D RBMK Control Rod with physically moving piston (level 0=withdrawn high, 1=mid, 2=SCRAM flush!)
$rodHeights = @{ 0 = 22; 1 = 19; 2 = 16 }
foreach ($lvl in @(0,1,2)) {
    $h = $rodHeights[$lvl]
    Write-Json "$assets\models\block\rbmk_control_rod_$lvl.json" @{
        parent = "minecraft:block/block"
        textures = @{ side = "fissionworks:block/rbmk_side"; top = "fissionworks:block/rbmk_control_rod_top"; piston = "fissionworks:block/rbmk_control_piston"; particle = "fissionworks:block/rbmk_side" }
        elements = @(
            (Box-Elem @(0,0,0) @(16,14,16) "side" "top" "side"),
            (Box-Elem @(3,14,3) @(13,16,13) "top" "top" "side"),
            (Box-Elem @(6,14,6) @(10,$h,10) "piston" "piston" "piston")
        )
    }
}
Write-Json "$assets\blockstates\rbmk_control_rod.json" @{
    variants = @{
        "level=0" = @{ model = "fissionworks:block/rbmk_control_rod_0" }
        "level=1" = @{ model = "fissionworks:block/rbmk_control_rod_1" }
        "level=2" = @{ model = "fissionworks:block/rbmk_control_rod_2" }
    }
}
Write-Json "$assets\models\item\rbmk_control_rod.json" @{ parent = "fissionworks:block/rbmk_control_rod_1" }

# 2C. 3D Flanged Caps for Moderator, Reflector, Boiler, Absorber
foreach ($col in @("rbmk_moderator","rbmk_reflector","rbmk_boiler","rbmk_absorber")) {
    Write-Json "$assets\models\block\$col.json" @{
        parent = "minecraft:block/block"
        textures = @{ side = "fissionworks:block/rbmk_side"; top = "fissionworks:block/${col}_top"; particle = "fissionworks:block/rbmk_side" }
        elements = @(
            (Box-Elem @(0,0,0) @(16,14,16) "side" "top" "side"),
            (Box-Elem @(1,14,1) @(15,16,15) "top" "top" "side")
        )
    }
}

# 2D. 3D RBMK Control Console with red AZ-5 emergency mushroom button!
Write-Json "$assets\models\block\rbmk_console.json" @{
    parent = "minecraft:block/block"
    textures = @{ base = "fissionworks:block/rbmk_side"; panel = "fissionworks:block/rbmk_console"; az5 = "fissionworks:block/az5_red"; particle = "fissionworks:block/rbmk_console" }
    elements = @(
        (Box-Elem @(0,0,0) @(16,10,16) "base" "panel" "base"),
        (Box-Elem @(1,10,2) @(15,15,14) "panel" "panel" "base"),
        (Box-Elem @(11,15,4) @(14,17,7) "az5" "az5" "az5")
    )
}

# 2E. 3D Cylindrical Gas Centrifuge, Tapered Hyperbolic Cooling Tower, Armored Waste Cask & Tokamak!
Write-Json "$assets\models\block\gas_centrifuge.json" @{
    parent = "minecraft:block/block"
    textures = @{ base = "fissionworks:block/rbmk_side"; drum = "fissionworks:block/gas_centrifuge"; particle = "fissionworks:block/gas_centrifuge" }
    elements = @(
        (Box-Elem @(1,0,1) @(15,3,15) "base" "base" "base"),
        (Box-Elem @(3,3,3) @(13,14,13) "drum" "drum" "base"),
        (Box-Elem @(2,14,2) @(14,16,14) "base" "drum" "base")
    )
}
Write-Json "$assets\models\block\cooling_tower.json" @{
    parent = "minecraft:block/block"
    textures = @{ wall = "fissionworks:block/cooling_tower"; rim = "fissionworks:block/radiation_shield_concrete"; particle = "fissionworks:block/cooling_tower" }
    elements = @(
        (Box-Elem @(0,0,0) @(16,5,16) "rim" "wall" "rim"),
        (Box-Elem @(1,5,1) @(15,11,15) "wall" "wall" "wall"),
        (Box-Elem @(2,11,2) @(14,16,14) "rim" "wall" "wall")
    )
}
Write-Json "$assets\models\block\waste_cask.json" @{
    parent = "minecraft:block/block"
    textures = @{ cask = "fissionworks:block/waste_cask"; rim = "fissionworks:block/lead_block"; particle = "fissionworks:block/waste_cask" }
    elements = @(
        (Box-Elem @(1,0,1) @(15,2,15) "rim" "rim" "rim"),
        (Box-Elem @(2,2,2) @(14,14,14) "cask" "cask" "rim"),
        (Box-Elem @(1,14,1) @(15,16,15) "rim" "cask" "rim")
    )
}

# 2F. Tokamak Fusion Blocks
foreach ($b in @("fusion_casing","fusion_magnet")) {
    Write-Json "$assets\blockstates\$b.json" @{ variants = @{ "" = @{ model = "fissionworks:block/$b" } } }
    Write-Json "$assets\models\block\$b.json" @{ parent = "minecraft:block/cube_all"; textures = @{ all = "fissionworks:block/$b" } }
    Write-Json "$assets\models\item\$b.json" @{ parent = "fissionworks:block/$b" }
}
Write-Json "$assets\blockstates\tokamak_core.json" @{
    variants = @{
        "facing=north" = @{ model = "fissionworks:block/tokamak_core" }
        "facing=east"  = @{ model = "fissionworks:block/tokamak_core"; y = 90 }
        "facing=south" = @{ model = "fissionworks:block/tokamak_core"; y = 180 }
        "facing=west"  = @{ model = "fissionworks:block/tokamak_core"; y = 270 }
    }
}
Write-Json "$assets\models\block\tokamak_core.json" @{
    parent = "minecraft:block/block"
    textures = @{ core = "fissionworks:block/tokamak_core"; coil = "fissionworks:block/fusion_magnet"; particle = "fissionworks:block/tokamak_core" }
    elements = @(
        (Box-Elem @(0,0,0) @(16,3,16) "coil" "coil" "coil"),
        (Box-Elem @(2,3,2) @(14,13,14) "core" "core" "coil"),
        (Box-Elem @(0,13,0) @(16,16,16) "coil" "core" "coil")
    )
}
Write-Json "$assets\models\item\tokamak_core.json" @{ parent = "fissionworks:block/tokamak_core" }

# Loot tables + pickaxe tags for Fusion blocks
foreach ($b in @("fusion_casing","fusion_magnet","tokamak_core")) {
    Write-Json "$data\loot_table\blocks\$b.json" @{
        type = "minecraft:block"
        pools = @(@{ rolls = 1; entries = @(@{ type = "minecraft:item"; name = "fissionworks:$b" }); conditions = @(@{ condition = "minecraft:survives_explosion" }) })
    }
}
foreach ($tagFile in @("$mcData\tags\block\mineable\pickaxe.json", "$mcData\tags\block\needs_iron_tool.json")) {
    $j = Get-Content $tagFile -Raw | ConvertFrom-Json
    $vals = [System.Collections.Generic.List[string]]::new()
    foreach ($v in $j.values) { $vals.Add($v) }
    foreach ($b in @("fissionworks:fusion_casing","fissionworks:fusion_magnet","fissionworks:tokamak_core")) {
        if (-not $vals.Contains($b)) { $vals.Add($b) }
    }
    Write-Json $tagFile @{ replace = $false; values = $vals.ToArray() }
}

# =========================================================================
# 3. HYBRID #c:* FUSION FLUID & ITEM TAGS (GTCEu FUSION COMPAT!)
# =========================================================================
Write-Json "$cData\tags\fluid\deuterium.json" @{ replace = $false; values = @("fissionworks:deuterium") }
Write-Json "$cData\tags\fluid\tritium.json"   @{ replace = $false; values = @("fissionworks:tritium") }
Write-Json "$cData\tags\fluid\helium_3.json"  @{ replace = $false; values = @("fissionworks:helium_3") }
Write-Json "$cData\tags\item\dusts\lithium.json" @{ replace = $false; values = @("fissionworks:lithium_dust") }

# =========================================================================
# 4. NEW v0.2.0 RECIPES (MANUAL, LITHIUM, TOKAMAK FUSION!)
# =========================================================================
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

Add-Shapeless "nuclear_manual" @(@{item="minecraft:book"}, @{tag="c:ingots/lead"}, @{item="fissionworks:fluorite_gem"}) "fissionworks:nuclear_manual" 1
Add-Shapeless "lithium_dust"   @(@{item="fissionworks:boron_ingot"}, @{item="minecraft:quartz"}, @{item="minecraft:redstone"}) "fissionworks:lithium_dust" 4
Add-Shaped "superconducting_coil" @("ZCZ","BRB","ZCZ") @{ Z=@{item="fissionworks:zircaloy_plate"}; C=@{item="minecraft:copper_block"}; B=@{item="fissionworks:beryllium_ingot"}; R=@{item="minecraft:redstone_block"} } "fissionworks:superconducting_coil" 2
Add-Shaped "fusion_casing"        @("ZCZ","LCL","ZCZ") @{ Z=@{item="fissionworks:zircaloy_plate"}; C=@{item="fissionworks:radiation_shield_concrete"}; L=@{item="fissionworks:lead_plate"} } "fissionworks:fusion_casing" 4
Add-Shaped "fusion_magnet"        @("CSC","SFS","CSC") @{ C=@{item="fissionworks:fusion_casing"}; S=@{item="fissionworks:superconducting_coil"}; F=@{item="fissionworks:beryllium_ingot"} } "fissionworks:fusion_magnet" 2
Add-Shaped "tokamak_core"         @("MSM","PCP","MSM") @{ M=@{item="fissionworks:fusion_magnet"}; S=@{item="fissionworks:superconducting_coil"}; P=@{item="fissionworks:plutonium_239_dust"}; C=@{item="fissionworks:rbmk_console"} } "fissionworks:tokamak_core" 1

# =========================================================================
# 5. MERGE NEW v0.2.0 EN + RU TRANSLATIONS (INCLUDING 5-CHAPTER MANUAL!)
# =========================================================================
$enAdd = [ordered]@{
    "block.fissionworks.fusion_casing" = "Plasma Containment Casing"
    "block.fissionworks.fusion_magnet" = "Superconducting Magnet Coil"
    "block.fissionworks.tokamak_core" = "Tokamak Fusion Reactor Core"
    "item.fissionworks.lithium_dust" = "Lithium-6 Dust"
    "item.fissionworks.target_rod_lithium" = "Lithium-6 Neutron Target Rod"
    "item.fissionworks.superconducting_coil" = "Superconducting Magnet Winding"
    "item.fissionworks.deuterium_capsule" = "Deuterium Gas Capsule"
    "item.fissionworks.tritium_capsule" = "Tritium Gas Capsule"
    "item.fissionworks.helium_3_capsule" = "Helium-3 Gas Capsule"
    "item.fissionworks.nuclear_manual" = "Nuclear Engineer's Handbook"
    "item.fissionworks.deuterium_bucket" = "Deuterium Bucket"
    "item.fissionworks.tritium_bucket" = "Tritium Bucket"
    "item.fissionworks.helium_3_bucket" = "Helium-3 Bucket"
    "item.fissionworks.fusion_plasma_bucket" = "Fusion Plasma Bucket"
    "fluid_type.fissionworks.deuterium" = "Deuterium Gas"
    "fluid_type.fissionworks.tritium" = "Tritium Gas"
    "fluid_type.fissionworks.helium_3" = "Helium-3 Gas"
    "fluid_type.fissionworks.fusion_plasma" = "Fusion Plasma"
    "gui.fissionworks.tokamak.ignite" = "IGNITE"
    "tooltip.fissionworks.tokamak_core" = "Endgame 5x5 Tokamak Fusion Core (16 Magnet Coils). Burns D-T (100k FE/t) or D-He3 (220k FE/t)!"
    "tooltip.fissionworks.nuclear_manual" = "Right-click to open the Fissionworks Engineering Manual (RBMK, Fuel Cycle & Tokamak)."

    "manual.fissionworks.page0.title" = "1. Radiation Safety & Gear"
    "manual.fissionworks.page0.body" = "Every isotope, spent rod, and nuclear waste emits RAD/s when unshielded. Carry a Geiger Counter for audio alerts and right-click diagnostics. Wear a Hazmat Suit (92% shield) or Lead-Lined Hazmat Suit (99.5%) before handling Plutonium or Spent Fuel. Store radioactive items in a Lead Crate or Waste Cask, cure dose with RadAway/Iodine, and scrub chunk contamination with a Decontaminator."
    "manual.fissionworks.page1.title" = "2. Nuclear Fuel Cycle"
    "manual.fissionworks.page1.body" = "Mine Uraninite, Thorium, Fluorite, Zircon, Lead & Boron. 1) Chemical Converter: Fluorite+Water -> HF Acid; Uraninite -> Yellowcake; Yellowcake+HF -> UF6 Gas. 2) Gas Centrifuge: UF6 -> LEU-235 -> MEU-235 -> HEU-235 (place centrifuges side-by-side for +35% Cascade speed!). 3) Fuel Assembler: Empty Zircaloy Rod + 4x Pellets -> Fuel Rod. 4) PUREX: Reprocess Spent Rods in the Chemical Converter for Pu-239, U-233 & Am-241!"
    "manual.fissionworks.page2.title" = "3. RBMK Reactor Engineering"
    "manual.fissionworks.page2.body" = "Build any open grid of RBMK columns! Fuel Channels emit fast neutrons 4 blocks in 4 directions. Graphite Moderators thermalize neutrons to boost fission. Control Rods absorb flux (0-100%, Redstone, or AZ-5 SCRAM on Console). Reflectors bounce flux back. Boilers pull heat & boil Water into HP/Superheated Steam! Keep temp below 1500C or the core melts into Corium!"
    "manual.fissionworks.page3.title" = "4. Steam Power & GregTech"
    "manual.fissionworks.page3.body" = "Pipe Water into RBMK Boilers to generate HP Steam (>100C) or Superheated Steam (>550C). Feed steam into the Industrial Steam Turbine for massive FE output + Exhaust Steam. Pipe Exhaust Steam into a Hyperbolic Cooling Tower to condense it back into Water! All Fissionworks steam uses #c:steam — fully compatible with GregTech CEu Modern turbines and pipes."
    "manual.fissionworks.page4.title" = "5. Tokamak Fusion (Tier 2)"
    "manual.fissionworks.page4.body" = "Place a Tokamak Core surrounded by a 5x5 horizontal ring of 16 Superconducting Magnet Coils (radius 2). Craft Deuterium Capsules (Beryllium+Water in Chemical Converter) and breed Tritium Capsules by irradiating Lithium-6 Target Rods inside an active RBMK! Refine 2x Tritium in a Centrifuge for aneutronic Helium-3. Charge 500k FE and press IGNITE for 100k-220k FE/t!"
}

$ruAdd = [ordered]@{
    "block.fissionworks.fusion_casing" = "Корпус удержания плазмы"
    "block.fissionworks.fusion_magnet" = "Сверхпроводящая магнитная катушка"
    "block.fissionworks.tokamak_core" = "Ядро термоядерного Токамака"
    "item.fissionworks.lithium_dust" = "Пыль лития-6"
    "item.fissionworks.target_rod_lithium" = "Мишенный стержень лития-6"
    "item.fissionworks.superconducting_coil" = "Сверхпроводящая обмотка"
    "item.fissionworks.deuterium_capsule" = "Капсула дейтерия"
    "item.fissionworks.tritium_capsule" = "Капсула трития"
    "item.fissionworks.helium_3_capsule" = "Капсула гелия-3"
    "item.fissionworks.nuclear_manual" = "Справочник инженера-ядерщика"
    "item.fissionworks.deuterium_bucket" = "Ведро дейтерия"
    "item.fissionworks.tritium_bucket" = "Ведро трития"
    "item.fissionworks.helium_3_bucket" = "Ведро гелия-3"
    "item.fissionworks.fusion_plasma_bucket" = "Ведро термоядерной плазмы"
    "fluid_type.fissionworks.deuterium" = "Дейтерий"
    "fluid_type.fissionworks.tritium" = "Тритий"
    "fluid_type.fissionworks.helium_3" = "Гелий-3"
    "fluid_type.fissionworks.fusion_plasma" = "Термоядерная плазма"
    "gui.fissionworks.tokamak.ignite" = "ЗАЖИГАНИЕ"
    "tooltip.fissionworks.tokamak_core" = "Финальный Токамак 5x5 (16 магнитных катушек). D-T (100k FE/t) или чистый D-He3 (220k FE/t)!"
    "tooltip.fissionworks.nuclear_manual" = "ПКМ — открыть справочник Fissionworks (РБМК, топливный цикл и Токамак)."

    "manual.fissionworks.page0.title" = "1. Радиация и защита"
    "manual.fissionworks.page0.body" = "Изотопы, ОЯТ и отходы фонят в РАД/с. Носи Счётчик Гейгера для треска и диагностики по ПКМ. Надевай Костюм химзащиты (92%) или Свинцовый костюм (99.5%) перед работой с плутонием и ОЯТ. Храни радиоактивные предметы в Свинцовом ящике или Контейнере для ОЯТ, выводи дозу Антирадом/Йодом и очищай чанки Деконтаминатором."
    "manual.fissionworks.page1.title" = "2. Ядерный топливный цикл"
    "manual.fissionworks.page1.body" = "Добудь Уранинит, Торий, Флюорит, Циркон, Свинец и Бор. 1) Химконвертер: Флюорит+Вода -> HF; Уранинит -> Жёлтый кек; Кек+HF -> газ UF6. 2) Газовая центрифуга: UF6 -> НОУ -> СОУ -> ВОУ (ставь рядом ради каскадного бонуса +35%!). 3) Сборщик ТВЭЛов: Пустая оболочка + 4 таблетки -> ТВЭЛ. 4) PUREX: перерабатывай ОЯТ в Pu-239, U-233 и Am-241!"
    "manual.fissionworks.page2.title" = "3. Реактор РБМК"
    "manual.fissionworks.page2.body" = "Строй любую сетку колонн! Топливные каналы бьют быстрыми нейтронами на 4 блока в 4 стороны. Графит замедляет нейтроны и усиливает деление. Стержни управления гасят поток (0-100%, редстоун или АЗ-5 на Пульте). Отражатели возвращают поток. Бойлеры снимают тепло и кипятят воду в пар! Следи за температурой (<1500C), иначе — взрыв и Кориум!"
    "manual.fissionworks.page3.title" = "4. Паровой контур и GregTech"
    "manual.fissionworks.page3.body" = "Подавай воду в Бойлеры РБМК ради Пара ВД (>100C) или Перегретого пара (>550C). Направь пар в Промышленную турбину для выработки FE + Отработанного пара. Градирня конденсирует отработанный пар обратно в воду! Весь пар в теге #c:steam — полная совместимость с турбинами и трубами GregTech CEu Modern."
    "manual.fissionworks.page4.title" = "5. Термоядерный Токамак (T2)"
    "manual.fissionworks.page4.body" = "Поставь Ядро Токамака в центр кольца 5x5 из 16 Сверхпроводящих магнитных катушек (радиус 2). Получай Дейтерий (Бериллий+Вода в Химконвертере), а Тритий — облучая Мишенные стержни лития-6 в активном РБМК! 2 Трития в Центрифуге дают безнейтронный Гелий-3. Заряди 500k FE и жми ЗАЖИГАНИЕ для 100k-220k FE/t!"
}

foreach ($pair in @(@("$assets\lang\en_us.json", $enAdd), @("$assets\lang\ru_ru.json", $ruAdd))) {
    $path = $pair[0]; $add = $pair[1]
    $cur = Get-Content $path -Raw | ConvertFrom-Json
    $merged = [ordered]@{}
    foreach ($p in $cur.PSObject.Properties) { $merged[$p.Name] = $p.Value }
    foreach ($k in $add.Keys) { $merged[$k] = $add[$k] }
    Write-Json $path $merged
    Write-Host "Updated $(Split-Path $path -Leaf): $($merged.Count) keys" -ForegroundColor Cyan
}
Write-Host "Fissionworks v0.2.0 3D models, textures, recipes & bilingual manual generated!" -ForegroundColor Green
