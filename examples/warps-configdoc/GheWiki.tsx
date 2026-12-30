import { Link } from "@astryxdesign/core/Link";

export default function GheWiki() {
  return (
    <section aria-label="Ghe Wiki">
      <p>
        Use this reference to look up Warps settings and messages. To learn how
        to load YAML files and translate messages in your own Paper plugin, see
        the{" "}
        <Link href="https://fishingnetstudios.gitbook.io/ghe" hasUnderline>
          Ghe Wiki
        </Link>
        .
      </p>
    </section>
  );
}
