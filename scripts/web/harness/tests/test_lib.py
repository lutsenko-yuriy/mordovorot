"""GH-363: lib.sh's shared pieces: the touch variant's rewrite (portable sed), a profile of its own for each
query, and waiting for the server by asking it.

Run: python -m unittest discover -s scripts/web/harness/tests -t scripts/web/harness
"""

import re
import shutil
import socket
import subprocess
import tempfile
import time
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


class MakeWorkTest(unittest.TestCase):

    def test_the_site_gets_every_script_harness_html_loads(self):
        loaded = re.findall(r'<script src="([^"]+)"', (HARNESS / "harness.html").read_text())
        self.assertIn("wait.js", loaded)
        result = bash(f'here="{HARNESS}"; text_size=100; make_work; ls "$work/site"')
        self.assertEqual(0, result.returncode, result.stderr)
        site = result.stdout.split()
        self.assertEqual([], [name for name in ["harness.html", *loaded] if name not in site])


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

    def test_a_script_without_the_touch_query_fails_before_anything_is_rewritten(self):
        (self.dist / "web.js").write_text("matchMedia('(hover: none)')\n")
        result = self.add_variant("touch", "touch")
        self.assertNotEqual(0, result.returncode)
        self.assertIn("web.js", result.stderr)
        self.assertIn("@media (pointer: coarse)", self.site("touch", "styles.css"))
        self.assertEqual([], sorted(p.name for p in (self.work / "site/touch").glob("*.bak")))

    def test_the_scripts_stop_when_a_variant_cannot_be_made(self):
        for script in ("measure.sh", "styles_diff.sh"):
            text = (HARNESS / script).read_text()
            calls = [line for line in text.splitlines() if line.lstrip().startswith("add_variant ")]
            self.assertTrue(calls, script)
            self.assertTrue(all(line.rstrip().endswith("|| exit 2") for line in calls), f"{script}: {calls}")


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


class RunQueriesTest(unittest.TestCase):
    """run_queries over a stub in place of Chrome: it records the profile it was given and what the profile held."""

    STUB = """#!/bin/bash
for arg in "$@"; do [[ "$arg" == --user-data-dir=* ]] && dir="${arg#*=}"; done
echo "$dir" >>"$WORK/profiles.log"
ls "$dir" | tr '\\n' ' ' >>"$WORK/held.log"; echo >>"$WORK/held.log"
touch "$dir/leaked"
echo '#done' >>"$WORK/results.txt"
exec sleep 30
"""

    def setUp(self):
        self.work = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.work)
        (self.work / "profile/Default").mkdir(parents=True)
        (self.work / "profile/Default/Preferences").write_text("{}")
        (self.work / "results.txt").write_text("")
        stub = self.work / "chrome"
        stub.write_text(self.STUB)
        stub.chmod(0o755)

    def run_queries(self, *queries):
        script = f'WORK="{self.work}"; export WORK; work="$WORK"; results="$WORK/results.txt"; chrome="$WORK/chrome"; port=1; max_wait_s=5; run_queries "$@"'
        return bash(script, *queries)

    def test_each_query_starts_on_a_clean_copy_and_its_profile_is_removed_afterwards(self):
        result = self.run_queries("a=1", "b=2")
        self.assertEqual(0, result.returncode, result.stderr)
        profiles = (self.work / "profiles.log").read_text().split()
        self.assertEqual(2, len(set(profiles)))
        held = [line.split() for line in (self.work / "held.log").read_text().splitlines()]
        self.assertEqual([["Default"], ["Default"]], held, "the second query saw nothing the first left")
        self.assertEqual([], [p for p in profiles if Path(p).exists()])

    def test_a_query_that_never_reports_is_named_and_fails(self):
        (self.work / "chrome").write_text("#!/bin/bash\nexec sleep 30\n")
        result = self.run_queries("a=1")
        self.assertEqual(1, result.returncode)
        self.assertIn("TIMEOUT a=1", result.stdout)


class WaitForServerTest(unittest.TestCase):

    def serve(self, token, port):
        """Starts serve.py on [port] for a site whose token file holds [token]."""
        site = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, site)
        (site / "harness-token.txt").write_text(token)
        server = subprocess.Popen(
            ["python3", str(HARNESS / "serve.py"), str(site), str(site / "results.txt"), str(port)],
            stderr=subprocess.DEVNULL,
        )
        self.addCleanup(server.wait)
        self.addCleanup(server.kill)
        return server

    @staticmethod
    def wait_until_listening(port):
        for _ in range(100):
            with socket.socket() as s:
                if s.connect_ex(("127.0.0.1", port)) == 0:
                    return
            time.sleep(0.1)
        raise AssertionError(f"nothing listens on {port}")

    def wait_for(self, port, server, token):
        return bash('SERVER_WAIT_TRIES=20; wait_for_server "$1" "$2" "$3"', str(port), str(server.pid), token)

    def test_it_returns_once_the_server_serves_its_token(self):
        port = free_port()
        server = self.serve("mine", port)
        result = self.wait_for(port, server, "mine")
        self.assertEqual(0, result.returncode, result.stderr)

    def test_it_stops_at_once_when_the_server_process_is_gone(self):
        gone = subprocess.Popen(["true"])
        gone.wait()
        result = self.wait_for(free_port(), gone, "mine")
        self.assertEqual(1, result.returncode)
        self.assertIn("exited", result.stderr)

    def test_another_runs_server_on_the_port_does_not_count(self):
        port = free_port()
        self.serve("theirs", port)
        self.wait_until_listening(port)
        # Ours either dies on the busy port or never serves our token: the answer on the port is not ours.
        second = self.serve("mine", port)
        result = self.wait_for(port, second, "mine")
        self.assertEqual(1, result.returncode)
        self.assertRegex(result.stderr, "exited|did not answer")


if __name__ == "__main__":
    unittest.main()
