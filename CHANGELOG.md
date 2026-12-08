# Changelog

All notable changes to this project are documented in this file.

## 1.7.0 - Update 8 Support - 2026-12-08

### Changed
- Added Hytale Update 8 (`0.8.0` pre-releases) support in the same jar as Update 7, and dropped Update 5 and Update 6 support. The server range is now `>=0.7.0 <0.9.0`, and the optional Tamework range is `>=3.0.0 <7.0.0`.

## 1.6.0 - Tamework 5 and Update 7 - 2026-10-04

### Added
- Added Hytale Update 7 compatibility, including the `0.7.0-pre.4` pre-release, while retaining Update 5 and Update 6 support.
- Added Tamework 5 companion store diagnostics: records per location, unreadable records, last flush time, and last write failure. The optional Tamework dependency range is now `>=3.0.0 <6.0.0`.
- Added Spawn Source under Lifecycle / Persistence, including beacon, spawn-marker, and world-spawn asset names when available.

## 1.5.2 - Beacon Descriptor Migration - 2026-09-01

### Changed
- Moved the passive telemetry descriptor to `Server/Beacon/project.json` for the Beacon telemetry namespace.

## 1.5.1 - Stable 0.6 Compatibility Hotfix - 2026-08-27

### Changed
- Moved the telemetry descriptor to `Server/Telemetry/project.json`, updated it to the current stats descriptor schema, and removed dev endpoint overrides so Alec's Telemetry uses its default hosted endpoint.
- Standardized the Hytale server compatibility range on `>=0.5.0 <0.7.0`.

## 1.5.0 - Runtime Harness Evidence and Telemetry Stats - 2026-06-18

### Added
- Added richer NPC runtime harness evidence, including causal-chain assertions, correlated action and sensor observers, fixture-derived combat line-of-sight checks, explicit action outcome evidence, and sensor distance-band assertions.
- Added runtime block fixture reset mutations and related allowlist updates for more complete fixture-driven scenario coverage.
- Added a telemetry consent icon and stats descriptor so Alec's NPC Inspector can opt into hosted usage summaries through the shared telemetry consent flow.

### Changed
- Updated release metadata for Hytale `0.5.x`, Modtale `0.5.3`, and project version `1.5.0`.

### Fixed
- Updated hosted telemetry stats routing to the current Alec telemetry ingest endpoint used by the shared rollout.

## 1.4.2 - Asset Pack Icon - 2026-06-07

### Added
- Added a 256x256 in-game icon for the NPC Inspector asset pack.

## 1.4.1 - Update 5 Compatibility - 2026-05-28
### Changed
- Updated Hytale compatibility metadata for the Update 5 `0.5.x` patchline.
- Updated the pinned overlay HUD and item-use messaging paths for Update 5 API changes.

### Fixed
- Fixed the Update 5 crash caused by removed Hytale vector classes in NPC highlight visualization and targeting.
- Updated inspector distance math, display-name lookup, and active hotbar handling for Update 5 runtime APIs.

## 1.4.0 - Tamework API Sections + Update 4 Compatibility - 2026-03-31
### Added
- Added API-backed Tamework inspector sections that surface Tamework state through integration hooks when Alec's Tamework is present.

### Changed
- Bumped `ServerVersion` compatibility in `manifest.json` to `2026.03.26-89796e57b`.

### Fixed
- Updated highlight visualization wiring to align with Update 4 `DebugUtils` debug-flag behavior.
- Removed builder-tool classification from the NPC Inspector item so it no longer appears under builder-only tooling rules.

## 1.3.0 - HStats Telemetry + Runtime UUID Override - 2026-03-14
### Added
- Added HStats telemetry bootstrap for Alec's NPC Inspector, including server-owner opt-out support through `hstats-server-uuid.txt`.
- Added optional runtime override for the HStats plugin UUID via `-Dalecsnpcdebuginspector.hstats.uuid` or `ALECS_NPC_INSPECTOR_HSTATS_UUID`.

## 1.2.0 - Roster Pause Signal + Release Pipeline Updates - 2026-03-11
### Added
- Added a roster warning when world game time is paused, to clarify when timer/cooldown-driven debug values are not advancing.
- Added CurseForge update-check metadata in `manifest.json` (`UpdateChecker.CurseForge = 1476193`) so supported clients can detect newer versions.

### Changed
- Bumped project version to `1.2.0` in `pom.xml`.
- Updated README shields/badges.
- Aligned release/build automation with the Hytale downloader packaging flow (`publish.yml` and release scripts).

## 1.1.1 - 2026-03-07
### Added
- Added Recent Events category filters (`Core`, `Targeting`, `Timers`, `Alarms`, `Needs`, `Flock`) to control event log noise.

### Changed
- Moved Recent Events filters into the `Recent Events` section for a more consistent inspector layout.
- Improved state transition rendering to mark component-local fallback substates with `[L]` (for example `NeedSeekWater.[L]Start`) while preserving normal role substates when available.

### Fixed
- Fixed roster-to-page navigation timing to prevent intermittent CustomUI missing-selector errors when opening Inspector or Debug Flags.
- Fixed Recent Events filter selector update order so filter values are applied only after the filter row exists.

## 1.1.0 - 2026-03-05
- Added an optional Tamework inspector extension that appears only when Alec's Tamework is detected.
- Added Tamework-specific debug fields for key systems (owner/tamed/hook, name, links, happiness, needs, breeding, traits, attachments, and life stage).
- Added a custom icon for the NPC Inspector tool.
- Fixed Creative Builder Tools menu integration so the NPC Inspector tool shows its display name correctly.

## 1.0.0 - 2026-03-02
- First stable release of Alec's NPC Inspector! as a standalone mod.
- Added the in-game NPC Debug Inspector tool with link/unlink roster management.
- Added inspector, pinned overlay, and debug flags UI surfaces.
- Added release automation pipeline (`publish.yml`, release scripts, and publish config).
