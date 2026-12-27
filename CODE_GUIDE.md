# Finding your way around the code

The whole game is in a few large Java files. That's on purpose: the project is built on a phone in Sketchware Pro, where a handful of big files is much easier to handle than hundreds of small ones. Inside each file, everything is sorted into classes. Find the class first, then the method.

- [Before you start](#before-you-start)
- [What is where](#what-is-where)
- [Inside GameView](#inside-gameview)
- [Add something to the shop](#add-something-to-the-shop)
- [Add a sky](#add-a-sky)
- [Add a match mode](#add-a-match-mode)
- [Add a setting](#add-a-setting)
- [Add or change a sound](#add-or-change-a-sound)
- [What you shouldn't rename or change](#what-you-shouldnt-rename-or-change)
- [Check your work](#check-your-work)

---

## Before you start

- **This code isn't free to reuse.** [LICENSE.md](LICENSE.md) says what you may do with it.
- **No AI.** AI tools may not read, use or change this code, even if you ask them to. See Section 6 of the license. The only exception is the author.
- **The code uses Java 11.** In Sketchware Pro, set the Java version to 11 in the project's build settings. In Android Studio, add this inside `android { }` in `app/build.gradle`:

  ```gradle
  compileOptions {
      sourceCompatibility JavaVersion.VERSION_11
      targetCompatibility JavaVersion.VERSION_11
  }
  ```

- **The game runs on Android 5 (API 21) and newer.** `var` and lambdas are fine. Library methods that Android added later are not, even if they compile: `List.of`, `String.isBlank`, `String.repeat`, `Map.merge`, `List.sort` and streams crash on old phones. For newer Android features, check `Build.VERSION.SDK_INT` first like the rest of the code does.
- **Use search.** Every name below can be pasted straight into your editor's search. Line numbers aren't listed because they change all the time.

---

## What is where

**MainActivity.java: the game**

| Class | What it does |
|---|---|
| `MainActivity` | The Android screen. First launch questions, back button, name box |
| `GameView` | The game itself. See the next section |
| `LightSettings`, `LightScene` | What Enhanced graphics should draw: sun, storm, clouds |
| `SnowField` | Snow piling up on pipes and the ground, and the bird knocking it off. Both graphics modes use it |
| `PixelWeather` | Rain, snow and storm clouds for Regular graphics, also used by the settings preview |
| `Sounds` | Sound effects made in code |
| `WeatherSoundPlayer`, `SoundDecoder` | The rain and storm sounds, cut into loops without a gap |
| `Pipe` | One pair of pipes, where the gap goes, and how it moves |
| `TypingOverlay`, `NamePanel` | Text boxes on top of the game |
| `Challenges` | Daily challenges, their rewards and the special rounds |
| `Shop` | Every item, its price and its colors |
| `CustomSkins` | Skins that players paint themselves |
| `SkinArt`, `HatArt` | Pixel art for birds and hats |
| `CrashArt`, `ArenaArt` | Pixel art for crash animations, and for the bubbles, doors, targets and stars in the match modes |
| `PipeAndGroundArt` | Pipes, ground and score numbers |
| `Sky`, `SkyArt` | The rules for every sky, and how each one is painted |
| `SkyLife` | Leaves, bubbles, embers and everything else that floats through a sky |
| `PixelSprites` | Small icons and the color palette |

**SettingsActivity.java: settings and everything online**

| Class | What it does |
|---|---|
| `SettingsActivity` | The settings screen. All `PREF_` keys and `DEFAULT_` values are at the top |
| `Leaderboard` | Everything that talks to the server: scores, wallet, friends, matches |
| `LocalServer` | Plays the part of the server on the device when somebody picks **Just this device** |
| `ActivityLog`, `Haptics` | The log and the vibration |
| `GamePreviewView` | The small moving preview at the top of settings |
| `PixelUi`, `PixelDialog`, `ToastCard` | Buttons, boxes and messages in the pixel style |
| `InviteBanner` | The match invite at the top of Settings and Replays |

**ReplayActivity.java: replays and Enhanced graphics**

| Class | What it does |
|---|---|
| `ReplayActivity` | The replay list and player |
| `VideoExporter` | Saves a replay as a video |
| `FilmPainter` | Draws the next picture of a video on its own thread while the last one is being saved |
| `HudSheet` | Remembers which parts of the 2D drawing changed, so only those go to the graphics chip |
| `LightView` | The OpenGL renderer behind Enhanced graphics, with all the shaders |
| `GlCanvas` | Takes the game's normal drawing calls and sends them to OpenGL |

---

## Inside GameView

`GameView` holds the bird, the pipes, the score and the current state of the round. Its bigger parts are inner classes, listed together at the top of `GameView`:

| Part | What it does |
|---|---|
| `boardScreen` | The leaderboard and player cards |
| `coinScreen` | The coin screen, with the daily page |
| `homeScreen`, `gameOverScreen`, `pauseMenu` | What the names say |
| `keyControls` | Keyboard, gamepad and TV remote |
| `soundPlayer` | Plays all sounds |
| `sceneLight` | Tells Enhanced graphics what is on screen |
| `cinematicStorm` | The big lightning strike |
| `wornEffects` | Trails, flap effects and crash effects |
| `thrownHat` | Hats falling off, the rocket and the big wave (`WaveShow`) |
| `rowStyles` | Name styles, banners, glows, motions and badges |
| `autopilot` | The bird that flies by itself |
| `arena` | The match modes with their own controls: power ups, lasers, gravity, colors and stars |
| `dailyRounds` | Special challenge rounds |
| `walletSync` | Coins, purchases and what you wear |
| `roundRecorder`, `filmPlayer` | Recording a round and playing it back |
| `RivalTape` | The other birds of an online match, saved with your replay |

`InviteCard` is the invite that slides in at the top of the game. Settings and Replays use `InviteBanner` in `SettingsActivity.java`, and both read the same list, so an answered invite doesn't show up twice.

Further down are `ShopScreen`, `OnlineScreen`, `SkinMaker`, `WelcomeDialog`, `UnlockScreen` and `TalkBackReader`.

**What happens in a frame:** Android calls `doFrame`. That runs `stepGame`, which calls `update`. `update` calls `updatePlaying` during a round, and that moves the bird and pipes and checks for crashes. Then `drawFrame` draws everything.

**Good places to start:**

| You want to change | Look for |
|---|---|
| How the bird falls and flaps | `moveBird`, `flap`, `applyTuning` |
| When the bird hits something | `checkCollisions` |
| The home screen | `drawHomeScreen` |
| The game over panel | `drawGameOverScreen` |
| The leaderboard rows | `drawBoardRow` |
| Challenge rewards | `Challenges` |
| The questions on the first start | `askSetup` in `MainActivity` |
| The pictures for those questions | `drawPreview` in `WelcomeDialog` |

---

## Add something to the shop

Each kind of item has its own list in `Shop`: `NAMES`, `BANNERS`, `GLOWS`, `MOTIONS`, `BADGES`, `SKINS`, `HATS`, `TRAILS`, `CRASHES`, `FLAPS`, `PIPES`, `GROUNDS`, `SCORES` and `SKIES`. A line looks like this:

```java
new Item("t_bubbles", "Bubbles", 4000, 0xFF8FDBFF, 0, TRAIL_BUBBLES),
```

1. **ID:** Never change it after a release, because it's saved in people's wallets. The first letter says what kind of item it is, so copy it from the lines around it. After `_`, use lowercase letters and numbers, up to 20.
2. **Name** that players see.
3. **Price** in coins.
4. **Main color** and 5. **second color** (`0` for none).
6. **Effect:** which drawing it uses.

**The easy way:** reuse an effect with new colors. `Comet`, `Plasma` and `Rose comet` all use `TRAIL_COMET`. That's one new line and you're done.

**A new banner for a world:** Its effect is `SKY_BANNER` plus the number of the world, like `SKY_BANNER + SkyArt.MY_SKY`.

**A new trail, flap or crash effect**

1. Add a constant next to the others in `Shop`, using the next free number.
2. Add a `case` in `drawTrail`, `drawFlap` or `drawCrash` in `WornEffects`, and a new method next to the others for the drawing.
3. Add the item to its list.
4. For a flap or crash sound, add an entry to the end of `FLAPS` or `CRASHES` in `Sounds`.

Banners, motions and names work the same way in `RowStyles`.

**A new pipe, ground or score style:** Add a row to the end of `PIPES`, `LANDS` or `DIGITS` in `PipeAndGroundArt`. A row is a pattern followed by its colors. The item's effect is the row's position, counted from 0. A new pattern also needs a `case` in `pipePixel`, `groundPixel` or `digitPixel`.

The V1.6.5 pipes and grounds are in `worldPipePixel`, `placePipePixel`, `worldGroundPixel` and `placeGroundPixel`, with the edge under the grass strip in `worldRimPixel` and `placeRimPixel`. If a pattern should move, add it to `MOVING_PIPES` or `MOVING_GROUNDS`. The shop and the game ask for pictures with `pipeIfReady` and `groundIfReady`, which paint them on another thread so scrolling stays smooth. Don't call `pipeArt` or `groundArt` while drawing the shop. A ground has to repeat every 168 pixels, or you'll see a seam.

**A new crash animation made of pieces:** Draw the piece in `CrashArt`, where it's painted once and kept, and place it with `drawPiece` in `WornEffects`.

**A new hat:** Hats are drawn with letters, one letter per pixel. A dot is see-through, and the letters stand for the colors in `PixelSprites.PALETTE`.

1. Add a constant at the top of `HatArt`, using the next free number.
2. Add the drawing to the end of `MORE`.
3. Add where it sits on the bird to the end of `MORE_AT`.
4. If it should move, add a line to `MOVES`. `SWAY` and `SHINE` need nothing else.
5. Add the item to `HATS` in `Shop`.

**A new skin:** For a new color pattern, add a row to the end of `SKINS` in `SkinArt`. A full outfit goes at the end of `FITS`: first its colors in one long line, then the wing and body drawings.

Always add to the **end** of the art lists. Items find their art by number, so adding something in the middle changes everyone's items.

New items go on sale after the score checker has run with your new files, because it puts the prices online.

**A gift for the first players:** Add a line to the end of `DROPS` in `Shop`, with the item, a new code word, how many players get it and the version it starts with. Then add the same code word, number and item to `drops` and `wallet` in `firebase-rules.json`, next to the older ones. If the item has a price, everyone else can still buy it. If it's made with `EARN_FIRST` instead of a price, nobody else ever gets it. A line can also give coins instead of an item, like `COINS165`. The amount in the rules has to be the same as the one in `DROPS`.

---

## Add a sky

1. Add a constant at the end of the list in `SkyArt` and raise `COUNT` by one.
2. Add a line to the table in `Sky`:

   ```java
   sky(SkyArt.MY_SKY).drawsSun(108, 48).animated(8, 4).noClouds();
   ```

   | Word | Meaning |
   |---|---|
   | `drawsSun(x, y)` | The painting already has a sun or moon at that spot |
   | `needsSunDisc(x, y)` | Enhanced graphics should draw the sun there |
   | `lightFrom(x, y)` | Light comes from there, but there's no sun to see |
   | `animated(pictures, perSecond)` | How many pictures the animation has and how fast it plays |
   | `noWeather()`, `noSnow()`, `noClouds()`, `fewClouds()` | What shouldn't show up in front of it |
   | `alwaysRaining(storm)`, `alwaysSnowing()` | The sky brings its own weather |
   | `blackAndWhite()` | Everything turns gray in it, also the bird, the pipes and the score |
   | `lampLit(share)` | An indoor world that stays bright at night in Enhanced graphics |
   | `brightRays(power)` | Strong, sharp sun rays in Enhanced graphics. 1 is normal, 2 is a lot |
   | `softLight(amount)` | Less glow and sunlight in Enhanced graphics, from 0 to 1. Good for flat styles like ink or comic |
   | `throughTheDay()` | The sun really moves, from golden hour to sunset, night and morning. The picture gets painted once for each of 8 times of day, like in `paintMountainSunset`. Start with `if (!paintEveningSky(phase)) return;` |
   | `filledWith(kind, color, secondColor)` | What floats around in it, like `SkyLife.LEAVES` |
   | `matches(pipe, ground)` | The pipe and ground that go with it in online matches |

3. Write a `paintMySky()` method in `SkyArt` and call it from `paintFar`. If something should be closer to the player and scroll faster, paint it in `paintNear`.
   Enhanced graphics moves the layers at different speeds, and `useLayer` picks one: 0 for the sky, 1 for the sun, 2 for far away, 3 for the middle, 4 for close by and 5 for the very front. A painted sun or a white cartoon cloud belongs on layer 0. If you paint a window or an opening, paint the view on layer 0 and leave a hole in the wall in front of it.
4. Add the item to `SKIES` in `Shop`.

5. To use it in online matches, add its ID to the **end** of `MATCH_MAPS` in `Leaderboard`. Players on different versions pick maps by number, so never change the order. The first time you add maps after a release, also add that release and how many maps it had to the front of `MAPS_BY_VERSION`, so everyone in a mixed match sees the same one.

**Something new that floats around:** Add a constant in `SkyLife`, a row at the end of `HABITS` (how many, how fast they fall and drift, size, how they glow) and a row at the end of `SHAPES` (the pictures, one letter per pixel). It works in both graphics modes.

A sky is 144 pixels wide and 256 tall, and the ground starts at 200. The left and right edges have to match, because the picture repeats.

---

## Add a match mode

**A special rule for Surprise:** Add a constant and a name in `Challenges`, and its settings to the end of `TWISTS`. Every line there holds a setting, its value in the match, and its normal value. Then add the constant to the end of `MATCH_SPECIALS` in `Leaderboard`. Older versions only know the start of that list. `specialsKnownTo` says how much of it each version has, so add your release there.

**A new game mode:** Add a constant, a name and a note in `Leaderboard` (`MATCH_NAMES`, `MATCH_NOTES`, `MATCH_ORDER`), and say which rules it uses in `matchTwist`. If winning works differently, look at how `RACE` and `TEAMS` are handled in `OnlineScreen` and in `verifier/checker.txt`. Both have to agree on who won.

**A mode with its own controls:** Power ups, Laser birds, Gravity flip, Color gates and Star rush all live in `Arena`, an inner class of `GameView`. A setting called `PREF_MATCH_PLAY` says which of them is on, and `matchTwist` sets it through a line in `TWISTS`.

| Method in `Arena` | What it does |
|---|---|
| `step` | Moves everything forward, once per game step |
| `act` | The player pressed the action button |
| `receive` | Another player's power up or laser arrived |
| `hitsGate`, `absorbsHit` | Extra ways to crash, and ways to survive one |
| `drawControls` | The action button |
| `bends` | True for the 12 rules that change the world and use the usual controls |
| `place` | Moves the gap of a pipe, for rules like Pipe lifts and Staircase |
| `travelIn` | How far the world moves, for rules that change the speed |
| `sideAfter`, `driftAfter`, `pullLater`, `liftOf` | Which way is down, wind, gravity and flap strength. Autopilot asks the same methods to look ahead |
| `drawNews` | The small sign that says what's coming |

- What appears, and where, only depends on the match's seed and the pipe's number. That way everyone sees the same things. Never use `random` in there.
- `roundRecorder` writes down every press and every hit (`MARK_ACT` and `MARK_HIT`), and the checker plays them back at the same moment.
- Presses travel inside the flight trail that every player already sends, so a new power up doesn't need new database rules.

- The 12 world rules are also modes of their own. A room that has a player on an older version skips them, see `FEWER_MODES_VERSION`.

**Watching:** `flyWatched` in `OnlineScreen` flies the bird of the player you watch, and `watchOther` switches to another one. A new mode works with it as long as its state is in `Arena`.

**Classic feel in matches:** `applyRules` in `OnlineScreen` turns Classic feel on for every match, whatever the player's own settings are. The numbers in `TWISTS` are written for Alternative feel, so `matchSettingsFor` scales speed, gravity, flaps, gaps and spacing to Classic. The checker does the same, so a new rule only needs its line in `TWISTS`.

**Everyone in a match has to use the same rules.** When you change a mode, a rule or anything else that affects a match, raise `MATCH_RULES_VERSION` in `Leaderboard` to the version you're about to release. New rooms save that number, and older versions can't join them. They see a message to update instead.

---

## Add a setting

1. **Key and default:** Add a `PREF_` and a `DEFAULT_` constant at the top of `SettingsActivity`.
2. **The row people see:** Add a `toggle`, `slider` or `choice` line in `buildPages`, on the page where it belongs. The last text holds extra search words.
3. **The value behind it:** Add a line with the same row name in `createSettings`. Copy one of the same type.
4. **The game:** Add a field in `GameView` and read it in `loadSettings`.

If the setting makes the game easier or harder, it must also be added to `fairPlayMode` in `SettingsActivity`, so those rounds don't get posted, and to `settingsFingerprint` in `GameView`.

---

## Add or change a sound

Most sounds are short recipes in `Sounds`. Each part has six values:

```text
wave  from Hz  to Hz  start  length  volume
t     620      500    0      .05     .5
```

Waves are `t` soft, `q` buzzy, `b` bell, `s` plain and `n` noise. Put `;` between parts.

After you change a recipe, raise `VERSION` in `Sounds`. Finished sounds are saved on the device, and that number tells the game to make them again.

---

## What you shouldn't rename or change

**Names the score checker uses.** It plays rounds back with the real game code and looks up these names in `GameView`. If one of them changes, scores stop getting verified:

`gameState` `score` `clock` `scale` `pipes` `pipeKit` `pipeGap` `pipeSpacing` `pipeSpeedPerSec` `birdX` `birdY` `baseBirdX` `birdVelocityY` `birdRotation` `birdTiltVelocity` `birdFrame` `lastFlapTime` `groundX` `backgroundX` `gravityPerSec` `flapVelocityPerSec` `speedVariation` `fixedStepSec` `currentFairMode` `screenWidth` `screenHeight` `settingFixedStepEnabled` `settingUpsideDownEnabled` `applyTuning` `spawnPipes` `arena` `update` `handleGameplayTap` `waitingBirdY` `chainStart` `chainNext` `autopilot` (with `wantsLift` and `nextPipeAhead`), and everything starting with `windowInset`, `systemBar`, `safeInset` or `REPLAY_`.

From `Arena`, it uses `act`, `receive` and `isOn`.

The checker also uses `Leaderboard`, `Challenges`, `Shop`, `CustomSkins`, `Secrets` and `Pipe`. If you rename something in there, run the checker before you release.

**How the game plays.** If gravity, pipes or collisions change, old replays don't add up anymore and the checker rejects them. That includes the order in which random numbers are used for pipes. Effects have their own random numbers (`fxRandom`), so use those for anything that's only for looks.

**Saved things.** Don't change the text of `PREF_` and `KEY_` values, item IDs or the replay format. Players would lose what's stored under them.

---

## Check your work

1. Play a normal round and crash.
2. Turn on **Enhanced graphics** and play another one. Both graphics modes draw the same game, but in different ways.
3. Open the shop, the leaderboard, the settings and a replay.
4. Upload the source files together with `verifier/checker.txt` and run **Actions > Verify leaderboard runs**. If **Build the checker** is green, the checker can read your version.

The steps for a release are in [MAINTAINING.md](MAINTAINING.md#release-a-new-version).
