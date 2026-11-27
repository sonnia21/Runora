$vdir='.gradle/runora-step4-verifier-01'
$tooling=(Resolve-Path '.gradle/runora-step1-tooling').Path
$env:JAVA_HOME=Join-Path $tooling 'jdk-17.0.21.1+2'
$env:ANDROID_HOME=Join-Path $tooling 'android-sdk'
$env:ANDROID_USER_HOME=Join-Path $tooling 'android-user'
$env:GRADLE_USER_HOME=Join-Path $tooling 'gradle-user-home'
$env:ANDROID_AVD_HOME=(Resolve-Path '.gradle/runora-step2-device/avd').Path
$env:Path="$env:JAVA_HOME\bin;$env:ANDROID_HOME\platform-tools;$env:Path"
$jars=Join-Path $env:GRADLE_USER_HOME 'caches/modules-2/files-2.1'
$appJar=(Get-ChildItem app/build/intermediates/compile_app_classes_jar/debug -Recurse -Filter '*.jar' | Select-Object -First 1).FullName
$stdlib=(Get-ChildItem "$jars/org.jetbrains.kotlin/kotlin-stdlib/2.2.21" -Recurse -Filter '*.jar' | Select-Object -First 1).FullName
$coroutines=(Get-ChildItem "$jars/org.jetbrains.kotlinx/kotlinx-coroutines-core-jvm/1.10.2" -Recurse -Filter '*.jar' | Select-Object -First 1).FullName
$cp="$appJar;$coroutines;$stdlib"
javac -classpath $cp -d $vdir "$vdir/CoordinatorProbe.java"
if($LASTEXITCODE -ne 0){exit $LASTEXITCODE}
java -classpath "$cp;$vdir" CoordinatorProbe > "$vdir/coordinator-probe.log"
$probeExit=$LASTEXITCODE
Get-Content "$vdir/coordinator-probe.log"
exit $probeExit
