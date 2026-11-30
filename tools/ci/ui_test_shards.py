#!/usr/bin/env python3
"""Every Linux UI test ran, once, in the shard it belongs to (docs/engineering/CI-PERFORMANCE-AUDIT.md, S1).

    ui_test_shards.py PLAN --inventory DIR --results DIR [--summary FILE]

PLAN is tools/ci/ui-test-shards.txt. The inventory is the JUnit XML of a dry run of the whole, unfiltered `:ui:jvmTest`
(`--test-dry-run`: every test listed, none run), so it is made from the compiled tests and not from the plan. The results
directory has one directory for each shard, named with `shard-1` and so on at its end, with that shard's JUnit XML.

It fails if a shard is missing or empty, a test of the inventory was not reported, was reported twice or in a shard that is
not its own, a test failed, a test was skipped that the plan does not name, or a report names a test the inventory has not.
"""
import argparse
import collections
import pathlib
import re
import sys
import xml.etree.ElementTree as ET

Result = collections.namedtuple("Result", "state seconds")
Row = collections.namedtuple("Row", "shard classes assigned reported passed skipped failed seconds")


class PlanError(Exception):
    pass


class ReportError(Exception):
    pass


def read_plan(text):
    """The number of shards, the shard of each class named (a class not named is in the last), and the skips allowed."""
    count, shards, skips = None, {}, set()
    for number, line in enumerate(text.splitlines(), 1):
        fields = line.split("#", 1)[0].split()
        if not fields:
            continue
        if fields[0] == "shards" and len(fields) == 2 and fields[1].isdigit() and count is None:
            count = int(fields[1])
        elif fields[0] == "skip" and len(fields) == 2 and "/" in fields[1]:
            skips.add(tuple(fields[1].split("/", 1)))
        elif fields[0].isdigit() and len(fields) == 2 and count:
            if fields[1] in shards:
                raise PlanError(f"line {number}: {fields[1]} is named twice")
            if not 1 <= int(fields[0]) < count:
                raise PlanError(f"line {number}: shard {fields[0]} is not 1 to {count - 1} (what is not named is in shard {count})")
            shards[fields[1]] = int(fields[0])
        else:
            raise PlanError(f"line {number}: not understood: {line}")
    if not count or count < 2:
        raise PlanError("the plan names no number of shards")
    return count, shards, skips


def read_reports(directory):
    """Every test reported beneath a directory, with each time it was reported."""
    tests = collections.defaultdict(list)
    for path in sorted(pathlib.Path(directory).rglob("TEST-*.xml")):
        try:
            suite = ET.parse(path).getroot()
        except ET.ParseError as error:
            raise ReportError(f"{path.name}: {error}") from error
        cases = list(suite.iter("testcase"))
        bad = sum(1 for case in cases if case.find("failure") is not None or case.find("error") is not None)
        # An error of the class itself, or a report cut short, has no test of its own to be counted by.
        if int(suite.get("tests", len(cases))) != len(cases) or int(suite.get("failures", 0)) + int(suite.get("errors", 0)) > bad:
            raise ReportError(f"{path.name}: its counts are not those of its tests")
        for case in cases:
            state = "passed"
            if case.find("failure") is not None or case.find("error") is not None:
                state = "failed"
            elif case.find("skipped") is not None:
                state = "skipped"
            name = re.sub(r"\[jvm\]$", "", case.get("name"))
            tests[(case.get("classname"), name)].append(Result(state, float(case.get("time") or 0)))
    return tests


def verify(plan, inventory, results):
    """What is wrong (nothing, if every test ran as it should) and the table of what ran."""
    count, named, skips = plan
    wrong = []
    inventory_classes = {cls for cls, _ in inventory}
    if not inventory:
        wrong.append("the inventory has no tests")
    for test, times in sorted(inventory.items()):
        if len(times) != 1:
            wrong.append(f"in the inventory {len(times)} times: {test[0]}.{test[1]}")
    for cls in sorted(set(named) - inventory_classes):
        wrong.append(f"the plan names a class with no tests: {cls}")
    for cls, name in sorted(skips - set(inventory)):
        wrong.append(f"the plan allows a skip of a test that is not there: {cls}.{name}")
    if sorted(results) != list(range(1, count + 1)):
        wrong.append(f"shards reported: {sorted(results)}; expected 1 to {count}")
    seen = collections.defaultdict(list)
    skipped = []
    rows = []
    for shard in sorted(results):
        states = collections.Counter()
        seconds = 0.0
        for (cls, name), times in sorted(results[shard].items()):
            for result in times:
                seen[(cls, name)].append(shard)
                states[result.state] += 1
                seconds += result.seconds
                if result.state == "failed":
                    wrong.append(f"failed in shard {shard}: {cls}.{name}")
                if result.state == "skipped":
                    skipped.append((cls, name))
                    if (cls, name) not in skips:
                        wrong.append(f"skipped in shard {shard}, which the plan does not allow: {cls}.{name}")
            if named.get(cls, count) != shard:
                wrong.append(f"in shard {shard}, not its own ({named.get(cls, count)}): {cls}.{name}")
        if not states["passed"]:
            wrong.append(f"shard {shard} ran nothing")
        classes = len({cls for cls, _ in results[shard]})
        assigned = sum(1 for cls, _ in inventory if named.get(cls, count) == shard)
        rows.append(Row(shard, classes, assigned, sum(states.values()), states["passed"], states["skipped"], states["failed"], seconds))
    missing = sorted(set(inventory) - set(seen))
    doubled = sorted(test for test, where in seen.items() if len(where) > 1)
    unknown = sorted(set(seen) - set(inventory))
    wrong += [f"not run: {cls}.{name}" for cls, name in missing]
    wrong += [f"run more than once (shards {seen[test]}): {test[0]}.{test[1]}" for test in doubled]
    wrong += [f"not in the inventory: {cls}.{name}" for cls, name in unknown]

    def total(field):
        return sum(getattr(row, field) for row in rows)

    table = ["| Shard | Classes | Assigned | Reported | Passed | Skipped | Failed | Test minutes |", "| --- | --- | --- | --- | --- | --- | --- | --- |"]
    for row in rows:
        table.append(f"| {row.shard} | {row.classes} | {row.assigned} | {row.reported} | {row.passed} | {row.skipped} | {row.failed} | {row.seconds / 60:.1f} |")
    table.append(f"| All | {total('classes')} | {total('assigned')} | {total('reported')} | {total('passed')} | {total('skipped')} | {total('failed')} | {total('seconds') / 60:.1f} |")
    said = [f"Inventory: {len(inventory)} tests in {len(inventory_classes)} classes; not run {len(missing)}; run more than once {len(doubled)}; not in the inventory {len(unknown)}."]
    said += [f"Skipped: `{cls}.{name}`" for cls, name in sorted(skipped)]
    return wrong, "\n\n".join(["\n".join(table), *said])


def class_table(results):
    """The test seconds of each class, the longest first."""
    seconds, shard_of = collections.Counter(), {}
    for shard, report in results.items():
        for (cls, _), times in report.items():
            seconds[cls] += sum(result.seconds for result in times)
            shard_of[cls] = shard
    return "\n".join(["| Class | Shard | Seconds |", "| --- | --- | --- |"] + [f"| `{cls}` | {shard_of[cls]} | {s:.0f} |" for cls, s in seconds.most_common()])


def main(argv):
    parser = argparse.ArgumentParser()
    parser.add_argument("plan", type=pathlib.Path)
    parser.add_argument("--inventory", type=pathlib.Path, required=True)
    parser.add_argument("--results", type=pathlib.Path, required=True)
    parser.add_argument("--summary", type=pathlib.Path)
    options = parser.parse_args(argv)
    try:
        plan = read_plan(options.plan.read_text(encoding="utf-8"))
    except PlanError as error:
        print(f"{options.plan}: {error}", file=sys.stderr)
        return 1
    try:
        results = {}
        for directory in sorted(options.results.iterdir()) if options.results.is_dir() else []:
            match = re.fullmatch(r"(?:.*-)?shard-(\d+)", directory.name)
            if not match or int(match.group(1)) in results:
                raise ReportError(f"{directory.name}: not one shard's results, or a shard's a second time")
            results[int(match.group(1))] = read_reports(directory)
        inventory = read_reports(options.inventory)
    except ReportError as error:
        print(f"WRONG: {error}", file=sys.stderr)
        return 1
    wrong, table = verify(plan, inventory, results)
    print(table)
    print()
    print(class_table(results))
    for line in wrong:
        print(f"WRONG: {line}", file=sys.stderr)
    if options.summary:
        with options.summary.open("a", encoding="utf-8") as out:
            out.write(f"### Linux UI tests: {f'{len(wrong)} things wrong' if wrong else 'every test ran once'}\n\n{table}\n\n")
            out.writelines(f"- **{line}**\n" for line in wrong[:100])
            out.write(f"\n<details><summary>Classes</summary>\n\n{class_table(results)}\n\n</details>\n")
    return 1 if wrong else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
