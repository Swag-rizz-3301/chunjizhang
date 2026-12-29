# Third-party notices

## AndroidLiquidGlass (Backdrop)
- Source: https://github.com/Kyant0/AndroidLiquidGlass
- Copyright 2025 Kyant
- License: Apache License 2.0 (http://www.apache.org/licenses/LICENSE-2.0)

The Liquid Glass AGSL shader maths in
`src/com/justin/jizhang/MainActivity.java` (classes `LiquidGlass`
and `LiquidSurface`) is a port/adaptation of the upstream
rounded-rectangle SDF, refraction (circleMap profile, inward
sampling), 7-tap chromatic dispersion, vibrancy colour control
(saturation 1.5), and Default highlight specular formula
(angle 45, falloff 1). As of v17.106 it also follows the
upstream catalog recipes and effect order (vibrancy -> blur ->
lens; LiquidButton blur 2dp + lens 12dp/24dp, LiquidBottomTabs
blur 8dp + lens 24dp/24dp, chromaticAberration 1) and the
catalog pill's press-progress InnerShadow (black 0.15, radius
8dp x progress) and Highlight alpha, checked against upstream
default branch `kmp` at commit
28df770f7a7b4e5aec58b3a27e4e242c72739625 (2026-12-12).
The upstream Compose Multiplatform library itself is not
included; the sampled backdrop (analytic aurora, closed-form
blur) and tint compositing were rewritten for this app's
View-based UI.
