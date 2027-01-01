package io.github.fishingnetstudios.ghe.config.internal;

import io.github.fishingnetstudios.config.Dictionary;
import io.github.fishingnetstudios.config.SchemalessDictionary;
import io.github.fishingnetstudios.ghe.config.ConfigException;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.jetbrains.annotations.ApiStatus;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.error.Mark;
import org.yaml.snakeyaml.error.MarkedYAMLException;
import org.yaml.snakeyaml.error.YAMLException;
import org.yaml.snakeyaml.nodes.MappingNode;
import org.yaml.snakeyaml.nodes.NodeTuple;
import org.yaml.snakeyaml.nodes.ScalarNode;
import org.yaml.snakeyaml.nodes.Tag;

@ApiStatus.Internal
public record YamlNode(Path file, String path, Object value) {
  public static YamlNode read(Path file) {
    LoaderOptions options = new LoaderOptions();
    options.setAllowDuplicateKeys(false);
    // Paper supplies SnakeYAML. A safe constructor keeps Bukkit object tags out of the schema.
    try (Reader reader = Files.newBufferedReader(file)) {
      Object data = new Yaml(new SettingsConstructor(options)).load(reader);
      YamlNode root = new YamlNode(file, "", null);
      if (data == null) {
        return root.with(Map.of());
      }
      YamlNode result =
          root.convert(data, Collections.newSetFromMap(new IdentityHashMap<>()), new Budget());
      if (!result.isSection()) {
        throw result.expected("a YAML mapping", null);
      }
      return result;
    } catch (YAMLException failure) {
      Mark mark = failure instanceof MarkedYAMLException marked ? marked.getProblemMark() : null;
      if (mark != null) {
        String line = Integer.toString(mark.getLine() + 1);
        String column = Integer.toString(mark.getColumn() + 1);
        throw new ConfigException(
            "ghe.config.yaml_location",
            Map.of("line", line, "column", column),
            file,
            "",
            "invalid YAML at line " + line + ", column " + column + ".",
            failure);
      }
      throw new ConfigException("ghe.config.yaml", Map.of(), file, "", "invalid YAML.", failure);
    } catch (IOException failure) {
      throw new ConfigException(
          "ghe.config.read", Map.of(), file, "", "could not read YAML.", failure);
    }
  }

  // YAML 1.1 treats yes and no as booleans. Preserve these setting names before checking
  // duplicates, without changing the value of a scalar reused through a YAML alias.
  private static final class SettingsConstructor extends SafeConstructor {
    SettingsConstructor(LoaderOptions options) {
      super(options);
    }

    @Override
    protected void flattenMapping(MappingNode node) {
      List<NodeTuple> entries = node.getValue();
      for (int i = 0; i < entries.size(); i++) {
        NodeTuple entry = entries.get(i);
        if (entry.getKeyNode() instanceof ScalarNode key
            && key.isPlain()
            && Tag.BOOL.equals(key.getTag())
            && (key.getValue().equals("yes") || key.getValue().equals("no"))) {
          ScalarNode name =
              new ScalarNode(
                  Tag.STR,
                  key.getValue(),
                  key.getStartMark(),
                  key.getEndMark(),
                  key.getScalarStyle());
          entries.set(i, new NodeTuple(name, entry.getValueNode()));
        }
      }
      super.flattenMapping(node);
    }
  }

  private YamlNode convert(Object data, Set<Object> ancestors, Budget budget) {
    if (--budget.remaining < 0) {
      throw expected("at most 100,000 expanded YAML values", null);
    }
    if (data instanceof Map<?, ?> map) {
      enter(map, ancestors);
      Map<String, YamlNode> children = new LinkedHashMap<>();
      for (Map.Entry<?, ?> entry : map.entrySet()) {
        if (!(entry.getKey() instanceof String key) || key.equals("==")) {
          throw expected("string keys without Bukkit object tags", null);
        }
        if (entry.getValue() != null) {
          children.put(key, child(key).convert(entry.getValue(), ancestors, budget));
        }
      }
      ancestors.remove(map);
      return with(Collections.unmodifiableMap(children));
    }
    if (data instanceof List<?> list) {
      enter(list, ancestors);
      List<YamlNode> children = new ArrayList<>(list.size());
      for (int i = 0; i < list.size(); i++) {
        children.add(element(i).convert(list.get(i), ancestors, budget));
      }
      ancestors.remove(list);
      return with(List.copyOf(children));
    }
    if (data instanceof String || data instanceof Number || data instanceof Boolean) {
      return with(data);
    }
    throw expected("a string, number, boolean, list or mapping", null);
  }

  private void enter(Object container, Set<Object> ancestors) {
    if (!ancestors.add(container)) {
      throw expected("an acyclic YAML document", null);
    }
  }

  public boolean isSection() {
    return value instanceof Map<?, ?>;
  }

  @SuppressWarnings("unchecked")
  public Map<String, YamlNode> section() {
    if (!isSection()) {
      throw expected("a mapping", null);
    }
    return (Map<String, YamlNode>) value;
  }

  @SuppressWarnings("unchecked")
  public List<YamlNode> list() {
    if (!(value instanceof List<?>)) {
      throw expected("a list", null);
    }
    return (List<YamlNode>) value;
  }

  public YamlNode with(Object data) {
    return new YamlNode(file, path, data);
  }

  public YamlNode child(String key) {
    return new YamlNode(file, path.isEmpty() ? key : path + "." + key, null);
  }

  public YamlNode element(int index) {
    return new YamlNode(file, path + "[" + index + "]", null);
  }

  public Object simple() {
    return simple(new IdentityHashMap<>());
  }

  public Object simple(Map<Dictionary, YamlNode> sources) {
    if (isSection()) {
      SchemalessDictionary dictionary = new SchemalessDictionary();
      sources.put(dictionary, this);
      section().forEach((key, child) -> dictionary.put(key, child.simple(sources)));
      return dictionary;
    }
    if (value instanceof List<?>) {
      return list().stream().map(child -> child.simple(sources)).toArray();
    }
    return value;
  }

  private static final class Budget {
    private int remaining = 100_000;
  }

  public ConfigException expected(String expected, Throwable cause) {
    return new ConfigException(
        "ghe.config.expected",
        Map.of("expected", expected),
        file,
        path,
        "expected " + expected + ".",
        cause);
  }
}
