# Model Tiers

This project describes what each skill needs from a model using two axes: **Effort Tier** and **Reasoning Depth**. These are stable, provider-agnostic labels — mapped to your available models once at project setup by the `calibrate` skill.

---

## Effort Tiers

| Tier | Meaning |
|---|---|
| **THOROUGH** | Exhaustive analysis. Considers edge cases, synthesises across the whole codebase, slow is fine. |
| **FOCUSED** | Targeted work on a specific scope. Good quality, moderate speed. |
| **RAPID** | Fast pass, surface-level checks, high throughput. |

## Reasoning Depth

| Depth | Meaning |
|---|---|
| **ARCHITECTURAL** | Cross-cutting concerns, system design, long-horizon thinking. |
| **TACTICAL** | Implementation correctness, local patterns, code quality. |
| **MECHANICAL** | Formatting, linting, trivial transforms. |

---

## Skill capability map

### Meta skills — operate on the session and agent layer

| Skill | Effort | Reasoning | Why |
|---|---|---|---|
| `calibrate` | THOROUGH | ARCHITECTURAL | Reasoning about model strengths requires the most capable model available |
| `onboard` | FOCUSED | ARCHITECTURAL | Infers the stack across the repo and fixes project conventions; runs inline in the session |
| `style` | RAPID | MECHANICAL | Load and apply a communication style definition |
| `migrate-provider` | RAPID | TACTICAL | Well-specified provider-swap sequence |
| `skill-creator` | FOCUSED | ARCHITECTURAL | Designing a new skill or restructuring an existing one |
| `note` | RAPID | MECHANICAL | Capture a quick observation into the knowledge base |
| `checkup` | THOROUGH | ARCHITECTURAL | Codebase-wide, non-mechanical quality dimensions |
| `debrief` | FOCUSED | ARCHITECTURAL | Post-ticket retrospective synthesis |
| `sync-yab` | FOCUSED | ARCHITECTURAL | Merges the YAB workflow into the project and resolves conflicts with the user; runs inline in the session |
| `propose-yab` | FOCUSED | ARCHITECTURAL | Generalises a local workflow change into a proposal for YAB; runs inline in the session |

### Product skills — operate on the codebase and product

| Skill | Effort | Reasoning | Why |
|---|---|---|---|
| `plan` | THOROUGH | ARCHITECTURAL | Full codebase read, cross-file design decisions, long-horizon planning |
| `audit` | FOCUSED | TACTICAL | Targeted runtime, migration, and edge-case analysis of a PR/MR diff (downgraded from THOROUGH on GH-42's debrief - was the top token consumer) |
| `review` | FOCUSED | TACTICAL | Targeted architectural review of a PR/MR diff (downgraded from ARCHITECTURAL to match `audit`'s tier on GH-42's debrief) |
| `analyze` | FOCUSED | ARCHITECTURAL | Cross-cutting analytics reasoning scoped to one feature |
| `experiment` | FOCUSED | ARCHITECTURAL | Design a product experiment: hypothesis, metrics, variant spec |
| `brief` | FOCUSED | ARCHITECTURAL | Clarifying dialog scoping a new ticket |
| `research` | FOCUSED | ARCHITECTURAL | Thesis/antithesis/synthesis literature research |
| `draft-scenarios` | FOCUSED | TACTICAL | Write red integration test stubs from a ticket spec |
| `implement` | FOCUSED | TACTICAL | Implement a scoped work unit correctly and completely |
| `merge-pr` | RAPID | TACTICAL | Structured housekeeping: close issues, update docs, bump version, merge |
| `summarize` | RAPID | MECHANICAL | Structured PM data fetch and format |

---

## Available models

Models available to this project (set during `/onboard`):

| Model | Access |
|---|---|
| claude-opus-5-5, claude-sonnet-5-5, claude-haiku-5-5 | |

The `calibrate` skill reads this list and proposes the mapping below. Re-run `calibrate` whenever the available models change.

---

## Active mapping

_Last updated: 2026-12-20._

| Effort | Reasoning | Model | Claude Code alias |
|---|---|---|---|
| THOROUGH | ARCHITECTURAL | claude-opus-5-5 | `opus` |
| THOROUGH | TACTICAL | claude-opus-5-5 | `opus` |
| FOCUSED | ARCHITECTURAL | claude-sonnet-5-5 | `sonnet` |
| FOCUSED | TACTICAL | claude-sonnet-5-5 | `sonnet` |
| RAPID | TACTICAL | claude-haiku-5-5 | `haiku` |
| RAPID | MECHANICAL | claude-haiku-5-5 | `haiku` |

### Notes

- Only three models cover six tier combinations, so the Effort axis is the primary discriminator: Opus → both THOROUGH rows, Sonnet → both FOCUSED rows, Haiku → both RAPID rows.
- The session's own model is `claude-opus-5-5` (`opus`), so THOROUGH-tier skills run in the current session (passthrough). The command stubs route `audit` and `review` to a `sonnet` subagent and the RAPID skills (`merge-pr`, `migrate-provider`, `note`, `style`, `summarize`) to a `haiku` one. The other FOCUSED skills run inline on `opus`, because they are dialogs and a subagent cannot ask the user questions. `sync-yab` and `propose-yab` use the script stub, which exits with code 2 (`needs_session_tools`) and falls back to the session.

---

## Reference mapping: OpenAI

_Last updated: 2026-12-20. A cross-check for other harnesses; Claude Code cannot route a skill to these models, so no command stub reads this table._

Read from OpenAI's [Models](https://developers.openai.com/api/docs/models) and [Reasoning](https://developers.openai.com/api/docs/guides/reasoning) pages. Neither page shows a date, and part of the reasoning guide was read through a summary, so check the effort values against the pages before relying on them.

| Model | ID | Context | Price in / out per MTok | `reasoning.effort` it accepts |
|---|---|---|---|---|
| GPT-6.3 Astra (flagship) | `gpt-6.3-astra` | 1.05M | $8 / $40 | low, medium, high, xhigh, max |
| GPT-6.2 Sol (mid-size) | `gpt-6.2-sol` | 1.05M | $2 / $10 | low, medium, high, xhigh, max |
| GPT-6.1 Terra (fast) | `gpt-6.1-terra` | 1.05M | $1 / $5 | none, low, medium, high, xhigh, max |
| GPT-6 Luna (cheapest) | `gpt-6-luna` | 1.05M | $0.1 / $0.5 | none, low, medium, high, xhigh, max |

| Effort | Reasoning | Model | `reasoning.effort` |
|---|---|---|---|
| THOROUGH | ARCHITECTURAL | `gpt-6.3-astra` | `xhigh` |
| THOROUGH | TACTICAL | `gpt-6.3-astra` | `high` |
| FOCUSED | ARCHITECTURAL | `gpt-6.2-sol` | `high` |
| FOCUSED | TACTICAL | `gpt-6.2-sol` | `medium` |
| RAPID | TACTICAL | `gpt-6.1-terra` | `low` |
| RAPID | MECHANICAL | `gpt-6-luna` | `none` |

- The model carries the Effort axis, as in the Claude mapping: Astra for THOROUGH, Sol for FOCUSED, Terra and Luna for RAPID. The `reasoning.effort` setting carries the Reasoning axis: the more design thinking a task needs, the higher it goes.
- `minimal` is not accepted by any of these models. `none` is rejected by Astra and Sol, which is why the lowest setting for them is `low`.
- Omitting `effort` means `medium`, so set it explicitly. `max` works on the Responses API; Chat Completions may reject it, and `xhigh` is the fallback.

---

## How tiers are resolved

Each skill file declares its required tier in its frontmatter:

```yaml
---
name: plan
effort: THOROUGH
reasoning: ARCHITECTURAL
description: ...
---
```

The runtime (Claude Code, Cursor, your agent harness) consults the **Active mapping** table above to select the concrete model for that invocation. If your runtime does not support automatic resolution, set the model manually per invocation based on the table.

---

## Reference: tier-to-model examples

For teams that haven't run `calibrate` yet, or want to cross-check proposals:

| Tier + Depth | Example models |
|---|---|
| THOROUGH + ARCHITECTURAL | Claude Opus, GPT-4o, Gemini 1.5 Pro, Llama 3.1 405B; LM Studio (Llama 3.1 70B+, DeepSeek R1 32B+ at Q8) |
| THOROUGH + TACTICAL | Claude Opus, GPT-4o, Gemini 1.5 Pro; LM Studio (Qwen3-Coder 30B MoE Q5+, Llama 3.1 70B+ Q4) |
| FOCUSED + ARCHITECTURAL | Claude Sonnet, GPT-4o-mini, Gemini 1.5 Flash, Mistral Large; LM Studio (Llama 3.1 8B Q8, Qwen 2.5 14B, Mistral 7B Instruct) |
| FOCUSED + TACTICAL | Claude Sonnet, GPT-4o-mini, Gemini 1.5 Flash, Mistral Large; LM Studio (Devstral Small Q4, Qwen3-Coder 8B, Mistral 7B Instruct) |
| RAPID + TACTICAL | Claude Haiku, GPT-3.5-turbo, Gemini Flash, Mistral Small; LM Studio (Phi-3 Mini, Gemma 2 9B Q4, Qwen 2.5 7B) |
| RAPID + MECHANICAL | Claude Haiku, GPT-3.5-turbo, Gemini Flash, Mistral Small; LM Studio (Phi-3 Mini, Gemma 2 2B, Qwen 2.5 3B) |

These are starting points. A strong local model may outperform a cloud model for a specific task — `calibrate` will reason about this given your actual list. For LM Studio models, list the loaded model name (visible in the LM Studio UI or via `GET http://localhost:1234/v1/models`) and include the quantisation level if known — it directly affects which tier the model fits.
