# When Stage 2 is finished

## A feature

A record is finished when all of this is true:

1. Each of its criteria in [ACCEPTANCE-CRITERIA.md](../stage-1/ACCEPTANCE-CRITERIA.md) is met, with evidence that names build, environment and result; so are the [rules for every criterion](../stage-1/ACCEPTANCE-CRITERIA.md#rules-for-every-criterion).
2. The tests it listed as missing exist. For a fault, the test was seen failing before the repair.
3. It works on every platform and with every input that its record names. What was checked only on an emulator, in a VM or a container is called that.
4. Product documents, changelog, tracker and the record's status are up to date.
5. A security review is written, where the [strategy](IMPLEMENTATION-STRATEGY.md#security) asks for one.
6. CI passes on the commit that brought it in.

## A phase

1. Every record of the phase is finished or has a disposition by the developer.
2. If Android changed, the session on both devices took place and is recorded, or its absence is stated.
3. The measurements of PERF-01 and PERF-04 show no step slower than before the phase, or the reason is recorded and accepted.
4. No open blocker or critical issue comes from the phase.
5. `beta-4` can be built for every platform and updates a Beta 3 library.

## The stage

Stage 2 is finished when:

1. **All 178 records have an end:** finished, or a disposition recorded in the decision log by the developer. "Started" and "nearly" are not ends.
2. Every pending decision in [DECISIONS.md](../stage-1/DECISIONS.md#pending-decisions) is taken.
3. Every `B-` and `S1-` entry of the [register](../stage-1/ISSUE-AND-FINDING-REGISTER.md) is fixed, accepted or placed.
4. The whole `./gradlew check`, the window tests and the website's checks pass on one commit, without a weakened or skipped test.
5. A Beta 3 installation updates to that commit on Windows, Linux and Android with library, progress, profiles and downloads unchanged. Where the test ran is stated.
6. The reviews of security, privacy and accessibility have no open finding of high severity.
7. The documents describe what was built. Nothing unfinished is described as available.
8. The version is `0.9.0-beta.4`, changed on the developer's order.

That the application builds and starts is a condition of the first day, not the end. The end of Stage 2 is not a release either: [Stage 3](../stage-3/README.md) begins with that commit.
