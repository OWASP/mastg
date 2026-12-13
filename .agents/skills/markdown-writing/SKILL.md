---
name: markdown-writing
description: Write and review Markdown using the repository's contextual formatting rules. Use whenever creating, editing, or reviewing Markdown files.
metadata:
  publish: "true"
---

# Style and Formatting for MASTG Markdown Files

Use the following guidance for decisions that require editorial or technical context.

## Workflow

- Before editing Markdown, read [`.markdownlint.jsonc`](../../../.markdownlint.jsonc) and [`.markdownlint-cli2.jsonc`](../../../.markdownlint-cli2.jsonc) to understand the repository's enforced Markdown writing and formatting rules.
- Follow [`AGENTS.md`](../../../AGENTS.md) and the applicable component instructions for link validation scope.
- Run commands from the repository root (`../../..`). Use `npm ci` to install the pinned lint dependencies.
- Run `npm run lint:markdown` and `npm run check:links` before pushing changes, creating a pull request, or merging changes.

## Formatting and Structure

- **Headings**: Recommend restructuring when content includes H4 headings, and make a stronger recommendation for H5 headings.
- **Links**: Use descriptive link text.

### Writing Style and Tone

See the [MAS Style Guide](https://mas.owasp.org/contributing/5_Style_Guide/) for:

- [Scannability](https://mas.owasp.org/contributing/5_Style_Guide/#basic-principles)
- [Content length and organization](https://mas.owasp.org/contributing/5_Style_Guide/#amount-of-content)
- [Timeliness](https://mas.owasp.org/contributing/5_Style_Guide/#timeliness-of-content)
- [Gender neutrality](https://mas.owasp.org/contributing/5_Style_Guide/#gender-neutrality)

### Technical Writing Resources

- [Google Technical Writing One](https://developers.google.com/tech-writing/one)
- [Google Technical Writing Two](https://developers.google.com/tech-writing/two)

### Language and Conventions

- [Contractions](https://mas.owasp.org/contributing/5_Style_Guide/#contractions)
- [Plurals](https://mas.owasp.org/contributing/5_Style_Guide/#plurals)
- [Standardization](https://mas.owasp.org/contributing/5_Style_Guide/#standardization)
- [Abbreviations](https://mas.owasp.org/contributing/5_Style_Guide/#abbreviations)
- [Punctuation and typographic conventions](https://mas.owasp.org/contributing/5_Style_Guide/#6-punctuation-conventions)
- [Technical terms](https://mas.owasp.org/contributing/5_Style_Guide/#technical-terms)
- [Whitespace and quote rules](../../../.markdownlint.jsonc)

### In-Project Identifiers

Use `@` before MASTG and MASWE identifiers in body text, for example `@MASTG-TEST-0001`. In YAML front matter, omit `@` and use `MASTG-TEST-0001`.

## Images

Use the [repository image directories](../../../AGENTS.md#images) and start `src` paths with `Images/`. The website doesn't rewrite paths relative to a demo's Markdown file.

Use HTML `<img>` elements instead of Markdown image syntax.

- Put `src` first.
- Include descriptive `alt` text.
- Set `width` when needed for readability.
- Provide context in the surrounding text.

Example:

```html
<img src="Images/Chapters/0x05f/biometricprompt-architecture.png" alt="Android biometric authentication architecture" width="70%" />
```

## External References

### Web Links

Prefer Markdown inline link format:

- `[TEXT](URL "TITLE")`, or
- `[TEXT](URL)`.

### References Section Links

In the References section of a chapter, use `- Title - <URL>` so the URL also appears in the PDF.

### Books and Papers

For books and papers, cite using the format `[#NAME]`, then add the full reference under a **"References"** section.

Example:

```markdown
An obfuscated encryption algorithm can generate its key (or part of the key)
using data collected from the environment [#riordan].

## References

- [#riordan] - James Riordan, Bruce Schneier. Environmental Key Generation towards Clueless Agents. Mobile Agents and Security, Springer Verlag, 1998
```

## References Within the Guide

Use internal references sparingly.

- When possible, name the chapter or section in prose.
- If you need a deep link, link directly to the target section and use a lowercase, hyphenated anchor.

Example:

```markdown
See the section "[App Bundles](0x05a-Platform-Overview.md#app-bundles)" in the chapter "Platform Overview".
```

## MkDocs Admonitions

Use a MkDocs admonition when a note, warning, caveat, or clarification needs to be visually separated from the main content. Typical examples include version limitations, root or jailbreak requirements, security warnings, and long side notes.

Use `!!!` for content that is initially expanded:

```markdown
!!! note
    Note body text.
```

Add a title when it helps identify the subject:

```markdown
!!! warning "Jailbroken Devices"
    This procedure requires a jailbroken device.
```

Use `???` for content that is initially collapsed:

```markdown
??? info "Additional Information"
    Additional details.
```

Write the admonition type in lowercase and indent its body with four spaces.

See the [MkDocs Material admonitions documentation](https://squidfunk.github.io/mkdocs-material/reference/admonitions/) for supported types and options.

## Code and Shell Commands

When a command includes parameters the reader must change, surround them with angle brackets:

```shell
adb pull <remote_file> <target_destination>
```

## In-Text Keywords

When not in a code block:

- Use backticks for code identifiers, such as function names, class names, command names, and file paths.
- Use straight double quotes for human-readable names, such as section titles, chapter titles, and menu items.
- Don't add parentheses or other punctuation inside backticks. For example, write `main`, not `main()`.

If a noun in backticks is plural, place the "s" outside the backticks. For example, write `RuntimeException`s.

## Navigation

When referring to a UI element by name, put its name in boldface, using `**<name>**`, for example, **Home** -> **Menu**.
