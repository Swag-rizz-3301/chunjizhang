# Third-party notices

## AndroidLiquidGlass (Backdrop)
- Source: https://github.com/Kyant0/AndroidLiquidGlass
- Copyright 2025 Kyant
- License: Apache License 2.0 (http://www.apache.org/licenses/LICENSE-2.0)

The Liquid Glass AGSL shader maths in
`src/com/justin/jizhang/MainActivity.java` (class `LiquidGlass`) is a
port/adaptation of the upstream rounded-rectangle SDF, refraction
(circleMap profile, inward sampling), 7-tap chromatic dispersion,
vibrancy colour control, and default highlight specular formula.
The upstream Compose Multiplatform library itself is not included;
the sampled backdrop and tint compositing were rewritten for this
app's View-based UI.
