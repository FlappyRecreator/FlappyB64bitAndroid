<div align="center">

# Flappy Bird 64-bit

The 2013 game, rebuilt for modern Android. Free, no ads, and it flies the way you remember.

[![Download Latest](https://img.shields.io/badge/Download-Latest_APK-2ea44f?style=for-the-badge&logo=android&logoColor=white)](../../releases/latest)

<br>

<img src="https://github.com/user-attachments/assets/fd685be8-0166-4b06-a90b-afc2388b7258" alt="Flappy Bird 64-bit screenshot" width="295">

<br>

[Install](#install) •
[How to play](#how-to-play) •
[What's new](#whats-new-in-v164) •
[Online](#playing-online) •
[Privacy](#privacy) •
[Help](#help)

</div>

---

## What is this?

The original Flappy Bird left the app stores in 2014, and many newer phones can't run it anymore. I wanted to keep playing it, so I rebuilt it from scratch.

- **It feels like 2013.** The bird, the pipes and the scoring match the original Android game.
- **There's more if you want it.** Online matches, leaderboards, daily challenges and a shop with 95 worlds.
- **It's really free.** No ads, no purchases, no email, no password.

It works on phones, tablets, Chromebooks and Android TV with Android 5 or newer, and on PC with BlueStacks.

---

## Install

1. Download the APK from the **[Releases page](../../releases/latest)**.
2. Open it on your device.
3. If Android asks, allow your browser or file manager to install apps.

**Updating?** Install the new version over the old one. You keep everything.

> [!WARNING]
> Only download from the [Releases page](../../releases/latest). The old Mediafire link has outdated versions, and I can't change or remove them.

---

## How to play

**Tap to flap. Don't hit the pipes or the ground.** That's all there is to it.

The first time you open the game, it asks 8 short questions. Each choice has a picture that shows what it does, and the recommended one is already picked. The one that matters most is how you want to play:

| Pick this | If you want |
| :--- | :--- |
| **Original** | Only the 2013 game, nothing else on the screen |
| **Full game** | Online play, challenges, coins and the shop too |

You can switch at any time in **Settings > Game feel**.

A keyboard, mouse, controller or TV remote works too. Every setting, mode and shortcut is explained in the **[player guide](PLAYER_GUIDE.md)**.

---

## What's new in V1.6.4

- **19 new worlds**, each with its own pipes and ground
- **A free world:** The first 20 players on V1.6.4 get **Cloudtop city**. Everyone else can buy it in the shop
- **Classic feel everywhere:** It's the default now, and online matches use it too
- **An easier first start:** 8 short questions, with a big picture for every choice
- **Invites you can't miss:** They show up on every screen, even in Settings
- **Better rain and snow** without Enhanced graphics
- **Stronger anti-cheat:** Much better at spotting autopilots, tapping programs and slowed down games
- **V1.6.4 is needed to play online and post scores**

---

## Playing online

1. Tap **ONLINE** on the main screen.
2. Pick a name and an `@handle`. Friends use your handle to find you.
3. Pick **1 VS 1** or **BIRD ROYALE**, or make a room and invite friends.

Everyone in a match gets the same pipes at the same time, with Classic feel. The other birds are real players.

> [!IMPORTANT]
> **Every account needs an `@handle`.** Three weeks after V1.6.4 comes out, accounts without one are deleted for good, with their scores, coins and items. The game shows the exact date. If you already have a handle, you're all set.

**Scores are checked.** The game's checker plays your round back tap by tap, so cheated scores don't stay on the leaderboard. It also looks for autopilots and tapping programs. A purple check mark means a score passed.

**Coins can't be bought.** You earn Flight Coins with daily challenges, pipes and match wins. Everything in the shop is only for looks.

---

## Privacy

- No ads, no tracking, no email and no password.
- Nothing goes online until you pick a name for the leaderboard.
- You decide what other players see in **Settings > Privacy**.
- You can delete your online account in **Settings > Profile > Delete my online profile**.

<details>
<summary><strong>What is sent online, and when is it deleted?</strong></summary>

<br>

When you pick a name, the game makes an anonymous ID with Google Firebase. It isn't linked to your Google account, email or phone number. After that, the game sends:

- **Your account:** Name, `@handle`, the day you last opened the game, and your friends list
- **Your scores:** Best scores, round length, number of flaps, time paused, whether you used Classic feel, and the game version
- **Recordings of your taps:** Used to check scores, challenges and matches. They're deleted after the check
- **Matches:** Your live score, flight path, look and chat. Rooms are deleted after a few hours
- **Coins and items:** Your balance, streak, what you own, and your custom skin
- **Your profile, if you leave it on:** Your message, device model, Android version, when you last played and when you installed the game

Names, handles, scores, looks, custom skins and anonymous IDs are public. The leaderboard pages are saved in this repository's `boards` branch. If you join someone else's server, all of this goes to their server instead.

**Accounts that are deleted:**

| Account | When |
| :--- | :--- |
| No `@handle` | After the date shown in the game. New accounts get a day to pick one |
| No coins and no items | After 60 days away |
| Any other account | After 1 year away. It leaves the leaderboard after 60 days, and comes back when you do |

Top 100 accounts stay even when they're away, as long as they have a handle.

</details>

---

## Help

**Found a bug?** [Open an issue](../../issues) and tell me what happened. It helps a lot if you add the file from **Settings > Help > Activity log**.

**Common questions**

- **"App not installed":** Save your settings in **Settings > Save and reset > Save to a file**, uninstall the old version, install the new one and load the file.
- **My score isn't checked yet:** That can take up to 30 minutes.
- **My antivirus complains:** Some warn about every app from outside the Play Store. Each release has a SHA-256 checksum, and all the code is here to read.
- **Will it keep working?** Yes. The game works without the servers. If they ever close, you can move your coins, items and records to your device.

**More pages**

| Page | What's in it |
| :--- | :--- |
| [Player guide](PLAYER_GUIDE.md) | Modes, settings, the shop, replays, shortcuts |
| [Your own server](OWN_SERVER.md) | A private server for you and your friends |
| [Keeping it running](MAINTAINING.md) | For whoever looks after the project |
| [Code guide](CODE_GUIDE.md) | Where everything is in the code |

---

## Legal

This is an unofficial fan project. It isn't made, approved or sponsored by Dong Nguyen, .GEARS or any owner of the Flappy Bird name. The name, characters, artwork and sounds belong to their owners, and I claim no rights to them. The project makes no money. If you own something in it and want it changed or removed, contact me through an issue and I'll take care of it.

**The code is source-available, not open source.** You may read it, learn from it and make your own free app with your own name, artwork and sounds. You may not sell it, republish this game, train AI on it or have AI copy it. The **[license](LICENSE.md)** is short and easy to read.

## Credits

- **Breathe:** made this version
- **Dong Nguyen (.GEARS):** made the original Flappy Bird in 2013. All credit for the game, its design and its artwork is his
- **Rain sound:** ["rain ambience"](https://freesound.org/people/alex36917/sounds/524605/) by alex36917 ([CC BY 4.0](https://creativecommons.org/licenses/by/4.0/)), edited
- **Storm sound:** ["Infinite Storm"](https://freesound.org/people/digifishmusic/sounds/41739/) by digifishmusic ([CC BY 4.0](https://creativecommons.org/licenses/by/4.0/)), edited
- **Everyone who tested the game and reported bugs.** Thank you!
