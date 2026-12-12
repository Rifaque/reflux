# Reflux 1.0 completion programme

How Reflux gets from its published beta to a complete 1.0.

**On 2026-12-13 the scope of 1.0 changed.** Everything planned for 1.1, 1.2, 1.3, 1.4 and 1.5 now belongs to 1.0, together with new requirements for pinned sources, notifications, updates, downloads, interface quality and the website ([decision](../../decisions/DECISIONS.md#2026-12-13--10-absorbs-11-to-15-the-completion-programme)). **This is scope, not a claim that any of it exists.** What the application does today is in [ROADMAP.md](../../ROADMAP.md#where-reflux-is), the one statement of status.

## Why

1.0 was planned as a stability release that added nothing, with the product's most wanted parts spread over five later releases. The developer decided that 1.0 should be the complete product. Releases after 1.0 will be planned separately, when the time comes; 1.1 to 1.5 have no content until then.

The [seventeen criteria](../releases/V1.0.md#criteria) of 1.0 stay exactly as they were. The programme adds to them.

## The three stages

| Stage | What | Status |
| --- | --- | --- |
| [1: research and planning](stage-1/README.md) | What exists, what is missing, what each part needs, how it is judged | **In progress** ([what is outstanding](stage-1/README.md)) |
| [2: implementation](stage-2/README.md) | Sixteen workstreams in eleven phases | **Planned, not started.** It opens when the developer says so |
| [3: qualification and release readiness](stage-3/README.md) | Evidence on every platform, then the release gates | **Planned, not started** |

## Where to look

| Question | Document |
| --- | --- |
| What is in 1.0 now? | [PRODUCT-SCOPE.md](stage-1/PRODUCT-SCOPE.md) |
| What exactly is feature X, and does it exist? | [FEATURE-INVENTORY.md](stage-1/FEATURE-INVENTORY.md) |
| Where did the 1.3 plan go? | [V1X-ROADMAP-ABSORPTION.md](stage-1/V1X-ROADMAP-ABSORPTION.md) |
| What must the developer decide? | [DECISIONS.md, "Pending decisions"](stage-1/DECISIONS.md#pending-decisions) |
| What is built first? | [IMPLEMENTATION-PHASES.md](stage-2/IMPLEMENTATION-PHASES.md) |
| When is 1.0 done? | [RELEASE-GATES.md](stage-3/RELEASE-GATES.md) |

## Approved and pending

**Approved:** the scope (D-01 to D-10 in [DECISIONS.md](stage-1/DECISIONS.md#decisions)).

**Pending:** twenty-four questions (D-11 and D-20 to D-42), each with a recommendation. Two of them come before Stage 2: which version the next builds carry (D-20), and when the fix-only freeze on `rc-1` ends (D-21). Until D-21 is answered no feature work starts.

## Relation to RC 1

RC 1's Parts 1 to 8 are done and their results stand. Nothing was published. Part 9 (final readiness and publication) stays as written and has not started; under the larger scope its work comes after Stage 2, and Stage 3 is built on it. `1.0.0-rc.1` is still the version that `rc-1` declares; this programme has not changed it.
