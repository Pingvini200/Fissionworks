<#
.SYNOPSIS
    Fissionworks v0.3.0 Visual Overhaul Generator:
    - Upgrades all 40+ block textures to crisp 32x32 HD industrial pixel art (riveted steel,
      brushed metal grain, machined bezels, recessed details, crystalline ores).
    - Generates 5 smooth 4-frame animated textures (.png.mcmeta): Cherenkov Fuel Rod,
      Tokamak Plasma Core, Superconducting Magnet Coils, Molten Corium, and Console CRT.
    - Generates authentic multi-part 3D industrial block models for all RBMK columns,
      sloped RBMK Console (with FACING), Centrifuge, Steam Turbine, Hyperbolic Cooling Tower,
      Chemical Converter, Fuel Assembler, Decontaminator, Waste Cask, Fusion Magnet & Tokamak Core.
#>
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing

$root = Split-Path -Parent $PSScriptRoot
$assets = Join-Path $root "src\main\resources\assets\fissionworks"
$texBlock = Join-Path $assets "textures\block"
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
function Save-Png($bmp, $path) {
    Ensure-Dir (Split-Path -Parent $path)
    $bmp.Save($path, [System.Drawing.Imaging.ImageFormat]::Png)
    $bmp.Dispose()
}
function HashNoise($x, $y, $seed) {
    $n = ($x * 374761393 + $y * 668265263 + $seed * 1442695041) -band 0x7fffffff
    $n = ($n -bxor ($n -shr 13)) * 1274126177
    $n = ($n -bxor ($n -shr 16)) -band 255
    return ($n / 255.0) - 0.5
}

# Draws a 32x32 riveted, brushed-steel industrial plate with bevels, corner bolts & optional hazard bar
function Draw-SteelPlate($bmp, $yOff, $baseCol, $seed, $rivets = $true, $hazardBottom = $false, $seamGrid = $false) {
    for ($y = 0; $y -lt 32; $y++) {
        for ($x = 0; $x -lt 32; $x++) {
            $grain = [int]((HashNoise ($x/2) $y $seed) * 14 + (HashNoise $x $y ($seed + 17)) * 8)
            $c = Shift $baseCol $grain

            # Crisp 3D bevel frame
            if ($x -eq 0 -or $y -eq 0 -or $x -eq 31 -or $y -eq 31) {
                $c = Shift $baseCol -34
            } elseif ($x -eq 1 -or $y -eq 1) {
                $c = Shift $baseCol 22
            } elseif ($x -eq 30 -or $y -eq 30) {
                $c = Shift $baseCol -20
            } elseif ($x -eq 2 -or $y -eq 2 -or $x -eq 29 -or $y -eq 29) {
                $c = Shift $baseCol -10
            }

            if ($seamGrid -and ($x -eq 15 -or $x -eq 16 -or $y -eq 15 -or $y -eq 16)) {
                $c = if ($x -eq 15 -or $y -eq 15) { Shift $c -24 } else { Shift $c 12 }
            }

            if ($hazardBottom -and $y -ge 25 -and $y -le 29 -and $x -ge 2 -and $x -le 29) {
                $stripe = (($x + $y) % 8) -lt 4
                $c = if ($stripe) { Shift (Col 228 174 16) $grain } else { Shift (Col 26 28 34) ($grain / 2) }
                if ($y -eq 25 -or $y -eq 29) { $c = Shift $c -28 }
            }
            $bmp.SetPixel($x, $yOff + $y, $c)
        }
    }

    if ($rivets) {
        $pts = @(@(4,4), @(26,4), @(4,26), @(26,26))
        if ($hazardBottom) { $pts = @(@(4,4), @(26,4), @(4,22), @(26,22)) }
        foreach ($p in $pts) {
            $rx = $p[0]; $ry = $p[1]
            $bmp.SetPixel($rx,   $yOff + $ry,   (Shift $baseCol 42))
            $bmp.SetPixel($rx+1, $yOff + $ry,   (Shift $baseCol 12))
            $bmp.SetPixel($rx,   $yOff + $ry+1, (Shift $baseCol -8))
            $bmp.SetPixel($rx+1, $yOff + $ry+1, (Shift $baseCol -40))
        }
    }
}

# Draws a circular machined recess + radial plug in the center of a 32x32 RBMK deck cap
function Draw-RbmkCap($bmp, $yOff, $plateCol, $ringCol, $coreCol, $coreGlowCol, $seed, $style = "standard", $glowPulse = 0.0) {
    Draw-SteelPlate $bmp $yOff $plateCol $seed $true $false $false
    $cx = 15.5; $cy = 15.5

    for ($y = 3; $y -le 28; $y++) {
        for ($x = 3; $x -le 28; $x++) {
            $dx = $x - $cx; $dy = $y - $cy
            $dist = [math]::Sqrt($dx*$dx + $dy*$dy)
            $ang = [math]::Atan2($dy, $dx)
            $n = [int]((HashNoise $x $y ($seed + 91)) * 10)

            if ($dist -le 11.6 -and $dist -ge 9.8) {
                # Outer recessed shadow groove
                $shade = if ($dx + $dy -lt 0) { -30 } else { 18 }
                $bmp.SetPixel($x, $yOff + $y, (Shift $ringCol ($shade + $n)))
            } elseif ($dist -lt 9.8 -and $dist -ge 7.0) {
                # Heavy bolted pressure flange ring
                $c = Shift $ringCol ($n + $(if ($dx + $dy -lt 0) { 14 } else { -12 }))
                # 8 flange bolt dimples around ring
                $boltAngle = ([math]::Abs((($ang + [math]::PI) % ([math]::PI / 4)) - ([math]::PI / 8)))
                if ($dist -ge 7.8 -and $dist -le 9.0 -and $boltAngle -lt 0.14) {
                    $c = Shift $ringCol -36
                }
                $bmp.SetPixel($x, $yOff + $y, $c)
            } elseif ($dist -lt 7.0) {
                # Inner functional core window / plug
                if ($style -eq "cherenkov") {
                    $t = [math]::Max(0.0, 1.0 - ($dist / 6.8))
                    $pCol = LerpCol $coreCol $coreGlowCol ([math]::Min(1.0, $t * (0.85 + $glowPulse * 0.35)))
                    if ($dist -gt 5.8) { $pCol = Shift $pCol -45 }
                    $bmp.SetPixel($x, $yOff + $y, $pCol)
                } elseif ($style -eq "graphite") {
                    # Hex/grid graphite cooling channel blocks
                    $grid = (($x % 3) -eq 0 -or ($y % 3) -eq 0)
                    $c = if ($grid) { Shift $coreCol -20 } else { Shift $coreCol ($n + 8) }
                    if ($dist -gt 6.1) { $c = Shift $c -24 }
                    $bmp.SetPixel($x, $yOff + $y, $c)
                } elseif ($style -eq "boiler") {
                    # Brass steam port + cyan water gauge center
                    if ($dist -gt 4.6) {
                        $c = Shift (Col 186 138 66) ($n + $(if ($dx + $dy -lt 0) { 24 } else { -20 }))
                    } else {
                        $t = 1.0 - ($dist / 4.6)
                        $c = LerpCol $coreCol $coreGlowCol $t
                    }
                    $bmp.SetPixel($x, $yOff + $y, $c)
                } elseif ($style -eq "reflector") {
                    # Machined radial titanium-beryllium facets
                    $rib = ([math]::Abs($dx) -lt 1.1 -or [math]::Abs($dy) -lt 1.1)
                    $c = if ($rib) { Shift $coreGlowCol 16 } else { Shift $coreCol ($n + $(if ($dx * $dy -gt 0) { 12 } else { -8 })) }
                    $bmp.SetPixel($x, $yOff + $y, $c)
                } elseif ($style -eq "absorber") {
                    # Slatted matte-black boron damper grille
                    $slat = ($y % 2 -eq 0)
                    $c = if ($slat) { Shift $coreCol -18 } else { Shift $coreCol 10 }
                    if ([math]::Abs($dx) -lt 1.0) { $c = Shift $ringCol -10 }
                    $bmp.SetPixel($x, $yOff + $y, $c)
                } elseif ($style -eq "control") {
                    # Black/amber hazard ring around hydraulic shaft socket
                    if ($dist -gt 4.8) {
                        $stripe = (($x + $y) % 4) -lt 2
                        $c = if ($stripe) { Col 220 165 18 } else { Col 24 26 32 }
                    } else {
                        $c = Shift $coreCol ($n - 10)
                    }
                    $bmp.SetPixel($x, $yOff + $y, $c)
                } else {
                    # Inactive fuel plug: dark recessed tungsten plug with copper clamp
                    $t = 1.0 - ($dist / 7.0)
                    $c = LerpCol (Shift $coreCol -20) $coreGlowCol ($t * 0.7)
                    if ([math]::Abs($dx) -lt 1.0 -and [math]::Abs($dy) -lt 4.5) { $c = Shift $ringCol 18 }
                    $bmp.SetPixel($x, $yOff + $y, $c)
                }
            }
        }
    }
}

# =========================================================================
# 1. RBMK HEAVY INDUSTRIAL 32x32 TEXTURES (INCLUDING ANIMATED CHERENKOV!)
# =========================================================================

# Shared riveted heavy biological shield side texture
$bmp = New-Object System.Drawing.Bitmap 32, 32
Draw-SteelPlate $bmp 0 (Col 58 65 78) 101 $true $false $false
# Add recessed vertical coolant ribs on sides
for ($y = 6; $y -le 25; $y++) {
    foreach ($rx in @(9, 15, 21)) {
        $bmp.SetPixel($rx, $y, (Col 36 42 52))
        $bmp.SetPixel($rx+1, $y, (Col 78 86 102))
    }
}
Save-Png $bmp "$texBlock\rbmk_side.png"

# Inactive Fuel Rod Top (Heavy bolted tungsten/copper cap)
$bmp = New-Object System.Drawing.Bitmap 32, 32
Draw-RbmkCap $bmp 0 (Col 64 72 86) (Col 96 106 122) (Col 46 54 68) (Col 120 134 152) 102 "inactive"
Save-Png $bmp "$texBlock\rbmk_fuel_rod_top.png"

# ACTIVE Fuel Rod Top — 4-frame ANIMATED pulsing Cherenkov cyan glow!
$bmp = New-Object System.Drawing.Bitmap 32, 128
$pulses = @(0.0, 0.55, 1.0, 0.45)
for ($f = 0; $f -lt 4; $f++) {
    Draw-RbmkCap $bmp ($f * 32) (Col 48 64 86) (Col 72 104 134) (Col 8 118 196) (Col 148 248 255) 103 "cherenkov" $pulses[$f]
}
Save-Png $bmp "$texBlock\rbmk_fuel_rod_active_top.png"
Write-Json "$texBlock\rbmk_fuel_rod_active_top.png.mcmeta" @{ animation = @{ interpolate = $true; frametime = 5 } }

# Graphite Moderator Top
$bmp = New-Object System.Drawing.Bitmap 32, 32
Draw-RbmkCap $bmp 0 (Col 56 60 70) (Col 82 88 100) (Col 34 38 46) (Col 52 58 68) 104 "graphite"
Save-Png $bmp "$texBlock\rbmk_moderator_top.png"

# Control Rod Base Cap Top
$bmp = New-Object System.Drawing.Bitmap 32, 32
Draw-RbmkCap $bmp 0 (Col 62 66 76) (Col 94 98 110) (Col 28 32 40) (Col 48 54 64) 105 "control"
Save-Png $bmp "$texBlock\rbmk_control_rod_top.png"

# Control Rod Hydraulic Piston (Brushed dark tungsten steel + crisp black/amber hazard stripe band!)
$bmp = New-Object System.Drawing.Bitmap 32, 32
Draw-SteelPlate $bmp 0 (Col 72 78 90) 106 $false $true $false
# Machined horizontal hydraulic grooves
for ($y = 4; $y -le 21; $y += 4) {
    for ($x = 2; $x -le 29; $x++) {
        $bmp.SetPixel($x, $y, (Col 42 46 54))
        $bmp.SetPixel($x, $y+1, (Col 96 104 118))
    }
}
Save-Png $bmp "$texBlock\rbmk_control_piston.png"

# Reflector Top (Machined Titanium/Beryllium)
$bmp = New-Object System.Drawing.Bitmap 32, 32
Draw-RbmkCap $bmp 0 (Col 82 90 108) (Col 124 136 158) (Col 158 174 198) (Col 214 226 244) 107 "reflector"
Save-Png $bmp "$texBlock\rbmk_reflector_top.png"

# Steam Boiler Top (Stainless steel + brass manifold + cyan steam glass)
$bmp = New-Object System.Drawing.Bitmap 32, 32
Draw-RbmkCap $bmp 0 (Col 66 76 88) (Col 104 118 132) (Col 14 148 164) (Col 128 242 252) 108 "boiler"
Save-Png $bmp "$texBlock\rbmk_boiler_top.png"

# Boron Absorber Top
$bmp = New-Object System.Drawing.Bitmap 32, 32
Draw-RbmkCap $bmp 0 (Col 52 56 64) (Col 76 82 92) (Col 26 30 36) (Col 46 52 60) 109 "absorber"
Save-Png $bmp "$texBlock\rbmk_absorber_top.png"

# AZ-5 Guarded Red Mushroom Button
$bmp = New-Object System.Drawing.Bitmap 32, 32
Draw-SteelPlate $bmp 0 (Col 186 24 24) 110 $false $false $false
for ($y = 4; $y -le 27; $y++) {
    for ($x = 4; $x -le 27; $x++) {
        $d = [math]::Sqrt(($x - 15.5)*($x - 15.5) + ($y - 15.5)*($y - 15.5))
        if ($d -lt 10) {
            $t = 1.0 - ($d / 10.0)
            $bmp.SetPixel($x, $y, (LerpCol (Col 175 18 18) (Col 255 110 96) ($t * 0.85)))
        }
    }
}
Save-Png $bmp "$texBlock\az5_red.png"

# RBMK Console Deck + Animated CRT Oscilloscope Monitor!
$bmp = New-Object System.Drawing.Bitmap 32, 32
Draw-SteelPlate $bmp 0 (Col 48 56 68) 111 $true $false $false
# Row of colored indicator LEDs & switches
$leds = @((Col 34 197 94),(Col 34 197 94),(Col 250 204 21),(Col 56 189 248),(Col 239 68 68))
for ($i = 0; $i -lt 5; $i++) {
    $lx = 4 + $i * 5
    for ($dy = 0; $dy -lt 3; $dy++) {
        for ($dx = 0; $dx -lt 3; $dx++) {
            $bmp.SetPixel($lx + $dx, 6 + $dy, $(if ($dx -eq 1 -and $dy -eq 1) { Shift $leds[$i] 40 } else { Shift $leds[$i] -30 }))
        }
    }
}
# Tactile switch bank
for ($y = 14; $y -le 25; $y += 4) {
    for ($x = 4; $x -le 27; $x += 4) {
        $bmp.SetPixel($x, $y, (Col 24 28 36))
        $bmp.SetPixel($x+1, $y, (Col 120 132 148))
        $bmp.SetPixel($x+1, $y+1, (Col 76 86 102))
    }
}
Save-Png $bmp "$texBlock\rbmk_console.png"

# Animated CRT Monitor Screen (4 frames, 32x128)
$bmp = New-Object System.Drawing.Bitmap 32, 128
for ($f = 0; $f -lt 4; $f++) {
    $yOff = $f * 32
    Draw-SteelPlate $bmp $yOff (Col 42 48 58) 112 $false $false $false
    # Recessed dark CRT bezel (x: 3..28, y: 4..25)
    for ($y = 4; $y -le 25; $y++) {
        for ($x = 3; $x -le 28; $x++) {
            $scan = if ($y % 2 -eq 0) { -5 } else { 4 }
            $c = Col (8 + $scan) (24 + $scan) (32 + $scan)
            if ($x -eq 3 -or $x -eq 28 -or $y -eq 4 -or $y -eq 25) { $c = Col 16 20 26 }
            $bmp.SetPixel($x, $yOff + $y, $c)
        }
    }
    # Live glowing green/cyan sine oscilloscope wave shifting across frames
    for ($x = 5; $x -le 26; $x++) {
        $wy = [int](14.5 + [math]::Sin(($x * 0.45) + ($f * 1.57)) * 4.5)
        $bmp.SetPixel($x, $yOff + $wy, (Col 74 248 168))
        if ($wy -gt 5) { $bmp.SetPixel($x, $yOff + $wy - 1, (Col 22 140 96)) }
    }
    # Tiny bar-graph telemetry at bottom of CRT
    for ($i = 0; $i -lt 5; $i++) {
        $bx = 6 + $i * 4
        $bh = 2 + (($i + $f) % 4)
        for ($k = 0; $k -lt $bh; $k++) {
            $bc = if ($k -ge 3) { Col 250 204 21 } else { Col 56 210 248 }
            $bmp.SetPixel($bx, $yOff + 23 - $k, $bc)
            $bmp.SetPixel($bx+1, $yOff + 23 - $k, $bc)
        }
    }
}
Save-Png $bmp "$texBlock\rbmk_console_screen.png"
Write-Json "$texBlock\rbmk_console_screen.png.mcmeta" @{ animation = @{ interpolate = $false; frametime = 6 } }

# =========================================================================
# 2. INDUSTRIAL MACHINES & TOKAMAK FUSION 32x32 HD TEXTURES
# =========================================================================

# Chemical Converter (Steel + green/cyan chemical sight glass + hazard trim)
$bmp = New-Object System.Drawing.Bitmap 32, 32
Draw-SteelPlate $bmp 0 (Col 64 76 86) 201 $true $true $false
for ($y = 6; $y -le 21; $y++) {
    for ($x = 10; $x -le 21; $x++) {
        $border = ($x -eq 10 -or $x -eq 21 -or $y -eq 6 -or $y -eq 21)
        $c = if ($border) { Col 32 40 48 }
             elseif ($y -ge 12) { Shift (Col 132 214 54) $(if ($x -eq 13) { 36 } else { 0 }) }
             else { Col 28 46 56 }
        $bmp.SetPixel($x, $y, $c)
    }
}
Save-Png $bmp "$texBlock\chemical_converter.png"

# Gas Centrifuge (Brushed aerospace aluminum rotor drum + blue/green UF6 gauge rings)
$bmp = New-Object System.Drawing.Bitmap 32, 32
Draw-SteelPlate $bmp 0 (Col 126 138 152) 202 $false $false $false
for ($y = 3; $y -le 28; $y++) {
    for ($x = 2; $x -le 29; $x++) {
        # Cylindrical horizontal lighting gradient!
        $cyl = [int]([math]::Sin(($x / 31.0) * [math]::PI) * 34 - 16)
        $n = [int]((HashNoise $x $y 203) * 8)
        $c = Shift (Col 122 134 148) ($cyl + $n)
        if ($y -eq 9 -or $y -eq 10 -or $y -eq 21 -or $y -eq 22) {
            $c = Shift (Col 52 62 76) $cyl
        } elseif ($y -eq 15 -or $y -eq 16) {
            $c = Shift (Col 158 226 62) ($cyl / 2)
        }
        $bmp.SetPixel($x, $y, $c)
    }
}
Save-Png $bmp "$texBlock\gas_centrifuge.png"

# Fuel Assembler (Precision industrial gantry console)
$bmp = New-Object System.Drawing.Bitmap 32, 32
Draw-SteelPlate $bmp 0 (Col 68 74 88) 204 $true $true $false
for ($y = 8; $y -le 20; $y++) {
    for ($x = 6; $x -le 25; $x++) {
        $c = if ($y -eq 8 -or $y -eq 20 -or $x -eq 6 -or $x -eq 25) { Col 32 36 44 }
             elseif ($y -eq 14) { Col 56 218 248 }
             else { Col 42 48 58 }
        $bmp.SetPixel($x, $y, $c)
    }
}
Save-Png $bmp "$texBlock\fuel_assembler.png"

# Industrial Steam Turbine (Ribbed steel housing + copper stator winding stripes)
$bmp = New-Object System.Drawing.Bitmap 32, 32
Draw-SteelPlate $bmp 0 (Col 76 82 94) 205 $true $false $false
for ($y = 4; $y -le 27; $y++) {
    for ($x = 4; $x -le 27; $x++) {
        $cyl = [int]([math]::Sin(($y / 31.0) * [math]::PI) * 28 - 14)
        $rib = ($x % 6 -eq 0 -or $x % 6 -eq 1)
        $copper = ($x % 6 -eq 3 -or $x % 6 -eq 4)
        $c = if ($rib) { Shift (Col 52 58 68) $cyl }
             elseif ($copper) { Shift (Col 196 118 56) $cyl }
             else { Shift (Col 96 104 118) $cyl }
        $bmp.SetPixel($x, $y, $c)
    }
}
Save-Png $bmp "$texBlock\steam_turbine.png"

# Hyperbolic Cooling Tower (Weathered reinforced concrete panels with subtle formwork seams)
$bmp = New-Object System.Drawing.Bitmap 32, 32
for ($y = 0; $y -lt 32; $y++) {
    for ($x = 0; $x -lt 32; $x++) {
        $n = [int]((HashNoise $x $y 206) * 18 + (HashNoise ($x/3) ($y/3) 207) * 12)
        $c = Shift (Col 148 152 156) $n
        if ($y % 8 -eq 0) { $c = Shift $c -20 }
        elseif ($y % 8 -eq 1) { $c = Shift $c 10 }
        if ($x % 16 -eq 0) { $c = Shift $c -16 }
        $bmp.SetPixel($x, $y, $c)
    }
}
Save-Png $bmp "$texBlock\cooling_tower.png"

# Decontaminator (HEPA Scrubber grille + glowing cyan ion-purifier core)
$bmp = New-Object System.Drawing.Bitmap 32, 32
Draw-SteelPlate $bmp 0 (Col 64 78 92) 208 $true $false $false
for ($y = 6; $y -le 25; $y++) {
    for ($x = 6; $x -le 25; $x++) {
        $grille = ($y % 3 -eq 0)
        $c = if ($grille) { Col 38 46 56 }
             else { LerpCol (Col 14 156 196) (Col 120 244 255) (1.0 - [math]::Abs($x - 15.5) / 14.0) }
        $bmp.SetPixel($x, $y, $c)
    }
}
Save-Png $bmp "$texBlock\decontaminator.png"

# Waste Cask (Heavy Yellow/Black Radiation Shielded Dry-Cask with lead cooling ribs)
$bmp = New-Object System.Drawing.Bitmap 32, 32
Draw-SteelPlate $bmp 0 (Col 196 152 24) 209 $true $true $false
# Central black radiation trefoil badge
$cx = 15.5; $cy = 13.0
for ($y = 6; $y -le 20; $y++) {
    for ($x = 8; $x -le 23; $x++) {
        $dx = $x - $cx; $dy = $y - $cy
        $d = [math]::Sqrt($dx*$dx + $dy*$dy)
        $a = [math]::Atan2($dy, $dx)
        if ($d -le 1.8) { $bmp.SetPixel($x, $y, (Col 24 24 28)) }
        elseif ($d -ge 2.8 -and $d -le 6.4) {
            $deg = (($a * 180.0 / [math]::PI) + 360.0) % 120.0
            if ($deg -lt 58.0) { $bmp.SetPixel($x, $y, (Col 24 24 28)) }
        }
    }
}
Save-Png $bmp "$texBlock\waste_cask.png"

# Lead Crate (Dark heavy bolted lead-lined military isotope crate)
$bmp = New-Object System.Drawing.Bitmap 32, 32
Draw-SteelPlate $bmp 0 (Col 62 66 80) 210 $true $false $true
# Yellow center stencil strip
for ($y = 13; $y -le 18; $y++) {
    for ($x = 6; $x -le 25; $x++) {
        $c = if ($y -eq 13 -or $y -eq 18 -or $x -eq 6 -or $x -eq 25) { Col 32 36 44 }
             elseif (($x + $y) % 4 -lt 2) { Col 218 168 22 } else { Col 28 30 36 }
        $bmp.SetPixel($x, $y, $c)
    }
}
Save-Png $bmp "$texBlock\lead_crate.png"

# Fusion Containment Casing (Heavy aerospace titanium-indigo armor plate)
$bmp = New-Object System.Drawing.Bitmap 32, 32
Draw-SteelPlate $bmp 0 (Col 52 56 82) 211 $true $true $true
Save-Png $bmp "$texBlock\fusion_casing.png"

# Superconducting Magnet Coil — 4-frame ANIMATED cryo-blue current bands!
$bmp = New-Object System.Drawing.Bitmap 32, 128
for ($f = 0; $f -lt 4; $f++) {
    $yOff = $f * 32
    Draw-SteelPlate $bmp $yOff (Col 46 48 82) 212 $true $false $false
    for ($y = 5; $y -le 26; $y++) {
        for ($x = 4; $x -le 27; $x++) {
            $band = ($y -ge 8 -and $y -le 11) -or ($y -ge 14 -and $y -le 17) -or ($y -ge 20 -and $y -le 23)
            if ($band) {
                $wave = 0.5 + 0.5 * [math]::Sin(($x * 0.35) - ($f * 1.57))
                $c = LerpCol (Col 58 96 226) (Col 124 238 255) $wave
                $bmp.SetPixel($x, $yOff + $y, $c)
            } elseif ($x -eq 4 -or $x -eq 27) {
                $bmp.SetPixel($x, $yOff + $y, (Col 26 28 44))
            }
        }
    }
}
Save-Png $bmp "$texBlock\fusion_magnet.png"
Write-Json "$texBlock\fusion_magnet.png.mcmeta" @{ animation = @{ interpolate = $true; frametime = 4 } }

# Tokamak Core — 4-frame ANIMATED glowing magenta-violet star-plasma containment!
$bmp = New-Object System.Drawing.Bitmap 32, 128
for ($f = 0; $f -lt 4; $f++) {
    $yOff = $f * 32
    Draw-SteelPlate $bmp $yOff (Col 42 34 74) 213 $false $false $false
    $p = @(0.2, 0.7, 1.0, 0.55)[$f]
    for ($y = 3; $y -le 28; $y++) {
        for ($x = 3; $x -le 28; $x++) {
            $dx = $x - 15.5; $dy = $y - 15.5
            $d = [math]::Sqrt($dx*$dx + $dy*$dy)
            if ($d -le 11.5) {
                $t = [math]::Max(0.0, 1.0 - ($d / 11.5))
                $c = LerpCol (Col 126 34 206) (Col 255 186 255) ([math]::Min(1.0, $t * (0.75 + $p * 0.4)))
                # Subtle energy rings
                if ([math]::Abs($d - (5.0 + $f * 1.2)) -lt 1.0) { $c = Shift $c 36 }
                $bmp.SetPixel($x, $yOff + $y, $c)
            }
        }
    }
}
Save-Png $bmp "$texBlock\tokamak_core.png"
Write-Json "$texBlock\tokamak_core.png.mcmeta" @{ animation = @{ interpolate = $true; frametime = 4 } }

# Corium Block — 4-frame ANIMATED molten radioactive lava-slag!
$bmp = New-Object System.Drawing.Bitmap 32, 128
for ($f = 0; $f -lt 4; $f++) {
    $yOff = $f * 32
    $p = @(0.0, 0.5, 1.0, 0.5)[$f]
    for ($y = 0; $y -lt 32; $y++) {
        for ($x = 0; $x -lt 32; $x++) {
            $v1 = [math]::Sin($x * 0.35 + $y * 0.25) * [math]::Cos($y * 0.4 - $x * 0.2)
            $n = HashNoise $x $y 214
            $heat = $v1 + $n * 0.55
            if ($heat -gt 0.22) {
                $t = [math]::Min(1.0, ($heat - 0.22) * 1.6 + $p * 0.25)
                $c = LerpCol (Col 220 72 12) (Col 255 232 96) $t
            } else {
                $c = Shift (Col 48 34 32) ([int]($n * 24))
            }
            $bmp.SetPixel($x, $yOff + $y, $c)
        }
    }
}
Save-Png $bmp "$texBlock\corium_block.png"
Write-Json "$texBlock\corium_block.png.mcmeta" @{ animation = @{ interpolate = $true; frametime = 6 } }

# =========================================================================
# 3. STRUCTURAL METAL BLOCKS & CRYSTALLINE 32x32 ORES
# =========================================================================

$structBlocks = @(
    @("lead_block",                (Col 74 78 96),   301, $true,  $false, $true),
    @("zircaloy_block",            (Col 148 164 180),302, $true,  $false, $true),
    @("nuclear_graphite_block",    (Col 40 44 52),   303, $false, $false, $true),
    @("depleted_uranium_block",    (Col 68 86 64),   304, $true,  $true,  $true)
)
foreach ($sb in $structBlocks) {
    $bmp = New-Object System.Drawing.Bitmap 32, 32
    Draw-SteelPlate $bmp 0 $sb[1] $sb[2] $sb[3] $sb[4] $sb[5]
    Save-Png $bmp "$texBlock\$($sb[0]).png"
}

# Radiation Shield Concrete (Bunker concrete with subtle aggregate & tie-rod holes)
$bmp = New-Object System.Drawing.Bitmap 32, 32
for ($y = 0; $y -lt 32; $y++) {
    for ($x = 0; $x -lt 32; $x++) {
        $n = [int]((HashNoise $x $y 305) * 24)
        $c = Shift (Col 114 118 122) $n
        if ($x -eq 0 -or $y -eq 0 -or $x -eq 31 -or $y -eq 31) { $c = Shift $c -24 }
        elseif ($x -eq 1 -or $y -eq 1) { $c = Shift $c 14 }
        $bmp.SetPixel($x, $y, $c)
    }
}
foreach ($p in @(@(6,6),@(24,6),@(6,24),@(24,24))) {
    $bmp.SetPixel($p[0], $p[1], (Col 58 62 66))
    $bmp.SetPixel($p[0]+1, $p[1], (Col 74 78 82))
    $bmp.SetPixel($p[0], $p[1]+1, (Col 74 78 82))
    $bmp.SetPixel($p[0]+1, $p[1]+1, (Col 136 140 144))
}
Save-Png $bmp "$texBlock\radiation_shield_concrete.png"

function Make-Ore32($name, $stoneCol, $veinDark, $veinBright, $seed) {
    $bmp = New-Object System.Drawing.Bitmap 32, 32
    for ($y = 0; $y -lt 32; $y++) {
        for ($x = 0; $x -lt 32; $x++) {
            $n = [int]((HashNoise $x $y $seed) * 24 + (HashNoise ($x/2) ($y/2) ($seed+7)) * 14)
            $bmp.SetPixel($x, $y, (Shift $stoneCol $n))
        }
    }
    $rng = New-Object System.Random $seed
    for ($c = 0; $c -lt 9; $c++) {
        $vx = $rng.Next(4, 27); $vy = $rng.Next(4, 27)
        $rad = $rng.Next(2, 4)
        for ($dy = -$rad; $dy -le $rad; $dy++) {
            for ($dx = -$rad; $dx -le $rad; $dx++) {
                $px = $vx + $dx; $py = $vy + $dy
                if ($px -ge 1 -and $px -lt 31 -and $py -ge 1 -and $py -lt 31) {
                    $dist = [math]::Abs($dx) + [math]::Abs($dy)
                    if ($dist -le $rad) {
                        $col = if ($dx + $dy -lt 0) { $veinBright } elseif ($dist -eq $rad) { Shift $veinDark -18 } else { $veinDark }
                        $bmp.SetPixel($px, $py, $col)
                    }
                }
            }
        }
    }
    Save-Png $bmp "$texBlock\$name.png"
}

$ores = @(
    @("uraninite_ore", (Col 44 132 48),  (Col 116 248 92),  401),
    @("thorium_ore",   (Col 142 78 38),  (Col 232 158 84),  402),
    @("fluorite_ore",  (Col 96 72 192),  (Col 148 214 255), 403),
    @("zircon_ore",    (Col 156 64 56),  (Col 244 148 128), 404),
    @("lead_ore",      (Col 72 78 98),   (Col 136 146 172), 405),
    @("boron_ore",     (Col 142 156 148),(Col 226 238 228), 406)
)
foreach ($o in $ores) {
    Make-Ore32 $o[0]               (Col 124 126 130) $o[1] $o[2] $o[3]
    Make-Ore32 ("deepslate_" + $o[0]) (Col 68 70 76)  $o[1] $o[2] ($o[3] + 50)
}

# =========================================================================
# 4. TRUE MULTI-PART 3D INDUSTRIAL BLOCK MODELS (ZERO X-RAY + HIGH DETAIL!)
# =========================================================================
function Box-Elem($f, $t, $texSide, $texTop, $texBot = $null, $texFront = $null) {
    if (-not $texBot)   { $texBot = $texSide }
    if (-not $texFront) { $texFront = $texSide }
    return @{
        from = $f; to = $t
        faces = @{
            north = @{ texture = "#$texFront" }; south = @{ texture = "#$texSide" }
            east  = @{ texture = "#$texSide" };  west  = @{ texture = "#$texSide" }
            up    = @{ texture = "#$texTop"  };  down  = @{ texture = "#$texBot"  }
        }
    }
}

# 4A. RBMK Fuel Rod (seamless full-width base + beveled cap + Cherenkov glass crown when active!)
Write-Json "$assets\models\block\rbmk_fuel_rod.json" @{
    parent = "minecraft:block/block"
    textures = @{ side = "fissionworks:block/rbmk_side"; top = "fissionworks:block/rbmk_fuel_rod_top"; particle = "fissionworks:block/rbmk_side" }
    elements = @(
        (Box-Elem @(0,0,0) @(16,14,16) "side" "top" "side"),
        (Box-Elem @(0.5,14,0.5) @(15.5,15.5,15.5) "side" "top" "side"),
        (Box-Elem @(4.5,15.5,4.5) @(11.5,16.5,11.5) "side" "top" "side")
    )
}
Write-Json "$assets\models\block\rbmk_fuel_rod_active.json" @{
    parent = "minecraft:block/block"
    textures = @{ side = "fissionworks:block/rbmk_side"; top = "fissionworks:block/rbmk_fuel_rod_active_top"; particle = "fissionworks:block/rbmk_side" }
    elements = @(
        (Box-Elem @(0,0,0) @(16,14,16) "side" "top" "side"),
        (Box-Elem @(0.5,14,0.5) @(15.5,15.5,15.5) "side" "top" "side"),
        (Box-Elem @(4,15.5,4) @(12,16.5,12) "side" "top" "side"),
        (Box-Elem @(5.5,16.5,5.5) @(10.5,17.4,10.5) "top" "top" "top")
    )
}

# 4B. RBMK Control Rod (steel servo collar + brushed tungsten/hazard piston rod!)
$rodHeights = @{ 0 = 22.5; 1 = 19.5; 2 = 16.6 }
foreach ($lvl in @(0,1,2)) {
    $h = $rodHeights[$lvl]
    Write-Json "$assets\models\block\rbmk_control_rod_$lvl.json" @{
        parent = "minecraft:block/block"
        textures = @{ side = "fissionworks:block/rbmk_side"; top = "fissionworks:block/rbmk_control_rod_top"; piston = "fissionworks:block/rbmk_control_piston"; particle = "fissionworks:block/rbmk_side" }
        elements = @(
            (Box-Elem @(0,0,0) @(16,14,16) "side" "top" "side"),
            (Box-Elem @(0.5,14,0.5) @(15.5,15.5,15.5) "side" "top" "side"),
            (Box-Elem @(4,15.5,4) @(12,16.4,12) "side" "top" "side"),
            (Box-Elem @(5.8,15.5,5.8) @(10.2,$h,10.2) "piston" "side" "piston"),
            (Box-Elem @(5.2,($h - 0.8),5.2) @(10.8,($h + 0.3),10.8) "side" "side" "side")
        )
    }
}

# 4C. RBMK Boiler (stainless cap + raised steam outlet pipe nozzle!)
Write-Json "$assets\models\block\rbmk_boiler.json" @{
    parent = "minecraft:block/block"
    textures = @{ side = "fissionworks:block/rbmk_side"; top = "fissionworks:block/rbmk_boiler_top"; pipe = "fissionworks:block/zircaloy_block"; particle = "fissionworks:block/rbmk_side" }
    elements = @(
        (Box-Elem @(0,0,0) @(16,14,16) "side" "top" "side"),
        (Box-Elem @(0.5,14,0.5) @(15.5,15.5,15.5) "side" "top" "side"),
        (Box-Elem @(5.5,15.5,5.5) @(10.5,16.8,10.5) "pipe" "top" "pipe")
    )
}

# 4D. RBMK Moderator, Reflector, Absorber (seamless 0..16 base + chamfered bolted deck cap)
foreach ($col in @("rbmk_moderator","rbmk_reflector","rbmk_absorber")) {
    Write-Json "$assets\models\block\$col.json" @{
        parent = "minecraft:block/block"
        textures = @{ side = "fissionworks:block/rbmk_side"; top = "fissionworks:block/${col}_top"; particle = "fissionworks:block/rbmk_side" }
        elements = @(
            (Box-Elem @(0,0,0) @(16,14,16) "side" "top" "side"),
            (Box-Elem @(0.5,14,0.5) @(15.5,15.6,15.5) "side" "top" "side")
        )
    }
}

# 4E. RBMK Control Console (Tiered 3D Soviet/HBM Control Desk with animated CRT monitor + guarded AZ-5!)
Write-Json "$assets\models\block\rbmk_console.json" @{
    parent = "minecraft:block/block"
    textures = @{
        base = "fissionworks:block/rbmk_side"
        deck = "fissionworks:block/rbmk_console"
        crt  = "fissionworks:block/rbmk_console_screen"
        az5  = "fissionworks:block/az5_red"
        guard = "fissionworks:block/rbmk_control_piston"
        particle = "fissionworks:block/rbmk_console"
    }
    elements = @(
        # Heavy steel base pedestal
        (Box-Elem @(0,0,0) @(16,9,16) "base" "deck" "base"),
        # Front button & switch desk
        (Box-Elem @(0.5,9,0.5) @(15.5,11,9) "base" "deck" "base"),
        # Raised rear CRT oscilloscope cabinet (front faces NORTH!)
        (Box-Elem @(0.5,9,8.5) @(15.5,16,15.5) "base" "base" "base" "crt"),
        # Guarded yellow/black collar around AZ-5
        (Box-Elem @(10.5,11,2.5) @(14.5,12,6.5) "guard" "guard" "base"),
        # Iconic Red Mushroom AZ-5 SCRAM Button
        (Box-Elem @(11.2,12,3.2) @(13.8,13.6,5.8) "az5" "az5" "az5")
    )
}
Write-Json "$assets\blockstates\rbmk_console.json" @{
    variants = @{
        "facing=north" = @{ model = "fissionworks:block/rbmk_console" }
        "facing=east"  = @{ model = "fissionworks:block/rbmk_console"; y = 90 }
        "facing=south" = @{ model = "fissionworks:block/rbmk_console"; y = 180 }
        "facing=west"  = @{ model = "fissionworks:block/rbmk_console"; y = 270 }
    }
}

# 4F. 3D Gas Centrifuge (vacuum pump base + ribbed rotor drum + UF6 feed nozzle)
Write-Json "$assets\models\block\gas_centrifuge.json" @{
    parent = "minecraft:block/block"
    textures = @{ base = "fissionworks:block/rbmk_side"; drum = "fissionworks:block/gas_centrifuge"; pipe = "fissionworks:block/zircaloy_block"; particle = "fissionworks:block/gas_centrifuge" }
    elements = @(
        (Box-Elem @(1,0,1) @(15,3,15) "base" "base" "base"),
        (Box-Elem @(3,3,3) @(13,14,13) "drum" "drum" "base"),
        (Box-Elem @(2.3,5.5,2.3) @(13.7,7,13.7) "base" "base" "base"),
        (Box-Elem @(2.3,10.5,2.3) @(13.7,12,13.7) "base" "base" "base"),
        (Box-Elem @(2,14,2) @(14,15.5,14) "base" "pipe" "base"),
        (Box-Elem @(6,15.5,6) @(10,17,10) "pipe" "pipe" "pipe")
    )
}

# 4G. 3D Chemical Converter (twin pressurized reaction tanks + overhead cross-pipe manifold!)
Write-Json "$assets\models\block\chemical_converter.json" @{
    parent = "minecraft:block/block"
    textures = @{ base = "fissionworks:block/rbmk_side"; tank = "fissionworks:block/chemical_converter"; pipe = "fissionworks:block/zircaloy_block"; particle = "fissionworks:block/chemical_converter" }
    elements = @(
        (Box-Elem @(0,0,0) @(16,3.5,16) "base" "base" "base"),
        (Box-Elem @(1,3.5,2) @(7.5,15,14) "tank" "base" "base" "tank"),
        (Box-Elem @(8.5,3.5,2) @(15,15,14) "tank" "base" "base" "tank"),
        (Box-Elem @(6.5,12,6) @(9.5,14.5,10) "pipe" "pipe" "pipe"),
        (Box-Elem @(2,15,5) @(6.5,16,11) "pipe" "pipe" "pipe"),
        (Box-Elem @(9.5,15,5) @(14,16,11) "pipe" "pipe" "pipe")
    )
}

# 4H. 3D Fuel Rod Assembler (heavy bench + overhead gantry press!)
Write-Json "$assets\models\block\fuel_assembler.json" @{
    parent = "minecraft:block/block"
    textures = @{ base = "fissionworks:block/rbmk_side"; front = "fissionworks:block/fuel_assembler"; press = "fissionworks:block/zircaloy_block"; particle = "fissionworks:block/fuel_assembler" }
    elements = @(
        (Box-Elem @(0,0,0) @(16,9,16) "base" "front" "base" "front"),
        (Box-Elem @(1,9,4) @(3.5,16,12) "base" "base" "base"),
        (Box-Elem @(12.5,9,4) @(15,16,12) "base" "base" "base"),
        (Box-Elem @(1,13.5,4.5) @(15,16,11.5) "base" "base" "base"),
        (Box-Elem @(6,10.5,6) @(10,13.5,10) "press" "press" "press")
    )
}

# 4I. 3D Industrial Steam Turbine (bolted bedplate + ribbed copper-wound horizontal rotor + steam intake!)
Write-Json "$assets\models\block\steam_turbine.json" @{
    parent = "minecraft:block/block"
    textures = @{ base = "fissionworks:block/rbmk_side"; rotor = "fissionworks:block/steam_turbine"; pipe = "fissionworks:block/zircaloy_block"; particle = "fissionworks:block/steam_turbine" }
    elements = @(
        (Box-Elem @(0,0,0) @(16,3,16) "base" "base" "base"),
        (Box-Elem @(1.5,3,1.5) @(14.5,13,14.5) "rotor" "rotor" "base" "rotor"),
        (Box-Elem @(1,4,4) @(15,12,6) "base" "base" "base"),
        (Box-Elem @(1,4,10) @(15,12,12) "base" "base" "base"),
        (Box-Elem @(5,13,5) @(11,16,11) "pipe" "base" "pipe")
    )
}

# 4J. 3D Hyperbolic Cooling Tower (4-tier tapered concrete shell + flared rim)
Write-Json "$assets\models\block\cooling_tower.json" @{
    parent = "minecraft:block/block"
    textures = @{ wall = "fissionworks:block/cooling_tower"; rim = "fissionworks:block/radiation_shield_concrete"; dark = "fissionworks:block/nuclear_graphite_block"; particle = "fissionworks:block/cooling_tower" }
    elements = @(
        (Box-Elem @(0,0,0) @(16,4,16) "rim" "wall" "rim"),
        (Box-Elem @(0.8,4,0.8) @(15.2,8,15.2) "wall" "wall" "wall"),
        (Box-Elem @(1.8,8,1.8) @(14.2,12,14.2) "wall" "wall" "wall"),
        (Box-Elem @(2.6,12,2.6) @(13.4,14.8,13.4) "wall" "dark" "wall"),
        (Box-Elem @(2,14.8,2) @(14,16,14) "rim" "dark" "rim")
    )
}

# 4K. 3D Decontaminator (HEPA ion scrubber unit)
Write-Json "$assets\models\block\decontaminator.json" @{
    parent = "minecraft:block/block"
    textures = @{ base = "fissionworks:block/rbmk_side"; core = "fissionworks:block/decontaminator"; particle = "fissionworks:block/decontaminator" }
    elements = @(
        (Box-Elem @(0.5,0,0.5) @(15.5,3,15.5) "base" "base" "base"),
        (Box-Elem @(1.5,3,1.5) @(14.5,14,14.5) "core" "core" "base" "core"),
        (Box-Elem @(0.5,14,0.5) @(15.5,16,15.5) "base" "core" "base")
    )
}

# 4L. 3D Armored Dry-Cask Waste Container
Write-Json "$assets\models\block\waste_cask.json" @{
    parent = "minecraft:block/block"
    textures = @{ cask = "fissionworks:block/waste_cask"; rim = "fissionworks:block/lead_block"; particle = "fissionworks:block/waste_cask" }
    elements = @(
        (Box-Elem @(1,0,1) @(15,2.5,15) "rim" "rim" "rim"),
        (Box-Elem @(2.2,2.5,2.2) @(13.8,13.5,13.8) "cask" "cask" "rim"),
        (Box-Elem @(1.5,5,1.5) @(14.5,6,14.5) "rim" "rim" "rim"),
        (Box-Elem @(1.5,10,1.5) @(14.5,11,14.5) "rim" "rim" "rim"),
        (Box-Elem @(1,13.5,1) @(15,16,15) "rim" "cask" "rim")
    )
}

# 4M. 3D Superconducting Fusion Magnet & Tokamak Fusion Core!
Write-Json "$assets\models\block\fusion_magnet.json" @{
    parent = "minecraft:block/block"
    textures = @{ coil = "fissionworks:block/fusion_magnet"; frame = "fissionworks:block/fusion_casing"; particle = "fissionworks:block/fusion_magnet" }
    elements = @(
        (Box-Elem @(0,0,0) @(16,2.5,16) "frame" "frame" "frame"),
        (Box-Elem @(1,2.5,1) @(15,13.5,15) "coil" "coil" "coil"),
        (Box-Elem @(0,13.5,0) @(16,16,16) "frame" "frame" "frame"),
        # 4 Armored vertical corner clamps
        (Box-Elem @(0,2.5,0) @(2.5,13.5,2.5) "frame" "frame" "frame"),
        (Box-Elem @(13.5,2.5,0) @(16,13.5,2.5) "frame" "frame" "frame"),
        (Box-Elem @(0,2.5,13.5) @(2.5,13.5,16) "frame" "frame" "frame"),
        (Box-Elem @(13.5,2.5,13.5) @(16,13.5,16) "frame" "frame" "frame")
    )
}

Write-Json "$assets\models\block\tokamak_core.json" @{
    parent = "minecraft:block/block"
    textures = @{ plasma = "fissionworks:block/tokamak_core"; coil = "fissionworks:block/fusion_magnet"; frame = "fissionworks:block/fusion_casing"; particle = "fissionworks:block/tokamak_core" }
    elements = @(
        # Bottom & top superconducting containment crown rings
        (Box-Elem @(0,0,0) @(16,2.5,16) "frame" "coil" "frame"),
        (Box-Elem @(0,13.5,0) @(16,16,16) "frame" "plasma" "frame"),
        # Glowing animated central fusion plasma core
        (Box-Elem @(2.5,2.5,2.5) @(13.5,13.5,13.5) "plasma" "plasma" "plasma"),
        # 4 Armored magnetic confinement pillars around plasma
        (Box-Elem @(0.5,2.5,0.5) @(3,13.5,3) "coil" "frame" "frame"),
        (Box-Elem @(13,2.5,0.5) @(15.5,13.5,3) "coil" "frame" "frame"),
        (Box-Elem @(0.5,2.5,13) @(3,13.5,15.5) "coil" "frame" "frame"),
        (Box-Elem @(13,2.5,13) @(15.5,13.5,15.5) "coil" "frame" "frame")
    )
}

Write-Host "Fissionworks v0.3.0 32x32 HD textures, 5 animated .mcmeta glows, and 15 multi-part 3D models generated!" -ForegroundColor Green
