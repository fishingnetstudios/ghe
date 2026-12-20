# Contributing to Ghe

## Issues and pull requests

- Before starting a feature or fix, look for an existing issue or open one. Comment if you plan to work on it so others can coordinate with you.
- For a bug report, include steps to reproduce, what you expected, and what happened. Include the Paper and Java versions when relevant.
- Keep pull requests focused. Link the related issue if there is one, explain what changed and why, and describe how you verified the change.
- For code changes, run the relevant checks and add tests for new behavior or bug fixes when appropriate. Update any documentation affected by the change.

## Commit messages

Use `type(scope): short summary`. The scope is optional. Use it when it helps identify the part of Ghe that changed. Write the summary in the imperative, start with a lowercase letter, and omit the trailing period.

| Type | Use for |
| --- | --- |
| `feat` | New functionality |
| `fix` | Bug fixes |
| `docs` | Documentation changes |
| `refactor` | Code changes that preserve behavior |
| `test` | Adding or updating tests |
| `build` | Build configuration or dependency changes |
| `ci` | Continuous integration changes |
| `chore` | Repository maintenance |

```text
chore: add license and contribution guide
docs(readme): clarify project goals
```
