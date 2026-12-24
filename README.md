<div align="center">

# Flappy Bird 64-bit

An unofficial fan recreation of Flappy Bird, rebuilt from scratch for modern Android devices.

[![Download Latest](https://img.shields.io/badge/Download-Latest_APK-2ea44f?style=for-the-badge&logo=android&logoColor=white)](../../releases/latest)
[![Platform](https://img.shields.io/badge/Android_64--bit-Phones_%7C_Tablets_%7C_TV_%7C_PC-3DDC84?style=for-the-badge&logo=android&logoColor=white)](#installation)
[![Free](https://img.shields.io/badge/Free-No_Ads_%7C_No_Paid_Items-0969da?style=for-the-badge)](#privacy)

<br>

<img src="https://github.com/user-attachments/assets/fd685be8-0166-4b06-a90b-afc2388b7258" alt="Flappy Bird 64-bit screenshot" width="295">

<br>

[About](#about) •
[Features](#features) •
[Online play](#online-play) •
[Flight Coins](#flight-coins-and-shop) •
[Replays](#replays) •
[Your own server](#your-own-server) •
[Install](#installation) •
[Privacy](#privacy)

*Play on PC with BlueStacks. If you enjoy the project, please consider giving it a star!*

</div>

---

## About

Flappy Bird 64-bit is a free, non-commercial fan project that brings the 2013 mobile game back to modern Android phones and tablets.

The original game was removed from app stores in 2014. Its Android version was built for older 32-bit devices, so many newer phones can no longer install or run it. I started this project to keep the game playable on today's hardware.

It's written from scratch in Java and modeled on version 1.3 of the original Android release. Out of the box, it plays just like the original. If you want more, you can tweak almost everything about how it looks and feels, race other players online, climb a verified leaderboard, do daily challenges, and save replays as videos.

---

## Features

### Classic gameplay, modern devices
- **Faithful by default:** Plays like the original tap-to-flap game, complete with medals, day and night skies, three bird colors, and original-style menu buttons.
- **Classic feel preset:** An optional preset that closely matches the original 1.3 physics, including gravity, flap strength, pipe layout, hitbox, scoring, and bird tilt. Open **Settings > Game feel > See what Classic changes** to compare it with your current setup.
- **Just the 2013 game:** One tap in **Settings > Game feel** turns on Classic feel and hides everything that was added since: coins, the shop, online matches, unlock animations, new sounds, scenery, and lighting. You keep everything you own, and **Undo** puts it all back.
- **Fair high scores:** Your best score earned by playing fairly is tracked separately. If a score was edited or reached with help (like autopilot, Invincible mode, or extra lives), the settings screen says so.
- **Built for today's screens:** Supports 64-bit Android up to Android 17 across phones, tablets, foldables, Chromebooks, Android TV, split-screen, and resizable windows. Handles camera cutouts and system bars automatically.
- **High refresh rates:** Runs at your screen's full speed (60, 90, 120, 144, or 240 Hz), with an optional 30, 60, 90, or 120 fps cap to save battery without slowing down the game.

### Play with almost any controller
- **Keyboards:** Full USB and Bluetooth support. Space flaps by default, and every key can be rebound.
- **Mouse:** Click to flap, right-click to pause, scroll lists with the wheel, and enjoy hover highlights. The cursor hides while you fly.
- **Gamepads and TV remotes:** Shows up in the Android TV launcher. Use OK to flap and Play/Pause to pause. Every menu, shop, match screen, and leaderboard works without touching the screen.
- **Screen readers:** The game's own menus work with TalkBack. Buttons, shop items, leaderboard rows, and match results are read out loud, and so are your score and the game over screen.

### Enhanced graphics
Made with OpenGL (requires Android 6 or newer), Enhanced graphics adds 3D layered backgrounds, real lighting and shadows, birds and hats that catch the light, glowing trails and rockets that light up the pipes around them, sun rays, reflections, splashing rain, snow buildup on pipes and ground, thunderstorms, and lit menus.
- Includes its own settings page with a live preview, 9 one-tap looks, a custom slot, and sliders for lighting, sun, color, depth, clouds, reflections, rain, and lightning.
- Five quality levels: **Auto**, **XHigh**, **High**, **Mid**, and **Low**. Auto tests your device's speed and only picks XHigh (glossy reflections, shaped bird/hat shadows, bounced pipe light, and glowing highlights) when there's plenty of headroom.
- Replays and exported videos keep your Enhanced graphics too.

<details>
<summary><strong>See all 150+ customization settings and tools</strong></summary>

<br>

Settings are grouped into clear categories with plain-English descriptions and a live preview as you make changes:

- **Bird:** Color, tint, size, hitbox, wing speed, trail, rainbow and see-through effects, tilt, and starting position.
- **World and Changing sky:** Background, sky and ground speed, day/night cycle, rain, snow, and storms. On first launch you can pick **Changing** (weather and rotating owned maps, purely visual so scores still count) or **Classic** (day and night only, like 2013).
- **Pipes and scoring:** Pipe color, width, gap, spacing, height variation, moving pipes, golden pipes, points per pipe, scoring point, and medal scores.
- **Physics:** Gravity, flap strength, hang time, fall speed limit, ceiling, game speed, difficulty ramp, and fixed-step physics (30, 60, or 120 Hz) with Smooth or Original timing.
- **Fun modes:** Invincible mode (ends if you stay off-screen too long so scores still save), extra lives, autopilot, jetpack, wobble mode, upside down, and reverse pipes.
- **Screen and menus:** Optional live blur behind menus, score size/position, live best score and clock, screen shake, motion blur, screen dimming, crash flash, FPS counter, and hitbox outlines.
- **Sound and vibration:** Over 60 optional extra sounds (menus, coins, hats, trails, crashes, matches), separate volume sliders, and vibration toggles for flaps, points, crashes, medals, and menus.
- **Controls and online tweaks:** Keybindings, mouse options, resizable pause button on either side, auto-pause with countdown, hiding other players' names, see-through online birds, and toggling quick messages.
- **Helpful settings tools:** Search that understands everyday words and typos (press `/` or `Ctrl + F`) with switches right in the results, shortcuts to popular and recently used settings, a **What you changed** list, one-tap reset arrows on changed items, warnings on settings that block leaderboard posting, 3 save slots, file/text sharing, **Undo** for resets and bulk changes, 3 text sizes, and a less-motion option.
- **Activity log:** Keeps a local log of rounds, setting changes, and crashes under **Settings > Help > Activity log** for bug reports. You can view, export, share, or turn it off there.

</details>

---

## Online play

You only need to pick a display name and an `@handle` to play online. Everything works offline too if you just want to play solo.

### Online matches
Tap **ONLINE** on the home screen to fly against other people. Friends who are online show up right there, so you can invite them with one tap. Everyone gets the exact same pipes, map, and weather at the same time, and the other birds you see are the players' real flights, tap for tap.

- **1 vs 1:** Quick match against one other player.
- **Bird royale:** Up to 20 birds at once. Last one flying wins.
- **Private rooms:** Pick any of the 13 modes and 78 maps, chat a little, and send the room code to your friends. Bad words are filtered, you can tap a player to mute them, and **Settings > Online > Room chat** turns the chat off.
- **Friends:** Add people by their `@handle` or from their leaderboard profile, see who's online, and invite them to rooms. New requests and invites show up on the main screen, with a red dot (requests) or a blue dot (invites) on the **ONLINE** button.
- **Practice:** Race computer birds anytime, even offline.

| Mode | How it works |
| :--- | :--- |
| **Last bird** | Speeds up as you go. Last player flying wins. |
| **Surprise** | One of 28 special rules, shared by everyone in the match. This is what you get most often in 1 vs 1. |
| **Time attack** | 90 seconds and unlimited tries. Best single run wins. |
| **First to 15** | First player to get 15 points in one run wins. |
| **Three lives** | Two crashes are okay. Last one flying wins. |
| **Team battle** | Red against blue. The best team average wins. |
| **Lights out** | It's dark, and you only see what's around your bird. |
| **Wild pipes** | The pipes don't hold still. |
| **Thick fog** | You see each pipe at the last moment. |
| **Moon jump** | Low gravity and slow, floaty jumps. |
| **Squeeze** | Pipe gaps get tighter as you go. |
| **Turbo** | Fast pipes right from the start. |
| **Standard** | Normal Flappy Bird rules. |

Every match has its own map, and the pipes and the ground match it. Racing other players costs 20 Flight Coins **once**, and then it's yours forever. Practice against computer birds is always free, and so is everything on [your own server](#your-own-server).

Matches always use normal physics so your personal settings don't give an advantage and won't get changed. Checked wins pay Flight Coins (up to 10 wins a day) and count on the **Matches won** leaderboard. If your connection drops, you can keep flying while the game reconnects and catches up; if it can't, the match ends as cut off instead of naming the wrong winner. After a match you get a podium, everyone's scores, and buttons to say something quick, add the people you played with, or go again. You can hide Online matches anytime in **Settings > Online**.

### Online leaderboard
Your best fair rounds post automatically once you choose a name (1 to 16 characters, or tap **Random name** for an unused one) and an `@handle` (yours for good, so choose well). You can change your name twice a week in **Settings > Profile**.

- **Boards and views:** **Weekly** and **All time** boards showing the top 10, 25, 50, or 100 players, filtered by **Everyone**, **Normal**, **Classic**, or **TV**. Your own rank always shows even if you're outside the top list.
- **13 special mode boards:** Thunderstorm, Upside down, Dizzy bird, Reverse pipes, Speed ramp, Fast pipes, Shrinking gaps, Tight gaps, Close pipes, Wide pipes, Giant bird, Tiny bird, and Moon gravity. Pick one from the top bar and tap **Play this** to compete without changing your own settings.
- **Podium and profiles:** Animated pixel medals for the top 3, animated score catch-up with light haptics, and custom row styles (turn off **Show player styles** if you want plain rows). Tap any player to see their bird, bio, special mode bests, device, Android version, and play times. You can hide your own device, Android version, or play times in **Settings > Profile**.
- **Works offline:** Opens right away using the last list you saw, with a retry button if you're offline.

<details>
<summary><strong>How verified scores and anti-cheat work</strong></summary>

<br>

Every posted score is checked by replaying your round exactly as you played it. Scores that pass get a **purple check mark** and show up on the leaderboard by default (turn on **Unverified** to also see runs waiting to be checked).

- **Exact replay checks:** Each round uses a fresh pipe seed and is replayed tap by tap. Modified game files, altered physics, or assisted modes (Invincible, autopilot, extra lives) won't pass.
- **Real-time proof:** The game sends small timing marks every few seconds while you play, catching slow motion even for short stretches.
- **Covers challenges and matches:** Daily challenges and online match winners are checked the same way before coins or wins are awarded.
- **Limits and bans:** Scores under 10 aren't posted. Rejected runs are removed, and 3 rejected runs in a week result in an automatic 14-day ban.

</details>

---

## Flight Coins and shop

Complete daily challenges to earn gold Flight Coins, then spend them in the shop to customize your bird, game, and leaderboard spot. Tap the coin button in the top left of the home screen (or press `C`) to open it.

> [!NOTE]
> Flight Coins are only earned by playing and can never be bought with real money. Want the game strictly like 2013? Pick **Original** on first launch, tap **Just the 2013 game** in **Settings > Game feel**, or turn off **Flight Coins and shop**, daily challenges, or just the **Unlock animations** in **Settings > Online**. Nothing you own is lost.

### Daily challenges
Four new challenges appear every 8 hours (midnight, 8 AM, and 4 PM UTC). Everyone gets the same set.

| Challenge | Reward | Bonus ways to earn |
| :--- | :--- | :--- |
| **Easy** | 75 coins | **1 coin per pipe** on every checked run (up to 200 coins/day) |
| **Medium** | 150 coins | **Streak bonus** for finishing Easy, Medium, and Hard in the same set |
| **Hard** | 300 coins | **Online match wins** (up to 10 paid wins/day) |
| **Extreme** | 600 coins | Special challenge setups never overwrite your own settings |

### Shop
A full-screen market stall with **14 shelves** and **over 800 items**, laid out specifically for phones, tablets, foldables, and TVs.

- **For your leaderboard row:** Name styles, banners, glows, motion effects, and badges.
- **For your bird:** 30 detailed outfit skins (business suit, chef, firefighter, astronaut, scuba diver, marching band, and more), hats, trails, flap effects, and crash effects. Your skin and hat show in gameplay, replays, and next to your name on the leaderboard.
- **For your game:** 76 custom skies (from a quiet countryside to a **Stormy lighthouse**, **Clockwork city**, and **Jellyfish sea**), pipes, ground, and score numbers (only visible to you). Most skies have their own life in them, like falling leaves, fireflies, embers, bubbles, or paper planes, and a few have their own weather.
- **Purely visual:** Nothing in the shop ever changes hitboxes, pipe gaps, or gameplay. Try anything on before buying, filter by **Mine**, or hit shuffle to mix a new look. Items over 20,000 coins ask once more before buying.
- **Rare and milestone items:** Some items can only be earned through long streaks, big coin totals, Extreme challenges, or VIP tiers. Limited early-player items include the **First flight cap** (first 100 players on V1.6.0), the **Rocket ace** (first 75 players on V1.6.2 or newer), and the **Nova stream** trail (first 1,000 players on V1.6.3 or newer), which are never given out again.

### Make your own skin
Open the shop and tap **Make a skin** on the preview, or tap the blue **Make your own skin** banner under **My bird > Skin**. You can test the editor before buying it (10,000 coins once, free to edit forever after).

1. Pick colors and paint the pixels, or use **Fill** to color whole sections.
2. Paint all three wing frames (up, middle, down) separately, or turn on **All wings** to paint them together.
3. Prefer your own drawing app? Tap **Template** to save the bird image, color it without changing its dimensions, and load it back with **From picture**.
4. Tap **Get it** the first time, or **Save and wear** later.

Custom skins keep the exact bird shape so they never change the hitbox. Other players see them on the leaderboard and in matches. If you see something inappropriate, open that player's profile and tap **Report skin** (skins with multiple reports are removed), or hide all custom skins in **Settings > Online > Custom skins**.

<details>
<summary><strong>Flight Coins keyboard, mouse, and controller shortcuts</strong></summary>

<br>

| Input | Action |
| :--- | :--- |
| `C` | Open or close Flight Coins |
| `Arrow keys` | Move around |
| `Enter` / `Space` | Pick highlighted button |
| `Tab` / `Shift + Tab` | Next or previous button |
| `Page Up` / `Page Down` | Jump a page up or down the shelves |
| `Home` / `End` | Jump to the top or bottom of the shop |
| `Esc` | Close |
| **Mouse** | Scroll wheel or drag shelves; right-click to close |
| **Controller** | `Y` opens Flight Coins, `A` picks, `B` closes, bumpers switch Daily and Shop |

</details>

---

## Replays

Every round records quietly in the background using almost no battery or storage. Find your recordings in **Settings > Replays**.

- **Storage options:** Keep your latest 1, 3, 5, or 10 rounds, or pick **Best only** to save just your top run until you beat it. Hold a replay to delete it.
- **Playback:** Play/pause, scrub through the run, step frame by frame, watch at `0.25x`, `0.5x`, `1x`, or `2x` speed, and double-tap the sides to skip 5 seconds (or the middle to pause). Normal speed plays your vibration back too.
- **Save as video:** Export any replay with sound and Enhanced graphics using fast hardware encoding (with a time-left estimate) and share it right away. Pick **Full**, **1080p**, or **720p** resolution, **30** or **60 fps**, and **High**, **Very high**, or **Best** quality.

<details>
<summary><strong>Replay viewer shortcuts</strong></summary>

<br>

| Key or input | Action |
| :--- | :--- |
| `Space` / `K` | Play or pause |
| `Left` / `Right` | Skip 5 seconds back or forward |
| `J` / `L` | Skip 10 seconds back or forward |
| `,` / `.` or `Shift + Left/Right` | Step one frame back or forward |
| `[` / `]` or `-` / `=` | Slower or faster |
| `Home` / `0` / `End` | Jump to start or end |
| `M` | Mute or unmute |
| `S` | Save as video |
| `Esc` | Close replay |
| **Media keys and controllers** | Media keys work; on a controller, `A` plays/pauses and `B` closes |

</details>

---

## Your own server

Want a private leaderboard, shop, and multiplayer server just for you and your friends? You can connect the game to your own free Firebase project in **Settings > Server**.

- The app tests your setup automatically and tells you if anything is missing.
- Send friends a single code so they can join by pasting it.
- Run your own copy of the score checker, or turn checking off for a small group you trust.
- Each server keeps its own names, coins, items, and scores, so switching back to the official server never loses anything.
- Don't want a server at all? Pick **Just this device**. Challenges, the shop, your records, and computer birds all work without internet, starting with a copy of your coins and items.

**[Read the setup guide (`OWN_SERVER.md`)](OWN_SERVER.md)** for full instructions and required files.

---

## Installation

1. Download the latest APK from the **[Releases page](../../releases/latest)**.
2. Open the file on your device (on Android TV, use a file manager or `adb install`).
3. If Android asks, allow your browser or file manager to install apps from unknown sources.
4. Follow the prompts to finish installing.

### Will it keep working?
Yes. The leaderboard, challenges, and score checker run on their own, and the game doesn't depend on them. If the online servers ever close, the game offers to move your coins, items, and records to your device, and everything except playing with other people keeps working. Looking after the project yourself? Read **[`MAINTAINING.md`](MAINTAINING.md)**. Want to change something in the code? **[`CODE_GUIDE.md`](CODE_GUIDE.md)** shows you where everything is.

### Updating and safety
- **Updating:** Install the new APK right over your old one to keep your settings, high score, leaderboard name, and replays. If Android says "App not installed," save your setup first in **Settings > Save and reset > Save to a file**, uninstall the old version, install the new one, and import your file back.
- **Stay current:** The game notifies you when a new version is out, or you can check in **Settings > Help**. **Version 1.6.0 or newer** is required for the leaderboard, daily challenges, and shop because older versions lack newer anti-cheat checks.
- **Safety:** All source code is open in this repository. Only download APKs from **[Releases](../../releases/latest)**, where each build includes a **SHA-256 checksum**. Some antivirus apps warn about any app installed outside the Play Store; feel free to check the APK on VirusTotal or build it from source yourself.

> [!WARNING]
> **Do not use the old Mediafire link.** Older builds are still sitting in a [Mediafire folder](https://www.mediafire.com/folder/at8q4prpl59m6/Flappy+Bird+64-bit+Recreation), including a subfolder called "LATEST VERSION". I no longer have access to that account and cannot update it. Always download from **[Releases](../../releases/latest)**.

---

## Privacy

- No ads, no in-app purchases, no analytics, and no tracking.
- No sign-up, email address, or password needed.
- **Settings > Privacy** lets you turn off friend requests and match invites, hide when you're online, and choose what other players see on your profile.
- Your settings, local high score, activity log, replays, and saved videos stay on your device. Nothing is sent online until you pick a leaderboard name.

<details>
<summary><strong>What gets sent online, inactivity rules, and how to delete your data</strong></summary>

<br>

### What the online features send
When you choose a leaderboard name, the game creates an anonymous Google Firebase ID (not linked to your Google account, email, or phone number). While online features are turned on, the game sends:

- **Account and scores:** Your display name, `@handle`, the day you last opened the app (for cleaning up inactive accounts), your best weekly and all-time scores, and basic round info (length, flap count, time paused, whether Classic feel was on, and app version).
- **Anti-cheat recordings:** Tap recordings and timing marks for leaderboard runs, daily challenges, special modes, and online matches. Recordings are deleted once checked, and match rooms, including their chat, are deleted after a few hours.
- **Multiplayer, friends, and shop:** Your live score, flight path, and style during matches; your custom skin image (visible to everyone); your friends list and requests; when you were last online (friends only, can be turned off); and your Flight Coins balance, streaks, and owned items.
- **Optional profile details:** Your short profile message, device model, Android version, last played time, and install date. Turn any of these off in **Settings > Profile** to remove them.

Leaderboard names, handles, scores, styles, custom skins, and anonymous IDs are published to this repository's `boards` branch, where the app loads the lists from. If you join someone else's server in **Settings > Server**, all of this goes to their server instead.

### Inactivity and opt-out
- **After 60 days away:** You're taken off the leaderboard unless you're in the top 100. Your coins, items, name, handle, and friends stay saved and return when you play again. Accounts with no coins and no items are deleted after 60 days.
- **After 1 year away:** The whole online account is deleted, including coins and items (top 100 accounts stay).
- **Turn things off or delete your profile:**
  - Stop posting scores: **Settings > Online > Post scores automatically**
  - Hide coins and shop: **Settings > Online > Flight Coins and shop**
  - Delete your online data: **Settings > Profile > Delete my online profile** (keeps your local high score, deletes your online profile, coins, and items)

</details>

---

## Reporting bugs and contributing

Found a bug? Please **[open an issue](../../issues)** and include:
1. **Your activity log:** Export it from **Settings > Help > Activity log** and attach the `.txt` file. If you'd rather not share the full log, use **Settings > Help > Copy app info** and paste that instead.
2. **Steps to reproduce the bug.**
3. **A screenshot or screen recording**, if possible (a saved replay video works great for gameplay bugs).

**Contributing:** Pull requests are normally not accepted, though you're welcome to fork the project and experiment. Please don't submit code, artwork, or audio that you don't have the right to share.

---

## Legal notice

This is an unofficial, non-commercial fan project. It is not affiliated with, endorsed by, or sponsored by Dong Nguyen, .GEARS, or any current owner of the Flappy Bird name.

"Flappy Bird" and all related names, characters, artwork, and sound effects belong to their respective owners. They are used only to identify the game this project recreates, and I claim no ownership of them. This project is free and makes no revenue.

If you hold rights to any material in this project and want it changed or removed, please contact me through an issue here or via my GitHub profile and I will respond promptly. The source code I wrote is shared under the `LICENSE` file in this repository, which does not cover the Flappy Bird name or the original game's artwork and sounds.

---

## Credits

- **Breathe:** developer of Flappy Bird 64-bit.
- **Dong Nguyen (.GEARS):** creator of the original Flappy Bird (2013). All credit for the original game, its design, and its artwork belongs to him.
- **Google:** Android, Android Studio, Firebase, and the Material Components library.
- **Everyone who tested, reported bugs, and suggested features:** thank you for helping make this project better.

### Weather sound credits
- **Rain:** ["rain ambience"](https://freesound.org/people/alex36917/sounds/524605/) by alex36917 ([CC BY 4.0](https://creativecommons.org/licenses/by/4.0/)), edited
- **Thunderstorm:** ["Infinite Storm"](https://freesound.org/people/digifishmusic/sounds/41739/) by digifishmusic ([CC BY 4.0](https://creativecommons.org/licenses/by/4.0/)), edited
