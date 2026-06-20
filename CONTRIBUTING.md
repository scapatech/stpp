# Contributing to STPP

STPP (Scapa Test and Performance Platform) is published as open source for inspection, reuse, and community maintenance. Scapa Technologies has ceased operations, so this is a **community-maintained, archival codebase** — there is no SLA on reviews or fixes.

## Before you build or change anything

STPP is a Windows-only product and is intentionally non-trivial to build. It requires a specific toolchain (Eclipse IDE 4.8.0, Visual Studio 2017, WiX 3.11, Boost 1.80.0, a 32-bit JRE 8) and a set of third-party dependencies. Please follow the full environment setup in the [README](./README.md#create-an-stpp-development-environment) before attempting changes.

> The two projects `com.scapatech.sgi` and `com.scapatech.testbench` are unused legacy code and are not built as part of STPP; see the README for details.

## How to contribute

1. Fork the repository and create a focused branch for your change.
2. Keep each pull request to **one concern** so it is easy to review.
3. For build-system or toolchain changes, describe the environment you built and tested with.
4. Open a pull request explaining **what** you changed and **why**, including any manual testing you performed.

Because the original team is no longer active, changes that keep the existing build working and lower the barrier for new contributors — build modernisation, dependency updates, and documentation — are especially welcome.

## Reporting bugs

Open a GitHub issue with the STPP version, your Windows version, and steps to reproduce. Check existing issues first.

## Security and conduct

These are covered by the organisation-wide policies, which apply to this repository:

- [Security policy](https://github.com/scapatech/.github/blob/HEAD/SECURITY.md) — report vulnerabilities via private advisories, **not** public issues.
- [Code of Conduct](https://github.com/scapatech/.github/blob/HEAD/CODE_OF_CONDUCT.md).
