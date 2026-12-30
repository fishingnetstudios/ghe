# Serve ConfigDoc over MCP

An assistant can use the Model Context Protocol (MCP) to look up the settings your plugin accepts. This example packages a [ConfigDoc export](export.md) in a Cloudflare Worker and makes it available through a read-only **Streamable HTTP** endpoint at `/mcp`. You can test the Worker locally even if you haven't published a [static site](site.md).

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

Start the Worker with `pnpm exec wrangler dev --local` and leave it running while you test. In an MCP client or [MCP Inspector](https://modelcontextprotocol.io/docs/tools/inspector), choose **Streamable HTTP** and connect to `http://127.0.0.1:8787/mcp`. If Wrangler reports a different port, use that port instead.

The address `127.0.0.1` points to the machine running the client. Run the client on the same machine as Wrangler for this test. Once connected, try the calls below in order.

| Tool | Input | Expected Warps result |
| --- | --- | --- |
| `get_schema` | `{}` | Roots including `example.warps.config.Settings` |
| `search_config` | `{"query":"cooldown-seconds"}` | A matching property on `Settings$Warp` |
| `get_schema` | `{"schemaId":"s1"}` using the ID returned for Settings | A property named `warps` |
| `explain_property` | The search result's `schemaId` and `property` | The field description and type |

Use the schema IDs returned by your running Worker. The example ID `s1` can change between exports. Read `configdoc://overview` and note the revision so you can compare it with the deployed copy. The schema calls above verify that the client can actually query MCP. Visiting the Worker root in a browser only tests that the Worker responds.

## Deploy remotely

The example has no built-in authentication. Review the entire export before making it public. Put access controls in place first if the reference is private.

```sh
pnpm exec wrangler deploy --dry-run
pnpm exec wrangler login
pnpm exec wrangler deploy
```

Append `/mcp` to the HTTPS URL Wrangler prints. Connect your client to that address using [Streamable HTTP](https://developers.cloudflare.com/agents/model-context-protocol/protocol/transport/) and repeat the schema checks. Before sharing the endpoint, confirm that `configdoc://overview` reports the same revision you tested locally.

The Worker includes a copy of the JSON at build time. When you update the export, redeploy the Worker so clients see the new schema.
