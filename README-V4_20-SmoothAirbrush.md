# v4_20 — Smooth shading airbrush
- Brush style SOFT (Airbrush category -> "Soft") now renders through AirbrushEngine in smooth mode: soft gradient only,
  no spray droplets, finer spacing, gentle build-up. Intended for shadows/shades like ibis' soft airbrush.
- "Airbrush" keeps the spray-can look (speckled halo) unchanged.
- Files: tools/AirbrushEngine.kt (new `smooth` param), MemeCanvasView.kt (live preview + commit route SOFT to engine).
- NOT compiled or run.
