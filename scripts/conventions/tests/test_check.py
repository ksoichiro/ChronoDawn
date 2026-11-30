import tempfile
import unittest
from pathlib import Path

from scripts.conventions import check

SHA = "3d3c42e5aac5ba805825da76410c181273ba90b1"
GOOD = f"""jobs:
  a:
    runs-on: ubuntu-24.04
    steps:
      - uses: actions/checkout@{SHA} # v7.0.1
      - uses: ./.github/actions/local
"""


def workflow(text):
    return check.check_workflow("w.yml", text)


class WorkflowTests(unittest.TestCase):
    def test_good_workflow_passes(self):
        self.assertEqual(workflow(GOOD), [])

    def test_tag_pin_fails(self):
        errs = workflow(GOOD.replace(f"@{SHA} # v7.0.1", "@v4"))
        self.assertEqual(len(errs), 1)
        self.assertIn("pinact run -u", errs[0])

    def test_missing_version_comment_fails(self):
        errs = workflow(GOOD.replace(" # v7.0.1", ""))
        self.assertEqual(len(errs), 1)
        self.assertIn("version comment", errs[0])

    def test_latest_runner_fails(self):
        errs = workflow(GOOD.replace("ubuntu-24.04", "ubuntu-latest"))
        self.assertEqual(len(errs), 1)
        self.assertIn("ubuntu-24.04", errs[0])

    def test_commented_uses_ignored(self):
        self.assertEqual(workflow(GOOD + "      # uses: foo/bar@v1\n"), [])

    def test_flow_style_uses_fails(self):
        errs = workflow(GOOD + "      - { uses: actions/cache@v4 }\n")
        self.assertEqual(len(errs), 1)

    def test_runs_on_list_and_matrix_fail(self):
        self.assertEqual(len(workflow(GOOD.replace("runs-on: ubuntu-24.04", "runs-on:\n      - ubuntu-latest"))), 2)
        self.assertEqual(len(workflow(GOOD + "    strategy:\n      matrix:\n        os: [ubuntu-latest]\n")), 1)

    def test_runs_on_block_scalar_reports_value(self):
        errs = workflow(GOOD.replace("runs-on: ubuntu-24.04", "runs-on: >-\n      ubuntu-latest"))
        self.assertTrue(any("`ubuntu-latest`" in e for e in errs))

    def test_flow_style_artifact_path_fails(self):
        text = GOOD + f"      - uses: actions/upload-artifact@{SHA} # v4\n        with: {{name: x, path: build/mod.jar}}\n"
        self.assertEqual(len(workflow(text)), 1)

    def test_artifact_error_is_reported_once(self):
        self.assertEqual(len(workflow(self.artifact('          path: "run"'))), 1)

    def test_tab_separated_url_fails(self):
        self.assertEqual(len(check.check_gradle("b.gradle", "  url\t'https://x'\n")), 1)

    def artifact(self, path_block):
        return GOOD + (
            f"      - uses: actions/upload-artifact@{SHA} # v4\n"
            f"        with:\n          name: x\n{path_block}\n"
            "      - run: echo after\n")

    def test_artifact_of_reports_passes(self):
        self.assertEqual(workflow(self.artifact("          path: build/reports/")), [])

    def test_artifact_jar_fails(self):
        self.assertEqual(len(workflow(self.artifact("          path: build/libs/*.jar"))), 1)

    def test_artifact_block_with_world_fails(self):
        errs = workflow(self.artifact("          path: |\n            build/reports\n            run/world"))
        self.assertEqual(len(errs), 2)

    def test_artifact_check_stops_at_next_step(self):
        text = self.artifact("          path: build/reports/") + "      - run: ls *.jar\n"
        self.assertEqual(workflow(text), [])


class GradleTests(unittest.TestCase):
    def test_assignment_passes(self):
        self.assertEqual(check.check_gradle("b.gradle", "maven { url = 'https://x' }\n"), [])

    def test_method_call_fails(self):
        errs = check.check_gradle("b.gradle", "maven { url 'https://x' }\n")
        self.assertEqual(len(errs), 1)
        self.assertIn("url = ", errs[0])

    def test_double_quote_fails(self):
        self.assertEqual(len(check.check_gradle("b.gradle", '  url "https://x"\n')), 1)

    def test_comment_and_property_access_ignored(self):
        text = "// url 'https://x'\ndef a = repo.url 'x'\nmaven.url = 'y'\n"
        self.assertEqual(check.check_gradle("b.gradle", text), [])


class RepoTests(unittest.TestCase):
    def test_repo_scan_skips_build_and_shared(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            (root / ".github/workflows").mkdir(parents=True)
            (root / ".github/workflows/ci.yml").write_text(GOOD)
            (root / "build").mkdir()
            (root / "build/x.gradle").write_text("url 'a'\n")
            (root / "gradle/shared").mkdir(parents=True)
            (root / "gradle/shared/x.gradle").write_text("url 'a'\n")
            (root / "fabric").mkdir()
            (root / "fabric/b.gradle").write_text("url 'a'\n")
            errs = check.check_repo(root)
            self.assertEqual(len(errs), 1)
            self.assertIn("fabric/b.gradle:1", errs[0])


if __name__ == "__main__":
    unittest.main()
