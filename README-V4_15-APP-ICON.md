# v4_15 - new app icon (A + brush), no white background
- Cut the rounded square out of the supplied image: transparent corners, no light fringe.
- Adaptive icon (Android 8+): dark gradient background (drawable/ic_launcher_dark_bg.xml) + white A/brush foreground (drawable-nodpi/ic_ava_launcher_foreground.png, 432px, kept inside the safe zone so no mask clips it) + monochrome layer for themed icons (Android 13+).
- Legacy icons (mipmap-mdpi..xxxhdpi, square and round) regenerated with transparency.
- The old green background and previous foreground are no longer used (files left in place: ic_launcher_green_bg, ic_ava_launcher_background.png).
