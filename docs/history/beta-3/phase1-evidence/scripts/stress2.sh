. <(head -2 stress.sh)
echo "# $(adb -s emulator-5556 shell getprop ro.build.fingerprint)"
run -e class $C
run -e class $C#theInstalledLibraryUnderTheRunningApplication -e refluxStressInstalled true
run -e class $C#everyWriterAtOnceLosesNothing -e refluxStressRounds 300
run -e class $C#theInstalledLibraryUnderTheRunningApplication -e refluxStressInstalled true -e refluxStressRounds 120
for k in 1 2 3; do
 ($D am instrument -w -r -e class $C#writeUntilKilled -e refluxStressInstalled true -e refluxStressKill write $R > kill$k.txt 2>&1 &)
 timeout 60 bash -c "until grep -q stress=writing kill$k.txt; do read -t 0.2 </dev/zero; done"; timeout $((2+k)) tail -f /dev/null
 P=$($D pidof dev.rsxdevelops.reflux.debug); echo "kill $k: pid $P"; $D run-as dev.rsxdevelops.reflux.debug kill -9 $P; timeout 2 tail -f /dev/null; tail -3 kill$k.txt
 run -e class $C#theLibraryOfAKilledProcessIsWhole -e refluxStressInstalled true -e refluxStressKill check
done
