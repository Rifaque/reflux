# Menu sounds (F-007)

Reflux's own, made in code (`MenuSoundDesign`): no recordings, nothing of anyone else's. Decision: DECISIONS.md, 2026-11-30.

| Sound | When | What it is | Length | Peak |
| --- | --- | --- | --- | --- |
| Move | Focus went somewhere; into the sidebar and out | One high soft tick | 34 ms | -30.5 dBFS |
| Open | Further in: a page, a panel, the keyboard, the sidebar widening | A soft pluck: one mid note (659 Hz) with a light octave, no glide (B-217) | 110 ms | -28.9 dBFS |
| Close | Back out of any of them | A tone falling a fifth | 140 ms | -29.6 dBFS |
| Confirm | A choice that took effect where it is | A muted low tap | 80 ms | -27.1 dBFS |
| Refused | A wrong PIN and its like | A low soft note | 150 ms | -28.0 dBFS |


**Every kind of action and what it sounds like** (AC-UX-29-1; the kinds are UX-29's). The choice is made in one place, `AppState.heard`, from what the action did:

| Kind | Sound | Why |
| --- | --- | --- |
| Move | Move | Focus went somewhere |
| Open | Open | The surface went deeper: a page, a panel, the keyboard, the sidebar widening |
| Back | Close | The surface came back out, or Back went to another page |
| Confirm | Confirm | A choice that took effect where it is |
| Switch | Confirm | Turning a switch or choosing a step is a choice that takes effect where it is; a sound of its own would be a sixth to learn for the same meaning |
| Section | Open, or Close going to Home | Changing destination is going to another page. Home is where Back leads, so arriving there sounds like coming back |
| Playback start | None | The sound would land on the film's first second. The sounds are checked after the action, and once something plays they are not heard (AC-UX-29-5) |
| Pause and resume | None | Play and pause are never sounded (`PLAY_PAUSE` is left out); the picture and the controls say it, and the sound would fall on the film |
| Refused | Refused | A wrong PIN and its like |
| Edge | None | Pressing against the end of a page changes nothing, and a noise there is heard as a fault, many times in a row while a direction is held |

Every sound is Reflux's own, made in code from a few soft tones when first needed (`MenuSounds.synthesize`); no recorded or borrowed sound is shipped.
- **Who hears them:** a controller, a remote, a keyboard's arrows. Never a mouse or a finger.
- **Never over what plays:** none in the player, and none while the mini-player plays. Android asks for no audio focus and uses the system's own volume for interface sounds.
- **Few:** a move at most every 90 ms, and at most every 200 ms and at 45 % while moves follow each other within 260 ms, so that no more than one is on its way to the loudspeaker when they stop (B-345: a Fire TV Stick needs 177 to 208 ms for it); nothing beside another sound; the edge of a page is silent.
- **No backlog:** what is waiting to be played is small and fresh (`SoundQueue`). Only the newest move waits, and a move that waited more than 40 ms is dropped (D-64: AC-UX-29-2's 50 ms from focus to sound, the rest left to the device's start of the sound, measured on the Fire TV); the other four have their own lane (three at most, in order, dropped after 400 ms) and a move waiting beside one is dropped. Android keeps one track a sound, one thread and one idle check; the player never makes the caller wait.
- **No device, or a busy one:** dropped, never queued late; tried again half a minute later. The desktop holds a device only while it sounds and 0.8 s after.
- **Settings, "Menu sounds":** on until turned off, kept as a device setting.
- **Settings, "Menu sounds volume"** (AC-UX-29-4): five steps, 20 % to 100 %, 100 % until changed. It is kept as a device setting, apart from playback's volume, and shown while the sounds are on. Each step plays the confirm sound at the new level, so it is heard as it is chosen. It scales every sound's level, the held direction's lower level included, in `MenuSounds`, the one gateway. (This replaces the earlier line that a separate volume was considered and left out; UX-29's criterion asks for one.)
- One gateway (`MenuSounds`); a test fails if anything else plays a sound.

**Judged by ear, 2026-12-16 (Fire TV Stick 4K Plus):** the developer found the move and close sounds acceptable and disliked the old open sound (a tone rising a fifth); of five candidates auditioned on the stick (`SoundAuditionOnDeviceTest`), chose the soft pluck (B-217, D-73). Confirm and Refused have not been judged by ear. Levels and shapes are measured (`MenuSoundsTest`).
