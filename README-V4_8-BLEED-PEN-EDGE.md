# v4_8 - Soft Mapping Pen (Bleed): ragged edge instead of plain blur
NOT COMPILED OR RUN. Only tools/InkEngine.kt changed (MAPPING_PEN_BLEED branch).
- Body line: finer width noise (cell ~0.3x size) stronger (0.10 -> 0.18) plus a sideways wobble of the centre line (0.20 x width) = small zig-zag edge.
- Halo: lighter (alpha 0.34 -> 0.26), more broken (jitter 0.22 -> 0.40, lateral 0.28), so it reads as a ragged fringe, not a smooth blur band.
- To tune: the numbers in the two pass(...) calls (jitter, cell, lateral).
