R=dev.rsxdevelops.reflux.debug.test/androidx.test.runner.AndroidJUnitRunner; C=dev.reflux.android.LibraryStressOnDeviceTest; D="adb -s emulator-5556 shell"
run() { echo "== $*"; $D am instrument -w -r "$@" $R | grep -E "stress=|INSTRUMENTATION_STATUS: test=|STATUS_CODE|^OK|Failures|AssertionError|Exception" | grep -v "STATUS_CODE: 1$" ; }
run -e class $C
