package example.warps.storage;

import static com.google.common.base.Preconditions.*;

import example.warps.config.Settings;
import io.github.fishingnetstudios.ghe.concurrent.Prepared;
import io.github.fishingnetstudios.ghe.config.ConfigLoader;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import org.yaml.snakeyaml.*;
import org.yaml.snakeyaml.constructor.SafeConstructor;

/** Keep templates and omitted fields exactly as supplied when editing unrelated values. */
public record WarpData(Settings settings, Map<String, Map<String, Object>> entries, String yaml) {
  public static WarpData read(Prepared.Builder builder, ConfigLoader loader, Path file) {
    try {
      String yaml = Files.readString(file);
      Settings settings = builder.include(loader.prepare(file, Settings.class));
      checkState(yaml.equals(Files.readString(file)), "File changed during load: %s", file);
      return new WarpData(settings, parse(yaml), yaml);
    } catch (IOException ex) {
      throw new UncheckedIOException(ex);
    }
  }

  @SuppressWarnings("unchecked")
  static Map<String, Map<String, Object>> parse(String yaml) {
    LoaderOptions options = new LoaderOptions();
    options.setAllowDuplicateKeys(false);
    Map<String, Object> root = new Yaml(new SafeConstructor(options)).load(yaml);
    return (Map<String, Map<String, Object>>) freeze(root.get("warps"));
  }

  private static Object freeze(Object value) {
    if (value instanceof Map<?, ?> map) {
      Map<Object, Object> copy = new LinkedHashMap<>();
      map.forEach((k, v) -> copy.put(k, freeze(v)));
      return Collections.unmodifiableMap(copy);
    }
    if (value instanceof List<?> list) return list.stream().map(WarpData::freeze).toList();
    return value;
  }

  String encode(Change change) {
    Map<String, Object> next = new LinkedHashMap<>(entries);
    change.apply(next);
    DumperOptions options = new DumperOptions();
    options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
    options.setSplitLines(false);
    return new Yaml(options).dump(Map.of("warps", next));
  }

  public Prepared<WarpData> prepare(Path file, ConfigLoader loader, Change change) {
    try {
      Path stage = Files.createTempFile(file.getParent(), "candidate-", ".yml");
      try {
        Files.writeString(stage, encode(change));
        Prepared.Builder builder = new Prepared.Builder();
        return builder.build(read(builder, loader, stage));
      } finally {
        Files.deleteIfExists(stage);
      }
    } catch (IOException ex) {
      throw new UncheckedIOException(ex);
    }
  }

  public void commit(Path file, String previous) {
    try {
      Path stage = Files.createTempFile(file.getParent(), "save-", ".tmp");
      try {
        Files.writeString(stage, yaml);
        checkState(
            Files.readString(file).equals(previous),
            "warps.yml changed on disk. Reload before saving.");
        Files.move(
            stage, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
      } finally {
        Files.deleteIfExists(stage);
      }
    } catch (IOException ex) {
      throw new UncheckedIOException(ex);
    }
  }
}
