param([string]$Tools="$PSScriptRoot/../sdk/android-15",[string]$Platform="$PSScriptRoot/../sdk/android-35",[string]$Out="$PSScriptRoot/build")
$ErrorActionPreference='Stop'
function CheckBuild {if($LASTEXITCODE -ne 0){throw "Build error $LASTEXITCODE"}}
New-Item -Force -ItemType Directory "$Out/classes","$Out/tests" | Out-Null
$jar="$Platform/android.jar"
$javaFiles=(Get-ChildItem "$PSScriptRoot/java/*.java").FullName
javac -encoding UTF-8 -d "$Out/tests" "$PSScriptRoot/java/Book.java" "$PSScriptRoot/test/Check.java"
CheckBuild
java -ea -cp "$Out/tests" cn.wuzhi.offline.Check
CheckBuild
javac -source 8 -target 8 -encoding UTF-8 -bootclasspath "$jar" -classpath "$Tools/core-lambda-stubs.jar" -d "$Out/classes" $javaFiles
CheckBuild
jar "-J-Djava.io.tmpdir=$Out" cf "$Out/app.jar" -C "$Out/classes" .
CheckBuild
java -cp "$Tools/lib/d8.jar" com.android.tools.r8.D8 --min-api 26 --lib "$jar" --output "$Out" "$Out/app.jar"
CheckBuild
& "$Tools/aapt2.exe" compile --dir "$PSScriptRoot/res" -o "$Out/res.zip"
CheckBuild
& "$Tools/aapt2.exe" link -A "$PSScriptRoot/assets" -o "$Out/raw.apk" -I "$jar" --manifest "$PSScriptRoot/AndroidManifest.xml" "$Out/res.zip"
CheckBuild
jar "-J-Djava.io.tmpdir=$Out" uf "$Out/raw.apk" -C "$Out" classes.dex
CheckBuild
& "$Tools/zipalign.exe" -f 4 "$Out/raw.apk" "$Out/aligned.apk"
CheckBuild
if(!(Test-Path "$Out/test.jks")){
keytool -genkeypair -keystore "$Out/test.jks" -alias wuzhi -storepass android -keypass android -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Wuzhi Local Test"
CheckBuild
}
java -jar "$Tools/lib/apksigner.jar" sign --ks "$Out/test.jks" --ks-pass pass:android --out "$Out/Wuzhi.apk" "$Out/aligned.apk"
CheckBuild
java -jar "$Tools/lib/apksigner.jar" verify --verbose "$Out/Wuzhi.apk"
CheckBuild


