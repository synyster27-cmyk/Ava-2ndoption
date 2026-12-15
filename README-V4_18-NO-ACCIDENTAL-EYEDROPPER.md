# v4_18 - brush no longer turns into the eyedropper while drawing zoomed in
NOT COMPILED OR RUN.
Cause: brush long-press (350 ms) was cancelled only after the finger moved >12 DOCUMENT pixels. At high zoom that is 100+ screen px, so a slow stroke along a small gap stayed "held still", the timer fired, the stroke was discarded and the colour was picked.
Fix (MemeCanvasView): cancel after 4dp of SCREEN movement; and never convert once the stroke has more than 6 points.
Hold-still-to-pick still works. Delay is adjustable in the eyedropper settings.
