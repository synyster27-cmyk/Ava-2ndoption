# v4_17
NOT COMPILED OR RUN.
- Confetti: now two emitters. Half falls from above the top edge, half is shot up from the bottom edge and falls back (gravity), staggered over the first 0.5 s, 2.8 s total.
- Soft Mapping Pen (Bleed): halo reduced from a wide soft glow (1.55x width, alpha 26%) to a tight broken fringe (1.24x, alpha 42%, finer noise); fewer, closer specks; core wobble finer (cell 0.22*size). Goal: crisp uneven ink edge, not blur.
- Tuning knobs: the two pass(...) calls and the speck threshold (h1 > 0.68) in tools/InkEngine.kt.
