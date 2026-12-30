# Publish a configuration reference

Turn [configdoc.json](export.md) into a searchable site like the [configuration reference](https://fishingnetstudios.github.io/ghe/) for [Warps](../examples/warps.md), Ghe's example teleport plugin. Use Node.js 22.13+ and pnpm for the Warps example.

## Configure package access

In your documentation project, add the scope to `.npmrc`.

```ini
@fishingnetstudios:registry=https://npm.pkg.github.com
```

Run `pnpm login --registry=https://npm.pkg.github.com` with a GitHub account that can read the package. For CI, supply `NODE_AUTH_TOKEN` as a secret and reference it in the build user's npm configuration.

```ini
//npm.pkg.github.com/:_authToken=${NODE_AUTH_TOKEN}
```

## Build and preview

In `examples/warps-configdoc`, run `pnpm install --frozen-lockfile`. For a fresh directory containing your export, run `pnpm init` and `pnpm add -D @fishingnetstudios/config-docgen@1.0.0` instead.

Create `configdoc.config.ts` for a new site. Warps already has [a configuration](https://github.com/fishingnetstudios/ghe/blob/main/examples/warps-configdoc/configdoc.config.ts).

```typescript
import { defineConfig } from "@fishingnetstudios/config-docgen";

export default defineConfig({
  input: "./configdoc.json",
  title: "Host configuration",
  base: "/",
  outDir: "./dist"
});
```

```sh
pnpm exec configdocgen build
pnpm exec configdocgen preview
```

Open the printed URL. Follow a nested schema link and refresh the page. Check `/llms.txt` for the text index. Use `pnpm exec configdocgen dev` while editing. Reserve `dist/` for generated files.

## Choose a host

For a domain root, keep `base: "/"`. For a project under `/ghe/`, run `pnpm exec configdocgen build --base /ghe/`. Publish the contents of `dist/` at that base. Serve each directory's own `index.html`.

| Host | How to deploy |
| --- | --- |
| [GitHub Pages](https://docs.github.com/en/pages/getting-started-with-github-pages/configuring-a-publishing-source-for-your-github-pages-site) | Choose **Settings → Pages → GitHub Actions**. Grant the repository package read access. Build with the project base, upload `dist/` as the Pages artifact and deploy. |
| [Cloudflare Pages](https://developers.cloudflare.com/pages/get-started/direct-upload/) | Create a Pages project and upload `dist/`, or connect Git with the build command above and output `dist`. |
| [Cloudflare Workers](https://developers.cloudflare.com/workers/static-assets/get-started/) | Use the static assets configuration below with a unique Worker name. |
| [Vercel](https://vercel.com/docs/deployments/configure-a-build) | Import the project, choose **Other**, set the documentation root, build command and output directory `dist`. |
| [Netlify](https://docs.netlify.com/build/configure-builds/overview/) | Set the documentation base directory, build command and publish directory `dist`, or upload the built folder. |

For a static Worker, put `wrangler.toml` beside `dist/`. Run `pnpm add -D wrangler`, `pnpm exec wrangler login` and `pnpm exec wrangler deploy`.

```toml
name = "my-host-docs"
compatibility_date = "2026-06-11"

[assets]
directory = "./dist"
```

For hosted builds, commit the lockfile and supply package credentials at build time. The [Warps workflow](https://github.com/fishingnetstudios/ghe/blob/main/.github/workflows/warps-configdoc.yml) builds the **committed JSON**. Regenerate it before pushing schema changes. Verify a deep link such as [ItemStackConfig](https://fishingnetstudios.github.io/ghe/schemas/item-stack-config/) after deployment.
