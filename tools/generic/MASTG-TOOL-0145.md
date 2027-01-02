---
title: frooky
platform: generic
source: https://github.com/frooky-org/frooky
hosts: [ windows, linux, macOS ]
---

frooky is a Frida-based dynamic analysis tool for Android and iOS applications. It enables security researchers to instrument mobile apps using YAML-based hook files, providing a declarative approach to method interception without writing custom Frida scripts. Hook files are reusable: they contain no code, work with any app that uses the hooked API, and can be combined in one run.

## Capabilities

- Hook Java/Kotlin methods and native C/C++ functions, as well as Objective-C and Swift (preview) methods on iOS
- Support for method overloads with specific argument signatures, interfaces, protocols, abstract classes, overriding subclasses (`includeSubclasses`), and wildcards in class and method names
- Decoding of arguments and return values for many data types, with settings to choose the fields, constants, or format to show
- Built-in signatures of common native functions, such as those of the C library, OpenSSL/BoringSSL, and SQLite
- Optional Java and native stack traces with configurable depth
- Filtering of events by argument value (`argFilter`), return value (`returnFilter`), including specific fields (`fields`), or caller (`callerFilter`)
- JSON Lines (NDJSON) output for streamlined data processing, or a single readable JSON array
- Overwriting simple arguments and return values, such as numbers, booleans, and strings, with fixed values (`set`)
- Handling of common hooking pitfalls, such as waiting for classes and libraries that load later, and skipping hooks that are known to crash apps
- Reloading of changed hook files while the app is running

## Installation

frooky requires Python 3.12 or later. Install the version that the YAML hook files in the MASTG are made for from [PyPI](https://pypi.org/project/frooky/):

```bash
pip install frooky==0.14.0rc2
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

By default, frooky writes the captured events and information about the session to `output.ndjson`, one JSON record per line. To write only the events with their essential fields as a readable JSON array to `output.json`, use `--minimal` and `--format json`:

```bash
frooky -U -f com.example.app --minimal --format json hooks.yaml
```

Add `-e` to also print the events to the terminal while the app is running. After changing a hook file, press `r` to reload it without restarting the app, or use `-w` (`--watch`) to watch the hook files and reload them automatically when they change.

Refer to the [official documentation](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/README.md) for more details on command-line options and hook files.

!!! tip "Writing your own hook files"
    - Use the hook files of the [MASTG demos](https://mas.owasp.org/MASTG/demos/) as a starting point. They follow the [MASTG guide for frooky hook files](https://github.com/OWASP/mastg/blob/master/.github/instructions/mastg-frooky-hooks.instructions.md).
    - Use the [frooky examples](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/examples/README.md) for more complex hooks.
