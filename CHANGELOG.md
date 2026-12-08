# Changelog

## [Unreleased]

## [0.3.0] - 2026-12-09

### Changed

- The plugin needs herdr-core 0.1.23 or later.

### Removed

- Copy > Session File of the sidebar context menu.
- Resume (toolbar, context menu, double-click and Enter), Copy > Resume Command, the Resume command label key and the setting for double-click. After a reboot or a core restart, herdr-core brings back the agent of a kept terminal if the agent supports OSC 7577.

### Fixed

- Sort By > Recent and the time since the last status change no longer move when only the status message changes.
- A herdr-core started by the plugin gives its terminals the login shell environment, not the IDE's. Before, with an IDE opened from the Dock, its terminals had only the system PATH.

## [0.2.0] - 2026-11-09

### Added

- Terminal tabs open again when the IDE restarts.
- The sidebar selects the row of the active terminal tab. View Options > Always Select Opened Terminal turns it off.
- The `herdr-attach` helper for Intel macOS and Linux (x86_64 and aarch64). Kitty graphics do not show as base64 text on these platforms.

### Fixed

- Split of a terminal tab moves the tab instead of showing the terminal twice.

## [0.1.0] - 2026-11-05

### Added

- First release.

[Unreleased]: https://github.com/knthmn/herdr-idea-plugin/compare/v0.3.0...HEAD
[0.3.0]: https://github.com/knthmn/herdr-idea-plugin/compare/v0.2.0...v0.3.0
[0.2.0]: https://github.com/knthmn/herdr-idea-plugin/compare/v0.1.0...v0.2.0
[0.1.0]: https://github.com/knthmn/herdr-idea-plugin/commits/v0.1.0
