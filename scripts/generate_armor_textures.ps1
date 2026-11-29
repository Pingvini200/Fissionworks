<#
.SYNOPSIS
    Generates crisp 128x64 HD properly UV-mapped Minecraft Armor Layer 1 & Layer 2 textures
    for both the Yellow Hazmat Suit and the Heavy Lead-Lined Hazmat Suit!
    Features: Wide tinted gas-mask visor, respirator filters, front storm-zipper & dosimeter,
    twin SCBA oxygen tanks on the back, padded shoulders, rubber chemical gloves, tactical belt,
    reinforced knee pads, and steel-toed boots!
#>
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing

$root = Split-Path -Parent $PSScriptRoot
$armorDir = Join-Path $root "src\main\resources\assets\fissionworks\textures\models\armor"
New-Item -ItemType Directory -Force -Path $armorDir | Out-Null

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
function New-ArmorCanvas() {
    $bmp = New-Object System.Drawing.Bitmap 128, 64
    for ($y = 0; $y -lt 64; $y++) { for ($x = 0; $x -lt 128; $x++) { $bmp.SetPixel($x, $y, (Col 0 0 0 0)) } }
    return $bmp
}
# Fill a UV rectangle given in standard 64x32 coords (auto-scaled 2x to 128x64) with rich shaded fabric/metal
function Fill-Uv($bmp, $u, $v, $w, $h, $baseCol, $seed, $bevel = $true) {
    $x0 = [int]($u * 2); $y0 = [int]($v * 2)
    $x1 = [int](($u + $w) * 2) - 1; $y1 = [int](($v + $h) * 2) - 1
    for ($y = $y0; $y -le $y1; $y++) {
        for ($x = $x0; $x -le $x1; $x++) {
            $n = [int]((HashNoise $x $y $seed) * 14)
            $c = Shift $baseCol $n
            if ($bevel) {
                if ($x -eq $x0 -or $y -eq $y0) { $c = Shift $c 12 }
                elseif ($x -eq $x1 -or $y -eq $y1) { $c = Shift $c -16 }
            }
            $bmp.SetPixel($x, $y, $c)
        }
    }
}
function Fill-Rect($bmp, $x0, $y0, $x1, $y1, $col) {
    for ($y = $y0; $y -le $y1; $y++) {
        for ($x = $x0; $x -le $x1; $x++) {
            if ($x -ge 0 -and $x -lt 128 -and $y -ge 0 -and $y -lt 64) {
                $bmp.SetPixel($x, $y, $col)
            }
        }
    }
}

function Generate-HazmatArmor($prefix, $suitCol, $suitTrim, $visorDark, $visorBright, $accentCol, $tankCol, $seed) {
    # =========================================================================
    # LAYER 1 (128x64): HELMET + CHESTPLATE + ARMS/GLOVES + BOOTS
    # =========================================================================
    $l1 = New-ArmorCanvas

    # 1. HELMET HOOD (Head UV at (0,0), 8x8x8)
    Fill-Uv $l1 8  0  8 8 $suitCol ($seed+1) $true   # Top of hood
    Fill-Uv $l1 16 0  8 8 (Shift $suitCol -18) ($seed+2) $true # Chin/bottom
    Fill-Uv $l1 0  8  8 8 $suitCol ($seed+3) $true   # Right side of hood
    Fill-Uv $l1 8  8  8 8 $suitCol ($seed+4) $true   # FRONT FACE
    Fill-Uv $l1 16 8  8 8 $suitCol ($seed+5) $true   # Left side of hood
    Fill-Uv $l1 24 8  8 8 $suitCol ($seed+6) $true   # Back of hood

    # Seam & helmet collar trim around bottom edge of hood (y=15 -> 30..31)
    Fill-Rect $l1 0 30 63 31 $suitTrim
    # Head-lamp / radiation badge on forehead (front x=16..31, y=16..31)
    Fill-Rect $l1 21 17 26 18 $suitTrim
    Fill-Rect $l1 22 17 25 18 $accentCol

    # Wide panoramic gas-mask VISOR on front face (u: 8..16 -> x: 16..31, v: 8..16 -> y: 16..31)
    Fill-Rect $l1 17 19 30 26 $suitTrim # heavy rubber gasket frame
    for ($y = 20; $y -le 25; $y++) {
        for ($x = 18; $x -le 29; $x++) {
            $t = 1.0 - (($x - 18) + ($y - 20)) / 18.0
            $vc = LerpCol $visorDark $visorBright $t
            if (($x - $y) -eq -1 -or ($x - $y) -eq 0) { $vc = Shift $visorBright 36 } # crisp glass specular glare!
            $l1.SetPixel($x, $y, $vc)
        }
    }
    # Twin cheek respirator canisters + central mouth grille on front lower face
    Fill-Rect $l1 21 26 26 30 $suitTrim
    Fill-Rect $l1 22 27 25 29 (Col 64 72 84)
    Fill-Rect $l1 17 27 20 30 (Shift $suitTrim -8)
    Fill-Rect $l1 27 27 30 30 (Shift $suitTrim -8)
    Fill-Rect $l1 18 28 19 29 $accentCol
    Fill-Rect $l1 28 28 29 29 $accentCol

    # Side ear/comm pods on right & left hood faces
    Fill-Rect $l1 6 22 9 26 $suitTrim
    Fill-Rect $l1 38 22 41 26 $suitTrim
    Fill-Rect $l1 7 23 8 25 $accentCol
    Fill-Rect $l1 39 23 40 25 $accentCol

    # Back of hood seam & air-hose coupling
    Fill-Rect $l1 54 16 57 31 $suitTrim
    Fill-Rect $l1 55 24 56 29 (Col 96 108 124)

    # 2. CHESTPLATE TORSO (Body UV at (16,16), 8x12x4)
    Fill-Uv $l1 20 16 8 4  $suitCol ($seed+10) $true # Shoulders top
    Fill-Uv $l1 28 16 8 4  (Shift $suitCol -16) ($seed+11) $false # Bottom
    Fill-Uv $l1 16 20 4 12 $suitCol ($seed+12) $true # Right flank
    Fill-Uv $l1 20 20 8 12 $suitCol ($seed+13) $true # FRONT CHEST
    Fill-Uv $l1 28 20 4 12 $suitCol ($seed+14) $true # Left flank
    Fill-Uv $l1 32 20 8 12 $suitCol ($seed+15) $true # BACK (SCBA TANKS!)

    # Front Chestplate details (x: 40..55, y: 40..63)
    # Central waterproof storm-zipper flap
    Fill-Rect $l1 47 40 48 61 $suitTrim
    # Shoulder harness straps down front
    Fill-Rect $l1 42 40 43 58 $suitTrim
    Fill-Rect $l1 52 40 53 58 $suitTrim
    # Chest armor / dosimeter panel + radiation badge
    Fill-Rect $l1 43 43 52 50 (Shift $suitCol -12)
    Fill-Rect $l1 49 44 51 47 $suitTrim
    Fill-Rect $l1 50 45 50 46 $accentCol # glowing status LED on chest dosimeter
    Fill-Rect $l1 44 45 46 47 $accentCol # radiation patch
    # Heavy utility waist belt (all around torso bottom y=58..61)
    Fill-Rect $l1 32 58 79 61 $suitTrim
    Fill-Rect $l1 46 58 49 61 (Col 156 168 184) # steel belt buckle

    # BACK OF CHESTPLATE (x: 64..79, y: 40..63) — TWIN SCBA OXYGEN BREATHING TANKS!
    # Harness backing plate
    Fill-Rect $l1 66 42 77 57 $suitTrim
    # Left oxygen cylinder (x: 67..70, y: 43..56) + Right cylinder (x: 73..76, y: 43..56)
    foreach ($tx in @(67, 73)) {
        for ($y = 43; $y -le 56; $y++) {
            for ($dx = 0; $dx -le 3; $dx++) {
                $cyl = @( -18, 22, 10, -24 )[$dx]
                $tc = Shift $tankCol $cyl
                if ($y -eq 43 -or $y -eq 56) { $tc = Shift $tankCol -26 }
                elseif ($y -eq 47 -or $y -eq 52) { $tc = $suitTrim } # tank clamp bands
                $l1.SetPixel($tx + $dx, $y, $tc)
            }
        }
        # Brass valve manifold at top of each tank
        Fill-Rect $l1 ($tx + 1) 41 ($tx + 2) 42 $accentCol
    }
    # Cross air-hose tube connecting both tanks
    Fill-Rect $l1 69 41 74 41 (Col 148 160 176)

    # 3. ARMS & HEAVY RUBBER GLOVES (Arm UV at (40,16), 4x12x4)
    Fill-Uv $l1 44 16 4 4  $suitTrim ($seed+20) $true # Padded shoulder cap
    Fill-Uv $l1 48 16 4 4  $suitTrim ($seed+21) $false # Glove palm bottom
    Fill-Uv $l1 40 20 16 12 $suitCol ($seed+22) $true  # All 4 sleeve faces (x: 80..111, y: 40..63)
    # Shoulder armor trim (y: 40..44)
    Fill-Rect $l1 80 40 111 43 $suitTrim
    Fill-Rect $l1 80 44 111 45 $accentCol # reflective arm stripe!
    # Elbow reinforcement pad
    Fill-Rect $l1 80 51 111 53 (Shift $suitCol -18)
    # Heavy sealed rubber chemical gloves (lower arm y: 56..63)
    Fill-Rect $l1 80 55 111 56 $accentCol # wrist cuff seal ring
    Fill-Rect $l1 80 57 111 63 $suitTrim
    Fill-Rect $l1 80 62 111 63 (Shift $suitTrim -14)

    # 4. HEAVY CHEMICAL BOOTS (Leg UV at (0,16) on Layer 1 — ONLY lower half y: 50..63!)
    Fill-Uv $l1 8 16 4 4 (Shift $suitTrim -18) ($seed+30) $false # Thick rubber sole
    Fill-Rect $l1 0 51 31 52 $accentCol # Boot top cuff seal stripe
    for ($y = 53; $y -le 63; $y++) {
        for ($x = 0; $x -le 31; $x++) {
            $n = [int]((HashNoise $x $y ($seed+31)) * 10)
            $bc = Shift $suitTrim $n
            if ($y -ge 61) { $bc = Shift $suitTrim -22 } # heavy treaded sole
            elseif ($y -eq 56 -or $y -eq 59) { $bc = Shift $suitTrim 14 } # boot ribs
            $l1.SetPixel($x, $y, $bc)
        }
    }
    # Reinforced steel toe cap on front of boot (x: 8..15, y: 58..61)
    Fill-Rect $l1 9 58 14 60 (Shift $suitTrim 24)

    $l1.Save((Join-Path $armorDir "${prefix}_layer_1.png"), [System.Drawing.Imaging.ImageFormat]::Png)
    $l1.Dispose()

    # =========================================================================
    # LAYER 2 (128x64): LEGGINGS (WAISTBAND + TROUSERS + REINFORCED KNEE PADS!)
    # =========================================================================
    $l2 = New-ArmorCanvas

    # Waistband section on Body UV (y: 54..63 across x: 32..79)
    Fill-Uv $l2 16 27 24 5 $suitCol ($seed+40) $false
    Fill-Rect $l2 32 54 79 57 $suitTrim
    Fill-Rect $l2 46 54 49 57 $accentCol

    # Full Hazmat Trousers (Leg UV at (0,16), 4x12x4 -> x: 0..31, y: 40..63)
    Fill-Uv $l2 4 16 4 4 $suitCol ($seed+41) $false
    Fill-Uv $l2 0 20 16 12 $suitCol ($seed+42) $true
    # Side seam & cargo pocket straps on outer leg (x: 0..7)
    Fill-Rect $l2 2 44 5 50 (Shift $suitCol -16)
    Fill-Rect $l2 2 44 5 45 $suitTrim
    # Reinforced tactical KNEE PADS on front face of leg (x: 8..15, y: 48..54)
    Fill-Rect $l2 9 48 14 54 $suitTrim
    Fill-Rect $l2 10 49 13 53 (Shift $suitTrim 16)
    Fill-Rect $l2 9 50 14 50 (Shift $suitTrim -14)
    # Reflective ankle stripe above boot line
    Fill-Rect $l2 0 56 31 57 $accentCol
    Fill-Rect $l2 0 58 31 63 (Shift $suitCol -14)

    $l2.Save((Join-Path $armorDir "${prefix}_layer_2.png"), [System.Drawing.Imaging.ImageFormat]::Png)
    $l2.Dispose()
}

# Standard Hazmat Suit (Iconic Chernobyl/HBM bright safety yellow, dark rubber trim, cyan visor, steel SCBA tanks)
Generate-HazmatArmor "hazmat" `
    (Col 228 176 24) (Col 36 42 52) (Col 18 118 186) (Col 148 238 255) (Col 250 204 21) (Col 156 172 188) 801

# Heavy Lead-Lined Hazmat Suit (Armored dark gunmetal/titanium lead plates, glowing amber visor, yellow hazard accents, heavy dark tanks)
Generate-HazmatArmor "lead_hazmat" `
    (Col 72 82 98)   (Col 30 34 42) (Col 196 102 14) (Col 255 214 78)  (Col 245 158 11) (Col 116 132 152) 851

Write-Host "Generated crisp 128x64 HD UV-mapped Hazmat & Lead-Lined Hazmat armor textures!" -ForegroundColor Green
