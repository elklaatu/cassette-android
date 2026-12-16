#!/usr/bin/env python3
"""Thin check entrypoint for Cassette.

Currently runs repo hygiene only. Extend later with more gates as needed.
"""

from __future__ import annotations

import sys
from pathlib import Path

# Allow `python scripts/check.py` from anywhere after resolving this file.
_SCRIPTS = Path(__file__).resolve().parent
if str(_SCRIPTS) not in sys.path:
    sys.path.insert(0, str(_SCRIPTS))

import repo_hygiene  # noqa: E402


def main() -> int:
    return repo_hygiene.main()


if __name__ == "__main__":
    sys.exit(main())
