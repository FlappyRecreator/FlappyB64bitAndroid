# Run your own server

Flappy Bird Recreation can play on any Firebase project, not only the official one. That's handy when you want a leaderboard and matches only for you and your friends, or when the official server is too busy.

It's free. You don't need a computer that stays on, and nobody has to install a different app.

- [Pick a kind of server](#pick-a-kind-of-server)
- [1. Make the Firebase project](#1-make-the-firebase-project)
- [2. Put in the rules](#2-put-in-the-rules)
- [3. Connect the game](#3-connect-the-game)
- [4. Invite your friends](#4-invite-your-friends)
- [Run your own checker](#run-your-own-checker)
- [Good to know](#good-to-know)
- [Something doesn't work](#something-doesnt-work)

---

## Pick a kind of server

| | Without a checker | With your own checker |
|---|---|---|
| Best for | A few friends who trust each other | A bigger group |
| Setup | About 10 minutes | About 20 minutes |
| Scores, wins and coins | Trusted as they are | Played back and checked, like the official server |
| Coins and scores arrive | Right away | Up to about 30 minutes later |
| Can people cheat? | Yes, if they know how | It gets caught |
| Rules file | [`firebase-rules-no-checker.json`](firebase-rules-no-checker.json) | [`firebase-rules.json`](firebase-rules.json) |

**The official checker only looks after the official server.** On your own server you either run your own checker or turn checking off. If you publish the normal rules without a checker, scores stay unverified and coins never arrive.

Not sure? Start without a checker. You can change it later.

---

## 1. Make the Firebase project

1. Open the [Firebase console](https://console.firebase.google.com) and sign in with a Google account.
2. Create a project. Any name works, and you can turn Google Analytics off.
3. Open **Authentication**, press **Get started**, pick **Anonymous** in the list of sign-in methods and turn it on.
4. Open **Realtime Database** and press **Create database**. Pick the location closest to you and start in **locked mode**.

Use **Realtime Database**, not Firestore. The free Spark plan is enough, so you don't need to add a card.

---

## 2. Put in the rules

1. In **Realtime Database**, open the **Rules** tab.
2. Delete everything there.
3. Paste the whole file you picked: [`firebase-rules-no-checker.json`](firebase-rules-no-checker.json) or [`firebase-rules.json`](firebase-rules.json).
4. Press **Publish**.

Don't use test mode or rules that let everyone read and write. The game refuses to connect to a database that's open to the whole internet.

---

## 3. Connect the game

You need two things from Firebase:

- **Database address:** at the top of the **Data** tab in Realtime Database. It looks like `https://your-project-default-rtdb.firebaseio.com` or ends with `firebasedatabase.app`
- **Web API key:** under the gear, **Project settings > General**. It starts with `AIza`

Then in the game:

1. Open **Settings > Server > Set up my own**.
2. Fill in the address and the key. Leave **Your GitHub copy** empty if you don't use a checker.
3. Press **Test**. The game tells you what's wrong if something is missing.
4. Press **Switch**. The game restarts and asks for a name on your new server.

---

## 4. Invite your friends

Open **Settings > Server > Invite friends** and send the code. Your friends open **Settings > Server > Join a friend's server** and paste it.

Everyone should use the newest version of the game, because online matches need V1.6.4 or newer. Only send the code to people you want on your server, because anyone who has it can join.

---

## Run your own checker

Skip this if you use the no-checker rules.

The checker runs for free on GitHub. It plays every waiting round again, marks the real ones as verified, pays coins and makes the leaderboard pages.

1. Make a GitHub account and **fork** this repository. Keep **Copy the main branch only** on. Your fork has to stay public so the game can read its leaderboard pages.
2. In Firebase, open **Project settings > Service accounts** and press **Generate new private key**. You get a `.json` file.
3. In your fork, open **Settings > Secrets and variables > Actions**, press **New repository secret**, name it `FIREBASE_SERVICE_ACCOUNT` and paste everything in that file.
4. Open the **Actions** tab in your fork and turn workflows on. Then open **Verify leaderboard runs** and press **Enable workflow** if you see it.
5. Press **Run workflow** once. A green check mark means it works.
6. In the game, open **Settings > Server > Change this server** and type your fork as `yourname/FlappyB64bitAndroid` under **Your GitHub copy**.

**Keep that `.json` file private.** Whoever has it controls your whole database. Never put it in a repository, a chat, a screenshot or the game. If it gets out, delete the key in the Google Cloud console and make a new one.

After that the checker runs by itself about every 30 minutes. **Settings > Server** shows when it last ran. In a hurry? Press **Run workflow** again.

The checker finds your database by itself. If its log says it can't, open **Settings > Secrets and variables > Actions > Variables** in your fork and add `DATABASE_URL` with your database address.

---

## Updating

When a new version of the game comes out:

1. Publish the newest version of your rules file in Firebase again, like in step 2. If you run your own checker, press **Sync fork** first, so your checker knows the new version too.
2. Tell your friends to update. Players with an older version can't join the same matches.

---

## Good to know

- **Servers are separate.** Your name, handle, coins, items, friends and scores belong to one server. Go back any time with **Settings > Server > Back to the official server**, and everything there is just as you left it
- Your settings, high score and replays stay on your device and are the same everywhere
- You own the data on your server. You can see names, scores and profile messages, so be fair to the people who play there. The game's official server never gets any of it
- Want to remove someone? In the **Data** tab, open or add `banned`, then add their ID with the value `true`. Their ID is the key next to their name under `scores`
- Moving from no checker to your own checker? Publish `firebase-rules.json`, set up the checker, then add your GitHub copy in **Change this server** and press **Test**. Your friends need a new invite code
- The free plan has limits on how much can be stored and downloaded each month. A group of friends won't get close

---

## Something doesn't work

| The game says | What to do |
|---|---|
| That isn't a Realtime Database address | Copy the address from the **Data** tab in Realtime Database, not from your browser |
| Firebase doesn't know that API key | Copy the Web API key again from **Project settings > General** |
| Turn on Anonymous sign-in | Open **Authentication > Sign-in method** and turn on **Anonymous** |
| The API key and the database are from different projects | Copy both again from the same project |
| This database is open to everyone | Publish one of the rules files from this page |
| This server has score checking on | You used the normal rules. Add your GitHub copy, or publish the no-checker rules |
| The checker hasn't run yet | Open the **Actions** tab in your fork and press **Run workflow**. If it's red, open it to see why |
