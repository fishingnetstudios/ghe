---
name: ghe-wiki
description: Write, update, or review Ghe’s GitBook wiki under wiki/, including navigation, server owner recipes, developer guides, ConfigDoc and Warps examples. Use for Ghe wiki work and GitBook content synced from this repository.
---

# Write the Ghe wiki

Work from the repository root. Read `wiki/gitbook-docs.yaml`, `wiki/ghe/SUMMARY.md` and the nearest pages first. Keep edits in the requested scope. The repository is the source for GitBook sync. Publishing, changing the live site or pushing commits requires a separate request.

## Choose the reader and task

Keep these five groups in order. Give host authors stable pages they can link to directly.

- **Getting started** — Explain what Ghe does, supported Paper and Java versions, and which files to install. Embedded hosts bundle Ghe. Standalone hosts require a separate Ghe plugin. Show how to identify the right download.
- **For users** — Help server owners edit a host plugin without Java knowledge. Start with the desired in-game result. Show the smallest valid YAML change and how to check it. Identify the host-defined parent key, file and reload procedure separately. Keep Warps-specific paths and commands clearly labeled.
- **For developers** — Show Maven and Gradle setup for each mode, dependency scopes, packaging and host lifecycle. Group Config by task. Cover Ghe’s reusable models, loading and validation, diagnostics, translations, templates, Interaction and Proxy. Explain ownership, failure and cleanup where they change how the host uses an API.
- **ConfigDoc** — Trace compiled classes or a JAR through the host factory and classpath to `configdoc.json`. Show how to regenerate it. Branch into static publishing and MCP. Cover GitHub Pages, Cloudflare Pages or Workers, Vercel and Netlify for the site. Verify local MCP startup and remote Streamable HTTP on Cloudflare Workers independently. Include a check that retrieves a known schema.
- **Examples** — Walk through Warps in both modes. Connect an observable player action to the relevant configuration and host code. Link back to shared guides.

## Check the evidence

1. Start with `README.md`, `DESIGN.md` and the relevant parts of `docs/usage.md` and `docs/design.md`. Confirm behavior in the implementation, callers, tests and Warps resources. Treat proposals as proposals. Check release artifacts before recommending a version from a development checkout.
2. For Config coverage, inventory the supported features in `references/config/docs/` when available. This ignored checkout may be absent. Check the dependency version in the build and use matching official documentation when needed. Cover schemas, naming, defaults, validation, dictionaries, generics, conversion, adapters, processors, fallback, key injection and polymorphism. Separate Config functionality from Ghe recipes. Exclude speculative features.
3. For tools, start with `examples/warps-configdoc/README.md` and the publishing workflow. Verify commands, package names, authentication and transport support against the relevant release or official documentation. A generated site alone establishes no MCP endpoint. Flag unverified instructions to the requester.

## Write for a colleague

Prioritize human readability over brevity. Start with what the reader wants to do and what they should expect to see. Introduce concepts as the example needs them. Before showing code, explain where it belongs and which decisions the reader has already made. Afterward, show how to check the result and why it matters.

Use natural, complete sentences. Explain how one step leads to the next, especially when a default, a version difference or an earlier choice changes the outcome. Give an idea another sentence when that saves the reader from having to reconstruct the connection.

For example, “Bind once. No fallback on failure.” leaves the reader guessing when Ghe chooses a prompt. Write “Ghe chooses the first supported prompt when your plugin binds the configuration. If the player later opens a book prompt with a full hotbar, Ghe reports the problem to your plugin. Your plugin can then offer another way to enter the text.”

## Share reusable AI prompts

Use [GitBook’s standard prompt block](https://gitbook.com/docs/create-content/blocks/prompt) whenever readers are meant to copy instructions into an AI assistant. Give the block a short description of the task. Keep the inner Markdown fence inside the prompt tags so GitBook can present the content as a reusable prompt. Leave the provider menu at the site default unless the user requests a different setting.

````markdown
{% prompt description="Review a menu icon change" icon="rectangle-terminal" defaultExpanded="full" %}

```markdown
Compare the original menu YAML with my proposed edit. Check that only the icon changed and explain any differences in the button’s action or permissions.
```

{% endprompt %}
````

When converting a standalone code block, preserve the prompt text, placeholders and indentation of any embedded YAML. Keep ordinary code, commands and in-game text prompt configurations in their own language-specific fences. See `wiki/ghe/users/ai.md` and `wiki/ghe/developers/ai.md` for examples.

## Illustrate decisions and sequences

Add a Mermaid diagram when it helps readers follow a branching decision, understand which component acts next or see how a player returns to an earlier step. Use a `mermaid` fence with `flowchart` for decisions or `sequenceDiagram` for exchanges over time. A short, linear procedure is usually clearer as numbered steps.

Introduce the situation before the diagram. Use the same names as the surrounding example, label meaningful branches and explain the outcome in prose so the page still makes sense without the diagram. Keep labels readable on narrow pages. See `wiki/ghe/developers/interaction/prompts.md` for a decision and `wiki/ghe/developers/interaction/navigation.md` for a sequence.

## Write a page readers can use

- Use descriptive headings, numbered steps for procedures and language identifiers for code examples. Prefer one working example and a verification step over a list of options. Link to deeper pages for exceptions.
- For ItemStackConfig, show small variations such as changing a name or adding lore. Explain the visible effect beside each snippet. Preserve the host’s naming policy, exact keys and indentation. Link the full schema for field details.
- Put an AI-assisted route near the start of the user guides. Offer a prompt with a redacted YAML excerpt, the intended change and a request to preserve unrelated settings. For desktop agents, show how to copy files locally via SFTP or FTP, back up, review the diff, upload and verify. Keep secrets out of prompts. Distinguish optional host-provided local or remote ConfigDoc MCP, GitBook MCP, skills and plugins from ordinary chat.
- Keep developer snippets small enough to follow. Label fragments and show where they belong. Check Java examples against the supported baseline and the host’s actual dependency setup.

## Keep links portable

Use relative Markdown links between pages and register pages in `wiki/ghe/SUMMARY.md`. Preserve existing useful URLs and check inbound links before moving pages. The agreed site mapping is `space-1`, directory `./ghe`, path `ghe` in `wiki/gitbook-docs.yaml`.

Only link source code in [Ghe](https://github.com/fishingnetstudios/ghe). External official documentation, releases, downloads and packages are allowed. Keep local paths, ignored checkouts and private tooling out of published references.

- [Warps variants and standalone Ghe](https://github.com/fishingnetstudios/ghe/releases)
- [Ghe packages](https://github.com/orgs/fishingnetstudios/packages?repo_name=ghe)
- [Warps ConfigDoc](https://fishingnetstudios.github.io/ghe/)
- [ItemStackConfig schema](https://fishingnetstudios.github.io/ghe/schemas/item-stack-config/)

## Verify the change

Read each changed section as a colleague encountering the topic for the first time. Check that the reader can tell what to do, why it works and how to recognize success. For AI prompts, verify the opening and closing tags and compare the copyable text with the intended instructions. Render new or changed Mermaid diagrams when possible and trace each branch against the documented behavior.

Resolve navigation and relative links from their containing files. Check anchors, case, orphaned pages and any leftover starter content in the changed area. Parse YAML and check the fields against the host schema. Test runnable snippets when possible. Review the diff as a reader arriving directly from another plugin. Report what you verified and any checks you could not run.
