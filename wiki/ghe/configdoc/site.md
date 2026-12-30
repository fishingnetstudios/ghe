# Publish a configuration reference

Turn [configdoc.json](export.md) into a searchable site like the [configuration reference](https://fishingnetstudios.github.io/ghe/) for [Warps](../examples/warps.md), Ghe's example teleport plugin. Use Node.js 22.13+ and pnpm for the Warps example.

## Configure package access

The generator is published on GitHub Packages. Add the following line to `.npmrc` in your documentation project so pnpm knows where to download packages in the `@fishingnetstudios` scope.

```ini
@fishingnetstudios:registry=https://npm.pkg.github.com
```

Run `pnpm login --registry=https://npm.pkg.github.com` with a GitHub account that can read the package. For CI, supply `NODE_AUTH_TOKEN` as a secret and reference it in the build user's npm configuration.

```ini
//npm.pkg.github.com/:_authToken=${NODE_AUTH_TOKEN}
```

## Build and preview

If you're following the Warps example, run `pnpm install --frozen-lockfile` in `examples/warps-configdoc`. The lockfile already specifies the generator version.

For your own site, start in a new directory containing `configdoc.json`. Run `pnpm init` to create the project, then `pnpm add -D @fishingnetstudios/config-docgen@1.0.0` to install the generator.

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

Open the URL printed by the preview command. Follow a link to a nested schema, then refresh that page to check that readers can open it directly. Visit `/llms.txt` to check the text index.

While editing, use `pnpm exec configdocgen dev`. Keep your source files outside `dist/` because the generator writes its output there.

## Choose a host

The `base` setting tells the generator where the site will appear in a URL. Keep `base: "/"` if the reference occupies the root of the domain. If readers will visit a path such as `/ghe/`, build with `pnpm exec configdocgen build --base /ghe/` so links and assets point to the right place.

Publish the contents of `dist/` at that path. Configure the host to serve each directory's own `index.html` so links to individual schemas work when opened directly.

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

If your hosting provider builds the site, commit the lockfile and provide package credentials in the build environment. The [Warps workflow](https://github.com/fishingnetstudios/ghe/blob/main/.github/workflows/warps-configdoc.yml) reads the **committed JSON**, so changes to Java fields appear on the site only after you regenerate and commit the export. After deployment, open a direct link such as [ItemStackConfig](https://fishingnetstudios.github.io/ghe/schemas/item-stack-config/) and check the changed field.
