<#
.SYNOPSIS
    Fissionworks v0.4.0 HD Item Icons (all 71 items at 32x32!),
    10-node Advancement Progression Tree, and EN/RU Subtitle + Advancement Translations.
#>
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing

$root = Split-Path -Parent $PSScriptRoot
$assets = Join-Path $root "src\main\resources\assets\fissionworks"
$data = Join-Path $root "src\main\resources\data\fissionworks"
$texItem = Join-Path $assets "textures\item"
$utf8NoBom = New-Object System.Text.UTF8Encoding $false

function Ensure-Dir($p) { New-Item -ItemType Directory -Force -Path $p | Out-Null }
function Write-Json($path, $obj) {
    Ensure-Dir (Split-Path -Parent $path)
    [System.IO.File]::WriteAllText($path, ($obj | ConvertTo-Json -Depth 14), $utf8NoBom)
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
function New-Canvas() {
    $bmp = New-Object System.Drawing.Bitmap 32, 32
    for ($y = 0; $y -lt 32; $y++) { for ($x = 0; $x -lt 32; $x++) { $bmp.SetPixel($x, $y, (Col 0 0 0 0)) } }
    return $bmp
}
# Adds crisp dark 1px silhouette outline around non-transparent pixels for clean inventory readability!
function Apply-Outline($bmp, $outlineCol = $null) {
    if (-not $outlineCol) { $outlineCol = Col 18 22 30 }
    $copy = $bmp.Clone()
    for ($y = 0; $y -lt 32; $y++) {
        for ($x = 0; $x -lt 32; $x++) {
            if ($copy.GetPixel($x, $y).A -eq 0) {
                $adj = $false
                foreach ($d in @(@(-1,0),@(1,0),@(0,-1),@(0,1))) {
                    $nx = $x + $d[0]; $ny = $y + $d[1]
                    if ($nx -ge 0 -and $nx -lt 32 -and $ny -ge 0 -and $ny -lt 32) {
                        if ($copy.GetPixel($nx, $ny).A -gt 128) { $adj = $true; break }
                    }
                }
                if ($adj) { $bmp.SetPixel($x, $y, $outlineCol) }
            }
        }
    }
    $copy.Dispose()
}
function Save-Item($bmp, $name) {
    Apply-Outline $bmp
    Ensure-Dir $texItem
    $bmp.Save((Join-Path $texItem "$name.png"), [System.Drawing.Imaging.ImageFormat]::Png)
    $bmp.Dispose()
}

# 1. FUEL RODS (32x32 finned zircaloy nuclear fuel assemblies with glowing isotope windows!)
function Make-FuelRod($name, $coreDark, $coreBright, $capCol, $spent = $false) {
    $bmp = New-Canvas
    for ($y = 2; $y -le 29; $y++) {
        for ($x = 11; $x -le 20; $x++) {
            $cyl = [int]([math]::Sin((($x - 11) / 9.0) * [math]::PI) * 34 - 14)
            $isCap = ($y -le 5 -or $y -ge 26)
            $isFin = ($y -eq 10 -or $y -eq 16 -or $y -eq 22)
            if ($isCap) {
                $c = Shift $capCol $cyl
                if ($y -eq 5 -or $y -eq 26) { $c = Shift $c -24 }
                $bmp.SetPixel($x, $y, $c)
            } elseif ($isFin) {
                $bmp.SetPixel($x, $y, (Shift (Col 96 108 124) $cyl))
            } elseif ($x -eq 11 -or $x -eq 20) {
                $bmp.SetPixel($x, $y, (Shift (Col 128 142 158) $cyl))
            } else {
                $t = 1.0 - [math]::Abs($x - 15.5) / 5.0
                $c = LerpCol $coreDark $coreBright $t
                if ($spent -and (($x + $y) % 3 -eq 0)) { $c = Shift $c -38 }
                if ($x -eq 13) { $c = Shift $c 30 } # glass highlight streak
                $bmp.SetPixel($x, $y, $c)
            }
        }
    }
    # Top & bottom lifting bail lugs
    for ($x = 13; $x -le 18; $x++) {
        $bmp.SetPixel($x, 1, (Shift $capCol 16))
        $bmp.SetPixel($x, 30, (Shift $capCol -18))
    }
    Save-Item $bmp $name
}

Make-FuelRod "empty_fuel_rod"     (Col 56 64 78)   (Col 104 118 134) (Col 148 164 180) $false
Make-FuelRod "fuel_rod_leu_235"   (Col 24 134 52)  (Col 132 252 118) (Col 156 172 188) $false
Make-FuelRod "fuel_rod_meu_235"   (Col 16 146 138) (Col 94 248 232)  (Col 156 172 188) $false
Make-FuelRod "fuel_rod_heu_235"   (Col 14 116 218) (Col 134 236 255) (Col 214 176 48)  $false
Make-FuelRod "fuel_rod_mox"       (Col 186 82 18)  (Col 255 186 78)  (Col 184 126 56)  $false
Make-FuelRod "fuel_rod_th_232"    (Col 132 76 46)  (Col 226 154 96)  (Col 142 152 168) $false
Make-FuelRod "fuel_rod_pu_239"    (Col 156 34 196) (Col 244 138 255) (Col 214 176 48)  $false
Make-FuelRod "target_rod_lithium" (Col 156 176 196)(Col 236 248 255) (Col 74 222 128)  $false

Make-FuelRod "spent_fuel_rod_leu" (Col 58 68 54)   (Col 124 156 76)  (Col 96 92 88)    $true
Make-FuelRod "spent_fuel_rod_meu" (Col 52 72 72)   (Col 108 158 148) (Col 96 92 88)    $true
Make-FuelRod "spent_fuel_rod_heu" (Col 48 64 88)   (Col 112 162 214) (Col 116 96 68)   $true
Make-FuelRod "spent_fuel_rod_mox" (Col 84 48 34)   (Col 176 102 64)  (Col 104 82 72)   $true
Make-FuelRod "spent_fuel_rod_th"  (Col 78 58 46)   (Col 148 112 86)  (Col 92 88 86)    $true
Make-FuelRod "spent_fuel_rod_pu"  (Col 82 42 88)   (Col 164 88 178)  (Col 112 88 76)   $true

# 2. FUEL PELLETS (32x32 cylindrical ceramic UO2/PuO2 nuclear fuel pellets!)
function Make-Pellet($name, $colDark, $colBright) {
    $bmp = New-Canvas
    for ($y = 9; $y -le 23; $y++) {
        for ($x = 9; $x -le 22; $x++) {
            $cyl = [int]([math]::Sin((($x - 9) / 13.0) * [math]::PI) * 36 - 14)
            $t = 1.0 - [math]::Abs($x - 15.5) / 8.0
            if ($y -le 12) {
                $dx = ($x - 15.5) / 6.5; $dy = ($y - 11.0) / 2.4
                if ($dx*$dx + $dy*$dy -le 1.0) {
                    $bmp.SetPixel($x, $y, (Shift $colBright 18))
                }
            } elseif ($y -ge 21) {
                $dx = ($x - 15.5) / 6.5; $dy = ($y - 21.0) / 2.4
                if ($dx*$dx + $dy*$dy -le 1.0) {
                    $bmp.SetPixel($x, $y, (Shift $colDark ($cyl - 16)))
                }
            } else {
                $c = Shift (LerpCol $colDark $colBright $t) $cyl
                if ($x -eq 12) { $c = Shift $c 28 }
                $bmp.SetPixel($x, $y, $c)
            }
        }
    }
    Save-Item $bmp $name
}
Make-Pellet "leu_235_pellet" (Col 32 132 52)  (Col 128 242 114)
Make-Pellet "meu_235_pellet" (Col 20 142 136) (Col 96 244 232)
Make-Pellet "heu_235_pellet" (Col 18 112 208) (Col 124 232 255)
Make-Pellet "mox_pellet"     (Col 178 78 22)  (Col 252 176 74)
Make-Pellet "th_232_pellet"  (Col 124 72 44)  (Col 214 148 92)
Make-Pellet "pu_239_pellet"  (Col 148 34 188) (Col 236 132 252)

# 3. ISOTOPE DUSTS & NUCLEAR WASTE (32x32 fine shaded powder mounds!)
function Make-Dust($name, $colDark, $colBright, $seed) {
    $bmp = New-Canvas
    for ($y = 8; $y -le 26; $y++) {
        for ($x = 4; $x -le 27; $x++) {
            $dx = ($x - 15.5) / 10.8; $dy = ($y - 18.5) / 7.8
            $d = $dx*$dx + $dy*$dy + (HashNoise $x $y $seed) * 0.24
            if ($d -le 0.92) {
                $light = [math]::Max(0.0, 1.0 - [math]::Sqrt([math]::Max(0.0, $d))) * (1.0 - ($y - 10) / 26.0)
                $n = [int]((HashNoise $x $y ($seed + 31)) * 28)
                $c = Shift (LerpCol $colDark $colBright $light) $n
                $bmp.SetPixel($x, $y, $c)
            }
        }
    }
    Save-Item $bmp $name
}
Make-Dust "yellowcake_dust"   (Col 186 142 14)  (Col 255 232 68)  501
Make-Dust "uranium_238_dust"  (Col 54 96 58)    (Col 118 178 112) 502
Make-Dust "uranium_235_dust"  (Col 34 168 62)   (Col 148 255 128) 503
Make-Dust "uranium_233_dust"  (Col 24 148 168)  (Col 118 242 255) 504
Make-Dust "thorium_232_dust"  (Col 128 72 42)   (Col 226 154 94)  505
Make-Dust "plutonium_239_dust"(Col 138 34 176)  (Col 244 132 255) 506
Make-Dust "neptunium_237_dust"(Col 48 86 168)   (Col 132 184 255) 507
Make-Dust "americium_241_dust"(Col 176 46 68)   (Col 255 138 148) 508
Make-Dust "lithium_dust"      (Col 172 186 202) (Col 244 250 255) 509
Make-Dust "nuclear_waste"     (Col 56 64 36)    (Col 176 226 52)  510

# 4. INGOTS, PLATES, RAW ORES & FLUORITE GEM
function Make-Ingot($name, $colDark, $colBright) {
    $bmp = New-Canvas
    for ($y = 9; $y -le 23; $y++) {
        for ($x = 4; $x -le 27; $x++) {
            $slant = $x + ($y - 16) * 0.7
            if ($slant -ge 6 -and $slant -le 25 -and $y -ge 10 -and $y -le 22) {
                $t = 1.0 - [math]::Abs($y - 13) / 10.0
                $c = LerpCol $colDark $colBright $t
                if ($y -eq 10 -or $y -eq 11) { $c = Shift $colBright 26 }
                elseif ($y -ge 20) { $c = Shift $colDark -18 }
                $bmp.SetPixel($x, $y, $c)
            }
        }
    }
    Save-Item $bmp $name
}
Make-Ingot "lead_ingot"             (Col 68 74 96)    (Col 136 146 178)
Make-Ingot "zircaloy_ingot"         (Col 124 142 158) (Col 214 232 246)
Make-Ingot "boron_ingot"            (Col 116 128 120) (Col 206 222 212)
Make-Ingot "beryllium_ingot"        (Col 82 146 128)  (Col 168 238 214)
Make-Ingot "nuclear_graphite_ingot" (Col 34 38 46)    (Col 86 94 110)

function Make-Plate($name, $colDark, $colBright) {
    $bmp = New-Canvas
    for ($y = 5; $y -le 26; $y++) {
        for ($x = 5; $x -le 26; $x++) {
            $t = 1.0 - (($x + $y - 10) / 44.0)
            $c = LerpCol $colDark $colBright $t
            if ($x -eq 5 -or $y -eq 5) { $c = Shift $colBright 28 }
            elseif ($x -eq 26 -or $y -eq 26) { $c = Shift $colDark -24 }
            $bmp.SetPixel($x, $y, $c)
        }
    }
    foreach ($p in @(@(7,7),@(23,7),@(7,23),@(23,23))) {
        $bmp.SetPixel($p[0], $p[1], (Shift $colDark -32))
        $bmp.SetPixel($p[0]+1, $p[1]+1, (Shift $colBright 32))
    }
    Save-Item $bmp $name
}
Make-Plate "lead_plate"     (Col 68 74 96)    (Col 142 152 184)
Make-Plate "zircaloy_plate" (Col 126 144 162) (Col 218 234 248)

function Make-RawOre($name, $rockCol, $veinDark, $veinBright, $seed) {
    $bmp = New-Canvas
    for ($y = 5; $y -le 26; $y++) {
        for ($x = 5; $x -le 26; $x++) {
            $dx = ($x - 15.5) / 9.5; $dy = ($y - 15.5) / 9.5
            $r = $dx*$dx + $dy*$dy + (HashNoise $x $y $seed) * 0.35
            if ($r -le 0.85) {
                $v = HashNoise ($x / 2) ($y / 2) ($seed + 19)
                $c = if ($v -gt 0.14) { $veinBright } elseif ($v -gt -0.02) { $veinDark } else { Shift $rockCol ([int]((HashNoise $x $y ($seed + 5))*26)) }
                if ($dx + $dy -lt -0.4) { $c = Shift $c 18 }
                elseif ($dx + $dy -gt 0.4) { $c = Shift $c -18 }
                $bmp.SetPixel($x, $y, $c)
            }
        }
    }
    Save-Item $bmp $name
}
Make-RawOre "raw_uraninite" (Col 82 86 90)  (Col 42 134 48)  (Col 122 252 96)  601
Make-RawOre "raw_thorium"   (Col 92 84 80)  (Col 142 78 38)  (Col 236 162 84)  602
Make-RawOre "raw_zircon"    (Col 96 86 88)  (Col 162 62 56)  (Col 246 146 128) 603
Make-RawOre "raw_lead"      (Col 78 82 92)  (Col 72 78 102)  (Col 148 158 188) 604
Make-RawOre "raw_boron"     (Col 96 100 98) (Col 148 164 156)(Col 232 244 236) 605

# Fluorite Gem (faceted diamond-octahedron purple-cyan crystal!)
$bmp = New-Canvas
for ($y = 4; $y -le 27; $y++) {
    for ($x = 5; $x -le 26; $x++) {
        $d = [math]::Abs($x - 15.5) / 9.0 + [math]::Abs($y - 15.5) / 11.0
        if ($d -le 1.0) {
            $c = if ($x -lt 15.5 -and $y -lt 15.5) { Col 176 236 255 }
                 elseif ($x -ge 15.5 -and $y -lt 15.5) { Col 128 168 252 }
                 elseif ($x -lt 15.5) { Col 112 96 226 }
                 else { Col 78 56 176 }
            $bmp.SetPixel($x, $y, $c)
        }
    }
}
Save-Item $bmp "fluorite_gem"

# 5. GAS CAPSULES, SUPERCONDUCTING COIL & BUCKETS
function Make-Capsule($name, $gasDark, $gasBright) {
    $bmp = New-Canvas
    for ($y = 4; $y -le 27; $y++) {
        for ($x = 9; $x -le 22; $x++) {
            $cyl = [int]([math]::Sin((($x - 9) / 13.0) * [math]::PI) * 32 - 12)
            $cap = ($y -le 8 -or $y -ge 23)
            if ($cap) {
                $w = if ($y -le 5 -or $y -ge 26) { 3 } else { 0 }
                if ($x -ge (9 + $w) -and $x -le (22 - $w)) {
                    $bmp.SetPixel($x, $y, (Shift (Col 136 150 168) $cyl))
                }
            } elseif ($x -eq 9 -or $x -eq 22) {
                $bmp.SetPixel($x, $y, (Shift (Col 76 88 106) $cyl))
            } else {
                $t = 1.0 - [math]::Abs($x - 15.5) / 6.5
                $c = LerpCol $gasDark $gasBright $t
                if ($x -eq 12) { $c = Shift $c 36 }
                $bmp.SetPixel($x, $y, $c)
            }
        }
    }
    Save-Item $bmp $name
}
Make-Capsule "deuterium_capsule" (Col 18 134 214) (Col 148 238 255)
Make-Capsule "tritium_capsule"   (Col 24 162 76)  (Col 148 255 178)
Make-Capsule "helium_3_capsule"  (Col 148 52 214) (Col 242 172 255)

# Superconducting Magnet Winding (32x32 glowing copper-cryo torus coil!)
$bmp = New-Canvas
for ($y = 3; $y -le 28; $y++) {
    for ($x = 3; $x -le 28; $x++) {
        $dx = $x - 15.5; $dy = $y - 15.5
        $d = [math]::Sqrt($dx*$dx + $dy*$dy)
        if ($d -ge 5.8 -and $d -le 11.8) {
            $ang = [math]::Atan2($dy, $dx)
            $turn = ([math]::Sin($ang * 12.0) -gt 0)
            $t = 1.0 - [math]::Abs($d - 8.8) / 3.2
            $c = if ($turn) { LerpCol (Col 58 94 216) (Col 142 238 255) $t } else { LerpCol (Col 42 46 86) (Col 96 108 168) $t }
            $bmp.SetPixel($x, $y, $c)
        }
    }
}
Save-Item $bmp "superconducting_coil"

# Industrial Buckets (32x32 steel bucket with glowing fluid meniscus!)
function Make-Bucket($name, $liqDark, $liqBright) {
    $bmp = New-Canvas
    for ($y = 8; $y -le 27; $y++) {
        $inset = [int](($y - 8) * 0.16)
        for ($x = (6 + $inset); $x -le (25 - $inset); $x++) {
            $cyl = [int]([math]::Sin((($x - 6) / 19.0) * [math]::PI) * 34 - 14)
            if ($y -le 13) {
                $t = 1.0 - [math]::Abs($x - 15.5) / 10.0
                $c = if ($y -eq 8 -or $x -eq (6 + $inset) -or $x -eq (25 - $inset)) { Shift (Col 176 188 202) $cyl }
                     else { LerpCol $liqDark $liqBright $t }
                $bmp.SetPixel($x, $y, $c)
            } else {
                $c = Shift (Col 126 138 154) $cyl
                if ($y -eq 14) { $c = Shift $c 18 }
                elseif ($y -eq 27) { $c = Shift $c -24 }
                $bmp.SetPixel($x, $y, $c)
            }
        }
    }
    # Bucket handle arc
    for ($x = 9; $x -le 22; $x++) {
        $hy = [int](5 + [math]::Pow(($x - 15.5) / 5.5, 2) * 3.0)
        if ($hy -ge 4 -and $hy -le 9) { $bmp.SetPixel($x, $hy, (Col 164 176 192)) }
    }
    Save-Item $bmp $name
}
Make-Bucket "hydrofluoric_acid_bucket" (Col 104 196 42)  (Col 206 255 128)
Make-Bucket "uf6_gas_bucket"           (Col 148 188 46)  (Col 226 252 132)
Make-Bucket "hp_steam_bucket"          (Col 186 198 212) (Col 246 250 255)
Make-Bucket "superheated_steam_bucket" (Col 114 198 242) (Col 228 248 255)
Make-Bucket "exhaust_steam_bucket"     (Col 118 128 142) (Col 182 192 204)
Make-Bucket "molten_corium_bucket"     (Col 216 68 12)   (Col 255 218 76)
Make-Bucket "deuterium_bucket"         (Col 22 142 222)  (Col 156 238 255)
Make-Bucket "tritium_bucket"           (Col 26 168 78)   (Col 154 255 182)
Make-Bucket "helium_3_bucket"          (Col 148 56 218)  (Col 242 174 255)
Make-Bucket "fusion_plasma_bucket"     (Col 196 36 226)  (Col 255 188 255)

# 6. TOOLS, INSTRUMENTS, MEDICINE & HANDBOOK!
# Geiger Counter (yellow industrial meter body + analog dial + side probe wand!)
$bmp = New-Canvas
for ($y = 9; $y -le 26; $y++) {
    for ($x = 5; $x -le 20; $x++) {
        $c = Shift (Col 228 176 22) $(if ($x -le 7) { 18 } elseif ($x -ge 18) { -22 } else { 0 })
        if ($y -ge 11 -and $y -le 18 -and $x -ge 7 -and $x -le 18) {
            # Dial window
            $c = if ($y -eq 11 -or $y -eq 18 -or $x -eq 7 -or $x -eq 18) { Col 32 36 44 }
                 elseif ($y -eq 13 -and $x -ge 14) { Col 239 68 68 }
                 else { Col 232 242 236 }
        } elseif ($y -ge 21 -and $y -le 24 -and ($x % 2 -eq 0)) {
            $c = Col 42 46 54 # speaker grille
        }
        $bmp.SetPixel($x, $y, $c)
    }
}
# Dial needle
for ($i = 0; $i -lt 5; $i++) { $bmp.SetPixel(12 + $i, 17 - $i, (Col 220 38 38)) }
# Black Geiger probe wand + cable on right
for ($y = 6; $y -le 20; $y++) {
    for ($x = 23; $x -le 26; $x++) {
        $bmp.SetPixel($x, $y, $(if ($x -eq 24) { Col 92 102 116 } else { Col 42 48 58 }))
    }
}
for ($x = 20; $x -le 24; $x++) { $bmp.SetPixel($x, 22, (Col 34 38 46)); $bmp.SetPixel($x, 23, (Col 34 38 46)) }
Save-Item $bmp "geiger_counter"

# Pocket Radiation Dosimeter (digital LCD pen/badge meter)
$bmp = New-Canvas
for ($y = 5; $y -le 26; $y++) {
    for ($x = 10; $x -le 21; $x++) {
        $c = Shift (Col 64 74 88) $(if ($x -le 12) { 18 } elseif ($x -ge 19) { -18 } else { 0 })
        if ($y -ge 8 -and $y -le 15 -and $x -ge 12 -and $x -le 19) {
            $c = if ($y -eq 11 -and ($x -eq 14 -or $x -eq 17)) { Col 18 46 28 } else { Col 138 226 146 }
        } elseif ($y -eq 20 -and ($x -eq 13 -or $x -eq 18)) {
            $c = Col 250 204 21
        }
        $bmp.SetPixel($x, $y, $c)
    }
}
Save-Item $bmp "radiation_dosimeter"

# Reactor Alignment Wrench (forged diagonal steel wrench with amber grip!)
$bmp = New-Canvas
for ($i = 0; $i -lt 18; $i++) {
    $x = 6 + $i; $y = 25 - $i
    for ($dy = -1; $dy -le 1; $dy++) {
        for ($dx = -1; $dx -le 1; $dx++) {
            $c = if ($i -lt 7) { Col 224 164 20 } else { Col 156 172 190 }
            if ($dx + $dy -lt 0) { $c = Shift $c 24 } elseif ($dx + $dy -gt 0) { $c = Shift $c -24 }
            $bmp.SetPixel($x + $dx, $y + $dy, $c)
        }
    }
}
# C-shaped wrench jaw at top-right
for ($y = 4; $y -le 11; $y++) {
    for ($x = 20; $x -le 27; $x++) {
        $d = [math]::Sqrt(($x - 23.5)*($x - 23.5) + ($y - 7.5)*($y - 7.5))
        if ($d -le 4.2 -and -not ($x -ge 24 -and $y -le 7)) {
            $bmp.SetPixel($x, $y, $(if ($d -lt 2.2) { Col 196 212 228 } else { Col 138 152 172 }))
        }
    }
}
Save-Item $bmp "reactor_wrench"

# Nuclear Engineer's Handbook (dark navy leather manual + gold trim + amber radiation trefoil emblem!)
$bmp = New-Canvas
for ($y = 4; $y -le 27; $y++) {
    for ($x = 6; $x -le 26; $x++) {
        $c = if ($x -le 9) { Col 22 30 46 }
             elseif ($y -ge 25) { Col 226 232 240 }
             elseif ($x -eq 10 -or $x -eq 25 -or $y -eq 5 -or $y -eq 24) { Col 234 176 22 }
             else { Col 34 48 74 }
        $bmp.SetPixel($x, $y, $c)
    }
}
# Gold radiation trefoil on cover
for ($y = 10; $y -le 20; $y++) {
    for ($x = 12; $x -le 23; $x++) {
        $dx = $x - 17.5; $dy = $y - 15.0; $d = [math]::Sqrt($dx*$dx + $dy*$dy)
        $a = [math]::Atan2($dy, $dx)
        if ($d -le 1.4) { $bmp.SetPixel($x, $y, (Col 250 204 21)) }
        elseif ($d -ge 2.2 -and $d -le 4.8 -and (((($a * 180.0 / [math]::PI) + 360.0) % 120.0) -lt 56.0)) {
            $bmp.SetPixel($x, $y, (Col 250 204 21))
        }
    }
}
Save-Item $bmp "nuclear_manual"

# RadAway IV Pouch (translucent medical saline bag with glowing orange chelating fluid!)
$bmp = New-Canvas
for ($y = 6; $y -le 25; $y++) {
    for ($x = 8; $x -le 23; $x++) {
        $border = ($x -eq 8 -or $x -eq 23 -or $y -eq 6 -or $y -eq 25)
        $c = if ($border) { Col 196 212 228 }
             elseif ($y -ge 12) { Shift (Col 245 142 36) $(if ($x -eq 11) { 38 } else { 0 }) }
             else { Col 218 232 244 }
        $bmp.SetPixel($x, $y, $c)
    }
}
# Red medical cross on pouch
for ($i = -2; $i -le 2; $i++) { $bmp.SetPixel(15 + $i, 16, (Col 220 38 38)); $bmp.SetPixel(15, 16 + $i, (Col 220 38 38)) }
# Hanging loop & bottom IV tube
for ($x = 14; $x -le 17; $x++) { $bmp.SetPixel($x, 4, (Col 186 198 214)); $bmp.SetPixel($x, 5, (Col 186 198 214)) }
for ($y = 26; $y -le 29; $y++) { $bmp.SetPixel(15, $y, (Col 196 212 228)); $bmp.SetPixel(16, $y, (Col 196 212 228)) }
Save-Item $bmp "radaway"

# Potassium Iodide Pills (silver medical blister pack with crisp white/blue capsules!)
$bmp = New-Canvas
for ($y = 7; $y -le 24; $y++) {
    for ($x = 6; $x -le 25; $x++) {
        $c = Shift (Col 182 194 208) $(if ($x -eq 6 -or $y -eq 7) { 26 } elseif ($x -eq 25 -or $y -eq 24) { -26 } else { 0 })
        $bmp.SetPixel($x, $y, $c)
    }
}
foreach ($py in @(10, 17)) {
    foreach ($px in @(9, 15, 21)) {
        for ($dy = 0; $dy -le 4; $dy++) {
            for ($dx = 0; $dx -le 2; $dx++) {
                $c = if ($dy -le 2) { Col 56 189 248 } else { Col 248 250 252 }
                $bmp.SetPixel($px + $dx, $py + $dy, $c)
            }
        }
    }
}
Save-Item $bmp "iodine_pills"

# 7. HAZMAT & HEAVY LEAD-LINED HAZMAT ARMOR ICONS (32x32 HD!)
function Make-ArmorSet($prefix, $suitDark, $suitBright, $visorCol, $trimCol) {
    # Helmet (hood + respirator visor)
    $bmp = New-Canvas
    for ($y = 5; $y -le 26; $y++) {
        for ($x = 6; $x -le 25; $x++) {
            $dx = ($x - 15.5) / 9.5; $dy = ($y - 15.5) / 10.5
            if ($dx*$dx + $dy*$dy -le 1.0) {
                $t = 1.0 - ($x - 6) / 20.0
                $c = LerpCol $suitDark $suitBright $t
                if ($y -ge 11 -and $y -le 17 -and $x -ge 9 -and $x -le 22) {
                    $c = if ($y -eq 11 -or $y -eq 17 -or $x -eq 9 -or $x -eq 22) { $trimCol }
                         elseif ($y -eq 12 -and $x -le 15) { Shift $visorCol 44 }
                         else { $visorCol }
                } elseif ($y -ge 20 -and $y -le 24 -and $x -ge 13 -and $x -le 18) {
                    $c = $trimCol # respirator filter canister
                }
                $bmp.SetPixel($x, $y, $c)
            }
        }
    }
    Save-Item $bmp "${prefix}_helmet"

    # Chestplate
    $bmp = New-Canvas
    for ($y = 5; $y -le 27; $y++) {
        for ($x = 4; $x -le 27; $x++) {
            $inTorso = ($x -ge 8 -and $x -le 23)
            $inSleeve = ($y -le 15)
            $inNeck = ($y -le 8 -and $x -ge 12 -and $x -le 19)
            if (($inTorso -or $inSleeve) -and -not $inNeck) {
                $t = 1.0 - [math]::Abs($x - 15.5) / 13.0
                $c = LerpCol $suitDark $suitBright $t
                if ($x -eq 15 -or $x -eq 16) { $c = $trimCol } # central zip seal
                if ($y -eq 22 -or $y -eq 23) { $c = $trimCol } # belt strap
                $bmp.SetPixel($x, $y, $c)
            }
        }
    }
    Save-Item $bmp "${prefix}_chestplate"

    # Leggings
    $bmp = New-Canvas
    for ($y = 5; $y -le 27; $y++) {
        for ($x = 7; $x -le 24; $x++) {
            $gap = ($y -ge 14 -and $x -ge 14 -and $x -le 17)
            if (-not $gap) {
                $t = 1.0 - [math]::Abs($x - 15.5) / 10.0
                $c = LerpCol $suitDark $suitBright $t
                if ($y -le 7 -or $y -eq 19) { $c = $trimCol }
                $bmp.SetPixel($x, $y, $c)
            }
        }
    }
    Save-Item $bmp "${prefix}_leggings"

    # Boots
    $bmp = New-Canvas
    for ($y = 11; $y -le 26; $y++) {
        for ($x = 4; $x -le 27; $x++) {
            $leftBoot  = ($x -ge 5 -and $x -le 13 -and ($y -ge 19 -or $x -ge 8))
            $rightBoot = ($x -ge 18 -and $x -le 26 -and ($y -ge 19 -or $x -le 23))
            if ($leftBoot -or $rightBoot) {
                $c = if ($y -ge 24) { $trimCol } else { LerpCol $suitDark $suitBright (1.0 - ($y - 11)/16.0) }
                $bmp.SetPixel($x, $y, $c)
            }
        }
    }
    Save-Item $bmp "${prefix}_boots"
}
Make-ArmorSet "hazmat"      (Col 196 144 14) (Col 250 214 48) (Col 56 189 248) (Col 36 40 48)
Make-ArmorSet "lead_hazmat" (Col 54 62 78)   (Col 124 138 164)(Col 245 158 11) (Col 28 32 40)

# =========================================================================
# 8. 10-NODE ADVANCEMENT PROGRESSION TREE (data/fissionworks/advancement/)
# =========================================================================
$advDir = Join-Path $data "advancement\fissionworks"
Ensure-Dir $advDir

function Add-Adv($id, $parent, $iconId, $triggerItem, $frame = "task", $isRoot = $false) {
    $display = [ordered]@{
        icon = @{ id = $iconId }
        title = @{ translate = "advancement.fissionworks.$id.title" }
        description = @{ translate = "advancement.fissionworks.$id.desc" }
        frame = $frame
        show_toast = $true
        announce_to_chat = ($frame -ne "task")
        hidden = $false
    }
    if ($isRoot) {
        $display["background"] = "fissionworks:textures/block/radiation_shield_concrete.png"
    }
    $obj = [ordered]@{
        display = $display
        criteria = @{
            has_item = @{
                trigger = "minecraft:inventory_changed"
                conditions = @{
                    items = @(@{ items = $triggerItem })
                }
            }
        }
    }
    if ($parent) { $obj["parent"] = "fissionworks:fissionworks/$parent" }
    Write-Json (Join-Path $advDir "$id.json") $obj
}

Add-Adv "root"            $null            "fissionworks:nuclear_manual"     "fissionworks:raw_uraninite"     "task"      $true
Add-Adv "hazmat"          "root"           "fissionworks:hazmat_helmet"      "fissionworks:hazmat_chestplate" "task"      $false
Add-Adv "yellowcake"      "root"           "fissionworks:yellowcake_dust"    "fissionworks:yellowcake_dust"   "task"      $false
Add-Adv "centrifuge"      "yellowcake"     "fissionworks:gas_centrifuge"     "fissionworks:gas_centrifuge"    "task"      $false
Add-Adv "first_fuel_rod"  "centrifuge"     "fissionworks:fuel_rod_leu_235"   "fissionworks:fuel_rod_leu_235"  "goal"      $false
Add-Adv "rbmk_console"    "first_fuel_rod" "fissionworks:rbmk_console"       "fissionworks:rbmk_console"      "goal"      $false
Add-Adv "steam_power"     "rbmk_console"   "fissionworks:steam_turbine"      "fissionworks:steam_turbine"     "task"      $false
Add-Adv "purex"            "rbmk_console"     "fissionworks:plutonium_239_dust" "fissionworks:plutonium_239_dust" "challenge" $false
Add-Adv "tritium_breeding" "rbmk_console"     "fissionworks:tritium_capsule"    "fissionworks:tritium_capsule"    "goal"      $false
Add-Adv "tokamak"          "tritium_breeding" "fissionworks:tokamak_core"       "fissionworks:tokamak_core"       "challenge" $false

# =========================================================================
# 9. MERGE v0.4.0 EN + RU TRANSLATIONS (SUBTITLES + ADVANCEMENTS)
# =========================================================================
$enPath = Join-Path $assets "lang\en_us.json"
$ruPath = Join-Path $assets "lang\ru_ru.json"
$enObj = [System.IO.File]::ReadAllText($enPath, $utf8NoBom) | ConvertFrom-Json
$ruObj = [System.IO.File]::ReadAllText($ruPath, $utf8NoBom) | ConvertFrom-Json

$en = [ordered]@{}
foreach ($p in $enObj.PSObject.Properties) { $en[$p.Name] = $p.Value }
$ru = [ordered]@{}
foreach ($p in $ruObj.PSObject.Properties) { $ru[$p.Name] = $p.Value }

$enAdd = [ordered]@{
    "subtitles.fissionworks.geiger_click"   = "Geiger counter clicks"
    "subtitles.fissionworks.az5_alarm"      = "AZ-5 SCRAM engaged"
    "subtitles.fissionworks.meltdown_siren" = "Reactor critical overheat alarm"
    "subtitles.fissionworks.tokamak_ignite" = "Tokamak plasma ignites"
    "subtitles.fissionworks.tokamak_hum"    = "Tokamak magnetic field hums"
    "subtitles.fissionworks.turbine_hum"    = "Steam turbine whirs"

    "advancement.fissionworks.root.title"            = "Fissionworks: Nuclear Age"
    "advancement.fissionworks.root.desc"             = "Mine Raw Uraninite and begin your nuclear engineering journey"
    "advancement.fissionworks.hazmat.title"          = "Safety First"
    "advancement.fissionworks.hazmat.desc"           = "Craft a Hazmat Chestplate to shield yourself from RAD exposure"
    "advancement.fissionworks.yellowcake.title"      = "Yellowcake Refining"
    "advancement.fissionworks.yellowcake.desc"       = "Process Uraninite into Yellowcake in the Chemical Converter"
    "advancement.fissionworks.centrifuge.title"      = "Cascade Enrichment"
    "advancement.fissionworks.centrifuge.desc"       = "Build a Gas Centrifuge to enrich UF6 gas into reactor-grade U-235"
    "advancement.fissionworks.first_fuel_rod.title"  = "Loaded and Ready"
    "advancement.fissionworks.first_fuel_rod.desc"   = "Assemble your first LEU-235 Nuclear Fuel Rod"
    "advancement.fissionworks.rbmk_console.title"    = "Control Room"
    "advancement.fissionworks.rbmk_console.desc"     = "Build an RBMK Control Console with live 7x7 heatmap and AZ-5 SCRAM"
    "advancement.fissionworks.steam_power.title"     = "Boiling Point"
    "advancement.fissionworks.steam_power.desc"      = "Construct an Industrial Steam Turbine to turn RBMK steam into FE"
    "advancement.fissionworks.purex.title"           = "Closed Fuel Cycle"
    "advancement.fissionworks.purex.desc"            = "Extract Plutonium-239 from Spent Fuel via PUREX reprocessing"
    "advancement.fissionworks.tritium_breeding.title"= "Neutron Alchemy"
    "advancement.fissionworks.tritium_breeding.desc" = "Irradiate a Lithium-6 Target Rod inside an RBMK to breed Tritium"
    "advancement.fissionworks.tokamak.title"         = "Star in a Jar"
    "advancement.fissionworks.tokamak.desc"          = "Build the Tier 2 Tokamak Fusion Reactor Core"
}

$ruAdd = [ordered]@{
    "subtitles.fissionworks.geiger_click"   = "Треск счётчика Гейгера"
    "subtitles.fissionworks.az5_alarm"      = "Аварийный сброс АЗ-5"
    "subtitles.fissionworks.meltdown_siren" = "Сирена перегрева реактора"
    "subtitles.fissionworks.tokamak_ignite" = "Зажигание плазмы Токамака"
    "subtitles.fissionworks.tokamak_hum"    = "Гул магнитного поля Токамака"
    "subtitles.fissionworks.turbine_hum"    = "Работа паровой турбины"

    "advancement.fissionworks.root.title"            = "Fissionworks: Атомный век"
    "advancement.fissionworks.root.desc"             = "Добудь рудный уранинит и начни путь инженера-ядерщика"
    "advancement.fissionworks.hazmat.title"          = "Техника безопасности"
    "advancement.fissionworks.hazmat.desc"           = "Создай куртку химзащиты для защиты от радиации"
    "advancement.fissionworks.yellowcake.title"      = "Жёлтый кек"
    "advancement.fissionworks.yellowcake.desc"       = "Переработай уранинит в жёлтый кек в Химконвертере"
    "advancement.fissionworks.centrifuge.title"      = "Каскадное обогащение"
    "advancement.fissionworks.centrifuge.desc"       = "Построй Газовую центрифугу для обогащения UF6 до U-235"
    "advancement.fissionworks.first_fuel_rod.title"  = "Топливо загружено"
    "advancement.fissionworks.first_fuel_rod.desc"   = "Собери свой первый ТВЭЛ НОУ-235 в Сборщике ТВЭЛов"
    "advancement.fissionworks.rbmk_console.title"    = "Блочный щит управления"
    "advancement.fissionworks.rbmk_console.desc"     = "Создай Пульт управления РБМК с теплокартой 7x7 и кнопкой АЗ-5"
    "advancement.fissionworks.steam_power.title"     = "Точка кипения"
    "advancement.fissionworks.steam_power.desc"      = "Построй Промышленную паровую турбину для выработки FE из пара РБМК"
    "advancement.fissionworks.purex.title"           = "Замкнутый топливный цикл"
    "advancement.fissionworks.purex.desc"            = "Извлеки Плутоний-239 из ОЯТ методом PUREX-переработки"
    "advancement.fissionworks.tritium_breeding.title"= "Нейтронная алхимия"
    "advancement.fissionworks.tritium_breeding.desc" = "Облучи мишенный стержень лития-6 в РБМК и получи Тритий"
    "advancement.fissionworks.tokamak.title"         = "Звезда в банке"
    "advancement.fissionworks.tokamak.desc"          = "Создай Ядро термоядерного Токамака (Tier 2)"
}

foreach ($k in $enAdd.Keys) { $en[$k] = $enAdd[$k] }
foreach ($k in $ruAdd.Keys) { $ru[$k] = $ruAdd[$k] }

[System.IO.File]::WriteAllText($enPath, ($en | ConvertTo-Json -Depth 4), $utf8NoBom)
[System.IO.File]::WriteAllText($ruPath, ($ru | ConvertTo-Json -Depth 4), $utf8NoBom)

Write-Host "Generated 71 HD 32x32 item icons, 10 advancements, and $($en.Count) EN / $($ru.Count) RU lang keys!" -ForegroundColor Green
