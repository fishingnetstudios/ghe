package io.github.fishingnetstudios.ghe.interaction.dialog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.fishingnetstudios.config.ConfigFactory;
import io.github.fishingnetstudios.config.NamingPolicy;
import io.github.fishingnetstudios.config.SchemalessDictionary;
import io.github.fishingnetstudios.ghe.config.ConfigException;
import io.github.fishingnetstudios.ghe.config.ConfigLoader;
import io.github.fishingnetstudios.ghe.config.adapter.GheAdapters;
import io.github.fishingnetstudios.ghe.config.model.dialog.DialogConfig;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Cancel;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition.Submit;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DialogSchemaTest {
  @TempDir Path folder;

  @Test
  void multilinePreservesClientDefaults() throws Exception {
    for (UnaryOperator<String> policy : List.of(NamingPolicy.DEFAULT, NamingPolicy.KEBAB_CASE)) {
      ConfigFactory factory =
          GheAdapters.register(new ConfigFactory.Builder()).useNamingPolicy(policy).build();
      GheAdapters.registerShapes(factory);
      String yaml =
          """
          type: notice
          title: Notes
          inputs:
            - {type: text, key: single, label: Single}
            - {type: text, key: defaults, label: Defaults, multiline: {}}
            - {type: text, key: lines, label: Lines, multiline: {%s: 2}}
            - {type: text, key: height, label: Height, multiline: {height: 80}}
          """
              .formatted(policy.apply("maxLines"));
      List<DialogInput> inputs = roundTrip(factory, yaml).inputs();
      assertFalse(inputs.getFirst().accepts("a\nb"));
      DialogInput.Text defaults = assertInstanceOf(DialogInput.Text.class, inputs.get(1));
      assertEquals(new DialogInput.Multiline(null, null), defaults.multiline());
      org.junit.jupiter.api.Assertions.assertTrue(defaults.accepts("a\nb\nc\nd\ne"));
      assertEquals(
          new DialogInput.Multiline(2, null),
          assertInstanceOf(DialogInput.Text.class, inputs.get(2)).multiline());
      assertEquals(
          new DialogInput.Multiline(null, 80),
          assertInstanceOf(DialogInput.Text.class, inputs.get(3)).multiline());
    }
  }

  @Test
  void confirmationKeysDoNotChangeBooleanValuesOrBypassDuplicateChecks() throws Exception {
    ConfigFactory factory = GheAdapters.register(new ConfigFactory.Builder()).build();
    GheAdapters.registerShapes(factory);
    ConfigLoader loader = new ConfigLoader(factory);
    Path file = folder.resolve("confirmation.yml");
    String yaml =
        """
        type: confirmation
        title: Confirm
        pause: no
        yes: {label: Accept}
        no: {label: Decline}
        """;
    Files.writeString(file, yaml);
    assertFalse(loader.load(file, DialogConfig.class).render().pause());
    Files.writeString(file, yaml + "'yes': {label: Duplicate}\n");
    assertThrows(ConfigException.class, () -> loader.load(file, DialogConfig.class));
  }

  @Test
  void layoutsRoundTripThroughTheDeclaredBase() throws Exception {
    for (UnaryOperator<String> policy : List.of(NamingPolicy.DEFAULT, NamingPolicy.KEBAB_CASE)) {
      ConfigFactory factory =
          GheAdapters.register(new ConfigFactory.Builder()).useNamingPolicy(policy).build();
      GheAdapters.registerShapes(factory);
      String width = policy.apply("buttonWidth");
      String exit = policy.apply("exitAction");
      String close = policy.apply("canCloseWithEscape");
      DialogDefinition confirmation =
          roundTrip(
              factory,
              """
              type: confirmation
              title: Delete
              pause: false
              %s: false
              yes: {label: Delete, action: {type: submit, id: delete}}
              no: {label: Back, action: {type: cancel}}
              """
                  .formatted(close));
      assertFalse(confirmation.pause());
      assertFalse(confirmation.canCloseWithEscape());
      assertEquals(new Submit("delete"), confirmation.actions().getFirst().action());
      assertInstanceOf(Cancel.class, confirmation.actions().getLast().action());
      DialogDefinition notice =
          roundTrip(
              factory,
              """
              type: notice
              title: Hi
              button: {label: Continue}
              body: [{type: plain_message, contents: Welcome}]
              """);
      assertEquals(1, notice.actions().size());
      assertEquals(
          200, assertInstanceOf(DialogDefinition.Message.class, notice.body().getFirst()).width());
      DialogDefinition links =
          roundTrip(
              factory,
              """
              type: server_links
              title: Links
              columns: 1
              %s: 1024
              %s: {label: Back}
              """
                  .formatted(width, exit));
      assertEquals(1024, links.buttonWidth());
      assertEquals(1, links.columns());
      assertEquals(
          "example:menu",
          roundTrip(factory, "type: dialog_list\ntitle: Menu\ndialogs: [example:menu]\n")
              .dialogs()
              .getFirst()
              .asString());
      assertEquals(
          "example:tag",
          roundTrip(factory, "type: dialog_list\ntitle: Menu\ntag: example:tag\n")
              .tag()
              .asString());
      DialogDefinition menu =
          roundTrip(
              factory,
              """
              type: multi_action
              title: Actions
              actions:
                - {label: Website, action: {type: OPEN_URL, url: 'https://example.com'}}
                - {label: Help, action: {type: run_command, command: help}}
                - {label: Suggest, action: {type: suggest_command, command: help}}
                - {label: Copy, action: {type: copy_to_clipboard, value: Hello}}
                - {label: Page, action: {type: change_page, page: 3}}
                - {label: Settings, action: {type: show_dialog, dialog: example:settings}}
                - {label: Say, action: {type: command_template, template: 'say $(name)'}}
                - {label: Event, action: {type: custom, id: example:event, additions: '{count:1}'}}
              """);
      assertEquals(8, menu.actions().size());
      assertEquals(
          "3",
          assertInstanceOf(DialogDefinition.Static.class, menu.actions().get(4).action())
              .value()
              .value());
    }
  }

  private DialogDefinition roundTrip(ConfigFactory factory, String yaml) throws Exception {
    Path file = Files.writeString(folder.resolve("dialog.yml"), yaml);
    DialogConfig model = new ConfigLoader(factory).load(file, DialogConfig.class);
    DialogDefinition screen = model.render();
    SchemalessDictionary dictionary = new SchemalessDictionary();
    factory.getNormalizer().normalizeToDictionary(model, dictionary);
    DialogConfig copy =
        (DialogConfig) factory.getDenormalizer().denormalize(dictionary, DialogConfig.class);
    assertEquals(screen, copy.render());
    return screen;
  }

  @Test
  void reportsTheOffendingSetting() throws Exception {
    ConfigFactory factory =
        GheAdapters.register(new ConfigFactory.Builder())
            .useNamingPolicy(NamingPolicy.KEBAB_CASE)
            .build();
    GheAdapters.registerShapes(factory);
    ConfigLoader loader = new ConfigLoader(factory);
    Map<String, String> invalid =
        Map.ofEntries(
            Map.entry("notice\ncolumns: 2", "columns"),
            Map.entry("notice\nactions: []", "actions"),
            Map.entry(
                "notice\nbody: [{type: plain_message, contents: Hello, height: 10}]",
                "body[0].height"),
            Map.entry(
                "notice\nbody: [{type: item, description-width: 4}]", "body[0].description-width"),
            Map.entry(
                "notice\nbutton: {label: Go, action: {type: open_url, value: x}}",
                "button.action.value"),
            Map.entry(
                "notice\nbutton: {label: Go, action: {type: cancel, id: x}}", "button.action.id"),
            Map.entry(
                "notice\nbutton: {label: Go, action: {type: change_page, page: '2'}}",
                "button.action.page"),
            Map.entry(
                "notice\nbutton: {label: Go, action: {type: change_page, page: 0}}",
                "button.action.page"),
            Map.entry(
                "notice\n"
                    + "button: {label: Go, action: {type: command_template, template:"
                    + " '$(bad-key)'}}",
                "button.action.template"),
            Map.entry("dialog_list\ntag: example:tag\ndialogs: [example:menu]", "tag"),
            Map.entry("dialog_list", "dialogs"),
            Map.entry("confirmation\nyes: {label: OK}", "no"),
            Map.entry("server_links\nbutton-width: 1025", "button-width"),
            Map.entry("multi_action\nactions: []", "actions"));
    for (Map.Entry<String, String> entry : invalid.entrySet()) {
      Path file =
          Files.writeString(
              folder.resolve("invalid.yml"), "title: Test\ntype: " + entry.getKey() + "\n");
      ConfigException error =
          assertThrows(
              ConfigException.class, () -> loader.load(file, DialogConfig.class), entry.getKey());
      assertEquals(entry.getValue(), error.propertyPath(), entry.getKey());
    }
  }
}
