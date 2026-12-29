WORK IT 2.9
Offline task planner for desktop and mobile browsers

QUICK START
Extract the whole ZIP. Open index.html in a modern browser. Use the same file location for each session. Browser storage may change when you rename or move the file.
New profiles start with an empty list. Edited starter tasks are kept.

WINDOWS x64
Install Node.js LTS with npm. Extract to a writable folder on your PC.
Double-click BUILD_LOCALLY.bat with internet access for the dependencies.
The portable application will appear in dist as WorkIt.exe. It is unsigned.
For development, run npm ci and then npm start. Use node test.cjs
for the simulated storage and task logic checks with Node 22 or newer.
No compiled executable is included.

CONTROLS
N opens a new task, / searches, F opens Focus and Esc closes a sheet.
Click a task title to edit. Click the checklist count to expand steps.
Use the three dots for focus, duplicate or delete. Undo appears briefly.
Completing a repeating task schedules one follow-up from its due date
or today, whichever is later. Breaks do not add focus minutes.
Insights count tasks still in the list with a recorded completion time.

STORAGE AND MIGRATION
Before upgrading, keep a copy of the old app and back up its browser
or Electron profile. The app recognises the original workit_v4 local
records when opened in the same storage context. Legacy sign-in upgrades
the password record, so the old version may no longer accept that login.
Free-text due dates are preserved in notes. Historical tasks without
completion dates do not contribute to the daily graph.
Profile > Export tasks saves a readable JSON file for the active profile.
Use Import tasks in the destination profile. Matching IDs are skipped.
Accounts, passwords, preferences and timer state are excluded from exports.
Browser, guest, signed-in and Electron workspaces can be separate. Clearing
local storage removes your data. Use one window at a time.

LOCAL ACCOUNTS
The first account on an empty installation manages local users. Existing
installations with users and no owner keep their ordinary accounts. The
old embedded administrator login and name-based password reset are disabled.
Create a single-use recovery code in Profile before you need it.
There is no email-based recovery. Local profiles and privacy blur are convenience
features. Device storage is unencrypted. Use OS accounts for isolation.
This edition has no Firebase sync or hosted AI. Goal plans use category
templates or optional on-device AI when available. Optional dictation may require an online browser speech service.
The embedded font licensing information is included in index.html.


VERSION 2.1
Sign in or continue as a guest. Guest tasks are kept separate from accounts.
Select a date in the weekly strip to show tasks due then. Tap again to clear.
Use the task menu to pin, postpone, duplicate, delete or start a focus session.
Tap the microphone to type or dictate a goal. Edit or uncheck individual
steps in the preview before adding them. Dates and estimates are for planning.
No background alarm service is required or included.
The owner can open Manage users from Profile to inspect local counts, filter
activity, suspend a user or reset a session. There is no global admin password.

VERSION 2.2 — FURY AI
Open the microphone button or press R. Work routine accepts a whole
transcript or several recordings of up to five minutes each. Use Record
more to append. Choose Single goal to keep the earlier four-step planner.

Try these examples
  Tomorrow at 7 am walk for 30 minutes then study at 9 am for one hour.
  कल सुबह साढ़े छह बजे योग 30 मिनट फिर शाम पाँच बजे जिम जाना है।
  Kal subah 7 baje padhai 1 ghanta phir shaam 6 baje gym 45 minutes.

The scheduler recognises common dates, weekdays, clock times, ranges,
durations, priority and daily or weekly repeats. It interprets kal as
tomorrow. Use explicit AM/PM and date words and say then or phir between
activities. Speech and parsing can make mistakes. Read each row, change
times and deselect anything unwanted. Review warns about time overlaps
with open tasks and other selected rows, using one minute for a task with
no duration. It checks scheduled dates only, not future repeat instances.
The optional free-slot tool fills blank times in order, using the chosen
start time and duration. Saving a routine can be undone as one action.

WINDOWS DESKTOP
The microphone uses multilingual Whisper Small. Its first use downloads
about 252 MB. Optional sentence splitting uses Qwen2.5 0.5B Instruct
and downloads about 794 MB on first use. These are separate downloads,
not included in the installer. They run locally via Transformers.js in
a separate process. Allow internet access for initial model setup.
Weights are cached in the Electron user data folder under fury-models.
No API key is needed. The app passes recorded audio to the local speech
worker. It does not save recordings to disk. Text remains editable.
For difficult code switching, try the dominant language instead of Auto.

Model sources
https://huggingface.co/onnx-community/whisper-small
https://huggingface.co/onnx-community/Qwen2.5-0.5B-Instruct

BROWSER
The standalone HTML uses the browser's speech service, which may send
audio online. Hinglish uses the Hindi recogniser in this mode. Type or
paste the transcript if speech is unavailable. An on-device browser
language model is optional where available. Both editions can parse
typed schedules offline without a language model. AI is used for
sentence breaks only. Rewrites that change the transcript are rejected.

NAVIGATION
Hold and drag across the floating dock or a segmented control, then let
go to select. Drag away vertically to cancel. Arrow keys, Home and End
work when a tab is focused. Use Reduce motion in Profile to limit motion.

VERSION 2.3
F11 toggles full screen on desktop. On iPhone use Safari > Share >
Add to Home Screen and launch from the icon. The quick sum on sign-in
is local and provides no server-side bot protection.

Profile > Encrypted backup saves a portable copy including preferences,
photo, focus data and tasks. Keep your passphrase separately. On Android
choose a writable cloud document provider with persistent access.
Automatic saves replace that file from one device only. The encryption
key is retained in local app storage until you stop automatic backups.
Use Import tasks to restore a snapshot. Matching task IDs are skipped.
Cloud file availability and upload completion depend on the provider.
The plain Export tasks option is unchanged and contains no preferences.

MOBILE RELEASE
Use Python 3 and a separate gh-pages checkout at pages/ with the
existing launcher icons. Set a higher versionCode and versionName in
android/AndroidManifest.xml. Run python3 mobile.py, bash android/build.sh
and python3 release.py in that order. The shell build expects Android
build tools 35 in android/sdk/android-15, platform 35 in android/sdk/android-35,
and Eclipse ECJ in android/sdk/ecj.jar. Keep the original signing files
under android/signing on a private build machine. Never commit them.
Publish the generated Pages files including fury-version.json and its matching
signed APK together to gh-pages. A source push alone is not a release.
Android checks on resume and every 15 minutes in the foreground. Later
snoozes the release for a day. Android requires installer confirmation.
The web app checks for new service workers while open. A waiting worker
can also activate normally after all old app windows close.

VERSION 2.4
Check a task in place. Its position is preserved unless the current
filter excludes it. Use Done to see completed items. Stats compares
today with yesterday by local completion date. Upload a photo in
Profile and adjust its crop and zoom before saving it.

VERSION 2.5
The Android update prompt opens a versioned HTTPS download in a browser.
The app no longer requests package installation access. Release checks
verify the signing certificate, bundled HTML and permission list. Keep
Play Protect enabled. If an app is blocked, use the web edition and
report the exact warning, package version and file hash for review.
The mobile build restricts scripts to the hash of its bundled code.

Daily progress measures tasks completed today against the Profile goal.
The due-today line separately counts finished items due on this date.
Stats uses local completion dates. The dashed line shows the preceding
period of the same length. Tap a point or a calendar day to see tasks.
The current goal is used when comparing historical completion counts.

VERSION 2.6
WORK IT uses com.furynvrdies.workit. It installs separately from
Work It 2.5. Keep the old app while migrating. Export an encrypted backup
from Profile, create or select a destination workspace in the new app,
and use Profile > Import tasks. Enter the backup passphrase. Local login
credentials and administrative privileges are excluded. Check your data
before removing any older installation. The legacy version.json stays
on its original release channel.

Completed items only appear in Done. Stats uses aggregate counts.
Choose Custom under Focus for a 1–180 minute focus session or break.
Use the week arrows to browse dates and press the range to return.
Open Profile for policies, storage choices, contact and local deletion.
See DEPENDENCIES.md for the SDK review and remaining limitations.

VERSION 2.7
Use the GitHub Pages app or the signed WORK IT Android app.
On the original device open Profile > Connect planner. Choose a cloud ID
and a unique password of at least 12 characters. Keep the password safe.
Local profiles remain separate. New users can opt into cloud access at
registration. Choose Cloud sign-in on the other device. Check Profile
for pending changes and conflicts. Save a backup before replacing a copy.
The focus countdown pauses when imported. Offline edits retry on return.
Cloud deletion removes the server record and current cache. Other
devices and exported files can retain copies. Sign out on shared devices.
For a one-time local transfer use Open encrypted backup at sign-in.

VERSION 2.8
WORK IT uses the existing signed 2.7 installation. Do not remove a 2.5
installation until you have exported and verified its planner.
The web and Android sign-in form uses a shared ID and password by default.
Local sign-in opens older on-device profiles. Use Profile > Connect planner
to move a local copy to the shared service. New accounts share display
name and join date with the administrator. Legacy accounts have a random-
looking reference only. Admin access requires one-time owner activation
and is checked by the server for each page of results. The private activation
code and signing material must never be added to this repository.

VERSION 2.9
Use Profile > Activity sharing to share foreground time, last use,
platform and version with the administrator. Sharing starts off. IP
sharing requires a second explicit choice. Opting out online erases
activity and the latest address across the account. Timings estimate
foreground use and may omit offline time or short sessions.
The administrator can search display names, sort by usage or join
date, filter recent activity and expand individual accounts.
WORK IT leaves system navigation visible. Web and iOS use the same
standalone web app. Android follows work-it-version.json.
