# Keeping the game running

This page is for whoever looks after Flappy Bird Recreation. The short version: **you don't have to do anything.** The game, the leaderboard, the challenges and the shop keep running by themselves, and if the servers ever close, the game keeps working on every device without them.

- [What runs by itself](#what-runs-by-itself)
- [The handle date](#the-handle-date)
- [The oldest version that can play online](#the-oldest-version-that-can-play-online)
- [The 100 connection limit](#the-100-connection-limit)
- [What the checker looks for](#what-the-checker-looks-for)
- [Send players a message](#send-players-a-message)
- [Close or pause the online part](#close-or-pause-the-online-part)
- [Hand it over to someone else](#hand-it-over-to-someone-else)
- [Release a new version](#release-a-new-version)
- [Something doesn't work](#something-doesnt-work)

Changing the code? [CODE_GUIDE.md](CODE_GUIDE.md) shows you where everything is.

---

## What runs by itself

| What | How |
|---|---|
| Checking scores, matches and challenges | A GitHub Action, every 30 minutes |
| Weekly boards | Start over by themselves every week |
| Daily challenges | Picked from the date, so they never run out |
| Update notices in the game | The checker sees your newest GitHub release and tells the game |
| The oldest version that can play online | Becomes V1.6.4 as soon as the checker sees that release |
| Cheaters | Rejected runs are removed, 3 cheating runs in a week is a 14 day ban |
| Reported skins and old accounts | Cleaned up by the checker |
| Match rooms and chats | The game deletes chats when a match starts. The checker removes what's left: chats after 20 minutes and rooms after 3 hours. Messages written after a crash are part of the room |
| Accounts without an `@handle` | Deleted by the checker once the date in `config/handleBy` has passed |
| The Action's schedule | GitHub stops schedules in quiet repositories, so the Action adds an empty commit when nothing happened for 45 days |
| Warnings | If the checker fails 6 times in a row, it opens an issue here. It closes the issue when it works again |

GitHub emails you about new issues if you watch the repository. That's the only thing worth keeping an eye on.

---

## The handle date

The first time the checker sees release V1.6.4 or newer, it saves a date three weeks later as `config/handleBy` in the database. It only does this once, so later releases don't move the date.

- **Before the date:** Nothing is deleted. The game asks players without a handle to pick one, and the checker's log says how many are left.
- **After the date:** Accounts without a handle are deleted for good. New accounts get a day to pick a handle.
- **More time:** Open `config/handleBy` in the Firebase console and type a later date in milliseconds. [epochconverter.com](https://www.epochconverter.com) turns a date into that number.
- **Accounts with a handle** are never touched by this.

---

## The oldest version that can play online

The number `min` under `config` in the database is the oldest version that can post scores, earn coins and play matches. The checker sets it to `164` when it sees release V1.6.4, and older versions then ask players to update. Rounds that were sent before that moment still get checked.

To require a newer version later, raise `FORCE_VERSION` in `SettingsActivity.java` before you release it. In an emergency, you can also raise `min` in the Firebase console, but only to a version that people can already download.

Match rooms remember which version made them, so a new release can change the match rules without mixing versions. Raise `MATCH_RULES_VERSION` next to it when you do that. V1.6.5 did, so players on V1.6.4 can still use the leaderboard but only get matched with each other. V1.6.6 didn't need to. It plays with V1.6.5, and only leaves out the new modes and maps while somebody on V1.6.5 is in the room.

---

## The 100 connection limit

Firebase's free plan allows 100 live connections at once. The game doesn't need them: in a match, players share 80 live lines, and everybody else gets the same updates by asking for them a few times a second, which doesn't count toward the limit. Everything outside of matches already works without live connections.

- **What still counts:** The free plan's 10 GB of downloads a month. Opening the game and playing two rounds uses about 13 KB, so that's enough for roughly 25,000 of those visits a day. Matches use more. You can see how much is used in the Firebase console under **Realtime Database > Usage**.
- **Change the number of lines:** Add a number called `lines` under `config` in the database. `0` turns live lines off. If you ever move to a paid plan, you can use a much higher number.

---

## What the checker looks for

The game on a player's phone is never trusted. The checker plays every round back with the real game code, and all of these have to be right:

- **The flight:** Every flap has to lead to the same score with the normal physics and pipes.
- **The time:** The round has to match the marks that the server stamped while it was played, so slow motion doesn't pass.
- **The pipes:** Each round's pipes can only be used once. Players whose pipes are easier than chance allows, run after run, get rejected.
- **Matches:** Both sides have to agree on every power up and laser hit. A player who keeps ignoring hits can't win.
- **The flying:** Autopilots and programs that tap for the player get rejected when the flight gives them away.

Rejections for tapping programs and easy pipes only remove the run. They don't count toward a ban, because the checker goes by chance there. A very good bot that taps exactly like a person can't be ruled out, so watch the replays of the top scores now and then.

The database rules stop players from writing verified scores, coins or items themselves. Always publish `firebase-rules.json` on the official server. The file with `no-checker` in its name turns this protection off and is only for private servers.

---

## Send players a message

The game reads [`service.json`](service.json) from this repository up to twice a day. Edit it on GitHub to show every player a message on the main screen, without releasing a new version.

```json
{
  "online": true,
  "notice": 1,
  "title": "New Discord",
  "text": "Come talk about the game",
  "more": "A longer line that goes in the box.",
  "button": "OPEN",
  "link": "https://example.com",
  "server": ""
}
```

- **notice:** The number of the message. Add 1 every time you write a new one. Each player sees each number once. `0` means no message.
- **title:** Up to 22 letters. **text:** up to 60. **more:** up to 220. **button:** up to 12.
- **link:** Opens when they press the button. It has to start with `https://`. Leave it empty for a message without a link.
- **server:** A server code from **Settings > Server > Invite friends**. The button then moves the player to that server. Leave it empty if you don't need it.

Only V1.6.2 and newer read this file. If the file is broken or missing, nothing happens.

---

## Close or pause the online part

Set `"online": false` in [`service.json`](service.json). Players get a message that offers to move their coins, items, challenges and records to their own device. Everything except other players keeps working there: challenges pay coins, the shop sells items, and computer birds still race.

Set it back to `true` to reopen. Players who moved get asked if they want to go back, and what they had online is still there.

**If you do nothing at all and the servers disappear,** the game notices on its own. After two weeks without an answer it makes the same offer.

Players can also choose this any time in **Settings > Server > Just this device**.

---

## Hand it over to someone else

1. **GitHub:** Add them under **Settings > Collaborators**, or transfer the repository. The game looks for updates, messages and leaderboard pages at `FlappyRecreator/FlappyB64bitAndroid`, so keep that name. If you give the repository another owner, never use the old name for something else, because GitHub only forwards it while it's free.
2. **Firebase:** Open **Project settings > Users and permissions** and add their Google account as an Owner.
3. **The signing key:** Android only installs an update when it's signed with the same key as the version before. Give them the key file and its passwords in person or in another private way. **Never put them on GitHub.**
4. **The checker's key:** It's saved as the secret `FIREBASE_SERVICE_ACCOUNT` and keeps working after a transfer to an owner who has access. They can also make a new one in Firebase under **Project settings > Service accounts** and replace the secret.

If you lose the signing key, nobody can update the game over the old one. Keep a copy somewhere safe outside your phone.

If nobody takes over, anyone can still [run their own server](OWN_SERVER.md) or build their own version from this code.

---

## Release a new version

1. If the rules changed, publish `firebase-rules.json` in Firebase first.
2. Upload the new source files, always together with `verifier/checker.txt`. The checker plays rounds back with the game's real code, so the two have to match.
3. Run **Actions > Verify leaderboard runs** once and see that it's green.
4. Raise the version name and code, build the APK with Java 11 and sign it with the same key.
5. Make a GitHub release with a tag like `V1.6.6` and attach the APK. The game tells players about it on its own.

---

## Something doesn't work

| What you see | What to do |
|---|---|
| An issue called "The score checker needs help" | Open **Actions** and look at the last run. Red at **Build the checker** means the game files and `checker.txt` don't match. Red at **Check waiting runs** usually means Firebase was down or the secret is wrong |
| The Action doesn't run anymore | Open **Actions > Verify leaderboard runs** and press **Enable workflow** |
| New scores take up to 30 minutes | That's the normal schedule. If you use a script that starts the checker right after a round, its GitHub token probably ran out. Everything works without it, only slower |
| "Servers are down" in the game | See if the project still exists in the Firebase console and if a free limit was reached. Limits reset on their own |
| Something bad in the database | Open **Realtime Database**, press the three dots and pick **Export JSON** before you change anything. That file can be imported again |

The free Firebase plan allows 100 live connections at once, 1 GB of data and 10 GB of downloads a month. Leaderboard pages come from GitHub, so they don't count.
