# Menu sounds (F-007)

Reflux's own, made in code (`MenuSoundDesign`): no recordings, nothing of anyone else's. Decision: DECISIONS.md, 2026-11-30.

| Sound | When | What it is | Length | Peak |
| --- | --- | --- | --- | --- |
| Move | Focus went somewhere; into the sidebar and out | One high soft tick | 34 ms | -30.5 dBFS |
| Open | Further in: a page, a panel, the keyboard, the sidebar widening | A soft pluck: one mid note (659 Hz) with a light octave, no glide (B-217) | 110 ms | -28.9 dBFS |
| Close | Back out of any of them | A tone falling a fifth | 140 ms | -29.6 dBFS |
| Confirm | A choice that took effect where it is | A muted low tap | 80 ms | -27.1 dBFS |
| Refused | A wrong PIN and its like | A low soft note | 150 ms | -28.0 dBFS |

- **Who hears them:** a controller, a remote, a keyboard's arrows. Never a mouse or a finger.
- **Never over what plays:** none in the player, and none while the mini-player plays. Android asks for no audio focus and uses the system's own volume for interface sounds.
- **Few:** a move at most every 90 ms, at 45 % while a direction is held; nothing beside another sound; the edge of a page is silent.
- **No backlog:** what is waiting to be played is small and fresh (`SoundQueue`). Only the newest move waits, and a move that waited more than 40 ms is dropped (D-64: AC-UX-29-2's 50 ms from focus to sound, the rest left to the device's start of the sound, measured on the Fire TV); the other four have their own lane (three at most, in order, dropped after 400 ms) and a move waiting beside one is dropped. Android keeps one track a sound, one thread and one idle check; the player never makes the caller wait.
- **No device, or a busy one:** dropped, never queued late; tried again half a minute later. The desktop holds a device only while it sounds and 0.8 s after.
- **Settings, "Menu sounds":** on until turned off, kept as a device setting.
- **Settings, "Menu sounds volume"** (AC-UX-29-4): five steps, 20 % to 100 %, 100 % until changed. It is kept as a device setting, apart from playback's volume, and shown while the sounds are on. Each step plays the confirm sound at the new level, so it is heard as it is chosen. It scales every sound's level, the held direction's lower level included, in `MenuSounds`, the one gateway. (This replaces the earlier line that a separate volume was considered and left out; UX-29's criterion asks for one.)
- One gateway (`MenuSounds`); a test fails if anything else plays a sound.

**Judged by ear, 2026-12-16 (Fire TV Stick 4K Plus):** the developer found the move and close sounds acceptable and disliked the old open sound (a tone rising a fifth); of five candidates auditioned on the stick (`SoundAuditionOnDeviceTest`), chose the soft pluck (B-217, D-73). Confirm and Refused have not been judged by ear. Levels and shapes are measured (`MenuSoundsTest`).
