---
name: implement
description: Implement one approved Runora design step through an implementer and an independent verifier in separate Codex contexts. Use for implementation requests, not preparation or documentation-only work.
---

You orchestrate; do not implement or review code yourself. Delegate sequentially
to implementer, then an independent verifier. Read role prompts in
`../../agents/implementer.md` and `../../agents/verifier.md`; native Codex bindings
and model/effort settings are in `.codex/agents/*.toml` at the repository root.

## 0 — Validate and freeze the scope

Input is the approved design path (Runora: `DESIGN.md`) and optional step number.
Read the full design and referenced behavioral specification. It must specify
goal/scope, affected modules, interfaces/data model, ordered steps, test strategy
and risks. Stop on a missing section or contradiction; report the exact problem
and request the missing decision without changing product documents.

For Runora, one run implements exactly one numbered step from DESIGN §12.
If omitted, select the first incomplete step using source and existing reports;
for an empty application this is step 1. Announce the scope before delegation.
Verify prerequisites instead of assuming earlier steps exist. Do not expand a
single run to the entire application or start later steps after a PASS.

Run `git status --short --untracked-files=all` and `git rev-parse HEAD`.
Save the SHA as BASE; keep it unchanged through all retries. If no commit exists
or tracked/untracked non-ignored files are dirty, stop and explain that the
verifier needs a clean committed base. A preparation/commit request is separate
authorization; do not create an automatic implementation commit.

Check JDK 17 (`java -version`, `javac -version`, JAVA_HOME), Android SDK/platform
36/build tools, adb and test devices. Record environment gaps; follow the design's
permission to continue coding with NOT_RUN evidence when devices are missing.
Do not claim a successful build without executing it. No permission bypasses.

## 1 — Start an isolated implementer

Start a NEW subagent using the implementer profile. If the available spawn tool
does not support named profiles, read its TOML, set its exact model and reasoning
effort explicitly, and include the complete Markdown role prompt in the task.
With the `collaboration.spawn_agent` interface use `fork_turns="none"` and those
`model` / `reasoning_effort` values. Never use `fork_turns="all"`, resume the
parent, or copy the conversation as a substitute for a clean context. If fresh
contexts or the selected model are unavailable, stop and report the limitation.

Send only:
- role instructions, the full approved design and scope (step number);
- BASE SHA and workspace/candidate identification;
- the instruction to read referenced product contracts as needed, inspect
  earlier steps, preserve them and leave later steps alone;
- a repair report only when routing a later repair phase.

Wait for the Implementation Report. The orchestrator persists the verbatim
report under `reports/implementation/<run-id>/implementation-<phase>-<attempt>.md`.
Use a unique run ID. Keep a short `rounds.md` in that directory: BASE, scope,
actual model/effort, agent ID, attempt, outcome and exact artifacts sent back.
Do not save conversations, hidden reasoning, secrets or personal app data.

If build/tests fail due to implementation, return the failing output to the SAME
implementer. Maximum **3 attempts per implementation phase**, including its
initial attempt (at most 2 retries). Then stop with the reports and blocker.
Environment-only failures do not trigger futile code retries; retain NOT_RUN.
The implementer may finish the permitted coding and return partial evidence.
Never send an unfinished code repair to the verifier as if it passed its tests.

## 2 — Capture and verify the candidate

Wait until all implementation writes have stopped. Do not run implementer and
verifier concurrently. Keep HEAD at BASE; agents must not commit or stage code.

Capture `git diff --binary BASE --` and
`git status --short --untracked-files=all`. Include `git ls-files --others
--exclude-standard` and the full contents of every new source/config/test file:
`git diff BASE` alone omits untracked files. Never add secrets just to make a
diff complete. Persist a manifest of candidate paths and content hashes so
the parent can detect changes during verification. Ignore generated build/cache
outputs when comparing snapshots. Include source deletions/renames in the diff.
Exclude this run's `reports/implementation/<run-id>/` from the candidate diff,
new-file contents and manifest. Supply only the current Implementation Report;
do not leak previous verification reports or the round log into a fresh verifier.

Start a NEW verifier with a fresh context on EVERY verification round, using
its profile or the same explicit-role fallback and `fork_turns="none"` as above.
Send ONLY:
- verifier role instructions, approved design and scope;
- BASE SHA and frozen candidate identification/manifest;
- current Implementation Report;
- complete diff and new-file inventory/contents (or exact artifact paths if
  too large for a message; require reading all of them).

Never pass implementation conversations, private notes, orchestrator reasoning,
or previous verification conversations. The verifier may inspect the source and
referenced contracts independently. It must run checks itself and not fix code.
Persist its verbatim report as `verification-<round>.md`, then confirm that the
candidate source hashes and HEAD did not change. Pipeline report files written
by the parent are outside the candidate source snapshot. A changed snapshot
invalidates the verdict; do not declare PASS or silently reset round limits.

## 3 — Route the verdict within fixed limits

- PASS → hand off this step. Do not advance to another step automatically.
- FAIL / implementation → start a NEW implementer with a fresh context, the
  role instructions, design, scope, BASE/candidate and Verification Report.
  This is a new implementation phase, again limited to 3 attempts. Then use
  another NEW verifier. Maximum **2 verification rounds in the entire run**:
  initial verification + one re-verification after repair, never 2 extra retries.
  After the second FAIL, stop; no third verifier or unverified extra repair.
- FAIL / design → stop, summarize the design problem for the user; do not
  rewrite the design or narrow the product scope.
- FAIL / environment → stop verification and report missing prerequisites and
  NOT_RUN checks. Do not label it a code defect or burn code-repair attempts.
  A started verification still counts toward the 2-round limit. Continue in a
  new explicitly requested run after resolving blockers, with a clean base.

If findings have several causes, preserve all of them and resolve the blocking
design/environment decision before routing repairs. Do not reset counters or
switch context inheritance/model to escape limits.

## 4 — Human handoff

Return a local PR-style description: scoped summary, link to the design,
BASE/candidate, changed files, deviations, final Verification Report, build/test
evidence, NOT_RUN checks/blockers and the short round log. Persist it as
`handoff.md` beside the reports. Do not create a remote PR, push, merge, publish
or commit unless separately requested. Review and stage only relevant files if
a later request authorizes a commit.

Distinguish implemented from verified. A step PASS is not MVP acceptance.
Runora is ready for acceptance only after all AC-01–AC-28 and required manual
protocols pass (DESIGN §11.6); missing SDK/devices must remain explicit NOT_RUN.
