# Menu sounds (F-007)

Reflux's own, made in code (`MenuSoundDesign`): no recordings, nothing of anyone else's. Decision: DECISIONS.md, 2026-11-30.

| Sound | When | What it is | Length | Peak |
| --- | --- | --- | --- | --- |
| Move | Focus went somewhere; into the sidebar and out | One high soft tick | 34 ms | -30.5 dBFS |
| Open | Further in: a page, a panel, the keyboard, the sidebar widening | A tone rising a fifth | 150 ms | -28.9 dBFS |
| Close | Back out of any of them | The same fifth, falling | 140 ms | -29.6 dBFS |
| Confirm | A choice that took effect where it is | A muted low tap | 80 ms | -27.1 dBFS |
| Refused | A wrong PIN and its like | A low soft note | 150 ms | -28.0 dBFS |

- **Who hears them:** a controller, a remote, a keyboard's arrows. Never a mouse or a finger.
- **Never over what plays:** none in the player, and none while the mini-player plays. Android asks for no audio focus and uses the system's own volume for interface sounds.
- **Few:** a move at most every 90 ms, at 45 % while a direction is held; nothing beside another sound; the edge of a page is silent.
- **No backlog:** what is waiting to be played is small and fresh (`SoundQueue`). Only the newest move waits, and a move that waited more than 80 ms is dropped; the other four have their own lane (three at most, in order, dropped after 400 ms) and a move waiting beside one is dropped. Android keeps one track a sound, one thread and one idle check; the player never makes the caller wait.
- **No device, or a busy one:** dropped, never queued late; tried again half a minute later. The desktop holds a device only while it sounds and 0.8 s after.
- **Settings, "Menu sounds":** on until turned off, kept as a device setting. A separate volume was considered and left out: there is nothing to turn down to.
- One gateway (`MenuSounds`); a test fails if anything else plays a sound.

**Not judged by ear by anyone yet.** Levels and shapes are measured (`MenuSoundsTest`); whether they are pleasant is the owner's to say.
