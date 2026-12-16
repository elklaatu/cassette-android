---
name: cassette-loop
description: Run one Cassette backlog ticket end-to-end (pick, implement, verify, close).
---

# Cassette loop skill

Use this for a single development tick against `docs/loop/BACKLOG.md`.

## Steps

1. **Orient** — Read [STATE.md](../../../STATE.md). Skim the latest entries in [run-log.md](../../../run-log.md) if context is unclear.
2. **Pick** — In [docs/loop/BACKLOG.md](../../../docs/loop/BACKLOG.md), select the first ticket whose Status is `ready` (top of the Queue section).
3. **Claim** — Set that ticket’s Status to `doing`. Confirm no other ticket is `doing` (see [.cursor/rules/backlog.mdc](../../rules/backlog.mdc)).
4. **Prep** — If the ticket lists a Skill, read it before editing. Prefer Android behaviour when platforms trade off ([RULES.md](../../../RULES.md) / [AGENTS.md](../../../AGENTS.md)).
5. **Implement** — Stay within Goal / Touches. Avoid drive-by refactors and unrelated tickets.
6. **Verify** — Run or check the ticket’s Accept criteria. Also run `python3 scripts/check.py` when present. Prefer offline checks and Subsonic fixtures; do **not** hit the user’s personal Navidrome ([server-isolation.mdc](../../rules/server-isolation.mdc), [docs/dev/server-isolation.md](../../../docs/dev/server-isolation.md)).
7. **Close** — Set Status to `done`. Update `STATE.md` if behaviour, schema, surfaces, or verification changed ([.cursor/rules/state.mdc](../../rules/state.mdc)). Append a short dated section to `run-log.md` (shipped / verification / deferred).
8. **Stop** — One ticket per tick ([.cursor/rules/loop.mdc](../../rules/loop.mdc)).

## Blocked tickets

If Accept cannot be met, set Status to `blocked` and write in Notes what is waiting. Do not leave a stale `doing` ticket.

## Out of scope for this skill

- Starting a second ticket in the same tick
- Inventing large new epics without a backlog entry (add a follow-up under “Found while working” instead)
- Live probes or mutations against a personal / production music server
