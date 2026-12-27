package example.warps.storage;

import static com.google.common.base.Preconditions.*;

import java.util.Map;
import org.jetbrains.annotations.Nullable;

/** A null original creates a warp. A null replacement deletes one. */
public record Change(
    @Nullable String original, String name, @Nullable Map<String, Object> replacement) {
  public Change {
    checkNotNull(name, "warp name");
    checkArgument(original != null || replacement != null, "Missing warp");
    if (replacement != null) replacement = Map.copyOf(replacement);
  }

  public String permission() {
    return replacement == null ? "warps.delete" : original == null ? "warps.create" : "warps.edit";
  }

  public void apply(Map<String, Object> entries) {
    checkArgument(
        original == null || entries.containsKey(original), "Warp no longer exists: %s", original);
    if (replacement != null && !name.equals(original)) {
      checkArgument(
          valid(name) && !entries.containsKey(name), "Invalid or duplicate warp name: %s", name);
    }
    if (original != null) entries.remove(original);
    if (replacement != null) entries.put(name, replacement);
  }

  public static boolean valid(String name) {
    return !name.isBlank()
        && name.equals(name.strip())
        && name.length() <= 32
        && !name.equals("==")
        && !name.split(" ", 2)[0].matches("(?i)reply|reload")
        && name.chars().noneMatch(Character::isISOControl);
  }
}
