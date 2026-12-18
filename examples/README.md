# OverlapView Demo

[`OverlapViewDemo.aia`](OverlapViewDemo.aia) is a ready-to-import MIT App Inventor project that
demonstrates the maintained `dev.v5ati5h.overlap` package, including the ScrollArrangement fix and
the dim backdrop blocks.

## Importing

1. Download `OverlapViewDemo.aia` from this folder or from
   [Releases](https://github.com/V5ati5h/OverlapView/releases/latest).
2. In MIT App Inventor choose **Projects > Import project (.aia) from my computer**.
3. The project bundles the `dev.v5ati5h.overlap` extension in
   `assets/external_comps/dev.v5ati5h.overlap`, so it opens with the extension included.
4. If App Inventor asks for the extension separately, import `dev.v5ati5h.overlap.aix` first and
   then open the project.
5. Run it with the MIT App Inventor Companion or build an APK.

## What the demo shows

### 1. Layer stack inside a `VerticalScrollArrangement`

- `Screen1.Initialize` calls:
  - `MainContainer(StackScroll)`
  - `AddLayer(LayerBadge, "12", Overlap1.BottomCenter, 7)`
- `StackScroll` is a `VerticalScrollArrangement` with fixed height. This is the scenario that
  previously threw `ScrollView can host only one direct child`.
- `LayerBadge` is pinned at `BottomCenter` with 12dp margins and index `7`.
- The base content inside `StackScroll` still scrolls, and `BaseButton.Click` shows that content
  underneath the layer wrapper still receives taps.

### 2. Modal popup and dim backdrop

- `ShowModalButton.Click`:
  - sets `PopupPanel.Visible` to `true`,
  - calls `DimBackground(MainScroll, 55)`,
  - calls `Overlap(MainScroll, PopupPanel, "24", Overlap1.Center)`.
- `ClosePopupButton.Click` calls `RemoveOverlap(PopupPanel)` and `RemoveBackdrop(MainScroll)`.
- `Overlap1.BackdropClicked` closes the same popup when the dim area is tapped.

### 3. Backdrop helpers

- `ShowDimButton.Click` calls `ShowBackdrop(MainScroll, &HFF000000, 35, false)` for a
  non-blocking dim that leaves the content underneath touchable.
- `ClearButton.Click` removes any `Overlap` popup and the backdrop from `MainScroll`.

### 4. Safe invalid container handling

- `InvalidButton.Click` calls `Overlap` with a `Label` (`HeaderTitle`) as the container.
- The extension reports an error through `ErrorOccurred` instead of crashing.
- `Screen1.ErrorOccurred` writes the error message to `StatusLabel`.

## Components used

- `Overlap1` (`Overlap`, package `dev.v5ati5h.overlap`)
- `MainScroll` (`VerticalScrollArrangement`)
- `StackScroll` (`VerticalScrollArrangement`)
- `PopupPanel` (`VerticalArrangement`, hidden until shown)
- `LayerBadge` (`Label`, hidden until added as a layer)
- Buttons: `BaseButton`, `ShowModalButton`, `ShowDimButton`, `ClearButton`,
  `InvalidButton`, `ClosePopupButton`
- Labels for instructions, layer status and status output

## Notes

- Margins are in dp. `"12"` means 12dp on all sides; `"24"` means 24dp on all sides.
- `Overlap1.Center` and `Overlap1.BottomCenter` are gravity properties from the extension.
- The extension source lives in `src/dev/v5ati5h/overlap/Overlap.java`.
