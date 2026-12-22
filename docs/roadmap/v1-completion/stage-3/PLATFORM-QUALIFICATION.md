# Platform qualification

What is checked on which device before Beta 4 is published, and what can only be recorded as a limit. The rules on evidence are in [CLAUDE.md](../../../../CLAUDE.md#testing-environment): an emulator, a VM or a container never stands for a physical device.

## Devices

| Target | Device | Kind | Needed for Beta 4 | On 2026-12-13 |
| --- | --- | --- | --- | --- |
| Android phone | Nothing Phone (2a) | Physical | Yes | Not attached; the developer connects it during Stage 2 |
| Android tablet | Xiaomi Pad 7 | Physical | Yes | Not attached; the same |
| Fire TV | Amazon's virtual Fire TV, through Appstore Quality Central | Virtual | Yes ([D-95](../stage-1/DECISIONS.md#decisions)) | Waiting for the developer to accept its terms |
| Fire TV | Fire TV Stick 4K Plus and its remote | Physical | Before 1.0, not for Beta 4 | Not available |
| Windows | The development computer, Windows 11 | Physical | Yes | In use |
| Windows, clean | The Windows VM | VM | Yes, for installing and removing | Available; no 3D, so it says nothing about the picture |
| Linux | `Reflux-QA-Ubuntu-26.04` | VM | Yes: it is the project's Linux acceptance | Available |
| Linux, other desktops and packages | `Reflux-QA-CachyOS`, Fedora and Debian VMs, containers | VM, container | Yes, for the packages | Available |
| Linux | A physical computer | Physical | No | Not available; the developer's laptop was used until RC 1 Part 6 |
| Android TV and Google TV | `Reflux_TV` | Emulator | Yes | Available |
| Android TV and Google TV | A device and its remote | Physical | No; **required for 1.0** (criteria 7 and 12) | None |

The Galaxy Watch is not a target.

## Inputs and equipment

| What | Platforms | Needed for Beta 4 | Today |
| --- | --- | --- | --- |
| Touch | Phone, tablet | Yes | With the devices |
| Mouse or trackpad | Windows, Linux, tablet | Yes | Windows; the VM's pointer |
| Keyboard | Windows, Linux, tablet | Yes | The same |
| Fire TV remote | Fire TV | The virtual device's, for Beta 4; the real one before 1.0 | With the stick |
| Google TV remote | Google TV | No; required for 1.0 | Emulated keys only |
| Xbox layout: GameSir G7 Pro | Windows, Fire TV | Yes | The developer's |
| 8BitDo | Linux first, then Windows | If it can be had ([D-38](../stage-1/DECISIONS.md#pending-decisions)); otherwise LINUX-03 gets a disposition | None to test with |
| DualSense or another PlayStation controller | Windows, Linux | No; required for 1.0 (criteria 7 and 12) | None |
| Audio receiver or sound bar that takes a bitstream | Windows, Linux, Fire TV, Google TV | If it can be had; otherwise PLAY-01 and PLAY-02 state what is unproven | None |
| HDR display on Windows | Windows | The same for PLAY-03 | None recorded |
| HDR display of the phone or tablet, HDR television | Android, Fire TV | Yes, as far as the devices have it | With the devices |

**HDR on Windows is unproven in both directions** ([S1-12](../stage-1/ISSUE-AND-FINDING-REGISTER.md#found-in-this-stage)). Without a display, the product keeps saying that it does not put out HDR, or says "unknown". It never says that it works.

## The physical Android matrix

Two kinds of session use it: the short one at the end of each phase of Stage 2 that changes Android (QA-05), for the rows the phase touched, and the whole one in Stage 3 on the packaged build. **●** is checked, **—** does not apply.

| Area | What is checked | Phone (2a) | Pad 7 | Records |
| --- | --- | --- | --- | --- |
| Start and connection | PERF-04's protocol: cold, warm, after waking, with and without a network, each server off in turn | ● | ● | PERF-04, PERF-05, UX-23 |
| Home | Return from every page; order after adding to the server; place and focus kept; the hero by touch | ● | ● | HOME-01 to HOME-08 |
| Search | Idle page at once; typing with one hand; the keyboard open with the mini-player; suggestions; errors | ● | ● | SEARCH-01 to SEARCH-06 |
| Details | Main action in reach; more like this; portraits; what cannot be played says so | ● | ● | DETAIL-01 to DETAIL-03 |
| Episodes and seasons | The phone's row at 100 % and 200 % text; twenty seasons; the place in each season | ● | ● | DETAIL-04, DETAIL-05 |
| Grids, sorting and filtering | Sheet on the phone; side panel and sheet on the tablet; counts; clear all | ● | ● | LIB-03 to LIB-07, UX-26 |
| Pins | Pin and unpin a source, a library, a folder; a library that is gone | ● | ● | SRC-01 to SRC-04, SRC-11, SRC-12 |
| Notifications | Permission, each kind, grouping, opening the right place, channels of the system | ● | ● | NOTIF-01 to NOTIF-08 |
| In the background | A day each with the maker's battery rules as delivered; what was late is written down | ● | ● | BG-01, BG-02 |
| Downloads | 5 GB with the screen off; mobile data on the phone; full storage; restart in the middle; next episodes over a week | ● | ● | DOWN-01 to DOWN-12 |
| Offline | Start without any network and play | ● | ● | DOWN-12 |
| Layouts | Every page: both directions, 360 dp with the system's larger display size, large text, bars and cut-out | ● | ● | UX-25, UX-27 |
| Split screen and resizing | Half, a third, changing the size while playing | ● once | ● | UX-25 |
| Keyboard and mouse | Focus, shortcuts, hover, context menu, wheel | — | ● | UX-20 |
| Playback | The media matrix of [TEST-STRATEGY.md](TEST-STRATEGY.md), section 3.9; picture-in-picture; background audio; a call; headphones taken out | ● | ● | PLAY-01 to PLAY-15, SUB-01 to SUB-04 |
| Movement | Page changes with frame times; reduced motion; predictive back | ● | ● | UX-14, UX-24 |
| Accessibility | TalkBack through start, search, details, playback and downloads | ● | ● | UX-21 |
| Upgrade | Beta 3 from the store's channel to Beta 4 with a filled library | ● | ● | UPD-09, QA-01, QA-03 |

Conditions: the debug build stands beside the store's and never replaces it; the upgrade test uses the packaged build only with the developer's agreement, because it changes their installation. The tablet's system asks for each installation by cable. A PIN on it is never guessed, changed or removed. No picture from the developer's library is kept.

## The other platforms

| Area | Windows | Linux (Ubuntu VM) | Fire TV | Google TV (emulator) |
| --- | --- | --- | --- | --- |
| Install, update from Beta 3, remove | ● on the computer and in the clean VM | ● `.deb` and archive; RPM and Arch package in their VMs | ● | ● |
| Start | ● PERF-01's protocol | Recorded | Recorded | Recorded |
| Every page with every input of the platform | ● keyboard, mouse, controller | ● keyboard, mouse; a controller if passed through | ● remote, controller | ● emulated remote |
| Resizing | ● at 60 and 120 Hz if the display has it | ● | — | — |
| Two windows, another program in front (the arrow keys) | ● | ● | — | — |
| Playback matrix | ● | ● without hardware decoding in the VM | ● | Software decoding only |
| Subtitles beside every control | ● | ● | ● | ● |
| Passthrough, HDR | With equipment | Passthrough with equipment; HDR not offered | With equipment | Not possible |
| Notifications and monitoring | ● | ● GNOME, then KDE | History only | History only |
| Downloads and a start offline | ● | ● | ● small storage | ● |
| Sign-ins after a restart | ● | ● with and without a keyring | ● | ● |
| Update notice and hand-over | ● | ● | Points to the store | Points to the store |
| Screen reader | Narrator | Orca, as far as the toolkit allows; stated | VoiceView | TalkBack |
| Safe area, focus always visible | — | — | ● | ● |

## When something cannot be checked

| Case | What happens |
| --- | --- |
| One of the two Android devices or the virtual Fire TV is not there | Beta 4 waits, or the developer accepts the gap in writing before publication. It is named in the known issues |
| Equipment nobody has (receiver, HDR display, 8BitDo) | The feature's criteria that need it stay open and are shown as unproven, in the inventory and to testers. The developer decides whether it ships |
| A physical Google TV device or a PlayStation controller | No gate of Beta 4. Criteria 7 and 12 stay open for 1.0 |
| The VM cannot show it (hardware decoding, 4K, sound) | "Not checked on Linux", never "passed" |
