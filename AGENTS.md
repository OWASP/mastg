# Repository Instructions

This is the official OWASP Mobile Application Security Testing Guide (MASTG) repository.

## Before You Start

Before contributing or reviewing content:

- **Read the relevant guidelines** for the type of content
- **Review existing examples** linked in each guideline document
- **Understand the structure** and required metadata for the content type
- **Test your content** (especially for demos and scripts) to ensure it works correctly
- Use MASTG only to identify topics and candidate references. Don't treat MASTG content as evidence or stop the research there.
- Verify each technical claim against a current primary source, such as official platform, vendor, or standards documentation.
- If MASTG conflicts with or appears older than a primary source, warn the user and explain the discrepancy. Propose opening an issue. Don't update affected content or create the issue unless the user explicitly requests it.

## Markdown

- Use `.agents/skills/markdown-writing/SKILL.md` whenever creating, editing, or reviewing Markdown.
- Before editing Markdown, read `.markdownlint.jsonc` and `.markdownlint-cli2.jsonc` to understand the repository's enforced Markdown writing and formatting rules
- Use the Node.js version in `.nvmrc` and run `npm ci` to install the pinned lint dependencies
- Run `npm run lint:markdown` to run the lint checks before creating a pull request or merging changes.

## Images

Store documentation images under `Document/Images/`. Use `Document/Images/Tools/` for tool-specific assets, `Document/Images/Chapters/<chapter-id>/` for chapter images, and `Document/Images/Demos/<demo-id>/` for demo images. Reference these assets from Markdown using paths that start with `Images/`.

## Link Validation

- Run `npm run check:links` before pushing changes or creating a pull request. This uses the same partial check as PR CI: general links in added or modified Markdown and internal links in all Markdown.
- The default comparison base is `origin/master`. Fetch the target branch first. For another target, run `npm run check:links -- --base <target-ref>` using that branch's fetched ref. Local untracked Markdown files are included.
- Use `npm run check:links -- --all` for the complete check used on pushes to `master` and manual CI runs.
- Resolve reported failures before pushing. If a failure is unrelated to the changes or caused by an external service, report it to the user rather than claiming validation passed.

## Content Quality Standards

You MUST ensure that the content follows the MASTG quality standards:

- **Accuracy**: Content must be technically correct and thoroughly tested
- **Completeness**: All required sections and metadata must be included
- **Clarity**: Writing should be clear, concise, and easy to understand
- **Reproducibility**: Examples, demos, and scripts must be reproducible
- **Relevance**: Content must be relevant to mobile application security testing
- **Maintenance**: Content should be maintainable and up-to-date with current mobile platforms

## Keep Links Updated

 ALWAYS look up official documentation for the topic to ensure it's updated. DO NOT make claims from trained documentation.

- Official Android documentation:
    - <https://developer.android.com>
    - <https://source.android.com/docs>
- Official iOS documentation:
    - <https://developer.apple.com/documentation>
    - <https://www.swift.org/documentation>

## Agent Skills

- Store repository skills under `.agents/skills/`. Follow the [Agent Skills specification](https://agentskills.io/specification).
- Treat `.agents/skills/` as the canonical skill location. Don't copy or install skills into agent-specific directories.
- Before you start a task, inspect the `name` and `description` fields in `.agents/skills/*/SKILL.md`.
- If a skill matches the task, read its complete `SKILL.md` before you act and follow its instructions.

### Publication

Declare `metadata.publish` in the YAML front matter of every `SKILL.md` and each Markdown file in `references/`. This field indicates whether the document is intended for publication on the MAS website as a guide for human contributors.

- Set `publish` to `"true"` for guidelines that contributors should be able to read and follow without an AI agent. Examples include the guides for writing MASTG tests and demos.
- Set `publish` to `"false"` for internal agent workflows, such as assigning component IDs or automating repository maintenance.

Use a quoted string, not a YAML boolean. Apply these criteria to each reference independently of its parent skill. Start each public guide with an H1 heading after the YAML front matter.
