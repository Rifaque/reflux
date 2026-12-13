# When Beta 4 is complete

## Stage 3

Stage 3 is finished when:

1. Every gate of [RELEASE-GATES.md](RELEASE-GATES.md) has a result with evidence, for one build.
2. Every cell of the [matrix](PLATFORM-QUALIFICATION.md) is passed, failed with an issue, or recorded as not checked with the reason.
3. The [regression](REGRESSION-STRATEGY.md#what-is-repeated) is recorded row by row.
4. The seventeen criteria have a statement each: fulfilled, or open for 1.0 and why.
5. The developer has approved the publication or given the reason against it.

## Beta 4

Beta 4 is complete when, in addition:

1. `0.9.0-beta.4` has been published to the channels the developer chose, from the commit that passed, and the published files have the recorded checksums.
2. An installation of Beta 3 has received it through its channel.
3. The release is recorded as [RELEASE.md](../../../release/RELEASE.md) asks: tag, record, changelog, tracker, ROADMAP.md.
4. The records left open have a place: the release candidates, a release after 1.0, or given up.

## The programme

The programme ends with Beta 4. It does not end with 1.0: the release candidates are a programme of their own, started by the developer. Until then:

- Faults found by testers go into the tracker. Whether they lead to a `0.9.0-beta.5` or into the first candidate is decided then.
- No new feature is added on the way to 1.0 without a decision.
- What is planned here for Stage 3 is not renamed into the candidates' plan; it is their example.

## What does not count

- That the build runs. That CI is green. That most records are finished.
- An emulator in the place of a device the gates name.
- A result of RC 1's Parts 1 to 8.10.
