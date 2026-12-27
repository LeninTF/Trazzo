# Constraints

Last reviewed: 2026-10-13

Read this before writing code. Do not weaken it to make a change pass.

## Floor (always enforced, no setup required)

Checked on the diff against `origin/main` by `node scripts/floor-guard.mjs` (exit 1 blocks).

- No new suppressions: `@ts-ignore`, `eslint-disable`, `@SuppressWarnings`, `// NOSONAR`, `#pragma warning disable`, `nosemgrep`, `gitleaks:allow`
- No unfinished stubs: `throw new ...("not implemented")`, empty `catch {}`, new `TODO`
- No skipped or deleted tests, no assertions removed from tests that stay (`@Disabled`, `xit`, `it.skip`, `[Fact(Skip`)
- No secrets in source (Gitleaks, CI)
- This file does not get weakened to make a change pass

## Enforced with numbers

| Dimension | Rule | Checked by | Runs at |
|-----------|------|-----------|---------|
| Floor | Zero violations | `node scripts/floor-guard.mjs` | task end, CI |
| Coverage back | Changed lines >= 80% covered | `./mvnw verify` in `back/`, then `diff-cover back/target/site/jacoco/jacoco.xml --compare-branch=origin/main --fail-under=80` | task end, CI |
| Coverage front | Changed lines >= 80% covered | `pnpm test --code-coverage` in `front/`, then `diff-cover front/coverage/lcov.info --compare-branch=origin/main --fail-under=80` (needs Chrome via `CHROME_BIN`; lcov support in diff-cover not yet run here) | task end, CI |
| Security: code | No findings of severity ERROR | `semgrep scan --config p/default --severity ERROR --error` | CI |
| Security: deps | Nothing at high or above | `osv-scanner scan source -r .` | CI |
| Security: secrets | No secrets in source | `gitleaks detect --redact --no-banner` | CI (`gitleaks.yml`) |
| Quality gate | SonarCloud gate passes | `back-ci.yml`, `front-ci.yml` | CI |
| Architecture (front) | No circular dependencies | `npx madge --circular --extensions ts ./src` | CI (`front-ci.yml`) |

Why 80% on changed lines: high enough to force a test with each change, low enough to allow a config line. Why ERROR/high only for security: below that is mostly noise.

semgrep, osv-scanner and gitleaks are not installed on dev machines; they run in CI only (`.github/workflows/constraints.yml`, `gitleaks.yml`) to keep laptops clean. diff-cover: `pip install diff-cover`.

Mid-task behaviour: the floor blocks. Every other row warns until 2026-10-27, then blocks.

## Measured, not yet enforced

| Metric | Today | Direction |
|--------|-------|-----------|
| Back line coverage (JaCoCo, 2026-10-13) | 94.9% (7128/7511) | must not fall (tolerance 0.5%) |
| Front line coverage (lcov from 2026-07-25, stale: no Chrome available to re-measure) | 96.8% (3768/3892) | must not fall (tolerance 0.5%) |

## Exceptions

| ID | Rule | Path | Reason | Owner | Expires |
|----|------|------|--------|-------|---------|
