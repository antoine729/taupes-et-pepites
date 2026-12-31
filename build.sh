set -e
T=$ANDROID_HOME/build-tools/$(ls $ANDROID_HOME/build-tools | sort -V | tail -1); J=$ANDROID_HOME/platforms/android-35/android.jar
rm -rf out; mkdir -p out/c out/assets/jeu out/dex
cp jeu/*.js jeu/*.html jeu/*.png jeu/manifest.webmanifest out/assets/jeu/
$T/aapt2 compile --dir res -o out/r.zip
$T/aapt2 link -o out/a.apk -I $J --manifest AndroidManifest.xml -A out/assets out/r.zip
javac -encoding UTF-8 -source 11 -target 11 -classpath $J -d out/c $(find src -name '*.java')
$T/d8 --release --min-api 26 --lib $J --output out/dex $(find out/c -name '*.class')
(cd out/dex && zip -q ../a.apk classes.dex)
$T/zipalign -p -f 4 out/a.apk out/unsigned.apk
cp $T/lib/apksigner.jar out/
