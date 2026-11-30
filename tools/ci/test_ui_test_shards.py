"""Tests for ui_test_shards.py: whatever is not "every test once, in its own shard, and passed" fails."""
import contextlib
import io
import pathlib
import sys
import tempfile
import unittest

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import ui_test_shards as shards  # noqa: E402

PLAN = "shards 3\n1 a.One # why\n2 a.Two\nskip a.Three/z\n"
INVENTORY = [("a.One", "x"), ("a.One", "y"), ("a.Two", "x"), ("a.Three", "x"), ("a.Three", "z")]
ONE = [("a.One", "x", ""), ("a.One", "y", "")]
TWO = [("a.Two", "x", "")]
THREE = [("a.Three", "x", ""), ("a.Three", "z", "<skipped/>")]


def suite(directory, cases):
    directory.mkdir(parents=True, exist_ok=True)
    for cls in {case[0] for case in cases}:
        rows = "".join(f'<testcase classname="{c}" name="{n}[jvm]" time="1.5">{body}</testcase>' for c, n, body in cases if c == cls)
        (directory / f"TEST-{cls}.xml").write_text(f"<testsuite>{rows}</testsuite>", encoding="utf-8")


class ShardsTest(unittest.TestCase):
    def outcome(self, changes=None, plan=PLAN, inventory=None, more=None):
        """What the whole script says of three shards as they should be, with [changes] made to them."""
        ran = {1: ONE, 2: TWO, 3: THREE}
        ran.update(changes or {})
        with tempfile.TemporaryDirectory() as name:
            root = pathlib.Path(name)
            (root / "plan.txt").write_text(plan, encoding="utf-8")
            suite(root / "inventory", [(c, n, "<skipped/>") for c, n in (INVENTORY if inventory is None else inventory)])
            (root / "results").mkdir()
            for shard, cases in ran.items():
                if cases is not None:
                    suite(root / "results" / f"shard-{shard}", cases)
            if more:
                more(root / "results")
            with contextlib.redirect_stdout(io.StringIO()), contextlib.redirect_stderr(io.StringIO()):
                code = shards.main([str(root / "plan.txt"), "--inventory", str(root / "inventory"), "--results", str(root / "results"), "--summary", str(root / "s.md")])
            return code, (root / "s.md").read_text(encoding="utf-8") if (root / "s.md").exists() else ""

    def wrong(self, text, *args, **kwargs):
        code, summary = self.outcome(*args, **kwargs)
        self.assertEqual(1, code)
        self.assertIn(text, summary)

    def test_every_test_once(self):
        code, summary = self.outcome()
        self.assertEqual(0, code, summary)
        self.assertIn("Inventory: 5 tests in 3 classes; not run 0; run more than once 0; not in the inventory 0.", summary)
        self.assertIn("| All | 3 | 5 | 5 | 4 | 1 | 0 |", summary)

    def test_a_missing_shard(self):
        self.wrong("shards reported: [1, 2]; expected 1 to 3", {3: None})

    def test_an_empty_shard(self):
        self.wrong("shard 2 ran nothing", {2: []})

    def test_a_shard_too_many(self):
        self.wrong("shards reported: [1, 2, 3, 4]", {4: TWO})

    def test_a_test_not_run(self):
        self.wrong("not run: a.One.y", {1: ONE[:1]})

    def test_a_test_run_twice(self):
        self.wrong("run more than once (shards [1, 2]): a.One.x", {2: TWO + ONE[:1]})

    def test_a_test_in_another_shard(self):
        self.wrong("in shard 2, not its own (1): a.One.y", {1: ONE[:1], 2: TWO + ONE[1:]})

    def test_a_failure_and_an_error(self):
        self.wrong("failed in shard 2: a.Two.x", {2: [("a.Two", "x", "<failure/>")]})
        self.wrong("failed in shard 1: a.One.y", {1: ONE[:1] + [("a.One", "y", "<error/>")]})

    def test_a_skip_nobody_allowed(self):
        self.wrong("skipped in shard 1, which the plan does not allow: a.One.y", {1: ONE[:1] + [("a.One", "y", "<skipped/>")]})

    def test_a_dry_run_is_not_a_run(self):
        self.wrong("shard 2 ran nothing", {2: [("a.Two", "x", "<skipped/>")]})

    def test_a_test_the_inventory_has_not(self):
        self.wrong("not in the inventory: a.Three.new", {3: THREE + [("a.Three", "new", "")]})

    def test_a_class_nobody_named_is_in_the_last(self):
        code, summary = self.outcome({3: THREE + [("a.New", "x", "")]}, inventory=INVENTORY + [("a.New", "x")])
        self.assertEqual(0, code, summary)

    def test_a_plan_behind_the_tests(self):
        self.wrong("the plan names a class with no tests: a.Gone", plan=PLAN + "1 a.Gone\n")
        self.wrong("the plan allows a skip of a test that is not there: a.Gone.x", plan=PLAN + "skip a.Gone/x\n")

    def test_a_shard_given_twice(self):
        for name in ("a-shard-2", "shard-02"):
            self.assertEqual(1, self.outcome(more=lambda root: suite(root / name, [("a.Two", "x", "<failure/>")]))[0], name)

    def test_results_of_no_shard(self):
        self.assertEqual(1, self.outcome(more=lambda root: suite(root / "other", TWO))[0])

    def test_reports_that_are_not_whole(self):
        for text in ("<testsuite", '<testsuite tests="5"></testsuite>', '<testsuite tests="0" errors="1"></testsuite>'):
            def write(root):
                (root / "shard-2" / "TEST-a.Other.xml").write_text(text, encoding="utf-8")
            self.assertEqual(1, self.outcome(more=write)[0], text)

    def test_no_inventory(self):
        self.wrong("the inventory has no tests", inventory=[])

    def test_plans_not_understood(self):
        for plan in ("1 a.One\n", "shards 3\n1 a.One\n2 a.One\n", "shards 3\n3 a.One\n", "shards 3\nwhat\n", "shards 1\n", ""):
            with self.assertRaises(shards.PlanError, msg=plan):
                shards.read_plan(plan)

    def test_the_plan_in_use(self):
        count, named, _ = shards.read_plan((HERE / "ui-test-shards.txt").read_text(encoding="utf-8"))
        self.assertEqual(set(range(1, count)), set(named.values()), "every shard but the last is given something")
        # The matrix in the workflow has those shards, no more and no fewer.
        workflow = (HERE.parents[1] / ".github/workflows/ci.yml").read_text(encoding="utf-8")
        self.assertIn(f"shard: [{', '.join(str(i) for i in range(1, count + 1))}]", workflow)


if __name__ == "__main__":
    unittest.main()
