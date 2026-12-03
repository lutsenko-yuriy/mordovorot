"""GH-363: lib.sh's shared pieces: the touch variant's rewrite (portable sed), a profile of its own for each
query, and waiting for the server by asking it.

Run: python -m unittest discover -s scripts/web/harness/tests -t scripts/web/harness
"""

import shutil
import socket
import subprocess
import tempfile
import unittest
from pathlib import Path

HARNESS = Path(__file__).resolve().parent.parent
LIB = str(HARNESS / "lib.sh")


def bash(script, *args):
    """Runs [script] in bash with lib.sh sourced; the positional arguments follow."""
    return subprocess.run(["bash", "-c", f'source "{LIB}"; {script}', "-", *args], capture_output=True, text=True)


def free_port():
    with socket.socket() as s:
        s.bind(("127.0.0.1", 0))
        return s.getsockname()[1]


class AddVariantTest(unittest.TestCase):

    def setUp(self):
        self.root = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.root)
        self.dist = self.root / "dist"
        self.dist.mkdir()
        (self.dist / "styles.css").write_text("@media (pointer: coarse) { .a { color: red } }\n.b { color: blue }\n")
        (self.dist / "other.css").write_text(".c { color: green }\n")
        (self.dist / "web.js").write_text('matchMedia("(pointer: coarse)").matches\n')
        (self.dist / "offline-worker.js").write_text("// worker\n")
        self.work = self.root / "work"
        (self.work / "site").mkdir(parents=True)

    def add_variant(self, *args):
        return bash(f'work="{self.work}"; add_variant "$@"', str(self.dist), *args)

    def site(self, variant, name):
        return (self.work / "site" / variant / name).read_text()

    def test_touch_turns_the_touch_rules_on_in_the_css_and_the_script(self):
        result = self.add_variant("touch", "touch")
        self.assertEqual(0, result.returncode, result.stderr)
        self.assertIn("@media all {", self.site("touch", "styles.css"))
        self.assertNotIn("coarse", self.site("touch", "web.js"))

    def test_touch_leaves_no_backup_files(self):
        self.add_variant("touch", "touch")
        self.assertEqual([], sorted(p.name for p in (self.work / "site/touch").glob("*.bak")))

    def test_the_mouse_variant_is_a_plain_copy(self):
        self.assertEqual(0, self.add_variant("mouse", "mouse").returncode)
        self.assertEqual((self.dist / "styles.css").read_text(), self.site("mouse", "styles.css"))
        self.assertEqual((self.dist / "web.js").read_text(), self.site("mouse", "web.js"))

    def test_the_worker_stays_only_where_asked(self):
        self.add_variant("mouse", "mouse")
        self.add_variant("with-worker", "mouse", "worker")
        self.assertFalse((self.work / "site/mouse/offline-worker.js").exists())
        self.assertTrue((self.work / "site/with-worker/offline-worker.js").exists())

    def test_a_bundle_with_no_touch_rules_fails_loudly(self):
        (self.dist / "styles.css").write_text(".b { color: blue }\n")
        result = self.add_variant("touch", "touch")
        self.assertNotEqual(0, result.returncode)
        self.assertIn("pointer: coarse", result.stderr)


class QueryProfileTest(unittest.TestCase):

    def setUp(self):
        self.work = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.work)

    def profile(self, n):
        result = bash(f'work="{self.work}"; query_profile "$1"', str(n))
        self.assertEqual(0, result.returncode, result.stderr)
        return Path(result.stdout.strip())

    def test_each_query_gets_a_directory_of_its_own(self):
        self.assertNotEqual(self.profile(1), self.profile(2))

    def test_it_carries_the_text_size_preferences(self):
        (self.work / "profile/Default").mkdir(parents=True)
        (self.work / "profile/Default/Preferences").write_text('{"webkit":{}}\n')
        self.assertEqual('{"webkit":{}}\n', (self.profile(1) / "Default/Preferences").read_text())

    def test_what_one_query_leaves_behind_is_not_in_the_next(self):
        first = self.profile(1)
        (first / "Local Storage").mkdir()
        (first / "Local Storage/leaked").write_text("labels=letters")
        self.assertFalse((self.profile(2) / "Local Storage").exists())
        self.assertFalse((self.profile(1) / "Local Storage").exists(), "a profile reused for the same number starts clean too")

    def test_with_no_text_size_the_profile_starts_empty(self):
        profile = self.profile(1)
        self.assertTrue(profile.is_dir())
        self.assertEqual([], list(profile.iterdir()))


class WaitForServerTest(unittest.TestCase):

    def test_it_returns_once_the_server_answers(self):
        site = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, site)
        (site / "harness.html").write_text("<html></html>")
        results = site / "results.txt"
        port = free_port()
        server = subprocess.Popen(["python3", str(HARNESS / "serve.py"), str(site), str(results), str(port)])
        self.addCleanup(server.kill)
        result = bash('wait_for_server "$1" "$2"', str(port), str(server.pid))
        self.assertEqual(0, result.returncode, result.stderr)

    def test_it_stops_at_once_when_the_server_process_is_gone(self):
        gone = subprocess.Popen(["true"])
        gone.wait()
        result = bash('wait_for_server "$1" "$2"', str(free_port()), str(gone.pid))
        self.assertEqual(1, result.returncode)
        self.assertIn("exited", result.stderr)


if __name__ == "__main__":
    unittest.main()
