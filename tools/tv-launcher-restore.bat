@echo off
rem Puts the Google TV home screen and the old screensaver settings back.
cd /d "%~dp0"
set "ADB=%~dp0platform-tools\adb.exe"
set "TV=192.168.100.18:39739"
set "OUT=result-tv-launcher-restore.txt"
echo === RESTORE GOOGLE TV HOME === > %OUT%
"%ADB%" connect %TV% >> %OUT% 2>&1
"%ADB%" -s %TV% shell "pm enable com.google.android.apps.tv.launcherx; H=$(cmd package query-activities --brief -a android.intent.action.MAIN -c android.intent.category.HOME | grep launcherx | tail -1); echo home=$H; cmd package set-home-activity $H" >> %OUT% 2>&1
"%ADB%" -s %TV% shell "B=/data/local/tmp/launcher-backup.txt; [ -f $B ] && { ss=$(grep ^ss= $B | cut -d= -f2-); sot=$(grep ^sot= $B | cut -d= -f2); en=$(grep ^en= $B | cut -d= -f2); aos=$(grep ^aos= $B | cut -d= -f2); [ \"$ss\" != null ] && settings put secure screensaver_components $ss || settings delete secure screensaver_components; settings put system screen_off_timeout $sot; [ \"$en\" != null ] && settings put secure screensaver_enabled $en; [ \"$aos\" != null ] && settings put secure screensaver_activate_on_sleep $aos; echo settings restored; }" >> %OUT% 2>&1
"%ADB%" -s %TV% shell "am start -a android.intent.action.MAIN -c android.intent.category.HOME" >> %OUT% 2>&1
echo RESTORE FINISHED >> %OUT%
type %OUT%
timeout /t 5 >nul
