P=com.antoine729.premierhiver; shot(){ adb exec-out screencap -p > $1.png; }
go(){ timeout 60 adb shell am start -W -n $P/.Main; }
sleep 20; adb logcat -c
{ timeout 120 adb install signed/premier-hiver.apk; 
# 1. premier lancement hors ligne
adb shell cmd connectivity airplane-mode enable; sleep 6; go; sleep 25; shot 1-hors-ligne
adb shell input tap 540 1500; sleep 6; shot 2-touche
adb shell cmd connectivity airplane-mode disable; adb shell am force-stop $P; sleep 25
# 2. en ligne
go; sleep 40; shot 3-en-ligne; adb shell input keyevent BACK; sleep 3; shot 4-retour
go; sleep 5; adb shell dumpsys meminfo $P | grep -E "TOTAL PSS"; } > essai.txt 2>&1
adb logcat -d | grep -E "chromium|AndroidRuntime|FATAL|$P" | tail -60 > logcat.txt
