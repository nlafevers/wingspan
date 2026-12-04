# Wingspan

![Concept illustration of range fans clipped around no-fire zones on a topographic map](docs/images/concept-art.jpg)

*Concept illustration. Real screenshots are below.*

Wingspan is a native Android app for hunters and shooters that computes shotgun ballistic
range fans around a firing position and displays them on a map, automatically clipped so
they never cross a user-drawn no-fire zone. It reports each fan's left and right limits as
magnetic compass bearings, applies a wind safety buffer that grows the fans and the margin
kept from every zone, and supports offline use in the field: downloadable map areas, a
manual position override for planning away from the range, timestamped firing-position
snapshots, and a report mode that records each shot with a single tap and exports a
printable PDF range report with a map page, tabulated load configurations, positions and
shots, and a model-and-assumptions appendix.

> **Wingspan is a planning aid, not a safety device.** Its ranges are model estimates under
> idealized conditions. Read the [safety disclaimer](#safety-disclaimer) before relying on it.

## Screenshots

| Topo map with a line zone | Imagery with marker zones | Report mode |
| :---: | :---: | :---: |
| ![Range fan on the USGS topo map, cut by a red no-fire line along a trail](docs/images/screenshot-topo-line-zone.png) | ![Range fan on USGS imagery, cut by circular no-fire zones around houses](docs/images/screenshot-imagery-marker-zones.png) | ![Report mode with two recorded shots and their magnetic bearings](docs/images/screenshot-report-mode.png) |

A [sample exported range report](docs/sample-report.pdf) shows the PDF output.

## Installing

Wingspan isn't on Google Play. Signed APKs are published on the
[Releases page](https://github.com/nlafevers/wingspan/releases).

1. On your phone, open the latest release and download `wingspan-<version>.apk`.
2. Open the downloaded file. Android will ask you to allow installs from your browser or
   file manager; allow it, then tap **Install**.
3. To update later, install the newer APK the same way. Your zones, snapshots and settings
   are kept. [Obtainium](https://github.com/ImranR98/Obtainium) can watch this repository
   and offer updates automatically.

### Requirements

- Android 8.0 (API 26) or newer.
- Google Play Services, which provides the GPS location.

### Permissions and privacy

- **Location** is used only to place the firing position on the map. It is never sent
  anywhere.
- **Internet** is used only to download map tiles from the USGS and Esri tile servers listed
  under [Basemap Attributions](#basemap-attributions). Offline map areas work with no
  connection.
- Zones, snapshots, settings and reports are stored only on the phone. Nothing leaves it
  unless you export or share it yourself. The app has no accounts, analytics or ads.

## Features

- **Map and basemaps** — a zoomable map with a choice of USGS topographic or satellite
  imagery base layers, selectable at any time; the choice persists across sessions. Map
  areas can be downloaded for offline use (see below), so the app remains usable without a
  network connection in the field.
- **No-fire zones with GeoJSON import/export** — draw markers (point + radius), polygons,
  and buffered lines directly on the map by tapping to place points and dragging to refine
  them (drag existing vertices/markers, insert a vertex at a midpoint handle, delete a
  point, rename or delete a zone). Zones persist locally and can be exported to, or
  imported from, standard GeoJSON files, with a choice to replace or merge on import.
- **Settings and ballistics model** — configure shot size, pellet material, muzzle
  velocity, and choke constriction. These drive a point-mass trajectory model (RK4
  integration, ISA sea-level atmosphere, a Mach-dependent smooth-sphere drag curve) that
  computes maximum range and an effective (pattern- and energy-limited) range. The
  maximum-range figures are cross-checked against Journee's rule of thumb (maximum range
  in yards is approximately 2200 times shot diameter in inches) for lead shot, and this
  cross-check is an executable unit test, not just a design note.
- **Range fans and magnetic bearings** — fans are cast outward from the firing position in
  every direction the model allows, cut wherever a ray would cross a no-fire zone (with a
  safety margin on either side of a blocked run), and drawn as an outer arc at maximum
  range with an inner arc at effective range. Tapping a fan shows its left and right limits
  as magnetic bearings, corrected for local declination.
- **Wind safety buffer** — entering a wind speed adds a safety pad to every fan's radius and
  to the margin every no-fire zone keeps between itself and a fan; the buffer only ever
  makes fans more conservative. Wind direction is not modeled — the buffer is a
  worst-case, direction-independent pad. Clearing the wind speed restores the unpadded
  fans and margins exactly.
- **Manual position override** — for planning or testing away from the range, a long-press
  on the map places the firing position manually instead of using a live GPS fix; a banner
  indicates when manual mode is active.
- **Offline map areas** — download the visible map area at a chosen zoom range for use with
  no network connection, with a region list showing download progress and allowing
  deletion. Offline downloads are served through a small in-app local HTTP server that
  hands MapLibre's offline downloader the same bundled basemap style used by the live map,
  so no external hosting is required.
- **Firing-position snapshots** — capture a timestamped snapshot of the current firing
  position (map image, position, settings, ranges, fans, and notes), browse a list of past
  snapshots, view details, add notes, share a snapshot, show it back on the map, or export
  all snapshots as a zip file.
- **Report mode with PDF export** — a dedicated mode for recording shots with a single tap:
  each tap records a shot from the current firing position, with no separate "Add position"
  step, and a new firing position is created automatically whenever the shooter moves or the
  load or fans change. A report can hold multiple firing positions, each keeping the fans and
  settings that applied when it was recorded, and survives an app restart. It exports as a
  PDF with a map page (every firing position, fan, and numbered shot with readable labels, a
  north arrow, a scale bar, and a load summary), a firing-record page tabulating the load
  configurations, positions, and shots (changed values shown in bold), and a "Model and
  assumptions" appendix last, which describes the methodology (without repeating any value
  set in Settings) and records whether each firing position came from a live GPS fix or a
  manual placement.

## Building From Source

Requires JDK 21 and the Android SDK (platform 36). The Gradle wrapper downloads everything
else.

### Android Studio

Open the project root in Android Studio and build/run the `app` module normally.

### Command line

```bash
./gradlew testDebugUnitTest      # JVM unit tests
./gradlew assembleDebug          # debug APK
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Debug builds install as **Wingspan** with the application ID `com.wingspan.app.debug`, so
they sit alongside a release install without touching its data.

### Project documents

- [`docs/releasing.md`](docs/releasing.md): how signed releases are built and published.
- [`docs/acceptance-checklist.md`](docs/acceptance-checklist.md): manual checks to run on a
  device before a release.
- [`docs/roadmap.md`](docs/roadmap.md): the implementation roadmap, with the design
  decisions behind the app.

## Basemap Attributions

- Topographic and imagery basemap tiles courtesy of the **USGS National Map**
  (basemap.nationalmap.gov).
- Additional satellite imagery from **Esri World Imagery** (server.arcgisonline.com):
  Esri, Maxar, Earthstar Geographics, and the GIS User Community.

## Data Sources and Validation

Wingspan's ballistics model relies on a handful of reference tables and constants, each of
a different kind of provenance:

- **Shot diameters** (`ShotSize`) are the nominal diameters of standard US commercial shot
  sizes, in inches. This is a nominal industry standard — a catalogued value that
  manufacturers converge on — rather than a physical measurement, and real pellets vary
  within manufacturing tolerance.
- **Pellet material densities** (`PelletMaterial`) are given in grams per cubic centimeter.
  Lead and steel densities are physical constants of the bulk metals (though real shot is
  usually alloyed and runs slightly below the pure figure). Bismuth is a commercial alloy
  rather than pure bismuth. Tungsten "TSS" is flagged separately: it is a **vendor-dependent
  alloy figure**, not a fixed standard — its density varies by manufacturer and loading, and
  the value used here is a representative mid-range figure.
- **Choke pattern ranges** (`Choke`) are conventional rules of thumb for the distance at
  which each choke constriction still holds a useful pattern. These are conventions, not
  measurements: real pattern performance depends on the specific load, the barrel, and the
  pattern-percentage criterion chosen. This table only affects the pattern-limited half of
  effective range and never affects maximum range.
- **Atmosphere and drag model** (`DragModel`) uses the ISA (International Standard
  Atmosphere) sea-level values for air density and speed of sound — physical constants of a
  defined reference atmosphere, not of any particular day's weather — together with a
  smooth-sphere drag curve tabulated against Mach number. The model does not correct for
  altitude, temperature, or humidity, and the drag curve reflects an idealized smooth
  sphere rather than the surface finish or deformation of real shot.

The provenance of every individual number above is recorded in place as KDoc comments on
the relevant declarations in `app/src/main/java/com/wingspan/app/domain/ballistics/`
(`ShotSize.kt`, `PelletMaterial.kt`, `Choke.kt`, `DragModel.kt`), so the reasoning behind
each figure travels with the code.

The maximum-range calculation is cross-checked against Journee's rule of thumb for lead
shot as an executable JUnit test (`RangeCalculatorTest`), not just a design-time claim.
More generally, all of `domain/` (including `domain/ballistics` and `domain/geo`) is pure
Kotlin with zero Android dependencies, and is covered entirely by JVM unit tests that run
without a device or emulator.

## Safety Disclaimer

The ranges and fans Wingspan computes are model estimates under idealized conditions —
they are not a guarantee of where shot will or will not land. Users must apply their own
safety margins on top of the app's output and must follow all applicable range rules and
local regulations. This app does not replace a range safety officer, and it should never be
the sole basis for a safety decision.

## License

Wingspan is free software, licensed under the [GNU General Public License v3.0](LICENSE).
It is a personal project, provided as is, without warranty of any kind.
