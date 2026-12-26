WORK IT - STANDALONE WINDOWS .EXE BUILD KIT
===========================================

BEFORE YOU START:
Save the HTML code from work_tracker_app.html as "index.html" and place it inside this folder (next to package.json and main.js).

-------------------------------------------
OPTION A: CLOUD BUILD (GET A DIRECT DOWNLOAD LINK, ZERO INSTALLS)
-------------------------------------------
1. Create a new repository on GitHub (https://github.com/new).
2. Upload all files from this folder (including the ".github" folder and your "index.html").
3. Open the "Actions" tab in your GitHub repository.
4. Wait ~2 minutes for "Build WorkIt EXE" to show a green checkmark.
5. Click the workflow run -> scroll to "Artifacts" -> click "WorkIt-Windows-EXE" to download WorkIt.exe.

-------------------------------------------
OPTION B: LOCAL BUILD ON WINDOWS PC
-------------------------------------------
1. Install Node.js LTS from https://nodejs.org/
2. Place your "index.html" inside this folder.
3. Double-click "BUILD_LOCALLY.bat".
4. When finished, the "dist" folder will open automatically with your portable "WorkIt.exe".
