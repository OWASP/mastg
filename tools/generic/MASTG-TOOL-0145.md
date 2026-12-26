---
title: Frooky
platform: generic
source: https://github.com/frooky-org/frooky
hosts: [ windows, linux, macOS ]
---

Frooky is a Frida-based dynamic analysis tool for Android and iOS applications. It enables security researchers to instrument mobile apps using YAML-based hook files, providing a declarative approach to method interception without writing custom Frida scripts.

## Capabilities

- Hook Java/Kotlin methods and native C/C++ functions, as well as Objective-C and Swift (preview) methods on iOS
- Support for method overloads with specific argument signatures, subclasses and interfaces (`includeSubclasses`), and wildcards in class and method names
- Decoding of arguments and return values for many data types, with settings to choose the fields, constants, or format to show
- Built-in signatures of common native functions, such as those of the C library, OpenSSL/BoringSSL, and SQLite
- Optional Java and native stack traces with configurable depth
- Filtering of events by argument value (`argFilter`), return value (`returnFilter`), including specific fields (`fields`), or caller (`callerFilter`)
- JSON Lines (NDJSON) output for streamlined data processing, or a single readable JSON array
- Setting arguments and return values to fixed values (`set`)
- Validation of hook files without a device or app (`--validate`)
- Support for multiple hook files in one run
- Reloading of changed hook files while the app is running

## Installation

Frooky requires Python 3.12 or later.

!!! warning
    The YAML hook files used in the MASTG require Frooky 0.13.0b5 or later, which isn't available on PyPI yet. `pip install frooky` installs an older version that doesn't support them.

Until then, build and install it from source. This requires [uv](https://docs.astral.sh/uv/) and [Node.js](https://nodejs.org/):

```bash
git clone --branch v0.13.0b5 https://github.com/frooky-org/frooky.git
cd frooky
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

Check hook files without a device or app:

```bash
frooky --validate hooks.yaml
```

By default, Frooky writes the captured events and information about the session to `output.ndjson`, one JSON record per line. To write only the events with their essential fields as a readable JSON array to `output.json`, use `--minimal` and `--format json`:

```bash
frooky -U -f com.example.app --minimal --format json hooks.yaml
```

Refer to the [official documentation](https://github.com/frooky-org/frooky/blob/v0.13.0b5/docs/README.md) for more details on command-line options and hook files.
