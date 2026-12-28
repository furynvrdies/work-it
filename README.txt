WORK IT 2.1
Offline task planner for desktop and mobile browsers

QUICK START
Extract the whole ZIP. Open index.html in a modern browser. Use the same file location for each session. Browser storage may change when you rename or move the file.
First-time guest users can remove sample tasks below the list.

WINDOWS x64
Install Node.js LTS with npm. Extract to a writable folder on your PC.
Double-click BUILD_LOCALLY.bat with internet access for the dependencies.
The portable application will appear in dist as WorkIt.exe. It is unsigned.
For development, run npm install and then npm start. Use node test.cjs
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
