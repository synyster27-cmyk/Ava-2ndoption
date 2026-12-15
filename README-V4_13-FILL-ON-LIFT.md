# v4_13 - Bucket fill happens on finger lift (like ibis)
NOT COMPILED OR RUN.
Before: the Bucket filled the moment the first finger touched, so starting a two-finger zoom/pan with the Fill tool filled the canvas first.
Now (non-continuous Fill): touch is remembered; fill runs only on lift if the finger did not move more than 2x touch slop and no second finger joined. A second finger cancels it and starts navigation.
Continuous fill mode is unchanged. Code: MemeCanvasView.onTouchEvent + abortGestureForNavigation.
Not found: the reason zoom/move fails for you. See chat.
