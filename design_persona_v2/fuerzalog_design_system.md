---
name: "FuerzaLog — P5 Crimson OLED"
description: "High-contrast P5 Crimson OLED design system for FuerzaLog, an offline-first Android strength training tracker combining stylized anime menu energy with strict one-handed gym legibility."
---

## Overview

FuerzaLog is a fast, distraction-free personal strength training log for Android. Designed for one-handed use between heavy sets under harsh gym lighting, the **P5 Crimson OLED** visual direction fuses the stylized, high-contrast energy of *Persona 5 Royal* menus and the clean structural order of *Persona 3 Reload* with uncompromising gym legibility.

The design style is **Controlled Stylized Contrast**: sharp angular cuts, solid hard-offset shadows (zero blur), and full color inversion on active states, balanced by strict horizontal alignment and tabular numerals on every weight, rep, RPE, and timer readout.

## Colors

Pure OLED black (`#000000`) anchors the canvas, paired with deep charcoal cards (`#121212` and `#1C1A1C`) and graphite borders (`#2B282B`). Phantom Crimson (`#E30220`, with `#C0001A` for dense buttons/small text) drives primary actions and active states, while Royal Gold (`#FFD700`) highlights PRs and progressive overload cues.

- **Surface & Elevation:** `#000000` (`surface`) forms the OLED canvas; `#121212` (`surface-container`) holds routine and exercise cards; `#1C1A1C` (`surface-container-high`) elevates modals, floating rest timer bars, and bottom navigation.
- **Primary (`#E30220` / `#C0001A`):** Phantom Crimson for primary CTAs, active navigation inversion, and screen header accents, paired with pure `#FFFFFF` (`on-primary`) for crisp AA+ contrast.
- **Secondary / Royal Gold (`#FFD700`):** Reserved for Personal Records (PRs), All-Out Attack PR banners, and progressive overload suggestion chips, paired with `#000000` (`on-secondary`).
- **Semantic States:**
  - `success` (`#22C55E`): Completed sets and active workout indicator dot.
  - `warning` (`#F59E0B`): Warmup sets (`W`).
  - `error` (`#EF4444`): Failure sets (`F`) and destructive actions (delete routine).
  - `superset` (`#A78BFA`): Superset angular sidebars and grouping tags.

```yaml
colors:
  surface: "#000000"
  surface-container: "#121212"
  surface-container-high: "#1C1A1C"
  on-surface: "#FFFFFF"
  on-surface-variant: "#B0B0B0"
  outline: "#2B282B"
  outline-variant: "#2B282B"
  primary: "#E30220"
  on-primary: "#FFFFFF"
  primary-container: "#3A0009"
  on-primary-container: "#FFD9DD"
  primary-dense: "#C0001A"
  secondary: "#FFD700"
  on-secondary: "#000000"
  secondary-container: "#332B00"
  on-secondary-container: "#FFE866"
  success: "#22C55E"
  on-success: "#00210B"
  success-container: "#0B331C"
  on-success-container: "#86EFAC"
  warning: "#F59E0B"
  on-warning: "#2A1700"
  warning-container: "#3B2606"
  on-warning-container: "#FDE68A"
  error: "#EF4444"
  on-error: "#1A0404"
  error-container: "#3F1215"
  on-error-container: "#FCA5A5"
  superset: "#A78BFA"
  on-superset: "#1E103D"
  superset-container: "#2A1D4B"
  on-superset-container: "#DDD6FE"
  p3-surface: "#031927"
  p3-container: "#00284F"
  p3-outline: "#0073B1"
  p3-cyan: "#00E4FF"
  p3-gold: "#FFCC00"
```

## Typography

FuerzaLog pairs **Anton** (uppercase, high-impact display) for screen titles and PR banners, **Barlow Condensed** (Bold / ExtraBold) for card titles, buttons, and UI labels, and **JetBrains Mono** (Bold, `tabular-nums`) for all weights, reps, timers, RPE values, and 1RM percentages.

```yaml
typography:
  display-lg:
    fontFamily: "Anton"
    fontSize: 36px
    fontWeight: 400
    lineHeight: 40px
    letterSpacing: 0.5px
  display-lg-mobile:
    fontFamily: "Anton"
    fontSize: 28px
    fontWeight: 400
    lineHeight: 32px
    letterSpacing: 0.5px
  headline-lg:
    fontFamily: "Anton"
    fontSize: 22px
    fontWeight: 400
    lineHeight: 26px
    letterSpacing: 0.5px
  headline-md:
    fontFamily: "Barlow Condensed"
    fontSize: 20px
    fontWeight: 800
    lineHeight: 24px
    letterSpacing: 0.2px
  title-md:
    fontFamily: "Barlow Condensed"
    fontSize: 17px
    fontWeight: 700
    lineHeight: 22px
    letterSpacing: 0.1px
  body-md:
    fontFamily: "Barlow Condensed"
    fontSize: 15px
    fontWeight: 600
    lineHeight: 20px
    letterSpacing: 0.1px
  label-lg:
    fontFamily: "Barlow Condensed"
    fontSize: 14px
    fontWeight: 700
    lineHeight: 18px
    letterSpacing: 0.3px
  label-sm:
    fontFamily: "Barlow Condensed"
    fontSize: 12px
    fontWeight: 700
    lineHeight: 16px
    letterSpacing: 0.4px
  mono-lg:
    fontFamily: "JetBrains Mono"
    fontSize: 24px
    fontWeight: 700
    lineHeight: 28px
    letterSpacing: -0.3px
    fontFeature: "tnum"
  mono-md:
    fontFamily: "JetBrains Mono"
    fontSize: 15px
    fontWeight: 700
    lineHeight: 20px
    letterSpacing: 0px
    fontFeature: "tnum"
  mono-sm:
    fontFamily: "JetBrains Mono"
    fontSize: 12px
    fontWeight: 700
    lineHeight: 16px
    letterSpacing: 0px
    fontFeature: "tnum"
```

## Layout & Spacing

Mobile-first single-column fluid layout (`390px` base viewport) with `16px` horizontal page padding and a `4px` base spacing grid. Primary touch targets maintain at least `44px–48px` height. Fixed bottom navigation (`68px` height) and compact top app bar (`56px` height) frame the scrollable area, which always reserves generous bottom padding (`104px`+, or `160px` with FABs) so fixed navigation never obscures cards or action buttons.

```yaml
spacing:
  xs: 4px
  sm: 8px
  md: 12px
  lg: 16px
  xl: 24px
  2xl: 32px
  page-x: 16px
```

## Elevation & Depth

Surfaces use **solid hard-offset shadows without blur** (`4px 4px 0px #000000`, `#E30220`, or `#FFD700`) on featured cards, PR banners, and primary CTA buttons, paired with `1px–2px` crisp graphite (`#2B282B`) borders. Soft blurs, neon glows, and gradients are strictly prohibited. Subtle halftone dot textures (3%–5% opacity) appear ONLY on the top screen header and PR banner.

## Shapes & Legibility Discipline

Sharp, angular geometry (`0px–4px` radii) with controlled diagonal skew (`-3deg` to `-6deg`) applied ONLY to screen headers, rank/PR badges, superset tags, active navigation tabs, and primary CTA buttons. **Strict Legibility Rule:** all weights, reps, RPE, timers, and table rows MUST remain 100% horizontal, straight, and texture-free.

```yaml
rounded:
  sm: 2px
  DEFAULT: 4px
  md: 6px
  lg: 8px
  xl: 12px
  full: 9999px
```

## Motion & Micro-interaction

Fast, snappy mechanical state inversions suited for gym logging. Zero bouncing or decorative loops.

```yaml
motion:
  tap-feedback:
    duration: 80ms
    delay: 0ms
    timingFunction: ease-out
  sheet-enter:
    duration: 180ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  sheet-exit:
    duration: 120ms
    delay: 0ms
    timingFunction: cubic-bezier(0.3, 0, 1, 1)
```

## Voice & Content Strategy

- **Language:** Latin American Spanish (`es-419`). Punchy, direct, athletic, free of marketing fluff.
- **Terminology:** Consistent gym vocabulary: *Rutina*, *Entreno*, *Serie*, *Reps*, *Peso*, *Descanso*, *Superserie*, *Al fallo*, *Calentamiento*, *Sobrecarga progresiva*, *PR*, *1RM estimado*, *Discos*.
- **Numbers & Units:** Tabular numerals (`tabular-nums`) for all weights (`62.5 kg`), reps (`8`), timers (`01:42`), and percentages (`85%`).
- **Ranks:** Exact 9 FuerzaLog ranks: `Iron`, `Bronze`, `Silver`, `Gold`, `Ruby`, `Emerald`, `Diamond`, `Champion`, `Symmetric`.

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Badge** → `@components/badge.html` — `badge-numeric`, `badge-dot`
- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Chip** → `@components/chip.html` — `chip-action`, `chip-input`, `chip-with-icon`
- **Tabs** → `@components/tabs.html` — `tabs-horizontal`, `tabs-with-icon`
