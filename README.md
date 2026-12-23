# Flappy Bird 64-bit

An unofficial fan recreation of Flappy Bird, rebuilt from scratch for modern Android devices. It has online matches against other players, a leaderboard with verified scores, daily challenges that earn Flight Coins for styling your leaderboard spot, replays you can save as videos, and over a hundred optional settings.

<p align="center">
  <img src="https://github.com/user-attachments/assets/fd685be8-0166-4b06-a90b-afc2388b7258" alt="Flappy Bird 64-bit screenshot" width="295">
</p>

<p align="center">
  <b><a href="../../releases/latest">Download the latest version</a></b> • Free • No ads • Android 64-bit • Play on PC via BlueStacks
</p>

<p align="center"><b>If you enjoy the project, please consider giving it a star!</b></p>

---

## Contents

- [About](#about)
- [Features](#features)
- [Online leaderboard](#online-leaderboard)
- [Online matches](#online-matches)
- [Your own server](#your-own-server)
- [Flight Coins](#flight-coins)
- [Replays](#replays)
- [Installation](#installation)
- [Privacy](#privacy)
- [Reporting bugs](#reporting-bugs)
- [Contributing](#contributing)
- [Legal notice](#legal-notice)
- [Credits](#credits)

---

## About

Flappy Bird 64-bit is a free, non-commercial fan project that brings the 2013 mobile game Flappy Bird back to current Android phones and tablets.

The original game was removed from app stores in 2014. Its Android release was built for older 32-bit devices, and many modern phones can no longer install or run it. I started this project so the game could stay playable on today's hardware.

The game is written from scratch in Java and is modeled on version 1.3 of the original Android release. Out of the box it plays just like the original. If you want more, you can change nearly everything about how the game looks and feels, compete on a global leaderboard, take on daily challenges, and watch your best rounds again.

---

## Features

### Gameplay
- The classic tap-to-flap gameplay, faithful to the original by default
- An optional **Classic feel** preset that closely recreates the physics of the original 1.3 release, including gravity, flap strength, pipe layout, hitbox, scoring and bird tilt
- **See what Classic changes** in **Settings > Game feel** shows every Classic value next to yours
- Medals, high score, day and night backgrounds and three bird colors
- Original-style menu buttons, including the Rate button, the NEW label next to your best score and the leaderboard button

### Modern Android support
- Built for 64-bit devices and Android 17
- Works in portrait and landscape
- Supports phones, tablets, foldables, Chromebooks, Android TV, split-screen and resizable windows
- Runs at your screen's full refresh rate, including 60, 90, 120, 144 and 240 Hz
- An optional frame rate limit of 30, 60, 90 or 120 fps to save battery, without changing game speed
- Adjusts for camera cutouts and system bars

### Keyboard, mouse, controllers and TV remotes
- Full support for USB and Bluetooth keyboards. Space flaps by default
- Every key can be changed, including flap, pause, play and settings
- Mouse support: click to flap and right-click to pause. The pointer hides automatically during a run
- Every menu works without touch. Arrow keys or the D-pad move a selection around the home screen, score screen, shop, online matches, skin maker and leaderboard, and Enter or OK picks
- Press C on the home screen to open Flight Coins
- Buttons light up when you hover over them, and the mouse wheel scrolls lists
- On Android TV the game shows up in the TV launcher. OK on the remote flaps and Play/Pause pauses
- The replay viewer works with keyboards, media keys and game controllers

### Customization
More than 150 settings, sorted into groups like Bird, Sky, Pipes and Sound, with a live preview that shows each change as you make it. Every setting says what it does in plain words.

- **Bird:** color, tint, size, hitbox, wing speed, trail, rainbow and see-through effects, tilt and starting position
- **World:** background, sky and ground speed, a day and night cycle, and rain, storm or snow
- **Changing sky:** day slowly turns to night, and rain, snow or a storm rolls in now and then. It can also switch between the maps you own after each round. Only the look changes, so your scores count the same as always. The game asks which you want the first time: **Changing** has the weather and maps, and **Classic** has only day or night like the 2013 game
- **Pipes:** color, width, gap, spacing, height variation, moving pipes and golden pipes
- **Physics:** gravity, flap strength, hang time, fall speed limit, ceiling, game speed, a difficulty ramp, and fixed-step physics at 30, 60 or 120 Hz with Smooth or Original timing
- **Scoring:** points per pipe, scoring point and medal scores
- **Enhanced graphics:** 3D layered backgrounds, real lighting and shadows, light rays, reflections, realistic rain, snow and thunderstorms, and lit menus, shop and leaderboard, made with OpenGL. Has its own page in settings with a live preview, nine one-tap looks, a slot for your own look, and sliders for light, sun, color, depth, clouds, reflections, rain and lightning. It's the recommended choice when you first open the game, and it turns on screen shake too. Replays and saved videos use it as well. Snow piles up on the ground and pipes, and rain splashes where it lands. Needs Android 6 or newer
- **Graphics quality:** Auto, XHigh, High, Mid and Low. XHigh is for fast devices and adds glossy reflections, shadows in the real shape of your bird and hat, light bouncing off the pipes and glowing highlights. Auto measures how fast your device really draws, usually lands on High, and only goes to XHigh when there's plenty of room to spare
- **Menus:** a live blur behind the score screen, pause, leaderboard and pop-ups instead of a dark shade. The game asks which you want the first time you open it
- **Modes:** Invincible mode, extra lives, autopilot, jetpack, wobble mode, upside down and reverse pipes
- **Screen:** score size, height and strength, your best score and a clock while you play, screen shake, motion blur, screen dimming, the crash flash, frame rate limit, FPS counter and hitbox outlines
- **Sound:** over 60 extra sounds for menus, coins, hats, trails, crashes and matches, which can be turned off. Separate volumes for flaps, points, crashes, weather and extra sounds, and vibration for flaps, points, crashes, medals and menus
- **Controls:** keyboard keys, mouse options, a pause button on either side in any size, auto-pause and a countdown before the bird moves again
- **Online matches:** hide the names over other birds, make the birds easier to see through, or turn off quick messages

### Settings tools
- A home page with every group on it, and buttons at the top of each page that jump to a section
- **Search** that finds things even with typos or whole questions, like "vibraton" or "how do I turn off the flash". You can flip switches right in the results
- **What you changed** lists everything that isn't at its normal value, so you can put one thing or everything back
- A small arrow next to anything you changed puts only that back
- Settings that stop your scores from posting say so
- Works with touch, mouse, keyboard, controllers and TV remotes. Press / or Ctrl + F to search
- Text in three sizes, and an option for less motion
- **Save and reset** has three slots for your favorite setups, saving to a file, sending a setup to a friend, **Edit as text** and reset
- Undo for surprise setups, reset, load, paste and looks

### Fair high scores
- The game keeps a separate record of your best score **earned by playing**
- If a high score was changed by hand or reached with help, such as autopilot, Invincible mode or extra lives, the settings screen says so
- Invincible mode runs end when the bird stays off the screen too long, so their scores can still be saved

### Built-in bug reporting
- An **Activity log** records rounds, setting changes and crashes, along with useful details about your device and app version
- The log can be viewed, exported as a `.txt` file or shared from **Settings > Help > Activity log**
- **Settings > Help** shows the exact app version and device details, and can copy them for a report
- The log can be turned off on the same page

---

## Online leaderboard

Choose a name and a handle, and your best fair rounds are posted to a global leaderboard automatically.

- **Name:** what people see, for example FlappyBird
- **Handle:** your own @, for example @flappybird. Friends type it to find you. The game suggests a free one, and you can change it in **Settings > Profile > Handle** once every 3 days

- **Weekly** and **All time** boards, showing the top 10, 25, 50 or 100 players
- Separate leaderboards for Everyone, Normal, Classic and TV players
- 13 special modes with their own leaderboards: Thunderstorm, Upside down, Dizzy bird, Reverse pipes, Speed ramp, Fast pipes, Shrinking gaps, Tight gaps, Close pipes, Wide pipes, Giant bird, Tiny bird and Moon gravity. Tap the bar at the top to pick one, then **Play this** to compete. It never changes your own settings, and the tag on the home screen turns it off
- Your own place is always shown, even when you're outside the list
- Animated pixel art gold, silver and bronze medals for the top three, and a glowing gold name for first place
- Players can style their rows with colors, backgrounds, glows, effects and badges bought with Flight Coins. Turn off **Show player styles** to see every row plain
- Scores that went up since you last looked count up and slide to their new places, with light haptic ticks
- Scores played with Classic feel are labeled **Classic**, and scores played on a TV get a **TV** label
- The top three stand on a podium, and your own card shows how many points you need to pass the next player
- Tap any player to open their profile: their bird, message, score, best scores in the special modes, device, Android version, when they last played and when they started
- Write a short message for your own profile. Rude words, links and phone numbers are refused
- Hide your device, Android version or play times any time in **Settings > Profile**
- Opens instantly, even offline, using what you saw last time
- Tells you when you're offline or when the servers aren't answering, with a button to try again. The game itself always works without internet
- Names can be 1 to 16 characters, and rude names are refused

Leaderboard options are in **Settings > Online**. Your name, handle and message are in **Settings > Profile**.

### Verified scores and anti-cheat
Every posted score is checked by replaying the round exactly as it was played. Scores that pass get a **purple check mark**, and the leaderboard shows verified scores by default.

- Can't think of a name? **Random name** makes one that nobody has yet
- Only fair rounds can be posted. Rounds played with Invincible mode, autopilot, extra lives or other help stay off the leaderboard
- While you play, the game sends a small timing mark every few seconds, so a run must be played in real time. Slow motion is caught, even for a short stretch
- Each round's pipes come from a seed chosen at the start, and the checker makes sure the round started exactly like a fresh one
- Changed game files or modified physics are caught because the replay won't match the score
- Daily challenge runs are checked the same way before any Flight Coins are paid
- Rejected scores are taken down, and players with 3 rejected runs in a week are banned automatically for 14 days
- Online matches are checked too. The winner's round is played back by the checker before the win counts
- Scores below 10 aren't posted

Turn on **Unverified** on the leaderboard to also see scores that are still waiting to be checked.

---

## Online matches

Tap **ONLINE** on the home screen to fly against other people. Everyone gets the same pipes at the same moment, and you see the other birds flying next to yours.

- **1 vs 1:** get matched with one other player
- **Bird royale:** up to 20 birds at once, and the last one flying wins
- **Rooms:** make a private room, pick the mode and the map, and send the code to your friends
- **Maps:** everyone in a match sees the same map and the same weather. Public matches pick one at random
- **Practice:** race computer birds, even offline

| Mode | How it works |
|---|---|
| Last bird | It gets faster and faster. The last one flying wins |
| Time attack | 90 seconds and as many tries as you want. The best run wins |
| Squeeze | The gaps get smaller as you go |
| Surprise | A random special setup, the same for everyone |
| Standard | The normal game |
| Turbo | Fast pipes from the start |

- Wins are checked by replaying the round, then they pay Flight Coins (up to 10 wins a day) and count on the **Matches won** leaderboard
- **Friends:** add friends by @handle, by name or from their profile on the leaderboard, accept or decline requests, see who's online and invite them to a room
- Matches always use the normal physics, so your own settings don't give you an advantage and don't change
- Don't want it? Turn off **Online matches** in **Settings > Online**

If the connection drops, you can keep flying while the game tries to get back. If it can't, the match is shown as cut off instead of naming the wrong winner.

You need a leaderboard name and a handle to play online.

---

## Your own server

Want a leaderboard, shop and matches only for you and your friends? The game can use your own free Firebase project instead of the official server.

- Set it up in **Settings > Server**. The game tests it for you and says what's wrong if something is missing
- Send your friends one code, and they join by pasting it
- Run your own copy of the checker, or turn score checking off for a small group you trust. The official checker only looks after the official server
- Every server has its own names, coins, items and scores. Switch back any time and nothing is lost

**[Read the guide](OWN_SERVER.md)** for every step and the files you need.

---

## Flight Coins

Complete daily challenges to earn gold Flight Coins, then spend them in the shop to make your spot on the leaderboard stand out. Tap the coin button in the top left of the home screen to open it.

### Daily challenges
- Four new challenges every 8 hours, at midnight, 8 AM and 4 PM UTC: Easy, Medium, Hard and Extreme
- Everyone gets the same challenges
- Easy pays 75 coins, Medium 150, Hard 300 and Extreme 600
- Every run the checker confirms also pays 1 coin for each pipe, up to 200 coins a day
- Finish Easy, Medium and Hard in the same set for a bonus that grows with your daily streak. Finishing at least one set a day keeps the streak going
- Some challenges use a special setup, like Classic physics, a thunderstorm, upside down or a giant bird. Press **Play** to try one. It never changes your own settings and turns off when you're done

### Shop
- A little market stall with 14 shelves and over 700 things to collect. It fills the whole screen and has its own layout for phones, tablets, foldables and TVs
- For your leaderboard row: names, banners, glows, motion effects and badges
- For your bird: skins, hats, trails, flap effects and crash effects. They show up while you play and in your replays, and your skin and hat show next to your name on the leaderboard when you aren't wearing another badge
- For your game: skies, pipes, ground and score numbers. Only you see these
- Everything is only for looks. Nothing changes the bird's size, the hitbox, the pipe gaps or how the game plays
- Tap anything on a shelf to try it on before you buy it
- Swipe sideways to go to the next shelf
- 23 detailed outfit skins, like a business suit, black tie, chef, firefighter, astronaut and scuba diver
- One tap buys it and it's yours right away. Items over 20,000 coins ask once more so nothing expensive is bought by accident
- **Mine** shows only what you have, and the shuffle button mixes a new look from it
- Animated VIP items for the biggest spenders
- **Make your own skin** for 10,000 coins. See below
- Some items can't be bought, only earned with long streaks, lots of coins or Extreme challenges
- The **First flight cap** went to the first 100 players on V1.6.0, and the **Rocket ace** goes to the first 75 players on V1.6.2 or newer. They're never given out again
- Your row style, skin and hat are shown to everyone on the leaderboard

### Make your own skin
Open **Shop > My bird > Skin** and pick **Make your own**. You can try the skin maker before you buy it.

1. Pick a color and paint the squares. **Fill** paints a whole part at once
2. The bird has three pictures: wing up, middle and down. With **All wings** on, you paint them together
3. Want to use a drawing app? Tap **Template** to save a picture of your bird, color it without changing its size, then load it with **From picture**
4. Tap **Get it** the first time, or **Save and wear** later. Change it whenever you like, it only costs coins once

The bird keeps its shape, so custom skins never change the hitbox. Other players see your skin on the leaderboard and in matches. Seen something that isn't okay? Open that player's profile and tap **Report skin**. Skins that several players report are taken down. You can also hide all custom skins with **Settings > Online > Custom skins**.

### Good to know
- Flight Coins need an internet connection and a leaderboard name
- Coins are earned only by playing and can't be bought with real money
- Your coins and items are kept on the server and every challenge run is checked before it counts
- Want the game exactly as it was? Pick **Original** the first time you open it, or turn off **Flight Coins and shop** in **Settings > Online**. It hides the coins, shop, challenges and everything you're wearing, and nothing is lost. Daily challenges can also be turned off on their own

### Keyboard shortcuts

| Key | Action |
|---|---|
| C | Open or close Flight Coins |
| Arrow keys | Move around |
| Enter or Space | Pick the highlighted button |
| Tab / Shift + Tab | Next or previous button |
| Page Up / Page Down | Move a page up or down the shelves |
| Home / End | Jump to the top or bottom of the shop |
| Esc | Close |

With a mouse, scroll with the wheel or drag the shelves, and right-click to close. On a controller, Y opens Flight Coins, A picks, B closes, and the bumpers switch between Daily and Shop.

---

## Replays

Every round is recorded in the background, using almost no battery or storage. Open them from **Settings > Replays**.

- Keep your latest 1, 3, 5 or 10 rounds, or choose **Best only** to keep just your top round until you beat it
- Each replay shows a snapshot of the round and how long it lasted
- Play and pause, drag through the round, step frame by frame, and watch at 0.25x, 0.5x, 1x or 2x speed
- Double-tap the left or right side to skip 5 seconds, or the middle to play or pause
- Vibration plays just like the real round at normal speed
- Hold a replay to delete it

### Save as video
- Save any replay as a video, with the game's sounds mixed in
- Video size: Full, 1080p or 720p
- Frame rate: 30 or 60 fps
- Quality: High, Very high or Best
- Fast hardware encoding, with a time-left estimate while it saves
- Share the video as soon as it's saved

### Replay keyboard shortcuts

| Key | Action |
|---|---|
| Space or K | Play or pause |
| Left / Right | Skip 5 seconds back or forward |
| J / L | Skip 10 seconds back or forward |
| , / . | Step one frame back or forward |
| Shift + Left / Right | Step one frame back or forward |
| [ / ] or - / = | Slower or faster |
| Home or 0 / End | Jump to the start or the end |
| M | Mute or unmute |
| S | Save as video |
| Esc | Close the replay |

Media keys work too, and on a controller, A plays or pauses and B closes.

---

## Installation

1. Download the latest APK from the [Releases page](../../releases/latest).
2. Open the downloaded file.
3. If Android asks, allow your browser or file manager to install apps from unknown sources.
4. Follow the on-screen prompts to finish installing.

On Android TV, install the APK with a file manager app or with `adb install`.

> **About the Mediafire folder:** Much older versions are still available in the [Mediafire folder](https://www.mediafire.com/folder/at8q4prpl59m6/Flappy+Bird+64-bit+Recreation). Every release there is outdated, including the folder named "LATEST VERSION". I no longer have access to that account and cannot update it. For the current version, always use the **Releases** page.

### Updating
Install the new APK over the existing one. Your settings, high score, leaderboard name and replays are kept.

If Android shows "App not installed," uninstall the previous version first and then install the new one. Uninstalling deletes your settings, high score and replays. To keep your settings, use **Settings > Save and reset > Save to a file** before uninstalling, then import the file afterward.

Please keep the game up to date. When a new version is out, the game tells you and an **Update** button appears on the home screen. You can also tap **Check for updates** in **Settings > Help**. Version 1.6.0 or newer is needed for the leaderboard, daily challenges and shop. New versions often improve anti-cheat, so versions that are too old can't post scores or use Flight Coins, and their runs aren't verified.

### Safety
The full source code is in this repository and can be reviewed by anyone.

Please download the app only from the **Releases** page of this repository. I am not responsible for copies distributed anywhere else. Each release lists the APK's SHA-256 checksum so you can confirm your copy is genuine.

Some antivirus apps flag apps installed from outside the Play Store. If you have any doubts, you can scan the APK with a service such as VirusTotal, or build the app yourself from the source code.

---

## Privacy

- No ads, in-app purchases, analytics or tracking
- No sign-up, email or password
- Your settings, high score, activity log, replays and saved videos are stored only on your device. The log never leaves your device unless you choose to export or share it

### What the leaderboard sends
The leaderboard is the only part of the game that goes online. Nothing is sent until you choose a leaderboard name.

When you choose a name, the game creates an anonymous ID with Google Firebase. It isn't linked to your Google account, email or phone number. While posting is on, the game sends:

- Your leaderboard name and handle
- The day you last opened the game, so accounts nobody uses can be cleaned up
- Your best all-time and weekly scores
- Basic details about those rounds: how long they lasted, how many times you flapped, time spent paused, whether Classic feel was on, and the app version
- A recording of the taps in your round, so it can be checked. Recordings are deleted once they've been checked
- Small timing marks while you play, which prove the round was played in real time
- If you play daily challenges or special modes, recordings of those rounds too, so they can be checked before they count
- If you play online matches: your score, height and style during the match, and a recording of the round for the checker. Rooms are deleted after a few hours
- If you make your own skin: the picture you painted. Everyone can see it, and it's published with the leaderboard pages
- If you add friends: your friends list and requests. Friends see your name, handle, bird, best score and when you were last online
- Your profile: the message you write, your device model, your Android version, when you last played and when you installed the game. Players who open your profile can see these. Turn any of them off in **Settings > Profile** and they're removed

If you join someone else's server in **Settings > Server**, all of this goes to that server instead, and its owner can see it.

Leaderboard names, handles, scores, styles, custom skins and anonymous IDs are also published as pages in this repository's `boards` branch, which is where the game loads the lists from.

Your Flight Coins balance, challenge progress, streak, items and chosen style are stored with your anonymous ID. Your style is shown on the leaderboard next to your name.

**When you don't play for a while:**

- After 60 days away you're taken off the leaderboard, unless you're in the top 100. Your coins, items, name, handle and friends are kept, and you're back on the leaderboard when you open the game again
- After 60 days away, accounts with no coins and no items are deleted
- After a full year away, the whole account is deleted, including coins and items. Accounts in the top 100 stay

- **Stop posting:** turn off **Settings > Online > Post scores automatically**
- **Stop Flight Coins:** turn off **Settings > Online > Flight Coins and shop**
- **Remove your entry:** use **Settings > Profile > Delete my online profile**. Your local high score is kept. Your Flight Coins and items are deleted too

---

## Reporting bugs

Please [open an issue](../../issues) and include the following:

- **Your activity log.** Export it from **Settings > Help > Activity log** and attach the file. It already includes your device model, Android version and app version, and it's the most helpful thing you can send.
- **The steps that cause the problem.**
- **A screenshot or screen recording,** if possible. For gameplay bugs, a saved replay video is perfect.

If you'd rather not share the log, open **Settings > Help > Copy app info** and paste the result into your issue instead.

---

## Contributing

Contributions are normally not accepted but feel free to fork or play around.
Please do not submit code, artwork or audio that you don't have the right to share.

---

## Legal notice

This is an unofficial, non-commercial fan project. It is not affiliated with, endorsed by or sponsored by Dong Nguyen, .GEARS or any current owner of the Flappy Bird name.

"Flappy Bird" and all related names, characters, artwork and sound effects belong to their respective owners. They are used only to identify the game this project recreates, and I claim no ownership of them.

This project is free and does not generate any revenue.

If you hold rights to any material in this project and would like it changed or removed, please contact me through an issue on this repository or through my GitHub profile. I will review every request and respond promptly.

The source code I wrote is shared under the terms of the LICENSE file in this repository. That license does not cover the Flappy Bird name or the original game's artwork and sounds.

---

## Credits

- **Breathe**: developer of Flappy Bird 64-bit.
- **Dong Nguyen (.GEARS)**: creator of the original Flappy Bird (2013), which inspired this project. All credit for the original game, its design and its artwork belongs to him.
- **Google**: for Android, Android Studio, Firebase and the Material Components library.
- **Everyone who tested, reported bugs and suggested features**: thank you for helping make this project better.


## Weather sound credits

- Rain: ["rain ambience"](https://freesound.org/people/alex36917/sounds/524605/) by alex36917, [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/), edited
- Thunderstorm: ["Infinite Storm"](https://freesound.org/people/digifishmusic/sounds/41739/) by digifishmusic, [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/), edited
