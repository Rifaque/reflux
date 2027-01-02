# Reflux Beta 6: finding testers, joining and testing

Beta 6 is out for Windows and Linux since 2 January 2027. On Google Play and Fire TV testers have Beta 5 until their [channel](BETA.md#builds) says otherwise. Nothing has been sent from here. Beta 5's guide is [here](BETA-5-TESTER-GUIDE.md).

## What Google asks for

- A **personal** developer account made after 13 November 2023 needs a closed test with **at least 12 testers who stay opted in for 14 days in a row** before it can ask for production. Someone who leaves and comes back starts at day one ([Google](https://support.google.com/googleplay/android-developer/answer/14151465)).
- **It applies to Reflux:** the account is a personal one, and Google has applied the rule to it. It refused the request of 10 December 2026 two days later and asked for 12 testers for 14 more days ([then](BETA-NOTES.md)). On 20 December 12 were opted in and 8 of the 14 days were done. On 27 December Google refused the second request too: 12 testers for 14 more days from that day. On 2 January the console counted 12 in for 5 days.
- The number alone is not enough: Google also names too little use of the test as a reason, and the request asks how testers were found, what they used, what they said and what was changed because of it.
- **So:** the 12 who are in stay in. New testers are added to them, 5 to 8 or more, so that one who leaves does not start the count again, and so that there is real use to report. Testers of Fire TV, Windows and Linux help Reflux, but do not count for Google.
- Paid tester services and exchanged installs are not used: their answers say nothing about Reflux.

**Before the next request:** 12 or more for 14 days without a gap, read in the console; answers from testers with a date and a device; a list of what was changed because of them.

## The invitation

**Short, for a message:**

> I make Reflux, a free, open-source player that turns the films and shows you already have (folders, Jellyfin, Plex, network shares) into one library. I'm looking for people with an Android phone, tablet or Android TV to use it for two weeks before it goes on Google Play. No account, no ads, no tracking. Interested? Send me the Google account you use on the device: support@rsxdevelops.dev

**Longer, for a forum or a community that allows it:**

> **Testers wanted: Reflux, one library for the films and shows you already have**
>
> Reflux brings folders, Jellyfin, Plex, SMB shares and WebDAV into one library, and plays the copy that suits your screen. It runs on Android, Android TV, Fire TV, Windows and Linux. It is free and open source (GPL-3.0-or-later), has no account, no ads and no tracking, and comes with no films.
>
> **What I'm asking:** install the Android beta from Google Play, stay in the test for at least 14 days, use it for what you would watch anyway, and tell me what is wrong, slow or unclear. Google asks for 12 testers over 14 days before a new developer may publish.
>
> **What you need:** Android 8 or later and some films or shows of your own.
>
> **To join:** write to support@rsxdevelops.dev with the Google account you use on the device and what the device is. The address is used only for the test. More: https://reflux.rsxdevelops.dev/testing

It says who is asking and why. Where a community has rules about promotion, its moderators are asked first.

## Joining, step by step

**For whoever invites:** Play Console, Testing, Closed testing, Alpha, Testers, the list "Reflux Beta": add the address, save. Then send the steps below. Count who is in from the console and not from answers.

**For the tester:**

> 1. Your Google account is on the list now. Open https://play.google.com/apps/testing/dev.rsxdevelops.reflux in a browser signed in to **that** account.
> 2. Choose **Become a tester**.
> 3. Open Google Play from the link on that page and install Reflux. It can take a few hours to appear.
> 4. Stay in the test for at least 14 days, please, also if you are busy: leaving starts the count again.
> 5. "App not available"? Google Play is using another account. Tap your picture in Google Play and change it.

## What to send to those who are in already

One text for everyone. Send it once the store it speaks of has Beta 6; for Windows and Linux it holds now.

> **Reflux Beta 6 (0.9.0-beta.6) is here**
>
> New: Fire TV and Android TV keep up with the remote. Hold the picture, or OK, for double speed. Arrange Home by dragging its rows. Downloads carry on after a break. Everything: https://reflux.rsxdevelops.dev/patch-notes/beta-6
>
> **How to update.** Your library, settings and downloads stay.
> - Android phone, tablet, Android TV: Google Play, Reflux, Update. Please stay in the test.
> - Fire TV: Appstore Beta Hub, Reflux, its menu, "Check for Update", then Update.
> - Windows and Linux: Beta 5 does not update itself. Get Beta 6 once from https://reflux.rsxdevelops.dev/download and run Reflux Setup.
>
> Settings, About should then say 0.9.0-beta.6 (build 90039 on Android and Fire TV).
>
> **Known:** when the sound moves to other headphones, a film on Android can lag for one to three seconds. On Linux, Reflux crashed twice in testing as it was closing. TalkBack on a tablet reads a new page from the navigation.
>
> **Something wrong?** One e-mail per problem to support@rsxdevelops.dev: the device, the version, what you did, what happened.

## The guide for testers

> **First evening (10 minutes)**
> - Add a folder, or your Jellyfin or Plex server. Are your films and shows recognised?
> - Play something, leave in the middle, come back. Does it go on where you were?
>
> **During the two weeks**
> - Use Reflux for what you would watch anyway, on a few different days.
> - Keep a film on the device and watch it without a network.
> - Hold the picture for double speed. Arrange Home. Try the subtitles.
> - On a TV: is the remote quick, and do you always see what is selected?
>
> **Tell us**
> - Once after the first evening and once at the end: what was good, what was in the way, would you keep it?
> - At once when something breaks: one e-mail per problem to support@rsxdevelops.dev. The device, the version (Settings, About), what you did, what happened, and a picture if you can. "Save a support report" in Settings, About helps; it holds no titles and no addresses.
>
> **Good to know:** it is a beta. Reflux never changes your files. Leave whenever you want, on the page you joined with.

## The other platforms

| Platform | How a tester gets it |
| --- | --- |
| Fire TV (Fire OS 7 or later) | They send the e-mail address of their Amazon account and get an invitation from Amazon. On the Fire TV: Appstore Beta Hub, Reflux. Devices with Vega OS cannot run it |
| Windows 10 or 11, 64-bit | [Download](https://reflux.rsxdevelops.dev/download#windows). Windows may warn, as Reflux is not signed by a publisher |
| Linux, 64-bit x86 | [Download](https://reflux.rsxdevelops.dev/download#linux): Reflux Setup, the command, or the archive |

Beta 5 on Windows and Linux does not update itself: Beta 6 is downloaded once. From then on Reflux says when there is a newer one and installs it when asked.

Known problems, and what to try: [the notes](BETA-NOTES.md#beta-6-090-beta6-2-january-2027). What to write in a report: [Beta 5's guide](BETA-5-TESTER-GUIDE.md#reporting-a-problem).

## Kept for the next request

| Tester (a number, no name) | Device | Opted in since | Said, and when | What was changed because of it |
| --- | --- | --- | --- | --- |
| | | | | |

Names and addresses stay out of the repository.
