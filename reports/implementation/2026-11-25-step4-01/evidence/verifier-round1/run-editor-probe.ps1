$vdir='.gradle/runora-step4-verifier-01'
$tooling=(Resolve-Path '.gradle/runora-step1-tooling').Path
$env:JAVA_HOME=Join-Path $tooling 'jdk-17.0.21.1+2'
$env:ANDROID_HOME=Join-Path $tooling 'android-sdk'
$env:ANDROID_USER_HOME=Join-Path $tooling 'android-user'
$env:GRADLE_USER_HOME=Join-Path $tooling 'gradle-user-home'
$env:ANDROID_AVD_HOME=(Resolve-Path '.gradle/runora-step2-device/avd').Path
$env:Path="$env:JAVA_HOME\bin;$env:ANDROID_HOME\platform-tools;$env:Path"
$f=Get-ChildItem "$env:GRADLE_USER_HOME/.tmp" -Filter '*gradle-worker-classpath*' | Where-Object {(Get-Content -Encoding UTF8 $_.FullName -TotalCount 2)[1] -match 'runora-step4-verifier-01'} | Sort-Object LastWriteTime -Descending | Select-Object -First 1
if(!$f){throw 'Missing freshly built test classpath'}
$cp=(Get-Content -Encoding UTF8 $f.FullName)[1]+";"+(Resolve-Path $vdir).Path.Replace('\','\\')
@('-cp',$cp) | Set-Content -Encoding utf8 "$vdir/editor-jvm.args"
$argfile='@'+(Resolve-Path "$vdir/editor-jvm.args").Path
javac $argfile -d $vdir "$vdir/EditorTimeoutProbe.java"
if($LASTEXITCODE -ne 0){exit $LASTEXITCODE}
java $argfile EditorTimeoutProbe *> "$vdir/editor-timeout-probe.log"
$probeExit=$LASTEXITCODE
Get-Content "$vdir/editor-timeout-probe.log"
exit $probeExit
