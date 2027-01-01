package io.github.fishingnetstudios.ghe.version;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.bukkit.Bukkit;

/**
 * A Minecraft release ordered numerically by major, minor and patch, independent of Paper builds.
 * All components are nonnegative. An omitted patch compares equal to zero.
 *
 * {@snippet :
 * MinecraftVersion current = MinecraftVersion.current();
 * boolean meetsMinimum = current.isAtLeast(new MinecraftVersion(1, 21, 7));
 * }
 *
 * @since 0.1.1
 */
public record MinecraftVersion(int major, int minor, int patch)
    implements Comparable<MinecraftVersion> {
  private static final Pattern RELEASE = Pattern.compile("([0-9]+)\\.([0-9]+)(?:\\.([0-9]+))?");

  /**
   * @throws IllegalArgumentException if any component is negative
   * @since 0.1.1
   */
  public MinecraftVersion {
    checkArgument(
        major >= 0 && minor >= 0 && patch >= 0,
        "Negative Minecraft version component in %s.%s.%s",
        major,
        minor,
        patch);
  }

  /**
   * Returns the running server's Minecraft release. Call after Bukkit has initialized the server.
   *
   * @throws IllegalArgumentException if the server reports an unsupported version format
   * @since 0.1.1
   */
  public static MinecraftVersion current() {
    return parse(Bukkit.getMinecraftVersion());
  }

  /** Parses a release such as {@code 1.21.7} or {@code 26.3}. An omitted patch is zero.
   * @throws IllegalArgumentException if the release is malformed or a component exceeds the integer range
   * @since 0.1.1
   */
  public static MinecraftVersion parse(String version) {
    Matcher match = RELEASE.matcher(checkNotNull(version, "version"));
    checkArgument(match.matches(), "Unknown Minecraft version %s", version);
    return new MinecraftVersion(
        Integer.parseInt(match.group(1)),
        Integer.parseInt(match.group(2)),
        match.group(3) == null ? 0 : Integer.parseInt(match.group(3)));
  }

  /** Returns whether this release equals or follows the requested minimum. @since 0.1.1 */
  public boolean isAtLeast(MinecraftVersion minimum) {
    return compareTo(checkNotNull(minimum, "minimum")) >= 0;
  }

  @Override
  public int compareTo(MinecraftVersion other) {
    int result = Integer.compare(major, other.major);
    if (result == 0) result = Integer.compare(minor, other.minor);
    return result == 0 ? Integer.compare(patch, other.patch) : result;
  }
}
