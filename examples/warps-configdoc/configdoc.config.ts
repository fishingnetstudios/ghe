import { defineConfig } from "@fishingnetstudios/config-docgen";

const paperJavadoc = "https://jd.papermc.io/paper/26.4.1/";
const javaJavadoc = "https://docs.oracle.com/en/java/javase/22/docs/api/";
const adventureJavadoc = "https://jd.papermc.io/adventure/5.2.0/";

export default defineConfig({
  input: "./configdoc.json",
  title: "Warps Configuration Reference",
  base: "/",
  outDir: "./dist",
  theme: { preset: "neutral", appearance: "system" },
  slots: { HomeBefore: "./GheWiki.tsx" },
  javadoc: {
    sources: [
      { package: "org.bukkit", base: paperJavadoc },
      { package: "org.spigotmc", base: paperJavadoc },
      { package: "com.destroystokyo.paper", base: paperJavadoc },
      { package: "io.papermc.paper", base: paperJavadoc },
      {
        package: "net.kyori.adventure.key",
        base: adventureJavadoc,
        module: "net.kyori.adventure.key",
      },
      {
        package: "net.kyori.adventure.sound",
        base: adventureJavadoc,
        module: "net.kyori.adventure.api",
      },
      { package: "java", base: javaJavadoc, module: "java.base" },
      { package: "java.applet", base: javaJavadoc, module: "java.desktop" },
      { package: "java.awt", base: javaJavadoc, module: "java.desktop" },
      { package: "java.beans", base: javaJavadoc, module: "java.desktop" },
      { package: "java.lang.instrument", base: javaJavadoc, module: "java.instrument" },
      { package: "java.lang.management", base: javaJavadoc, module: "java.management" },
      { package: "java.net.http", base: javaJavadoc, module: "java.net.http" },
      { package: "java.rmi", base: javaJavadoc, module: "java.rmi" },
      { package: "java.sql", base: javaJavadoc, module: "java.sql" },
      { package: "java.util.logging", base: javaJavadoc, module: "java.logging" },
      { package: "java.util.prefs", base: javaJavadoc, module: "java.prefs" },
    ],
  },
});
