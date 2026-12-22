# Warps Configuration Reference

The site documents the Java schemas behind the Warps settings and message catalogs. It builds at base `/` into `dist/`.

## Regenerate the Java export

Use Java 21 and the standalone ConfigDoc CLI 2.0.1 JAR. From the Ghe root, publish the library for the independent Warps build, then compile Warps and write its documentation classpath.

```sh
./gradlew publishAllPublicationsToLocalTestRepository
./gradlew -p examples/warps configDocClasspath
```

On Windows, use `gradlew.bat` with the same arguments. From `examples/warps-configdoc`, run the CLI with the path to your standalone JAR.

```sh
java -jar /path/to/config-configdoc-cli-2.0.1.jar --config configdoc.export.json
```

The request uses the sibling Warps build output and the same Config factory as the plugin. It writes `configdoc.json` directly from the Java model. Regenerate this file when the Warps schemas change.

## Build and preview

Use Node.js 22.13+, pnpm, and a GitHub credential with read access to Config DocGen.

Run `pnpm login --registry=https://npm.pkg.github.com` to save your login. To use the environment token instead, add the following line to your user-level `~/.npmrc` or pnpm `auth.ini`.

```ini
//npm.pkg.github.com/:_authToken=${NODE_AUTH_TOKEN}
```

See [pnpm authentication settings](https://pnpm.io/npmrc#environment-variables-in-auth-settings).

```sh
pnpm install
pnpm run docs:build
pnpm run docs:preview
```

Open [the local preview](http://127.0.0.1:4173/) or [the text index](http://127.0.0.1:4173/llms.txt). Run `pnpm run docs:dev` to watch the export and site config while editing.
