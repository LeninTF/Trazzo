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
| E1 | Security: deps | back (io.jsonwebtoken:jjwt-impl) | Sin parche publicado. JwtService solo verifica JWS (verifyWith/parseSignedClaims), sin clave de descifrado JWE. GHSA-j78m-9g88-c867 | LeninTF | 2027-03-28 |
| E2 | Security: deps | back (org.springframework.boot:spring-boot-actuator-autoconfigure, org.springframework.boot:spring-boot-autoconfigure) | Corregido solo en Spring Boot 4. El código no usa EndpointRequest ni PathRequest. GHSA-qrf8-rpgm-gx6r | LeninTF | 2027-03-28 |
| E3 | Security: deps | back (org.springframework.security:spring-security-core, org.springframework.security:spring-security-web) | Corregido solo en Spring Security 7. Exposición no descartada. GHSA-vj7f-9q44-g5xv | LeninTF | 2027-03-28 |
| E4 | Security: deps | back (org.springframework.security:spring-security-web) | Corregido solo en Spring Security 7. El código no usa ELRequestMatcher. GHSA-jvvm-h938-83p5 | LeninTF | 2027-03-28 |
| E5 | Security: deps | back (org.springframework:spring-beans) | Corregido solo en Spring Framework 7. Exposición no descartada. GHSA-96vf-qc2m-7q49 | LeninTF | 2027-03-28 |
| E6 | Security: deps | back (org.springframework:spring-web) | Corregido solo en Spring Framework 7. El proyecto usa Tomcat, no Jetty reactivo. GHSA-53cv-4frm-9p27 | LeninTF | 2027-03-28 |
| E7 | Security: deps | back (org.springframework:spring-web) | Corregido solo en Spring Framework 7. El código no usa EscapedErrors ni htmlEscape. GHSA-549f-4rpc-3rw9 | LeninTF | 2027-03-28 |
| E8 | Security: deps | back (org.springframework:spring-webmvc) | Corregido solo en Spring Framework 7. El código no usa SSE funcional. GHSA-cqhh-73qg-8434 | LeninTF | 2027-03-28 |
| E9 | Security: deps | back (org.springframework:spring-webmvc) | Corregido solo en Spring Framework 7. El código no renderiza fragmentos por SSE. GHSA-j9f9-w8pj-32f8 | LeninTF | 2027-03-28 |
| E10 | Security: deps | back (org.springframework:spring-webmvc) | Corregido solo en Spring Framework 7. El código no usa XsltView. GHSA-pc63-qcmh-9cmg | LeninTF | 2027-03-28 |
| E11 | Security: deps | front (domutils) | Solo desarrollo (beasties, en el build). domutils 4 rompe ng build. GHSA-42h4-gpjh-8xhf, GHSA-5pwf-qwq7-cwxj, GHSA-67qx-9g9r-35qr, GHSA-f3vc-4w2g-4762, GHSA-pvqx-4ghw-x6gp, GHSA-qx47-vpjg-465w | LeninTF | 2027-03-28 |
| E12 | Security: deps | front (tar) | Solo desarrollo (pacote, en ng add y ng update). tar 8 rompe la extracción de paquetes. GHSA-25mm-r35j-6hgm, GHSA-343g-5v7x-x325, GHSA-3wwj-8j6r-q339, GHSA-4pf9-5fpx-xmr6, GHSA-5qxq-cgm8-6j7r, GHSA-6wwr-g865-f46r, GHSA-72fp-85cc-g945, GHSA-7c32-79xj-j3jp, GHSA-9239-v992-p74f, GHSA-98v3-7xjr-fg83, GHSA-9hmx-4f52-v64x, GHSA-ffhw-4r4q-5cwv, GHSA-gvrf-jx37-rjv5, GHSA-hqgx-p3r3-2cfg, GHSA-jmj2-9c5q-vw73, GHSA-mhqm-9wj8-w7r4, GHSA-mpg7-vg3p-wc3m, GHSA-p96f-8xj2-g85p, GHSA-qv2w-fc3h-pm27, GHSA-rgjp-p5j7-w36x, GHSA-wpwg-r92p-fjjh, GHSA-xm6h-2993-3ch9 | LeninTF | 2027-03-28 |
