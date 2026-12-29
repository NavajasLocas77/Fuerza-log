---
name: "FuerzaLog — OLED Gym & Strength Log"
description: "High-contrast OLED dark design system for FuerzaLog, an offline-first Android strength training tracker built for one-handed gym use."
---

## Overview

FuerzaLog is a fast, distraction-free personal strength training log for Android. Designed for one-handed use between heavy sets under harsh gym lighting, the interface pairs deep OLED-black surfaces with crisp cyan accents and unmistakable semantic color coding for set types, personal records, warmups, failure sets, and supersets.

The design style is **High-Contrast Technical Minimalism**: zero decorative clutter, large touch targets (minimum 48px), tabular numerals on every weight, rep, and timer readout, and immediate visual hierarchy that separates active logging controls from historical reference data.

## Colors

The palette is strictly dark-mode OLED. Every surface steps outward in subtle cool-slate luminance from `#0A0D12` to `#1A2230`, separated by hairline borders rather than heavy shadows.

- **Surface & Elevation:** `#0A0D12` (`surface`) forms the OLED canvas; `#121720` (`surface-container`) holds cards and exercise blocks; `#1A2230` (`surface-container-high`) elevates modals, active timer bars, and bottom navigation.
- **Primary (`#38BDF8`):** Electric cyan for primary actions, active navigation states, and key interactive controls, paired with deep `#001E2C` (`on-primary`) for crisp legibility.
- **Semantic States:**
  - `success` (`#22C55E`): Completed sets, active workout indicator dot, and Personal Records (PRs).
  - `warning` (`#F59E0B`): Warmup sets (`W`) and progressive overload suggestion chips.
  - `error` (`#EF4444`): Failure sets (`F`) and destructive actions (delete routine).
  - `superset` (`#A78BFA`): Superset grouping bars and badges.

```yaml
colors:
  surface: "#0A0D12"
  surface-container: "#121720"
  surface-container-high: "#1A2230"
  on-surface: "#F1F5F9"
  on-surface-variant: "#94A3B8"
  outline: "#3E484F"
  outline-variant: "#273238"
  primary: "#38BDF8"
  on-primary: "#001E2C"
  primary-container: "#00354A"
  on-primary-container: "#C4E7FF"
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
```

## Typography

FuerzaLog pairs **Hubot Sans** for punchy, technical screen headers and section titles, **Commissioner** for clean, high-legibility Spanish UI copy and exercise names, and **Chivo Mono** with `tabular-nums` for all weights, reps, timers, RPE values, and 1RM percentages.

```yaml
typography:
  display-lg:
    fontFamily: "Hubot Sans"
    fontSize: 36px
    fontWeight: 700
    lineHeight: 42px
    letterSpacing: -0.5px
  display-lg-mobile:
    fontFamily: "Hubot Sans"
    fontSize: 28px
    fontWeight: 700
    lineHeight: 34px
    letterSpacing: -0.25px
  headline-lg:
    fontFamily: "Hubot Sans"
    fontSize: 24px
    fontWeight: 700
    lineHeight: 30px
    letterSpacing: -0.2px
  headline-md:
    fontFamily: "Hubot Sans"
    fontSize: 18px
    fontWeight: 600
    lineHeight: 24px
    letterSpacing: 0px
  title-md:
    fontFamily: "Commissioner"
    fontSize: 16px
    fontWeight: 600
    lineHeight: 22px
    letterSpacing: 0px
  body-md:
    fontFamily: "Commissioner"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 20px
    letterSpacing: 0px
  label-lg:
    fontFamily: "Commissioner"
    fontSize: 14px
    fontWeight: 600
    lineHeight: 18px
    letterSpacing: 0.1px
  label-sm:
    fontFamily: "Commissioner"
    fontSize: 12px
    fontWeight: 500
    lineHeight: 16px
    letterSpacing: 0.2px
  mono-lg:
    fontFamily: "Chivo Mono"
    fontSize: 22px
    fontWeight: 700
    lineHeight: 28px
    letterSpacing: -0.3px
    fontFeature: "tnum"
  mono-md:
    fontFamily: "Chivo Mono"
    fontSize: 15px
    fontWeight: 600
    lineHeight: 20px
    letterSpacing: 0px
    fontFeature: "tnum"
  mono-sm:
    fontFamily: "Chivo Mono"
    fontSize: 12px
    fontWeight: 500
    lineHeight: 16px
    letterSpacing: 0px
    fontFeature: "tnum"
```

## Layout & Spacing

Mobile-first single-column fluid layout (`390px` base viewport) with generous `16px` horizontal page padding and a `4px` base spacing grid. Primary touch targets (set completion checks, +/- timer adjustments, primary CTAs) maintain at least `44px–48px` height for effortless one-handed tapping. Fixed bottom navigation (`68px` height) and compact top app bar (`56px` height) frame the scrollable content area.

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

OLED surfaces rely on **tonal layering** (`#0A0D12` -> `#121720` -> `#1A2230`) combined with `1px` `outline-variant` (`#273238`) hairline borders. Drop shadows are avoided on cards to keep dark-mode contrast razor sharp; only floating overlays (rest timer bar, FAB, modals) use subtle border separation and elevated `surface-container-high` fills.

## Shapes

Crisp, athletic corner radii: `16px` (`lg`) for routine and exercise cards, `12px` (`md`) for buttons, set inputs, and inner containers, `8px` (`DEFAULT`) for badges and type pills, and `9999px` (`full`) for filter chips, progress bars, and action FABs.

```yaml
rounded:
  sm: 4px
  DEFAULT: 8px
  md: 12px
  lg: 16px
  xl: 24px
  full: 9999px
```

## Motion & Micro-interaction

Fast, mechanical transitions suited for a gym utility. No decorative loops or bouncing animations.

```yaml
motion:
  tap-feedback:
    duration: 100ms
    delay: 0ms
    timingFunction: ease-out
  sheet-enter:
    duration: 220ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  sheet-exit:
    duration: 150ms
    delay: 0ms
    timingFunction: cubic-bezier(0.3, 0, 1, 1)
```

## Voice & Content Strategy

- **Language:** Latin American Spanish (`es-419`). Clear, direct, athletic, and free of marketing fluff.
- **Terminology:** Consistent gym vocabulary: *Rutina*, *Entreno*, *Serie*, *Repeticiones (Reps)*, *Peso*, *Descanso*, *Superserie*, *Al fallo*, *Calentamiento*, *Sobrecarga progresiva*, *PR (Récord Personal)*, *1RM estimado*, *Discos*.
- **Numbers & Units:** Tabular numerals (`tabular-nums`) for all weights (`62.5 kg`), reps (`8`), timers (`01:45`), and percentages (`85%`).
- **Button Labels:** Action-oriented verbs: *Iniciar entreno*, *Finalizar entreno*, *+ Serie*, *Exportar respaldo JSON*.

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Badge** → `@components/badge.html` — `badge-numeric`, `badge-dot`
- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Chip** → `@components/chip.html` — `chip-action`, `chip-input`, `chip-with-icon`
- **Tabs** → `@components/tabs.html` — `tabs-horizontal`, `tabs-with-icon`
