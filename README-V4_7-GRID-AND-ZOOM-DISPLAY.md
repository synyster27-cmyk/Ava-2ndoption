# v4_7 - 1px grid + Smooth/Pixelated (closer to ibis)
NOT COMPILED OR RUN. Build and test on device.
- Grid spacing now goes down to 1 px (was 4). Lines closer than ~3 screen px are hidden until you zoom in, and only on-screen lines are drawn (fast).
- Grid Settings: new Position X / Position Y (-256..256 px).
- View menu: "Display When Zoomed" is now Smooth / Pixelated (replaces the "Interpolation on Zoom In" switch; same setting underneath). The old None/Grid/Dot row is renamed "Pixel Markers (400%+)".
Not done: stroke-edge softness and the stray specks next to strokes (need to know which brush), Grid 2, Grid Reset button.
