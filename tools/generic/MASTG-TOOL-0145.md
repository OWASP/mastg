---
title: Frooky
platform: generic
source: https://github.com/bernhste/frooky
hosts: [ windows, linux, macOS ]
---

Frooky is a Frida-based dynamic analysis tool for Android and iOS (beta) applications. It enables security researchers to instrument mobile apps using YAML-based hook files, providing a declarative approach to method interception without writing custom Frida scripts.

## Capabilities

- Hook Java/Kotlin methods and native C/C++ functions, as well as Objective-C and Swift methods on iOS (beta)
- Support for method overloads with specific argument signatures, and wildcards in class and method names
- Decoding of arguments and return values for multiple data types
- Optional Java and native stack traces with configurable depth
- Filtering of events by argument values (`argFilter`) or by caller (`callerFilter`)
- JSON Lines (NDJSON) output for streamlined data processing, or a single readable JSON array
- Support for multiple hook files that get merged together
- Reloading of changed hook files while the app is running

## Installation

Frooky requires Python 3.12 or later.

!!! warning
    The YAML hook files used in the MASTG require a Frooky version newer than 0.9.0, which isn't available on PyPI yet. `pip install frooky` installs an older version that doesn't support them.

Until then, build and install it from source. This requires [uv](https://docs.astral.sh/uv/) and [Node.js](https://nodejs.org/):

```bash
git clone https://github.com/bernhste/frooky.git
cd frooky
git checkout ee4b95fbc5ffbbae870c52fbbce326a7b76434d7
uv sync
uv run scripts/compile_agent.py
uv tool install .
```

## Usage

Attach to an already running app:

```bash
frooky -U -n "My App" hooks.yaml
```

Spawn and instrument an app:

```bash
frooky -U -f com.example.app storage.yaml crypto.yaml
```

By default, Frooky writes the captured events to `output.json`, one JSON event per line. To write only the essential fields of each event as a readable JSON array, use `--minimal` and `--format json`:

```bash
frooky -U -f com.example.app --minimal --format json hooks.yaml
```

Refer to the [official documentation](https://github.com/bernhste/frooky#usage) for more details on command-line options and hook files.
