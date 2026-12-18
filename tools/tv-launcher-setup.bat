@echo off
rem Installs Riyadh Home on the TV box and makes it the home screen.
rem Put this file in the folder that has platform-tools\adb.exe. Turn on Wireless debugging on the box first.
cd /d "%~dp0"
set "ADB=%~dp0platform-tools\adb.exe"
set "TV="
rem Find the box automatically (it must have Wireless debugging ON and be paired with this PC once).
"%ADB%" start-server >nul 2>&1
for /l %%n in (1,1,5) do if not defined TV (
  for /f "tokens=3" %%a in ('""%ADB%" mdns services ^| findstr /c:"adb-tls-connect""') do set "TV=%%a"
  if not defined TV timeout /t 2 /nobreak >nul
)
if not defined TV set "TV=192.168.100.18:5555"
set "PKG=com.riyadh.tvlauncher"
set "OUT=result-tv-launcher-setup.txt"
echo === RIYADH HOME SETUP === > %OUT%
echo box: %TV% >> %OUT%
"%ADB%" connect %TV% >> %OUT% 2>&1
echo --- download --- >> %OUT%
curl.exe -L -s -o RiyadhHome.apk https://github.com/GeelyCar/tv-launcher/releases/latest/download/RiyadhHome.apk >> %OUT% 2>&1
echo --- backup current settings on the box --- >> %OUT%
"%ADB%" -s %TV% shell "[ -f /data/local/tmp/launcher-backup.txt ] || { echo ss=$(settings get secure screensaver_components); echo sot=$(settings get system screen_off_timeout); echo en=$(settings get secure screensaver_enabled); echo aos=$(settings get secure screensaver_activate_on_sleep); } > /data/local/tmp/launcher-backup.txt; cat /data/local/tmp/launcher-backup.txt" >> %OUT% 2>&1
echo --- install --- >> %OUT%
"%ADB%" -s %TV% install -r RiyadhHome.apk >> %OUT% 2>&1 || ("%ADB%" -s %TV% uninstall %PKG% >> %OUT% 2>&1 & "%ADB%" -s %TV% install RiyadhHome.apk >> %OUT% 2>&1)
echo --- permissions --- >> %OUT%
"%ADB%" -s %TV% shell "appops set %PKG% SYSTEM_ALERT_WINDOW allow; appops set %PKG% SCHEDULE_EXACT_ALARM allow; appops set %PKG% WRITE_SETTINGS allow; pm grant %PKG% android.permission.ACCESS_FINE_LOCATION; cmd notification allow_listener %PKG%/%PKG%.NotifListener; echo permissions done" >> %OUT% 2>&1
echo --- screensaver: Riyadh Home slideshow after 5 minutes --- >> %OUT%
"%ADB%" -s %TV% shell "settings put secure screensaver_enabled 1; settings put secure screensaver_activate_on_sleep 1; settings put secure screensaver_components %PKG%/%PKG%.NatureDream; settings put system screen_off_timeout 300000; echo screensaver done" >> %OUT% 2>&1
echo --- home screen --- >> %OUT%
"%ADB%" -s %TV% shell "pm disable-user --user 0 com.google.android.apps.tv.launcherx; pm disable-user --user 0 com.google.android.tungsten.setupwraith; cmd package set-home-activity %PKG%/.HomeActivity; am start -a android.intent.action.MAIN -c android.intent.category.HOME" >> %OUT% 2>&1
echo --- check --- >> %OUT%
"%ADB%" -s %TV% shell "cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME | tail -1; settings get secure screensaver_components; settings get system screen_off_timeout" >> %OUT% 2>&1
echo SETUP FINISHED >> %OUT%
type %OUT%
timeout /t 5 >nul
