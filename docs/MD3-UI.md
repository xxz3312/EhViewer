# Material 3 interface refresh

This refresh keeps the existing Compose destinations, download actions, search and paging pipeline, local database and native reader unchanged.

- Phone: four primary destinations (Home, Favorites, Downloads, Settings) with the existing overflow drawer retained. Wide layouts use a navigation rail.
- Search: pinned title and rounded search field, with existing actions and expanded suggestions. Gallery and download filter chips operate on the existing filter state.
- List/Detail/Downloads: tonal surfaces, outlined cards, role-based colors, larger spacing, rounded images, primary reading and secondary download actions.
- Settings: scrollable grouped Material 3 cards. Dynamic system colors and the AMOLED option are retained; supported older devices keep wallpaper palettes and a green fallback.

## Manual validation checklist

- [ ] Android 8+ default flavor; API 23 legacy flavor where supported.
- [ ] Home → search → gallery detail → reader → Back, ensuring reading position persists.
- [ ] Favorites: grid/list, long press selection, filtering, and drawer navigation.
- [ ] Downloads: switch states, start/pause, selection, refresh, and label filters.
- [ ] Settings: screen links, back navigation and preferences.
- [ ] Rotate / resize: compact bottom navigation, expanded rail, keyboard and status/navigation bar insets.
- [ ] Light, dark, wallpaper dynamic color and AMOLED; 1.3× font scale.
- [ ] Confirm existing cover loading and native archive reader still work.

The checklist is for device validation; it does not assert that these scenarios have already been tested.

## Reader seekbar thumbnail strip

- Open a gallery detail page, scroll through multiple preview batches, then enter the reader.
- Reveal the reader controls and drag the slider. The highlighted thumbnail and target page follow the slider; release to navigate.
- Swipe the thumbnail row independently and tap a tile to navigate. Verify both left-to-right and right-to-left modes.
- Verify previously browsed gallery preview batches share metadata and Coil cache keys; uncached batches load only when visible.
- Verify downloaded folders and CBZ/ZIP archives in airplane mode; local thumbnails use bounded sampled decoding, not full-page network requests.
- Disable the thumbnail preference in reader settings to restore the original seekbar behavior.
