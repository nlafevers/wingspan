# On-Device Acceptance Checklist

Manual checks to run on a physical device before a release. The JVM unit tests cover the
ballistics and geometry code, but everything below needs real GPS, real map tiles and a
real screen.

1. Topo and imagery basemaps both render, and the selected basemap persists across app
   restarts.
2. The GPS position dot with its accuracy circle appears; switching to manual mode and
   long-pressing the map moves the firing position.
3. Zone editing works end-to-end: drawing a polygon and a marker, dragging handles,
   inserting a vertex at a midpoint, deleting a point, renaming a zone, and deleting all
   zones.
4. Exporting zones to GeoJSON produces a file that opens correctly in geojson.io, and that
   file re-imports into the app.
5. Changing settings changes the computed ranges and fan sizes; fans are visibly cut by
   no-fire zones with a margin; tapping a fan shows magnetic bearings that agree with a
   separate compass app to within a few degrees.
6. An offline map area can be downloaded and still renders correctly with the device in
   airplane mode.
7. Firing-position snapshots can be captured, listed, opened in detail, annotated with
   notes, shared, shown back on the map, and exported together as a zip file.
8. Entering a wind speed enlarges the fan radius and widens the gap every fan keeps from
   each no-fire zone; clearing the wind speed restores the previous (unpadded) fans
   exactly.
9. In report mode the manual-position and recenter buttons stay usable; tapping records a
   shot from the current position without an "Add position" step, and moving, changing the
   load, or editing a zone creates a new position automatically. Shot rays end on the fan
   arc, with or without wind, and shots survive a restart. The exported PDF has the map
   page (every position, fan, and numbered shot with readable labels), a firing-record
   page with the configurations, positions, and shots tables (changed values in bold), and
   the appendix last, which correctly states GPS versus manual for each position and
   describes methodology only, printing no value that was set in Settings. Closing a
   snapshot shown on the map keeps it closed after visiting Settings or Offline maps.
