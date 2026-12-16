#!/usr/bin/env python3
"""Repo hygiene checks for the Cassette agent loop.

Checks:
  - Root entries match an allowlist of known files/dirs
  - Loop files exist (STATE.md, run-log.md, docs/loop/BACKLOG.md)
  - At most one backlog ticket has Status: doing
  - Common env/secret files are not tracked by git

Exit 0 on success, 1 on failure. Prints clear failures to stderr.
"""

from __future__ import annotations

import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]

# Known root entries. Include dirs that already exist so the check is not
# pedantic about layout history (.opencode, documentation, etc.).
ROOT_ALLOWLIST = frozenset(
    {
        ".cursor",
        ".editorconfig",
        ".git",
        ".github",
        ".gitignore",
        ".gradle",  # local Gradle cache (gitignored)
        ".kotlin",
        ".opencode",
        "AGENTS.md",
        "CHANGELOG.md",
        "CLAUDE.md",
        "LICENSE",
        "README.md",
        "RULES.md",
        "STATE.md",
        "androidApp",
        "build",  # root Gradle build dir (gitignored)
        "build.gradle.kts",
        "desktopApp",
        "docker",
        "docs",
        "documentation",
        "gradle",
        "gradle.properties",
        "gradlew",
        "gradlew.bat",
        "iosApp",
        "local.properties",
        "run-log.md",
        "scripts",
        "settings.gradle.kts",
        "shared",
    }
)

LOOP_FILES = (
    Path("STATE.md"),
    Path("run-log.md"),
    Path("docs/loop/BACKLOG.md"),
)

DOING_RE = re.compile(
    r"(?m)^###\s+\S+.*\n(?:- .*\n)*?- Status:\s*doing\b",
)

# Paths that must not be tracked (secrets / local env).
FORBIDDEN_TRACKED = (
    ".env",
    ".env.local",
    ".env.production",
    "local.properties",
)


def fail(msg: str, errors: list[str]) -> None:
    errors.append(msg)


def check_root_allowlist(errors: list[str]) -> None:
    try:
        entries = [p.name for p in ROOT.iterdir()]
    except OSError as exc:
        fail(f"cannot list repo root: {exc}", errors)
        return

    unexpected = sorted(name for name in entries if name not in ROOT_ALLOWLIST)
    if unexpected:
        fail(
            "unexpected root entries (not in allowlist): "
            + ", ".join(unexpected),
            errors,
        )


def check_loop_files(errors: list[str]) -> None:
    for rel in LOOP_FILES:
        path = ROOT / rel
        if not path.is_file():
            fail(f"missing required loop file: {rel.as_posix()}", errors)


def check_doing_tickets(errors: list[str]) -> None:
    backlog = ROOT / "docs/loop/BACKLOG.md"
    if not backlog.is_file():
        return  # already reported by check_loop_files

    text = backlog.read_text(encoding="utf-8")
    doing = DOING_RE.findall(text)
    if len(doing) > 1:
        fail(
            f"docs/loop/BACKLOG.md has {len(doing)} tickets with Status: doing "
            "(at most one allowed)",
            errors,
        )


def check_env_untracked(errors: list[str]) -> None:
    try:
        result = subprocess.run(
            ["git", "-C", str(ROOT), "ls-files", "--", *FORBIDDEN_TRACKED],
            check=False,
            capture_output=True,
            text=True,
        )
    except OSError as exc:
        fail(f"cannot run git ls-files: {exc}", errors)
        return

    if result.returncode != 0:
        err = (result.stderr or result.stdout or "").strip() or "git ls-files failed"
        fail(err, errors)
        return

    tracked = [line.strip() for line in result.stdout.splitlines() if line.strip()]
    if tracked:
        fail(
            "secret/env files must not be tracked: " + ", ".join(tracked),
            errors,
        )


def main() -> int:
    errors: list[str] = []
    check_root_allowlist(errors)
    check_loop_files(errors)
    check_doing_tickets(errors)
    check_env_untracked(errors)

    if errors:
        print("repo hygiene FAILED:", file=sys.stderr)
        for item in errors:
            print(f"  - {item}", file=sys.stderr)
        return 1

    print("repo hygiene OK")
    return 0


if __name__ == "__main__":
    sys.exit(main())
