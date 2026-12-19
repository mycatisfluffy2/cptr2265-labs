"""Black-box tests for the real HTTP API and PostgreSQL via Docker Compose.
Run against an isolated local/test database, never production.
"""
import argparse
import json
import os
import secrets
import subprocess
import unittest
from urllib.error import HTTPError
from urllib.parse import urlencode
from urllib.request import Request, urlopen

BASE = f"http://127.0.0.1:{os.environ.get('APP_PORT', '8080')}"
PERSISTENCE = False


def request(path, method="GET"):
    try:
        with urlopen(Request(BASE + path, method=method), timeout=10) as response:
            return response.status, json.load(response), response.headers
    except HTTPError as response:
        return response.code, json.load(response), response.headers


def calculate(expression):
    return request("/calculate?" + urlencode({"expr": expression}))


class ApiIntegrationTest(unittest.TestCase):
    def test_health_and_root(self):
        status, body, headers = request("/health")
        self.assertEqual(status, 200)
        self.assertEqual(body, {"status": "ok", "database": "up"})
        self.assertIn("application/json", headers["Content-Type"])
        self.assertEqual(headers["Cache-Control"], "no-store")
        status, body, _ = request("/")
        self.assertEqual(status, 200)
        self.assertEqual(body["service"], "notes-logs")

    def test_calculate_and_history(self):
        expression = f"{secrets.randbelow(900000) + 100000}\t+2"
        expected = str(int(expression.split()[0]) + 2)
        status, body, _ = calculate(expression)
        self.assertEqual(status, 200)
        self.assertEqual(body, {"expression": expression, "result": expected, "storage": "saved"})
        status, history, _ = request("/history")
        self.assertEqual(status, 200)
        self.assertEqual(history["count"], len(history["items"]))
        self.assertLessEqual(history["count"], 20)
        self.assertTrue(any(row["expression"] == expression and row["result"] == expected
                            for row in history["items"]))

    def test_invalid_requests_do_not_add_rows(self):
        status, before, _ = request("/history")
        self.assertEqual(status, 200)
        for expr in ("", "1/0", "2+", "(1+2", "3^6", "1" * 513):
            with self.subTest(expr=expr[:32]):
                status, body, _ = calculate(expr)
                self.assertEqual(status, 400)
                self.assertIn("error", body)
        status, body, _ = request("/calculate")
        self.assertEqual(status, 400)
        self.assertIn("error", body)
        self.assertEqual(request("/history")[1], before)
        self.assertEqual(request("/missing")[0], 404)
        self.assertEqual(request("/health/extra")[0], 404)
        status, _, headers = request("/calculate", method="POST")
        self.assertEqual(status, 405)
        self.assertEqual(headers["Allow"], "GET")

    def test_saved_calculation_survives_container_recreation(self):
        if not PERSISTENCE:
            self.skipTest("Use --verify-persistence on an isolated Compose stack")
        number = secrets.randbelow(900000) + 100000
        expression = f"{number}*2"
        status, body, _ = calculate(expression)
        self.assertEqual(status, 200)
        self.assertEqual(body["storage"], "saved")
        # down WITHOUT -v retains the named PostgreSQL volume. Never use this
        # test against a shared service or a production stack.
        subprocess.run(["docker", "compose", "down"], check=True)
        subprocess.run(["docker", "compose", "up", "-d", "--no-build", "--wait",
                        "--wait-timeout", "180"], check=True)
        status, history, _ = request("/history")
        self.assertEqual(status, 200)
        self.assertTrue(any(row["expression"] == expression and row["result"] == str(number * 2)
                            for row in history["items"]))


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--verify-persistence", action="store_true")
    args = parser.parse_args()
    PERSISTENCE = args.verify_persistence
    unittest.main(argv=[__file__], verbosity=2)
