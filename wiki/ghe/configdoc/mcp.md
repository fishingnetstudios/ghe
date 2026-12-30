# Serve ConfigDoc over MCP

Give assistants read-only access to your configuration schema. A Cloudflare Worker bundles one [export](export.md) and serves **Streamable HTTP** at `/mcp`. It can run locally without deploying the [static site](site.md).

The checks below use [Warps](../examples/warps.md), Ghe's example teleport plugin for developers. With your own export, substitute your server name, schema and property names.

## Create a Worker project

Use an empty directory and [configure the GitHub Packages scope](site.md) with access to the MCP package. Copy the reviewed export to `configdoc.json` in this directory.

```sh
pnpm init
pnpm add @fishingnetstudios/config-docgen-mcp
pnpm add -D wrangler typescript
```

Create `worker.ts`. The name and version identify the documentation server to clients.

```typescript
import { createConfigDocWorker } from "@fishingnetstudios/config-docgen-mcp";
import document from "./configdoc.json";

export default createConfigDocWorker({
  document,
  name: "Warps",
  version: "1.0.0"
});
```

Create `wrangler.jsonc`. Choose a unique deployment name, separate from any static site Worker.

```json
{
  "name": "my-warps-configdoc",
  "main": "worker.ts",
  "compatibility_date": "2026-06-11",
  "compatibility_flags": ["nodejs_compat"]
}
```

## Test locally

Run `pnpm exec wrangler dev --local`. In an MCP client or [MCP Inspector](https://modelcontextprotocol.io/docs/tools/inspector), select Streamable HTTP. Connect to `http://127.0.0.1:8787/mcp`, adjusting the port to match Wrangler. Use a client that can reach your machine.

| Tool | Input | Expected Warps result |
| --- | --- | --- |
| `get_schema` | `{}` | Roots including `example.warps.config.Settings` |
| `search_config` | `{"query":"cooldown-seconds"}` | A matching property on `Settings$Warp` |
| `get_schema` | `{"schemaId":"s1"}` using the ID returned for Settings | A property named `warps` |
| `explain_property` | The search result's `schemaId` and `property` | The field description and type |

Use IDs from the current export. Read `configdoc://overview` for the revision. A browser visit to the Worker root does not exercise MCP.

## Deploy remotely

The example has no built-in authentication. Review the entire export before making it public. Put access controls in place first if the reference is private.

```sh
pnpm exec wrangler deploy --dry-run
pnpm exec wrangler login
pnpm exec wrangler deploy
```

Append `/mcp` to the printed HTTPS URL. Connect using [Streamable HTTP](https://developers.cloudflare.com/agents/model-context-protocol/protocol/transport/) and repeat the schema checks. Compare the revision with your local result before sharing the endpoint. Redeploy the Worker whenever the JSON changes.
