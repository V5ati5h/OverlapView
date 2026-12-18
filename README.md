# OverlapView

<p align="center">
  <strong>Create overlapping layouts, floating layers, popups and dim backdrops in MIT App Inventor 2.</strong>
</p>

<p align="center">
  <a href="https://github.com/V5ati5h/OverlapView/releases/latest"><img src="https://img.shields.io/github/v/release/V5ati5h/OverlapView?style=for-the-badge&color=blue" alt="Latest Release"/></a>
  <a href="https://github.com/V5ati5h/OverlapView/releases"><img src="https://img.shields.io/github/downloads/V5ati5h/OverlapView/total?style=for-the-badge&color=green" alt="Downloads"/></a>
  <img src="https://img.shields.io/badge/Android-5.0%2B%20(API%2021%2B)-brightgreen?style=for-the-badge" alt="Android 5.0+"/>
  <img src="https://img.shields.io/badge/Rush-v2-blueviolet?style=for-the-badge" alt="Rush v2"/>
  <img src="https://img.shields.io/badge/License-MIT-green?style=for-the-badge" alt="MIT License"/>
</p>

<p align="center">
  <a href="https://github.com/V5ati5h">GitHub</a> |
  <a href="https://www.youtube.com/@V5ati5h">YouTube</a>
</p>

---

## Package Notice

OverlapView now uses the package name **`dev.v5ati5h.overlap`** and the component name **`Overlap`**.

The old package **`com.vsatish.overlapview`** (component `OverlapView`) is **no longer updated**.
All new releases, fixes and features will be published only for **`dev.v5ati5h.overlap`**.
Existing block names and signatures are preserved for compatibility, including `MainContainer`,
`AddLayer`, `Overlap`, `GetLayerIndex`, the original `Buttom*` properties and the
RePosition positioning blocks.

> **Updating an old project?** Because the package and component name changed, import
> `dev.v5ati5h.overlap.aix`, replace the old `OverlapView` component with the new `Overlap`
> component, and reconnect its blocks. The old extension can remain installed for projects that
> have not been migrated yet.

---

## Downloads

| File                                                                                         | Package                 | Description                                               |
| -------------------------------------------------------------------------------------------- | ----------------------- | --------------------------------------------------------- |
| [**OverlapView 5.0 Extension**](https://github.com/V5ati5h/OverlapView/releases/latest) | `dev.v5ati5h.overlap` | The importable `.aix` extension for new projects.       |
| [**OverlapView Demo Project**](examples/OverlapViewDemo.aia)                            | `dev.v5ati5h.overlap` | Ready-to-import `.aia` demo with the extension bundled. |
| [**Block Reference**](https://github.com/V5ati5h/OverlapView/releases/latest)           | `dev.v5ati5h.overlap` | Generated Markdown block documentation.                   |
| [**Source Code**](https://github.com/V5ati5h/OverlapView)                               | `dev.v5ati5h.overlap` | Public repository, open for issues and pull requests.     |

Each [GitHub Release](https://github.com/V5ati5h/OverlapView/releases/latest) contains:

- `dev.v5ati5h.overlap.aix` - the extension
- `dev.v5ati5h.overlap.md` - generated block reference
- `OverlapViewDemo.aia` - demo project with the extension bundled

Direct download links for the latest release:
[dev.v5ati5h.overlap.aix](https://github.com/V5ati5h/OverlapView/releases/latest/download/dev.v5ati5h.overlap.aix) |
[OverlapViewDemo.aia](https://github.com/V5ati5h/OverlapView/releases/latest/download/OverlapViewDemo.aia) |
[dev.v5ati5h.overlap.md](https://github.com/V5ati5h/OverlapView/releases/latest/download/dev.v5ati5h.overlap.md)

---

## Installation

1. Download `dev.v5ati5h.overlap.aix` from
   [Releases](https://github.com/V5ati5h/OverlapView/releases/latest).
2. Open your MIT App Inventor 2 project.
3. Go to **Palette > Extension**, click **Import extension**, and select the `.aix` file.
4. Drag the **Overlap** component into your project.
5. Use the blocks listed in the [Blocks](#blocks) section below.

**Requirements:** Android 5.0+ (API 21+), built with [Rush CLI](https://github.com/ShreyashSaitwal/rush-cli) v2.

---

## Demo Project (AIA)

[`examples/OverlapViewDemo.aia`](examples/OverlapViewDemo.aia) is a ready-to-import MIT App Inventor
project that demonstrates the main OverlapView blocks in one screen:

- `MainContainer` + `AddLayer` inside a `VerticalScrollArrangement` (the case that previously
  crashed with `ScrollView can host only one direct child`),
- `Overlap` + `DimBackground` + `RemoveOverlap` + `RemoveBackdrop`,
- `BackdropClicked` to close the popup when the dim area is tapped,
- a close button inside the overlay to show that child clicks still work,
- `ShowBackdrop` with `blockTouches = false` for a non-blocking dim,
- invalid container handling using `ErrorOccurred` instead of an app crash.

Import the `.aia` into MIT App Inventor (**Projects > Import project (.aia) from my computer**).
The demo bundles the `dev.v5ati5h.overlap` extension in `assets/external_comps`. If App Inventor
asks for the extension separately, import `dev.v5ati5h.overlap.aix` first and then import the
`.aia`.

See [`examples/README.md`](examples/README.md) for the full component and block walkthrough.

---

## Features and Fixes

- **ScrollArrangement support:** `MainContainer`, `AddLayer`, `Overlap` and
  `ShowBackdrop` work with `VerticalScrollArrangement` and `HorizontalScrollArrangement`
  containers. Scroll containers are hosted internally so overlays float above them without
  adding a second direct child to the `ScrollView`.
- **No Canvas / non-container crashes:** Passing a `Canvas`, `Label` or other non-container
  component as a container reports a friendly `ErrorOccurred` event instead of throwing a
  `ClassCastException`.
- **No unsafe container casts:** The old `(FrameLayout)` and `(ViewGroup)` casts were removed.
- **Safer margins:** Margins accept one, two or four dp values, decimals, brackets and whitespace.
  Invalid input reports an error instead of crashing.
- **Layer margins fixed:** Margins are applied to the real `LinearLayout.LayoutParams` after the
  layer view is added.
- **Layer and overlay lifecycle:** Added `RemoveOverlap`, `ClearOverlays`, `BringToFront` and
  `SendToBack`.
- **Backdrop / modal dimming:** Added `DimBackground`, `ShowBackdrop`, `RemoveBackdrop` and the
  `BackdropClicked` event.
- **Z-order helpers:** `SetLayerIndex` sets `translationZ`; `GetZIndex` and `GetViewId` return
  explicit values; `GetLayerIndex` supports both layer ids and Z-order indexes.
- **Naming compatibility:** Kept the original `Buttom*` names, and added
  correctly spelled `Bottom*` property aliases.

---

## Quick Start

### Stack layers inside an arrangement

```text
when Screen1.Initialize
  call Overlap1.MainContainer
    mainLayout = StackArrangement

  call Overlap1.AddLayer
    component = MyLayer
    margins   = "12"
    gravity   = Overlap1.BottomCenter
    index     = 7
```

`MainContainer` creates a full-size layer stack inside the arrangement. Each `AddLayer` call adds another layer on top. The `index` is assigned as the view id and can be read
with `GetLayerIndex(component)`.

### Show a modal popup with a dim backdrop

```text
when ShowPopupButton.Click
  set PopupPanel.Visible to true
  call Overlap1.DimBackground
    container      = MainArrangement
    opacityPercent = 55
  call Overlap1.Overlap
    container = MainArrangement
    layout    = PopupPanel
    margin    = "24"
    gravity   = Overlap1.Center
```

`DimBackground` adds a black backdrop behind the popup and blocks touches to the content
underneath. `ShowBackdrop(container, color, opacityPercent, blockTouches)` allows a custom colour
and either blocking or touch-through behaviour.

### Close the popup

```text
when Overlap1.BackdropClicked(container)
  call Overlap1.RemoveOverlap
    layout = PopupPanel
  call Overlap1.RemoveBackdrop
    container = MainArrangement
  set PopupPanel.Visible to false
```

Tapping a blocking backdrop fires `BackdropClicked`. A button inside the popup can call the same
`RemoveOverlap` / `RemoveBackdrop` blocks.

---

## Margins Format

All margins are in **dp** (density-independent pixels). Values may be given with or without
surrounding `[ ]` and separated by commas, spaces or semicolons:

| Input                | Meaning                                |
| -------------------- | -------------------------------------- |
| `"8"`              | 8dp on all four sides                  |
| `"12, 4"`          | 12dp left/right, 4dp top/bottom        |
| `"5, 10, 5, 20"`   | left, top, right, bottom               |
| `"[5, 10, 5, 20]"` | same as above (legacy JSON-array form) |
| `""`               | no margin                              |

Invalid margins report a descriptive `ErrorOccurred` event instead of crashing.

---

## Blocks

Full generated documentation is included with every release as
`dev.v5ati5h.overlap.md` and in the online
[Block Reference](https://github.com/V5ati5h/OverlapView/releases/latest).

### Overlay and layer stack

| Block                                            | Description                                                                                                                                      |
| ------------------------------------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------ |
| `MainContainer(mainLayout)`                    | Creates the full-size layer stack inside a container arrangement. Call before `AddLayer`.                                      |
| `AddLayer(component, margins, gravity, index)` | Adds a component as a new layer to the stack.                                                                                                    |
| `Overlap(container, layout, margin, gravity)`  | Places a component as an overlay inside a container.                                                                                             |
| `GetLayerIndex(component)`                     | Returns the layer index. For `AddLayer` layers this is the assigned index; if `SetLayerIndex` was used, returns the Z index. |
| `GetViewId(component)`                         | Returns the Android view id (the layer index assigned by `AddLayer`).                                                                          |
| `GetZIndex(component)`                         | Returns the explicit Z index (`translationZ`).                                                                                                 |
| `RemoveOverlap(layout)`                        | Removes an overlay created by `Overlap` and returns `true` if removed.                                                                       |
| `ClearOverlays(container)`                     | Removes all `Overlap` popups from a container and returns how many were removed.                                                               |
| `BringToFront(component)`                      | Brings the component or its layer/overlay to the front of its parent.                                                                            |
| `SendToBack(component)`                        | Sends the component or its layer/overlay behind its siblings.                                                                                    |

### Backdrop

| Block                                                            | Description                                                                                                                   |
| ---------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------- |
| `DimBackground(container, opacityPercent)`                     | Adds a black backdrop behind overlays and blocks touches to content underneath.                                               |
| `ShowBackdrop(container, color, opacityPercent, blockTouches)` | Adds a custom-colour backdrop behind overlays. Set `blockTouches` to `true` to consume taps and fire `BackdropClicked`. |
| `RemoveBackdrop(container)`                                    | Removes the backdrop and returns `true` if one was removed.                                                                 |

Event: `BackdropClicked(container)` fires when a blocking backdrop is tapped.

### Positioning and Z-order

| Block                                                                                               | Description                                                                                                          |
| --------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------- |
| `SetPosition(component, x, y)`                                                                    | Moves a component to X/Y coordinates in dp.                                                                          |
| `GetLeft(component)` / `GetTop(component)` / `GetRight(component)` / `GetBottom(component)` | Return the component edges in dp.                                                                                    |
| `AddBelow(component, anchor, spacing)`                                                            | Places `component` directly below `anchor` with dp spacing.                                                      |
| `AddNextTo(component, anchor, spacing)`                                                           | Places `component` directly right of `anchor` with dp spacing.                                                   |
| `SetLayerIndex(component, index)`                                                                 | Sets the Z layer index (`translationZ`). Higher values draw above lower values.                                    |

### Gravity properties

Original property names preserved:

`Left`, `Right`, `Start`, `End`, `Top`, `TopCenter`, `TopLeft`, `TopRight`, `Center`,
`CenterLeft`, `CenterRight`, `Buttom`, `ButtomCenter`, `ButtomLeft`, `ButtomRight`

Correctly spelled aliases also provided:

`Bottom`, `BottomCenter`, `BottomLeft`, `BottomRight`

---

## Migrating from `com.vsatish.overlapview`

The old `com.vsatish.overlapview` package is frozen and will not receive further updates.
To move a project to the maintained package:

1. Download `dev.v5ati5h.overlap.aix` from
   [Releases](https://github.com/V5ati5h/OverlapView/releases/latest) and import it into your
   project.
2. Drag the new **Overlap** component into the Designer.
3. Replace the old `OverlapView` component's blocks with the new `Overlap` blocks. Block names and
   parameter order match the original released blocks (`MainContainer`, `AddLayer`, `Overlap`,
   `GetLayerIndex`).
4. Test the screen on a device or Companion, especially any ScrollArrangement containers, popups
   and backdrops.

The old package is not removed from existing projects; it simply stops receiving updates.

---

## Building from Source

This repository is a [Rush](https://github.com/ShreyashSaitwal/rush-cli) v2 project. All extension
source lives in `src/`.

### Requirements

- [Rush CLI](https://github.com/ShreyashSaitwal/rush-cli) v2
- JDK 17 or newer

### Build

```bash
rush build
```

This compiles `src/` and writes:

```text
out/dev.v5ati5h.overlap.aix
out/dev.v5ati5h.overlap.md
```

For an optimized release build:

```bash
rush build --optimize
```

The demo project is kept in `examples/OverlapViewDemo.aia` and bundles the built extension in
`assets/external_comps/dev.v5ati5h.overlap`.

---

## Releases and CI

The repository uses the **`main` branch only**. Every push to `main` runs the GitHub Actions
workflow in `.github/workflows/build.yml`, which:

1. builds the extension with `rush build --optimize`,
2. reads the version from `rush.yml`,
3. creates or updates the GitHub Release tagged `v<version>`,
4. attaches `dev.v5ati5h.overlap.aix`, `dev.v5ati5h.overlap.md` and `OverlapViewDemo.aia`.

To publish a new version, update `version` in `rush.yml` and push to `main`. A `v*` tag push is
also supported, but the tag must match the version in `rush.yml` (for example `v5.0.0`). Pull
requests build and upload workflow artifacts without publishing a release.

---

## Contributing

This project is public and contributions are welcome. Open an issue or pull request on
[GitHub](https://github.com/V5ati5h/OverlapView/issues) for bug reports, block improvements,
documentation fixes or demo ideas.

When contributing:

- Keep existing block names, parameter order and property names backward compatible.
- Run `rush build` before opening a pull request.
- Update `README.md`, `out/dev.v5ati5h.overlap.md` notes or `examples/` when adding or changing
  blocks.
- Test changes in MIT App Inventor on a device or Companion when possible.

---

## Documentation and Links

- [Original Community Thread](https://community.appinventor.mit.edu/t/overlap-view-extension-create-overlying-layout/27540)
- [GitHub Repository](https://github.com/V5ati5h/OverlapView)
- [Latest Release and Downloads](https://github.com/V5ati5h/OverlapView/releases/latest)
- [Issue Tracker](https://github.com/V5ati5h/OverlapView/issues)
- [Demo Project Notes](examples/README.md)
- [Rush CLI Documentation](https://github.com/ShreyashSaitwal/rush-cli)
- [MIT App Inventor](https://appinventor.mit.edu/)

---

## Repository Layout

```text
src/dev/v5ati5h/overlap/Overlap.java   Extension source (dev.v5ati5h.overlap)
src/AndroidManifest.xml                Extension manifest
src/proguard-rules.pro                 ProGuard rules for optimized builds
assets/icon.png                        Extension icon
examples/OverlapViewDemo.aia           Ready-to-import demo project
examples/README.md                     Demo walkthrough
.github/workflows/build.yml            Build and release workflow
rush.yml                               Rush v2 configuration
README.md                              Project documentation
LICENSE                                MIT License
```

---

## Support the Developer

OverlapView is free to use. If it saves you time or helps your project, consider supporting
development:

<p align="center">
  <a href="https://buymeacoffee.com/v5ati5h"><img src="https://img.shields.io/badge/Buy%20Me%20a%20Coffee-v5ati5h-FFDD00?style=for-the-badge&logo=buy-me-a-coffee&logoColor=black" alt="Buy Me a Coffee"/></a>
  <a href="https://paypal.me/v5ati5h"><img src="https://img.shields.io/badge/PayPal-v5ati5h-00457C?style=for-the-badge&logo=paypal&logoColor=white" alt="PayPal"/></a>
</p>

- **Buy Me a Coffee**: [https://buymeacoffee.com/v5ati5h](https://buymeacoffee.com/v5ati5h)
- **PayPal**: [https://paypal.me/v5ati5h](https://paypal.me/v5ati5h)

---

## License

MIT License. See [LICENSE](LICENSE) for details.

Created by [Satish Vishwakarma (V5ati5h)](https://github.com/V5ati5h).
