> **Historical (archived 2026-12-03).** Part of the record of the Beta 3 programme (2026-11-29 to 2026-12-02), moved from `docs/release/beta-3-execution/` unchanged apart from its links. Not a current plan. Current documents: [README.md](../../../README.md#documentation); this archive: [history/README.md](../README.md).

# Beta 3 qualification: announcement, device checklists, acceptance evidence, store readiness

**Beta 3 is qualified for beta distribution (the developer, 2026-12-02; [the decision](BETA-3-QUALIFICATION-DECISION.md)).** The device checklists below are **optional follow-up confidence work**, not conditions of the Beta 3 milestone. RC 1's proposed mandatory checks are in [RC-1-PLAN.md](../../roadmap/releases/rc-1/README.md), section 6.

Prepared 2026-12-02 on the owner's instructions (DECISIONS.md, "Beta 3 observation: the owner's decisions after the statistics reading"). **Nothing here has been sent, installed, invited, applied for or published.** Each step that touches a tester, a device or a store console needs the owner's yes for that step. Results go to [BETA-3-OBSERVATION-REGISTER.md](BETA-3-OBSERVATION-REGISTER.md) and [VERIFICATION.md](../../verification/VERIFICATION.md), each with its environment.

## 1. The Beta 3 announcement

**The owner's decision (2026-12-02, final unless the owner changes it): this announcement is not sent.** The draft below is kept for reference only. It is not evidence that anyone was notified, and the owner is not asked about it again. Its consequence for the testing window is in [BETA-3-QUALIFICATION-DECISION.md](BETA-3-QUALIFICATION-DECISION.md), section 7.

**What the records hold (searched 2026-12-02).** Nothing records an announcement of Beta 3 or Beta 2 being sent:
- the release runbook says "Not done here: the testers' announcement";
- BETA.md holds Beta 2's text, marked "not sent" by the agent;
- VERIFICATION.md says "Announcement: not sent";
- the session handover lists announcing as the owner's;
- no owner message in the agent's sessions says it was sent.

The owner's instruction of 2026-12-02 mentions an earlier confirmation that Beta 3 was announced. That confirmation is not in any of these records, so **whether it happened is unknown, not "no"**.

**Notices the stores send on their own** (from general store behaviour, not read in the consoles):
- **Amazon** sends its invitation e-mail when a Live App Test goes live. Amazon's console shows that invitation "Delivered" to the group's only tester, the owner's own alias.
- **Play** does not tell closed testers that a new version exists. Testers who already have the app and auto-update get 90033 without being told.

Neither is an announcement.

**What the owner needs to give:** nothing about the announcement (decided: not sent). If an earlier Beta 3 message did go out, its date, channel and number of recipients would still be recorded.

**Draft, not sent (and not to be sent, by the owner's decision).** For the 12 people on Play's "Reflux Beta" list, sent by blind copy, never publicly:

> **Reflux Beta 3 is out**
>
> Reflux Beta 3 (0.9.0-beta.3) is now available to testers.
>
> **What's new:** a console-style on-screen keyboard and a compact PIN pad for controllers and remotes; Quick View that opens at once on long series; Continue Watching that follows you between devices on Jellyfin; a library refresh that no longer fails now and then; soft menu sounds (turn them off in Settings); and many navigation fixes on TV, phones, tablets and Linux.
>
> **Please note:** controller rumble is now off until you turn it on in Settings.
>
> **Get it:** Android: open Reflux's page in Google Play with the account you joined the test with and update (or install). Windows and Linux: https://reflux.rsxdevelops.dev/download.
>
> **What would help most this week:** update from the version you have and check your sources, profiles, downloads and watched items are all still there; play a film part-way, close Reflux and continue; try search with the on-screen keyboard if you use a controller or remote.
>
> **Report anything** that crashes, stops playback or feels wrong to support@rsxdevelops.dev (Settings → About Reflux makes a report you can attach). Say what device you used.
>
> Thank you for testing Reflux.

**The window.** Not a Beta 3 requirement (the developer, 2026-12-02; [the qualification decision](BETA-3-QUALIFICATION-DECISION.md), section 7).

## 2. Physical-device checklists

The owner provides each device and confirms it is free to use. The agent installs nothing and changes no device without the owner's yes for that device. The real library and downloads are never touched: tests use the store build as the owner uses it, and only read what is there, unless the owner allows otherwise.

**Priority order** (the owner's continuation mandate): 2.1 Nothing Phone, 2.2 Pad 7, 2.3 Fire TV through Beta Hub, 2.4 the Ubuntu laptop, 2.5 a controller; a Google TV only if one becomes available.

**The build under test is the released `0.9.0-beta.3`:** Android versionCode **90033** from Google Play or Amazon (not `adb`, not a debug build); Windows 0.9.33 or Linux 0.9.0~beta.3 from the download page, whose SHA-256 matches the release's `SHA256SUMS`.

**Evidence to capture on every device** (into the register, section 3, with VERIFICATION.md's environment line):
- device and OS version;
- where the build came from (store, download page), and the version and versionCode Reflux shows in Settings → About;
- the date and time of each step;
- a screenshot of each result named in the checklist;
- for anything wrong: the time, what was expected and what happened, and the support report from Settings → About.

Tester e-mail addresses, device serials and network addresses are never recorded.

**Not to be repeated** (sufficient evidence exists): data surviving the 90032 → 90033 upgrade, for profiles and PIN, settings, WebDAV, a local folder, a Jellyfin sign-in, watched and favourite marks, part-watched resume, Continue Watching, and a download played offline (emulator, register 7 and 7A). The physical checklists check these only as a store user sees them, not in depth.

### Device availability (one list, kept current)

| Device | Kind | Needed for | Available to the agent now | Next dependency |
| --- | --- | --- | --- | --- |
| Nothing Phone (2a) | Physical | 2.1; B2-004, B2-008, B2-012, B2-016 | Not attached (`adb devices` empty, 2026-12-02) | The owner attaches it and says it may be used |
| Xiaomi Pad 7 | Physical | 2.2; B2-009, B2-017/018/019 | Not attached | As above; HyperOS install acceptance on the device |
| Fire TV Stick 4K Plus | Physical | 2.3; B2-004, B2-008, B2-009, B2-017/018/019 | Not reachable (address unknown) | The owner's tester account in Amazon's group, accepted; the address for `adb` (read-only checks) |
| Ubuntu laptop | Physical | 2.4; B2-002/003/005/006/011/015 | Not available to the agent | The owner runs it (2.4) or gives access |
| Google TV | None physical | Android TV coverage | Emulator `Reflux_TV` only | No physical device exists; emulator results stay "verified on emulator" |
| Controller | Physical | 2.5; B2-009/013/014/017/018/019 | Not in the agent's hands | The owner, on Windows or Fire TV |
| Emulators, WSL2, containers, the Ubuntu VM | Not physical | Supporting evidence only | Available | — (the 90032 → 90033 upgrade passed twice on the emulator: register 7, 7A) |

### 2.1 Nothing Phone (2a): the store upgrade (Play, 90032 → 90033)
1. Before updating: write down the version shown in Settings → About; take a screenshot of Home, Sources, profiles, a download, a film watched part-way.
2. Update from the Play page with the tester account; note the time the update was offered.
3. After updating: the version reads 0.9.0-beta.3; the PIN works; the last profile opens; every source and its library are there; watched and favourite marks are kept; the download plays with network off; the part-watched film continues at the same place.
4. Settings: haptics as before; rumble off (intended, F-006); menu sounds on and can be turned off.
5. Play a film turned on its side and change the audio track and subtitles: the picture keeps its shape (B2-012).
6. A Jellyfin source, if there is one: Continue Watching agrees with another device (B2-004); Reflux started cold shows it connected (B2-016).
7. Any crash or freeze: the time, then the support report from Settings → About.

### 2.2 Xiaomi Pad 7: the store upgrade and the tablet layout
Steps 1 to 4 and 6 as on the phone (the Pad 7 has no vibrator and so no haptics switch). Then:
- the rail layout in both orientations;
- B2-017/018/019 with touch and, if one is paired, a controller: cards shown whole, Home takes focus from the sidebar, Continue Watching pictures consistent;
- B2-010: Quick View on a long series opens at once.

A USB install needs the owner to accept it on the device (HyperOS). The debug build's PIN is never guessed or changed.

### 2.3 Fire TV Stick 4K Plus: through Amazon's Live App Test
Needs the owner's tester account in the group and the invitation accepted, or an outside tester (section 5).
1. Accept the invitation from the e-mail with the Amazon account registered to the stick.
2. Install or update Reflux from the Appstore's Live App Testing entry. Confirm the version is 0.9.0-beta.3 (90033), and that it came from the store, not `adb`.
3. With the remote: Home, a library, Quick View (Menu) and Back to the same title; search with the on-screen keyboard; the PIN pad.
4. Play, pause, seek and scene steps; subtitles and audio track; close to the mini-player and back.
5. With a controller: the B2-009 button, B2-017/018/019, and rumble off until turned on.
6. Settings → About: send a test support report.

### 2.4 Physical Ubuntu desktop (the laptop)
Install the tarball from the download page, as a tester would. Then:
- the taskbar/dock name and icon (B2-011);
- playback with sound (B2-002);
- the picture in Reflux's own window with the controls over it, on both renderers (B2-003, B2-005);
- tooltips over the picture (B2-006);
- the mini-player's rounded corners (B2-005);
- a touchpad's scrolling, recorded (B2-015);
- one film to its end and the page free at once.

Note the desktop (GNOME, KDE…), whether it is Wayland or X11, and the graphics chip.

### 2.5 A controller on the final build
On Windows with the released 0.9.0-beta.3, and on Fire TV:
- Start shrinks the sidebar, and Y goes in and out of it (B2-009);
- X opens Quick View;
- the keyboard: a left-stick press is Shift, LT gives symbols, and the button hints shown on its keys (B2-013);
- the PIN pad (B2-014);
- scrolling rows with the labels whole (B2-017);
- Home from the sidebar (B2-018);
- rumble off until turned on, then felt;
- menu sounds never while something plays.

## 3. The 19 personal issues: what acceptance needs

The state of each is in the register, section 6. None is accepted, rejected or deferred. "The owner's look" means the owner's own judgement on the stated platform, recorded with the date.

| ID | Issue | Evidence that would close it | Who / which device |
| --- | --- | --- | --- |
| B2-001 | Windows taskbar shows a description instead of "Reflux" | The owner sees "Reflux" on the taskbar with the released build | Owner, Windows |
| B2-002 | Ubuntu VM audio unreliable | A reproduction in the VM with the owner's film (OD-13), and audio on physical Ubuntu | Owner's film; laptop |
| B2-003 | Blurry video, detached controls (reported on CachyOS) | Physical Ubuntu, both renderers, picture sharp and controls over it (CachyOS retired, OD-5) | Laptop |
| B2-004 | Jellyfin progress not shared across devices | Stop part-way on one physical device, continue on another at the same place | Phone and Fire TV or Windows |
| B2-005 | Ubuntu mini-player corners | Physical Ubuntu, both renderers | Laptop |
| B2-006 | Tooltips behind the video on Ubuntu | Physical Ubuntu | Laptop |
| B2-007 | Windows mini-player corners while scrolling | The owner's look at 125 % and 150 % | Owner, Windows |
| B2-008 | Library refresh write conflicts | No recurrence on the owner's PC through the window, plus physical Android and Fire TV refreshes | Owner's PC (observed); phone; Fire TV |
| B2-009 | Controller Sources/Menu button and the sidebar | A press on a physical controller on Windows, Pad 7 and Fire TV | Section 2.5 |
| B2-010 | Quick View slow on large series | The owner's acceptance (physical evidence already exists) | Owner |
| B2-011 | Linux dock icon and name | Physical Ubuntu | Laptop |
| B2-012 | Android picture tiny with black bars | The owner's film on the Nothing Phone (OD-6) | Phone |
| B2-013 | Xbox-style keyboard | OD-4's answers, then a controller, a remote and touch, and the owner's acceptance | Owner; section 2.5 |
| B2-014 | Compact PIN pad | As B2-013 | As B2-013 |
| B2-015 | Touchpad momentum | A physical touchpad recording first (no change without one) | Laptop or Windows touchpad |
| B2-016 | Jellyfin shown disconnected at start | A cold start on physical devices; Jellyfin at two addresses (OD-9) | Phone; owner's server |
| B2-017 | Card labels cut off when scrolling | Fire TV, Pad 7, Windows with a controller | Section 2.5 |
| B2-018 | Home does not take focus from the sidebar | As B2-017 | As B2-017 |
| B2-019 | Continue Watching pictures inconsistent | As B2-017 | As B2-017 |

## 4. Google Play production access: readiness checklist (not applying)

**Confirmed for this account** (console, 2026-12-02):
- the three eligibility criteria are met;
- **Open testing is locked until production access is granted**;
- App content needs nothing;
- managed publishing is on.

**What Google asks when applying** (general, not read in this account): how testers were recruited, how engaged they were, a summary of their feedback and what changed because of it, the intended audience, and whether the app is ready. The answers must be true. Before applying, have:

- [ ] The announcement sent and its date recorded (section 1).
- [ ] Play statistics for 90033 read (from about Dec 4): installed audience and install base. Recorded as installs, not as use.
- [ ] Tester feedback received at support@rsxdevelops.dev in the window: counts and a summary, each report entered in the tracker. None invented, and "none" stated as none.
- [ ] What changed because of tester feedback, across Beta 1 to Beta 3 (the tracker holds this).
- [ ] The window closed with no new critical report (BETA.md, "Exit").
- [ ] A physical-device store upgrade on the phone and the Pad 7 (sections 2.1, 2.2).
- [ ] Android vitals for 90033 read (0 crashes or ANRs so far, at about 4 users).
- [ ] The owner's decision on B-061, open, and the personal issues.

Applying grants access only. Production and Open testing releases are separate steps, each needing the owner's approval.

## 5. Amazon: recruiting outside Fire TV testers (plan only)

**Now:** Live App Test 1 is in progress on 0.9.0-beta.3 (APK 90033), Fire TV only. Its group "Reflux" has one tester, the owner's alias, with the invitation "Delivered".

1. **Who:** 3 to 5 people the owner knows who own a Fire TV and a Jellyfin, Plex or WebDAV library, or a folder on a network share, and who agree to test for a week and write back.
2. **What the owner collects:** the e-mail of the Amazon account each person's Fire TV is registered to (it must be that account), with their consent. These addresses are kept out of the repository.
3. **The owner adds them** to the "Reflux" group (or a new group added to Test 1). Amazon e-mails each an invitation. The test, its APK and its group settings stay as they are.
4. **Testers:** accept the invitation with that Amazon account, install from the Appstore's Live App Testing entry, and follow section 2.3, steps 3 to 6.
5. **Feedback:** to support@rsxdevelops.dev, with the device and what they did. Each report becomes a tracker entry.
6. **Recorded:** the number invited, the number accepted (Amazon's status), and the reports. Never names or addresses.

Live App Tests have an end date, and Amazon may limit testers (general knowledge; read the console before inviting).

### 5.1 The invitation to a prospective tester (draft, not sent)

The owner sends this to each person by themselves, not as a group:

> Hi — I'm looking for 3 to 5 people with an Amazon Fire TV to try Reflux, the media player I'm building, for a week. It plays your own films and shows from Jellyfin, Plex, a WebDAV server or a network folder; it doesn't sell or stream anything itself.
>
> **What it involves:** about 20–30 minutes at the start, then using it as you normally would for a week, and telling me what went wrong.
>
> **What I need from you:** the e-mail address of the Amazon account your Fire TV is registered to (Settings → My Account on the Fire TV shows which account). I use it only to send Amazon's tester invitation, and I don't share it.
>
> **What happens next:** Amazon e-mails you an invitation to the Reflux test. Open it on a phone or computer, accept it with that same Amazon account, and Reflux appears for that Fire TV in the Appstore, where you install it like any app.
>
> If you'd like to join, reply with that address. No pressure if not.

### 5.2 The tester's checklist (sent once they have accepted)

1. **Install** Reflux from the Appstore on the Fire TV after accepting the invitation. Under Settings → About it says **0.9.0-beta.3**.
2. **Add a source:** your Jellyfin, Plex, WebDAV or network folder. Does your library appear, with pictures and titles?
3. **Get around with the remote:** Home, a library, a film's page. Press **Menu** on a card for Quick View, then Back: are you returned to the same card?
4. **Search** with the on-screen keyboard. Add a profile with a PIN and try the PIN pad.
5. **Play** a film: pause, skip forward and back, subtitles and audio language. Press Back to shrink it to the corner and bring it back. Watch for a while, close Reflux, open it again: does it continue where you were?
6. **If you have a game controller** paired to the Fire TV, repeat 3 and 4 with it. Vibration is off until you turn it on in Settings.
7. **Use it normally for a week.**
8. **When something goes wrong:** note what you did and roughly when. Settings → About Reflux → send a report, or e-mail support@rsxdevelops.dev. Say which Fire TV model you have.
9. **At the end of the week:** one line saying whether you had a crash, a freeze, playback that stopped, or anything confusing — or that nothing went wrong.

### 5.3 What the owner does, in order (each step their own)

1. Send 5.1 to the people chosen; collect the addresses outside the repository.
2. In Amazon's developer console, Live App Testing → Test 1 → manage testers: add the addresses to the "Reflux" group. **The agent does not do this.**
3. Check each tester's status changes from "Delivered" to accepted. Send 5.2.
4. Tell the agent the counts (invited, accepted) and the date sent. The register records counts only.
