<div align="center">

# Flappy Bird 64-bit

**An unofficial fan recreation of Flappy Bird, rebuilt from scratch in Java for modern Android devices.**

[![Download](https://img.shields.io/badge/Download-Latest_APK-2ea44f?style=for-the-badge&logo=android&logoColor=white)](../../releases/latest)
[![Platform](https://img.shields.io/badge/Android-64--bit_%7C_TV_%7C_PC_(BlueStacks)-3DDC84?style=for-the-badge&logo=android&logoColor=white)](#installation)
[![Free](https://img.shields.io/badge/Free-No_Ads_%7C_No_IAP-0969da?style=for-the-badge)](#privacy)

<br>

<img src="https://github.com/user-attachments/assets/fd685be8-0166-4b06-a90b-afc2388b7258" alt="Flappy Bird 64-bit screenshot" width="295">

<br>

[About](#about) •
[Features](#features) •
[Online Matches](#online-matches) •
[Leaderboard](#online-leaderboard) •
[Flight Coins](#flight-coins--shop) •
[Replays](#replays--video-export) •
[Self-Hosting](#host-your-own-server) •
[Install](#installation) •
[Privacy](#privacy)

*If you enjoy the project, consider giving it a star!*

</div>

---

## About

**Flappy Bird 64-bit** is a free, non-commercial fan project that brings the 2013 classic back to modern Android phones, tablets, foldables, Chromebooks, and TVs.

Because the original 32-bit Android release was pulled from app stores in 2014 and can no longer run on many modern devices, this project rebuilds the game from the ground up—modeled on **version 1.3** of the original release. Out of the box, it plays just like you remember. Whenever you want more, you can unlock over 150 customization options, OpenGL lighting, real-time multiplayer matches, verified global leaderboards, daily challenges, and video replays.

---

## Features

| Category | Highlights |
| :--- | :--- |
| **Faithful Gameplay** | Classic tap-to-flap feel by default, optional **Classic feel** preset matching v1.3 physics (gravity, flap strength, hitboxes, tilt, pipe layout), medals, day/night cycles, and 3 bird colors. Includes a side-by-side comparison in **Settings > Game feel**. |
| **Modern Hardware** | Native 64-bit support up to **Android 17**. Portrait, landscape, split-screen, foldables, tablets, Chromebooks, and Android TV. Supports **60 / 90 / 120 / 144 / 240 Hz** displays with optional 30–120 fps battery caps and cutout awareness. |
| **Full Input Support** | Touch, USB/Bluetooth keyboards (fully remappable), mouse (click to flap, right-click to pause, scroll & hover), game controllers, and Android TV remotes. Every single menu is navigable without touch. |
| **Enhanced Graphics** | OpenGL 3D layered parallax, dynamic lighting & shadows, sun rays, reflections, splashes, snow buildup, and lit UI. Five quality tiers (`Auto`, `XHigh`, `High`, `Mid`, `Low`), 9 one-tap presets, and a custom look slot *(Android 6+)*. |
| **Fair Score Tracking** | Tracks your legitimate personal best separately from assisted runs (autopilot, invincible mode, extra lives) and flags edited or assisted scores automatically. |

<details>
<summary><strong>Explore all 150+ customization settings & tools</strong></summary>

<br>

Every setting includes plain-English descriptions and a **live preview** as you tweak it:

- **Bird:** Color, tint, size, hitbox, wing speed, trails, rainbow/transparency effects, tilt, and starting position.
- **World & Changing Sky:** Dynamic day/night cycle, rain, snow, and thunderstorms. Choose **Changing** (weather + rotating owned maps—purely visual, scores still count) or **Classic** (day/night only) on first launch.
- **Pipes & Scoring:** Pipe color, width, gap, spacing, height variation, moving/golden pipes, points per pipe, scoring point, and custom medal thresholds.
- **Physics:** Gravity, flap strength, hang time, fall speed limit, ceiling, game speed, difficulty ramp, and fixed-step physics (30 / 60 / 120 Hz) with Smooth or Original timing.
- **Modes:** Invincible mode (ends if off-screen too long so scores can save), extra lives, autopilot, jetpack, wobble mode, upside down, and reverse pipes.
- **Audio & Haptics:** 60+ toggleable extra sounds (menus, coins, hats, trails, crashes, matches), independent volume sliders, and granular haptics.
- **UI & Screen:** Live blur behind menus, score size/placement, live clock/best score, screen shake, motion blur, screen dimming, crash flash, FPS counter, and hitbox outlines.
- **Controls & Online:** Remappable keys, customizable pause button, auto-pause with resume countdown, hide player names, bird transparency, and quick-message toggles.
- **Power Tools:** Typo-tolerant search (press `/` or `Ctrl + F`) with inline toggles, **What you changed** diff view, per-setting reset arrows, 3 save slots, file import/export, text-based config sharing, **Undo** for bulk changes, 3 text sizes, and reduced-motion mode.
- **Built-in Activity Log:** Local log of rounds, setting changes, and crashes under **Settings > Help > Activity log** for easy bug reporting (can be toggled off anytime).

</details>

---

## Online Matches

Tap **ONLINE** on the home screen to race other players live—everyone gets the exact same pipes, map, and weather at the exact same moment.

- **1 vs 1:** Matchmake against another player.
- **Bird Royale:** Up to **20 birds** at once—last one flying wins.
- **Private Rooms:** Pick any mode and map, then share a room code with friends.
- **Friends System:** Add friends by `@handle`, name, or profile; see who's online and send room invites.
- **Offline Practice:** Race against AI birds even without internet.

| Mode | Rules |
| :--- | :--- |
| **Last Bird** | Speed ramps up continuously. Last player alive wins. |
| **Time Attack** | 90 seconds, unlimited attempts. Highest single run wins. |
| **Squeeze** | Pipe gaps gradually shrink as you progress. |
| **Surprise** | A random special modifier applied equally to everyone. |
| **Standard** | Pure, normal Flappy Bird rules. |
| **Turbo** | High-speed pipes right from the start. |

> [!NOTE]
> Online matches always enforce standard physics so custom settings never give an unfair edge. Wins are verified by replay before awarding Flight Coins (up to 10 paid wins/day) and updating the **Matches Won** leaderboard. If your connection drops mid-run, the game attempts to reconnect and marks the match as cut off rather than awarding a false win. You can disable online matches completely in **Settings > Online**.

---

## Online Leaderboard

Pick a display name (1–16 characters, or generate a unique **Random name**) and an `@handle` (changeable once every 3 days in **Settings > Profile**) to compete globally.

- **Boards & Filters:** **Weekly** and **All Time** leaderboards (Top 10 / 25 / 50 / 100) across **Everyone**, **Normal**, **Classic**, and **TV** categories.
- **13 Special Mode Boards:** *Thunderstorm, Upside Down, Dizzy Bird, Reverse Pipes, Speed Ramp, Fast Pipes, Shrinking Gaps, Tight Gaps, Close Pipes, Wide Pipes, Giant Bird, Tiny Bird,* and *Moon Gravity*. Tap **Play this** to compete without altering your personal settings.
- **Rich Profiles & Podium:** Animated pixel medals and a podium for the top 3, animated score catch-up ticks, custom row styling (toggleable via **Show player styles**), and player profile cards (custom bio, bird, special mode bests, device/Android info, play timestamps—any of which you can hide in **Settings > Profile**).
- **Offline Caching:** Opens instantly offline using cached data and retries cleanly when back online.

<details>
<summary><strong>How Verified Scores & Anti-Cheat work</strong></summary>

<br>

Every posted score is replayed server-side to verify authenticity. Verified scores earn a **purple check mark** and are shown by default (toggle **Unverified** to see pending runs):

- **Deterministic Replay Checking:** Every run starts from a fresh seed and is re-simulated tap-for-tap. Modified APKs, altered physics, or assisted modes (Invincible, Autopilot, Extra Lives) fail verification.
- **Real-Time Proof:** Periodic timing marks sent during play catch slow-motion or speed-hacking, even over short stretches.
- **Covers Everything:** Global leaderboards, daily challenges, and online match winners are all verified before scores or Flight Coins are awarded.
- **Thresholds & Enforcement:** Scores below 10 are not posted. Rejected scores are removed, and **3 rejected runs within a week** trigger an automatic **14-day ban**.

</details>

---

## Flight Coins & Shop

Earn gold **Flight Coins** exclusively through gameplay (never sold for real money) and spend them in a full-screen market stall with **14 shelves** and **700+ cosmetic items**.

### Daily Challenges
Four global challenges reset every **8 hours** (`00:00`, `08:00`, and `16:00 UTC`). Complete Easy, Medium, and Hard in the same set to earn a streak bonus that grows every consecutive day you complete a set.

| Difficulty | Reward | Extra Earnings |
| :--- | :--- | :--- |
| **Easy** | 75 Coins | + **1 Coin per pipe** on every verified run (up to 200/day) |
| **Medium** | 150 Coins | + **Daily Streak Bonus** for clearing Easy + Medium + Hard |
| **Hard** | 300 Coins | + **Online Match Wins** (up to 10 paid wins/day) |
| **Extreme** | 600 Coins | Special modifier challenges never overwrite your saved settings |

### Cosmetic Shop & Skin Maker
- **Purely Cosmetic:** Nothing ever alters hitboxes, bird size, or gameplay. Try anything on before buying, or use **Mine** + Shuffle to mix your collection. Items over 20,000 coins prompt for confirmation.
- **What You Can Style:** Leaderboard rows (colors, banners, glows, motion effects, badges), your bird (23 detailed outfits, skins, hats, trails, flap & crash effects), and client-side world themes (skies, pipes, ground, score fonts).
- **Exclusive & Milestone Items:** Unlockable via long streaks, Extreme challenges, VIP spend tiers, or limited edition early-adopter badges (**First Flight Cap** for the first 100 players on v1.6.0; **Rocket Ace** for the first 75 on v1.6.2+).
- **Make Your Own Skin (10,000 Coins, one-time):** Paint all 3 wing frames in the built-in pixel editor (with Fill and **All wings** sync) or export/import a **Template** image from any drawing app. Custom skins are visible on leaderboards and in matches, can be reported from player profiles, or hidden entirely via **Settings > Online > Custom skins**.

> [!TIP]
> Prefer a 100% pure 2013 experience? Pick **Original** on first launch, or disable **Flight Coins and shop** (or daily challenges individually) under **Settings > Online** at any time—nothing is lost.

<details>
<summary><strong>Flight Coins keyboard, mouse & controller shortcuts</strong></summary>

<br>

| Input | Action |
| :--- | :--- |
| `C` | Open or close Flight Coins (from home screen) |
| `Arrow Keys` | Navigate |
| `Enter` / `Space` | Select highlighted item |
| `Tab` / `Shift + Tab` | Next / previous button |
| `Page Up` / `Page Down` | Scroll shelves up / down a page |
| `Home` / `End` | Jump to top / bottom of shop |
| `Esc` | Close |
| **Mouse** | Scroll wheel or drag shelves; right-click to close |
| **Controller** | `Y` opens Flight Coins, `A` selects, `B` closes, Bumpers switch Daily/Shop |

</details>

---

## Replays & Video Export

Every run is quietly recorded in the background with minimal storage and battery overhead. Access them in **Settings > Replays**.

- **Retention:** Keep your latest `1`, `3`, `5`, or `10` rounds, or **Best only** (auto-replaced when beaten). Hold any replay to delete it.
- **Playback:** Scrub timeline, step frame-by-frame, adjust speed (`0.25x`, `0.5x`, `1x`, `2x`), double-tap sides to skip ±5s or center to pause, with real haptic playback at 1x speed.
- **Export to Video:** Fast hardware-encoded MP4 export with full audio and Enhanced Graphics preserved. Choose resolution (**Full**, **1080p**, **720p**), frame rate (**30** or **60 fps**), and quality (**High**, **Very High**, **Best**), with live ETA and instant sharing.

<details>
<summary><strong>Replay viewer shortcuts</strong></summary>

<br>

| Key / Input | Action |
| :--- | :--- |
| `Space` / `K` | Play or pause |
| `Left` / `Right` | Skip 5 seconds back / forward |
| `J` / `L` | Skip 10 seconds back / forward |
| `,` / `.` or `Shift + Left/Right` | Step one frame back / forward |
| `[` / `]` or `-` / `=` | Decrease / increase speed |
| `Home` / `0` / `End` | Jump to start / end |
| `M` | Mute / unmute |
| `S` | Save as video |
| `Esc` | Close replay |
| **Controller / Media Keys** | Media keys supported; Controller `A` plays/pauses, `B` closes |

</details>

---

## Host Your Own Server

Want a private leaderboard, shop, and multiplayer server just for your friends or community? Point the game to your own **free Firebase project** in **Settings > Server**.

- Built-in connection tester highlights any missing config automatically.
- Share a single invite code so friends can join with one paste.
- Run your own copy of the replay checker—or disable verification for a small trusted group.
- Every server maintains its own isolated names, coins, items, and scores; switch back to the official server anytime without losing anything.

👉 **[Read the Self-Hosting Guide (`OWN_SERVER.md`)](OWN_SERVER.md)**

---

## Installation

1. Download the latest APK from the **[Releases page](../../releases/latest)**.
2. Open the APK file on your Android device *(or install via a file manager / `adb install` on Android TV)*.
3. Allow your browser or file manager to install apps from unknown sources if prompted.
4. Follow the on-screen prompts to finish installing.

### Updating & Safety
- **In-place updates:** Install the new APK directly over the old one to keep all settings, high scores, profiles, and replays.
- **Minimum version:** **v1.6.0 or newer** is required for leaderboards, daily challenges, and the shop. Outdated versions cannot post scores or verify Flight Coins. Check for updates anytime in **Settings > Help**.
- **If you see "App not installed":** Back up your setup first via **Settings > Save and reset > Save to a file**, uninstall the old version, install the new APK, and re-import your file.
- **Verification:** Full source code is open in this repository. Only download APKs from **[Releases](../../releases/latest)**—each release includes a **SHA-256 checksum**. Play Protect or antivirus apps may occasionally flag sideloaded apps; feel free to scan with VirusTotal or compile from source.

> [!WARNING]
> **Outdated Mediafire Link:** Older builds still exist in the legacy [Mediafire folder](https://www.mediafire.com/folder/at8q4prpl59m6/Flappy+Bird+64-bit+Recreation), including a subfolder labeled `"LATEST VERSION"`. I no longer have access to that account and every file there is obsolete. Always download from **[GitHub Releases](../../releases/latest)**.

---

## Privacy

- **Zero ads, zero in-app purchases, zero analytics, zero tracking.**
- **No sign-up, email, or password required.**
- **Local by default:** Settings, local high scores, activity logs, replays, and exported videos stay strictly on your device. Nothing is sent online until you choose a leaderboard name.

<details>
<summary><strong>Details on online data, retention & deletion</strong></summary>

<br>

### What is sent when you go online
Choosing a leaderboard name creates an anonymous **Google Firebase ID** (unlinked to your Google account, email, or phone number). While online features are active, the game sends:

- **Identity & Activity:** Display name, `@handle`, last-opened date (for inactivity cleanup), best weekly/all-time scores, and basic round metadata (duration, flap count, pause time, Classic feel status, app version).
- **Verification Data:** Tap recordings and periodic timing marks for leaderboards, daily challenges, special modes, and online matches. Recordings are deleted once checked; match rooms are deleted after a few hours.
- **Social & Cosmetics:** Live height/score/style during matches, custom skin images (publicly visible), friends lists/requests, Flight Coins balance, streaks, and owned items.
- **Optional Profile Info:** Custom bio, device model, Android version, last played date, and install date. Toggle any of these off in **Settings > Profile** to remove them.

> Leaderboard names, handles, scores, styles, custom skins, and anonymous IDs are published to this repository's `boards` branch so the app can load leaderboards quickly. If you connect to a third-party server in **Settings > Server**, your data is sent to that server instead.

### Inactivity & Opt-Out Controls
- **60 days inactive:** Removed from leaderboards (unless in the Top 100); coins, items, name, handle, and friends are kept and restored when you return. Empty accounts with no coins/items are deleted after 60 days.
- **1 year inactive:** Full account deleted, including coins and items (Top 100 accounts are preserved).
- **Controls:**
  - Stop posting scores: **Settings > Online > Post scores automatically**
  - Disable Flight Coins: **Settings > Online > Flight Coins and shop**
  - Delete everything online: **Settings > Profile > Delete my online profile** *(keeps your local high score; permanently deletes online coins and items)*

</details>

---

## Reporting Bugs & Contributing

Found a bug? Please **[open an issue](../../issues)** and include:
1. **Activity Log:** Export from **Settings > Help > Activity log** and attach the `.txt` file *(or paste **Settings > Help > Copy app info** if you prefer not to share the full log)*.
2. **Steps to reproduce** the issue.
3. **Screenshots or a saved replay video**, if relevant.

**Contributing:** Pull requests are normally not accepted, but you are very welcome to fork the repository and experiment. Please do not submit code, artwork, or audio you do not have the rights to share.

---

## Legal Notice

This is an unofficial, non-commercial fan project. It is not affiliated with, endorsed by, or sponsored by Dong Nguyen, .GEARS, or any current owner of the Flappy Bird name.

"Flappy Bird" and all related names, characters, artwork, and sound effects belong to their respective owners. They are used solely to identify the game this project recreates, and no ownership is claimed over them. This project is completely free and generates no revenue.

If you hold rights to any material in this project and would like it changed or removed, please reach out via a GitHub issue or my GitHub profile for a prompt review and response. Original source code in this repository is licensed under the `LICENSE` file, which does not cover the Flappy Bird trademark or original game assets.

---

## Credits

- **Breathe** — Developer of Flappy Bird 64-bit
- **Dong Nguyen (.GEARS)** — Creator of the original *Flappy Bird* (2013)
- **Google** — Android, Android Studio, Firebase, and Material Components
- **Testers & Community** — Everyone who tested builds, reported bugs, and suggested features

### Weather Audio Attribution
- **Rain:** ["rain ambience"](https://freesound.org/people/alex36917/sounds/524605/) by alex36917 ([CC BY 4.0](https://creativecommons.org/licenses/by/4.0/)), edited
- **Thunderstorm:** ["Infinite Storm"](https://freesound.org/people/digifishmusic/sounds/41739/) by digifishmusic ([CC BY 4.0](https://creativecommons.org/licenses/by/4.0/)), edited
