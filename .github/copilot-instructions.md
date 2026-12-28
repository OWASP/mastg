# GitHub Copilot instructions for OWASP MASTG

OWASP MASTG documents mobile application security testing. It is the testing guide that maps to MASWE weaknesses and MASVS controls. Use the existing guidance in this repository instead of inventing a new structure.

## Before editing

1. Read `.github/instructions/index.md` and then the specific instruction file for the content type you are changing:
   - tests: `mastg-test.instructions.md`
   - demos: `mastg-demo.instructions.md`
   - knowledge: `mastg-knowledge.instructions.md`
   - techniques: `mastg-techniques.instructions.md`
   - tools: `mastg-tools.instructions.md`
   - best practices: `mastg-best-practice.instructions.md`
   - rules, apps, scripts, and general markdown: the remaining files in `.github/instructions/`
2. Follow `.github/instructions/markdown.instructions.md` for formatting. Do not add H1 headings to content pages; the site generates them from front matter.
3. Read `.github/PULL_REQUEST_TEMPLATE.md` and include the required AI tool disclosure in the PR description.
4. Keep demos and tests consistent with their existing IDs, front matter, `MastgTest.kt`/app samples, scripts, and recorded outputs. Do not renumber existing IDs without an explicit maintainer request.

## Verification

- Run `npm run lint:markdown` for Markdown changes.
- For demo or script changes, run the demo's documented steps and update its recorded output only when behavior actually changes.
- Keep changes focused; avoid bulk rewrites, generated-content churn, or unrelated formatting changes.

## Project conventions

- Content lives under `Document/`, `techniques/`, `knowledge/`, `best-practices/`, `demos/`, `rules/`, `apps/`, and `tests/`.
- Use the project's existing references and MASVS/MASWE IDs rather than introducing new identifiers.
- Link to source references and existing MASTG pages instead of duplicating long explanations.
- Follow the Code of Conduct and report security issues through the process in `.github/SECURITY.md`.
