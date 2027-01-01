package io.github.fishingnetstudios.ghe.interaction;

import static org.junit.jupiter.api.Assertions.*;

import io.github.fishingnetstudios.ghe.interaction.dialog.DialogDefinition;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogForm;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogInput;
import io.github.fishingnetstudios.ghe.interaction.dialog.DialogResponse;
import io.github.fishingnetstudios.ghe.interaction.dialog.Dialogs;
import io.github.fishingnetstudios.ghe.interaction.dialog.internal.DialogBackend;
import io.github.fishingnetstudios.ghe.interaction.internal.SharedViewers;
import io.github.fishingnetstudios.ghe.interaction.menu.Menu;
import io.github.fishingnetstudios.ghe.interaction.menu.MenuSession;
import io.github.fishingnetstudios.ghe.interaction.menu.MenuSession.Address;
import io.github.fishingnetstudios.ghe.interaction.menu.Metadata;
import io.github.fishingnetstudios.ghe.interaction.menu.Region;
import io.github.fishingnetstudios.ghe.interaction.text.BookPrompt;
import io.github.fishingnetstudios.ghe.interaction.text.ChatPrompt;
import io.github.fishingnetstudios.ghe.interaction.text.CommandPrompt;
import io.github.fishingnetstudios.ghe.interaction.text.SignPrompt;
import io.github.fishingnetstudios.ghe.interaction.text.TextPromptSelector;
import io.papermc.paper.chat.ChatRenderer;
import io.papermc.paper.event.player.AsyncChatEvent;
import io.papermc.paper.threadedregions.scheduler.EntityScheduler;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import java.lang.reflect.Proxy;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.logging.Logger;
import net.kyori.adventure.chat.SignedMessage;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.Server;
import org.bukkit.damage.DamageSource;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.junit.jupiter.api.Test;

class InteractionServiceTest {
  private final ArrayDeque<Runnable> tasks = new ArrayDeque<>();
  private int registrations;
  private int tick;
  private boolean rejectScheduling;
  private boolean online = true;
  private int inventoryOpens;
  private int inventoryCloses;
  private InteractionService events;
  private boolean rejectOpen;
  private int cancellations;
  private Inventory top;
  private InventoryView view;
  private PlayerInventory storage;
  private ItemStack cursor;
  private Component message;
  private final ItemStack[] displayed = new ItemStack[9];

  private static <T> T proxy(Class<T> type, BiFunction<String, Object[], Object> calls) {
    return type.cast(
        Proxy.newProxyInstance(
            type.getClassLoader(),
            new Class<?>[] {type},
            (self, method, args) ->
                switch (method.getName()) {
                  case "hashCode" -> System.identityHashCode(self);
                  case "equals" -> self == args[0];
                  case "toString" -> type.getSimpleName();
                  default -> calls.apply(method.getName(), args);
                }));
  }

  @Test
  void standaloneHostsClaimBeforeFlowCreationAndReleaseOnClose() {
    SharedViewers.enable();
    try (InteractionService first = start();
        InteractionService second = start()) {
      Player player = viewer();
      List<InvocationResult<String>> results = new ArrayList<>();
      Flow<String, String> idle = (viewer, input) -> Session.of(step -> {});
      Flow<String, String> opening =
          (viewer, input) -> {
            second.open(viewer, idle, input, results::add);
            return Session.of(step -> {});
          };
      first.open(player, opening, "", ignored -> fail());
      second.open(player, idle, "", results::add);
      InvocationResult<String> busy =
          new InvocationResult.Interrupted<>(InterruptionReason.STACK_OCCUPIED);
      assertEquals(List.of(busy, busy), results);
      Player other = viewer();
      second.open(other, idle, "", ignored -> fail());
      first.close();
      second.open(player, idle, "", ignored -> fail());
      assertNotNull(second.current(player));
      assertNotNull(second.current(other));
    } finally {
      SharedViewers.disable();
    }
  }

  private InteractionService start() {
    return new InteractionService(plugin());
  }

  private Plugin plugin() {
    PluginManager manager =
        proxy(
            PluginManager.class,
            (method, args) -> {
              if (method.equals("registerEvents")) registrations++;
              if (method.equals("registerEvent") && args[0] == Click.class) {
                if (rejectDialogListener) throw new IllegalStateException("listener rejected");
                dialogEvents = (org.bukkit.plugin.EventExecutor) args[3];
                dialogRegistrations++;
              }
              return null;
            });
    Server server =
        proxy(
            Server.class,
            (method, args) ->
                switch (method) {
                  case "getMinecraftVersion" -> "1.21.4";
                  case "isPrimaryThread" -> true;
                  case "getCurrentTick" -> tick;
                  case "getPluginManager" -> manager;
                  case "createInventory" -> {
                    Object holder = args[0];
                    Inventory created =
                        proxy(
                            Inventory.class,
                            (name, values) ->
                                switch (name) {
                                  case "getHolder" -> holder;
                                  case "getSize" -> displayed.length;
                                  case "setItem" ->
                                      displayed[(int) values[0]] = (ItemStack) values[1];
                                  default -> null;
                                });
                    yield created;
                  }
                  default -> null;
                });
    return proxy(
        Plugin.class,
        (method, args) ->
            switch (method) {
              case "getServer" -> server;
              case "isEnabled" -> true;
              case "getLogger" -> Logger.getAnonymousLogger();
              default -> null;
            });
  }

  private org.bukkit.plugin.EventExecutor dialogEvents;
  private boolean rejectDialogListener;
  private boolean failDialogSend;
  private int dialogSends;
  private int dialogRegistrations;
  private Key submitKey;
  private Key cancelKey;
  private final List<Map<String, Object>> drafts = new ArrayList<>();
  private final List<Component> feedback = new ArrayList<>();

  private static class Click extends org.bukkit.event.Event {
    final Key id;
    final Player player;
    final Map<String, Object> values;

    Click(Key id, Player player, Map<String, Object> values) {
      this.id = id;
      this.player = player;
      this.values = values;
    }

    @Override
    public org.bukkit.event.HandlerList getHandlers() {
      throw new UnsupportedOperationException();
    }
  }

  @SuppressWarnings("unchecked")
  private DialogBackend backend() {
    return proxy(
        DialogBackend.class,
        (method, args) ->
            switch (method) {
              case "managed" -> true;
              case "event" -> Click.class;
              case "key" -> ((Click) args[0]).id;
              case "player" -> ((Click) args[0]).player;
              case "view" -> ((Click) args[0]).values;
              case "values" -> args[0];
              case "render" -> {
                Function<DialogDefinition.Action, Key> route =
                    (Function<DialogDefinition.Action, Key>) args[3];
                DialogDefinition screen = (DialogDefinition) args[0];
                for (DialogDefinition.Button button : screen.actions()) {
                  if (button.action() instanceof DialogDefinition.Submit submit) {
                    submitKey = route.apply(submit);
                  }
                }
                if (screen.exitAction() != null
                    && screen.exitAction().action() instanceof DialogDefinition.Cancel cancel) {
                  cancelKey = route.apply(cancel);
                }
                drafts.add((Map<String, Object>) args[1]);
                feedback.add((Component) args[2]);
                yield args[0];
              }
              case "validate" -> null;
              case "show" -> {
                dialogSends++;
                if (failDialogSend) throw new NoSuchMethodError("showDialog");
                assertNull(top, "Must close suspended view before showing");
                yield null;
              }
              default -> throw new AssertionError("Unexpected dialog operation " + method);
            });
  }

  private DialogDefinition form() {
    return DialogDefinition.builder(DialogDefinition.Type.MULTI_ACTION, Component.text("Name"))
        .input(new DialogInput.Text("name", Component.text("Name"), 200, true, "", 32, null))
        .button(DialogDefinition.Button.submit(Component.text("Save"), "save"))
        .exit(DialogDefinition.Button.cancel(Component.text("Cancel")))
        .build();
  }

  @Test
  void managedDialogsNeedACompletionPath() {
    try (InteractionService service = new InteractionService(plugin(), 16, this::backend)) {
      DialogDefinition.Builder notice =
          DialogDefinition.builder(DialogDefinition.Type.NOTICE, Component.text("Info"));
      assertThrows(IllegalArgumentException.class, () -> service.dialogs().bind(notice.build()));
      assertThrows(IllegalArgumentException.class, () -> service.dialogs().show(viewer(), form()));
      assertEquals(0, dialogSends);
      service.dialogs().show(viewer(), notice.build());
      assertEquals(1, dialogSends);
      service.dialogs().bind(notice.timeout(40).build());
      service
          .dialogs()
          .bind(
              DialogDefinition.builder(DialogDefinition.Type.SERVER_LINKS, Component.text("Links"))
                  .exit(DialogDefinition.Button.cancel(Component.text("Back")))
                  .build());
    }
  }

  @Test
  void failedDialogInitializationLeavesOtherInteractionsAvailable() {
    try (InteractionService service =
        new InteractionService(
            plugin(),
            16,
            () -> {
              throw new NoClassDefFoundError("missing dialog");
            })) {
      assertFalse(service.dialogs().canShow());
      assertThrows(IllegalArgumentException.class, () -> service.dialogs().bind(form()));
      assertEquals(1, registrations);
    }
    rejectDialogListener = true;
    try (InteractionService service = new InteractionService(plugin(), 16, this::backend)) {
      assertFalse(service.dialogs().supported());
      assertEquals(2, registrations);
      service.invalidate();
      assertFalse(service.dialogs().canShow());
    }
  }

  @Test
  void brokenSendDisablesOnlyDialogAndNeverRetries() {
    try (InteractionService service = new InteractionService(plugin(), 16, this::backend)) {
      DialogForm<DialogResponse> bound = service.dialogs().bind(form());
      Player unrelated = viewer();
      Flow<String, String> idle = (player, input) -> Session.of(step -> {});
      service.open(unrelated, idle, "", ignored -> fail());
      Player first = viewer();
      service.open(first, (Player player, String input) -> bound.session(), "", ignored -> fail());
      assertNotNull(service.current(first));
      failDialogSend = true;
      Player second = viewer();
      assertThrows(IllegalStateException.class, () -> service.dialogs().show(second, new Object()));
      assertFalse(service.dialogs().canShow());
      assertNull(service.current(first));
      assertNotNull(service.current(unrelated));
      assertEquals(2, dialogSends);
      assertThrows(
          IllegalArgumentException.class, () -> service.dialogs().show(second, new Object()));
      assertEquals(2, dialogSends);
    }
  }

  @Test
  void dialogRetryRotatesRoutesAndReturnsToMenu() throws Exception {
    try (InteractionService service = new InteractionService(plugin(), 16, this::backend)) {
      events = service;
      Player player = menuViewer();
      MenuSession<String> parent = screen();
      List<InvocationResult<String>> results = new ArrayList<>();
      DialogForm<String> form =
          service
              .dialogs()
              .bind(form())
              .onSubmit((reply, decision) -> {
                if (reply.text("name").equals("taken")) decision.retry(Component.text("Duplicate"));
                else decision.submit(Transition.complete(reply.text("name")));
              });
      service.open(player, (p, input) -> parent, "", result -> fail());
      Flow<String, String> child = (p, input) -> form.session();
      parent.submit(
          Transition.push(
              child,
              "",
              true,
              result -> {
                results.add(result);
                return Transition.resume();
              }));
      tasks.remove().run();
      assertEquals(1, inventoryCloses);
      assertEquals(1, dialogRegistrations);
      Key old = submitKey;
      dialogEvents.execute(service, new Click(old, viewer(), Map.of("name", "wrong")));
      assertTrue(tasks.isEmpty());
      tick += 12000;
      dialogEvents.execute(service, new Click(old, player, Map.of("name", "taken")));
      dialogEvents.execute(service, new Click(old, player, Map.of("name", "duplicate")));
      tasks.remove().run();
      assertEquals(List.of(Map.of(), Map.of("name", "taken")), drafts);
      assertEquals(Component.text("Duplicate"), feedback.getLast());
      assertNotEquals(old, submitKey);
      dialogEvents.execute(service, new Click(old, player, Map.of("name", "stale")));
      assertTrue(tasks.isEmpty());
      dialogEvents.execute(service, new Click(submitKey, player, Map.of("name", "new")));
      tasks.remove().run();
      assertEquals(List.of(new InvocationResult.Success<>("new")), results);
      assertTrue(parent.active(2));
      assertEquals(1, dialogRegistrations);
    }
  }

  @Test
  void dialogCancellationAndMalformedAndLateSubmissions() throws Exception {
    try (InteractionService service = new InteractionService(plugin(), 16, this::backend)) {
      Player p = viewer();
      List<InvocationResult<String>> results = new ArrayList<>();
      CompletableFuture<String> pending = new CompletableFuture<>();
      DialogForm<String> form =
          service
              .dialogs()
              .bind(form())
              .onSubmit((reply, d) ->
                  d.await(pending, (value, next) -> next.submit(Transition.complete(value))));
      Flow<String, String> flow = (player, input) -> form.session();
      service.open(p, flow, "", results::add);
      dialogEvents.execute(service, new Click(cancelKey, p, Map.of()));
      tasks.remove().run();
      service.open(p, flow, "", results::add);
      dialogEvents.execute(service, new Click(submitKey, p, Map.of("name", false)));
      tasks.remove().run();
      service.open(p, flow, "", results::add);
      dialogEvents.execute(service, new Click(submitKey, p, Map.of("name", "valid")));
      service.invalidate();
      pending.complete("late");
      while (!tasks.isEmpty()) tasks.remove().run();
      assertEquals(
          List.of(
              new InvocationResult.Cancelled<>(),
              new InvocationResult.Interrupted<>(InterruptionReason.INVALID_DIALOG_RESPONSE)),
          results);
      assertNull(service.current(p));
      assertEquals(0, cancellations);
    }
  }

  @Test
  void importedDialogRejectsWrongPlayerAndStaleCallbacks() {
    try (InteractionService service = new InteractionService(plugin(), 16, this::backend)) {
      Player p = viewer();
      List<InvocationResult<String>> results = new ArrayList<>();
      List<Dialogs.Reply<String>> replies = new ArrayList<>();
      List<String> cleanup = new ArrayList<>();
      Flow<String, String> flow =
          (player, input) ->
              service
                  .dialogs()
                  .hosted(
                      reply -> {
                        replies.add(reply);
                        reply.onClose(() -> cleanup.add(input));
                        return new Object();
                      },
                      20);
      service.dialogs().show(p, new Object());
      service.open(p, flow, "first", results::add);
      assertThrows(IllegalStateException.class, () -> service.dialogs().show(p, new Object()));
      service.end(p);
      service.open(p, flow, "second", results::add);
      replies.getFirst().complete(p, "old");
      replies.getLast().complete(viewer(), "foreign");
      replies.getLast().complete(p, "ok");
      replies.getLast().cancel(p);
      tasks.remove().run();
      assertEquals(List.of(new InvocationResult.Success<>("ok")), results);
      assertEquals(List.of("first", "second"), cleanup);
      assertEquals(2, cancellations);
    }
  }

  private Player viewer() {
    UUID id = UUID.randomUUID();
    EntityScheduler scheduler =
        proxy(
            EntityScheduler.class,
            (method, args) -> {
              if (method.equals("execute"))
                return !rejectScheduling
                    && tasks.add(() -> {
                      tick++;
                      ((Runnable) args[1]).run();
                    });
              return proxy(
                  ScheduledTask.class,
                  (name, values) -> {
                    if (name.equals("cancel")) cancellations++;
                    return null;
                  });
            });
    return proxy(
        Player.class,
        (method, args) ->
            switch (method) {
              case "getScheduler" -> scheduler;
              case "sendMessage" -> message = (Component) args[0];
              case "getOpenInventory" -> view;
              case "openInventory" -> {
                inventoryOpens++;
                if (events != null && top != null)
                  events.onClose(
                      new InventoryCloseEvent(view, InventoryCloseEvent.Reason.OPEN_NEW));
                if (rejectOpen) {
                  rejectOpen = false;
                  yield null;
                }
                top = (Inventory) args[0];
                if (events != null) events.onOpen(new InventoryOpenEvent(view));
                yield view;
              }
              case "closeInventory" -> {
                inventoryCloses++;
                if (events != null && top != null)
                  events.onClose(new InventoryCloseEvent(view, InventoryCloseEvent.Reason.PLUGIN));
                top = null;
                yield null;
              }
              case "getInventory" -> storage;
              case "getUniqueId" -> id;
              case "isOnline" -> online;
              default -> null;
            });
  }

  @Test
  void commandFallbackAcceptsOnlyOneReplyFromTheCorrectPlayer() {
    try (InteractionService service = start()) {
      TextPromptSelector prompt =
          new TextPromptSelector(
              List.of(
                  new SignPrompt(List.of(), 0, 32, 200),
                  new CommandPrompt(List.of(Component.text("Reply")), 32, 200)));
      assertInstanceOf(
          SignPromptSession.class, prompt.bind(service, null, player -> null).start(viewer(), ""));
      assertThrows(IllegalArgumentException.class, () -> prompt.bind(service, null));
      Flow<String, String> names = prompt.bind(service, "/pets reply");
      List<InvocationResult<String>> results = new ArrayList<>();
      Player player = viewer();
      service.open(player, names, "", results::add);
      String token = message.clickEvent().value().split(" ")[2];
      assertTrue(token.matches("[A-Za-z0-9_-]{8}"));
      assertFalse(service.reply(viewer(), token, "Wrong player"));
      assertFalse(service.reply(player, "unknown", "Stale"));
      assertTrue(service.reply(player, token, "Buddy"));
      assertFalse(service.reply(player, token, "Twice"));
      tasks.remove().run();
      assertEquals(List.of(new InvocationResult.Success<>("Buddy")), results);
      service.open(player, names, "", results::add);
      assertFalse(service.reply(player, token, "Previous opening"));
      assertEquals(1, results.size());
    }
  }

  @Test
  void commandFitsExactlyAtTheClientLimitAndPreservesInitialText() {
    try (InteractionService service = start()) {
      String route = "/warpspet reply";
      String initial = "x".repeat(229) + "\uD83D\uDC36";
      CommandPrompt command = new CommandPrompt(List.of(Component.text("Reply")), 231, 200);
      TextPromptSelector selector =
          new TextPromptSelector(List.of(command, new ChatPrompt(List.of(), 231, 200)));
      service.open(viewer(), selector.bind(service, route), initial, ignored -> {});
      String suggestion = message.clickEvent().value();
      assertEquals(256, suggestion.length());
      assertTrue(suggestion.startsWith(route + " "));
      assertTrue(suggestion.endsWith(" " + initial));
    }
  }

  @Test
  void oversizedCommandSkipsToTheFirstUsableAlternativeAtBindTime() {
    try (InteractionService service = start()) {
      String route = "/warpspet reply";
      CommandPrompt large = new CommandPrompt(List.of(), 232, 200);
      CommandPrompt small = new CommandPrompt(List.of(), 231, 200);
      ChatPrompt chat = new ChatPrompt(List.of(), 232, 200);
      BookPrompt book = new BookPrompt(Component.empty(), List.of(), 232, 200);
      TextPromptSelector choices = new TextPromptSelector(List.of(large, small, chat, book));
      assertInstanceOf(
          CommandPromptSession.class, choices.bind(service, route).start(viewer(), ""));
      assertInstanceOf(
          ChatPromptSession.class, choices.bind(service, route + "s").start(viewer(), ""));
      assertInstanceOf(ChatPromptSession.class, choices.bind(service, null).start(viewer(), ""));
      assertThrows(IllegalArgumentException.class, () -> choices.bind(service, "missingSlash"));
      IllegalArgumentException failure =
          assertThrows(
              IllegalArgumentException.class,
              () -> new TextPromptSelector(List.of(large)).bind(service, route));
      assertTrue(failure.getMessage().contains("231"), failure.getMessage());
    }
  }

  private AsyncChatEvent chat(Player player, String value) {
    Component message = Component.text(value);
    return new AsyncChatEvent(
        true,
        player,
        Set.of(),
        ChatRenderer.defaultRenderer(),
        message,
        message,
        SignedMessage.system(value, message));
  }

  @Test
  void endingChatPromptRemovesCaptureAndActiveLookup() {
    try (InteractionService service = start()) {
      Player player = viewer();
      Flow<String, String> flow =
          new TextPromptSelector(List.of(new ChatPrompt(List.of(), 32, 200))).bind(service, null);
      service.open(player, flow, "", ignored -> fail("Forced end invoked completion"));
      assertInstanceOf(ChatPromptSession.class, TextPromptSession.activeFor(service, player));
      service.end(player);
      assertNull(TextPromptSession.activeFor(service, player));
      AsyncChatEvent event = chat(player, "ordinary chat");
      service.onChat(event);
      assertFalse(event.isCancelled());
    }
  }

  @Test
  void chatCaptureIsSingleUseAndStaleDeliveryCannotAnswerANewPrompt() {
    try (InteractionService service = start()) {
      Player player = viewer();
      Flow<String, String> flow =
          new TextPromptSelector(List.of(new ChatPrompt(List.of(), 32, 200))).bind(service, null);
      List<InvocationResult<String>> results = new ArrayList<>();
      service.open(player, flow, "", results::add);
      AsyncChatEvent first = chat(player, "old");
      service.onChat(first);
      assertTrue(first.isCancelled());
      AsyncChatEvent second = chat(player, "ignored");
      service.onChat(second);
      assertFalse(second.isCancelled());
      service.invalidate();
      service.open(player, flow, "", results::add);
      tasks.remove().run();
      assertTrue(results.isEmpty());
      service.onChat(chat(player, "new"));
      tasks.remove().run();
      tasks.remove().run();
      assertEquals(List.of(new InvocationResult.Success<>("new")), results);
    }
  }

  @Test
  void fullHotbarInterruptsWithoutTryingTheNextPrompt() {
    try (InteractionService service = start()) {
      storage = proxy(PlayerInventory.class, (name, args) -> name.equals("firstEmpty") ? 9 : null);
      TextPromptSelector selector =
          new TextPromptSelector(
              List.of(
                  new BookPrompt(Component.text("Story"), List.of(), 64, 200),
                  new CommandPrompt(List.of(Component.text("Reply")), 32, 200)));
      List<InvocationResult<String>> results = new ArrayList<>();
      service.open(viewer(), selector.bind(service, "/reply"), "", results::add);
      tasks.remove().run();
      assertEquals(
          List.of(new InvocationResult.Interrupted<>(InterruptionReason.NO_FREE_HOTBAR_SLOT)),
          results);
      assertNull(message);
    }
  }

  @Test
  void lazyFailureRetryAndSupersededPagePreserveLatestMapping() {
    try (InteractionService service = start()) {
      Player player = viewer();
      view =
          proxy(
              InventoryView.class,
              (name, args) ->
                  switch (name) {
                    case "getTopInventory" -> top;
                    case "getPlayer" -> player;
                    case "convertSlot" -> args[0];
                    default -> null;
                  });
      List<CompletableFuture<Region.Page>> requests = new ArrayList<>();
      List<Throwable> failures = new ArrayList<>();
      Region source =
          Region.lazy(
                  true,
                  100,
                  query -> {
                    CompletableFuture<Region.Page> future = new CompletableFuture<>();
                    requests.add(future);
                    return future;
                  })
              .loadingItem(frame -> new Stack(7));
      MenuSession<String> session =
          Menu.<String>builder(Component.empty(), "CNN......")
              .cell(
                  'C',
                  new Menu.Cell(p -> new Stack(1), null, Metadata.EMPTY, null, "pets:list", null))
              .cell(
                  'N',
                  new Menu.Cell(
                      p -> new Stack(2), "ghe:next-page", Metadata.EMPTY, null, null, null))
              .region("pets:list", source)
              .onFailure(failures::add)
              .build()
              .session();
      service.open(player, (p, input) -> session, "", ignored -> fail());
      assertEquals(7, displayed[1].getAmount());
      assertEquals(7, displayed[2].getAmount());
      requests.getFirst().completeExceptionally(new IllegalStateException());
      tasks.remove().run();
      assertNull(session.address(0));
      assertEquals(1, displayed[0].getAmount());
      assertEquals(2, displayed[1].getAmount());
      session.refresh("pets:list");
      Region.Entry first = new Region.Entry("first", p -> new Stack(4), Metadata.EMPTY);
      assertThrows(IllegalArgumentException.class, () -> session.removeEntry("pets:list", 0));
      assertThrows(IllegalArgumentException.class, () -> session.removeEntry(new Address.Fixed(0)));
      assertThrows(
          IllegalArgumentException.class, () -> session.removeEntry("pets:missing", "first"));
      assertEquals(2, requests.size());
      requests.getLast().complete(new Region.Page(List.of(first), true));
      tasks.remove().run();
      click(service, 1);
      click(service, 2);
      assertEquals(3, requests.size());
      requests.getLast().completeExceptionally(new IllegalArgumentException());
      tasks.remove().run();
      assertEquals(new Address.Keyed("pets:list", "first"), session.address(0));
      assertEquals(0, session.page("pets:list"));
      assertEquals(2, failures.size());
      click(service, 2);
      session.refresh("pets:list");
      requests.get(3).complete(new Region.Page(List.of(), false));
      tasks.remove().run();
      assertEquals(7, displayed[2].getAmount());
      assertEquals(new Address.Keyed("pets:list", "first"), session.address(0));
      service.invalidate();
      requests.getLast().complete(new Region.Page(List.of(), false));
      tasks.remove().run();
      assertEquals(10, cancellations);
      assertEquals(2, failures.size());
    }
  }

  @Test
  void lazyRemovalUsesExactIdentityAndRejectsMismatchesBeforeMutation() {
    for (boolean keyed : List.of(false, true)) {
      try (InteractionService service = start()) {
        Player player = menuViewer();
        List<Address> removed = new ArrayList<>();
        Region.Entry entry = new Region.Entry("01", p -> null, Metadata.EMPTY);
        Region source =
            Region.lazy(
                    keyed,
                    100,
                    query ->
                        CompletableFuture.completedFuture(new Region.Page(List.of(entry), false)))
                .loadingItem(frame -> new Stack(1));
        MenuSession<String> session =
            Menu.<String>builder(Component.empty(), "L........")
                .cell(
                    'L',
                    new Menu.Cell(
                        p -> null,
                        null,
                        Metadata.EMPTY,
                        new Menu.Rules(true, true, 64, item -> true),
                        "pets:list",
                        null))
                .region("pets:list", source)
                .recovery((p, address, stack) -> removed.add(address), (p, address, stack) -> false)
                .build()
                .session();
        Address expected =
            keyed ? new Address.Keyed("pets:list", "01") : new Address.Positional("pets:list", 0);
        assertThrows(IllegalStateException.class, () -> session.removeEntry(expected));
        service.open(player, (p, input) -> session, "", ignored -> fail());
        tasks.remove().run();
        Address saved = session.address(0);
        assertEquals(expected, saved);
        session.deposit(0, new Stack(1));
        if (keyed)
          assertThrows(IllegalArgumentException.class, () -> session.removeEntry("pets:list", 1));
        else
          assertThrows(IllegalArgumentException.class, () -> session.removeEntry("pets:list", "0"));
        assertEquals(saved, session.address(0));
        assertTrue(tasks.isEmpty());
        assertTrue(removed.isEmpty());
        session.removeEntry(saved);
        assertNull(session.foreground(saved));
        tasks.remove().run();
        session.deposit(0, new Stack(2));
        if (keyed) session.removeEntry("pets:list", "01");
        else session.removeEntry("pets:list", 0);
        tasks.remove().run();
        assertEquals(List.of(expected, expected), removed);
      }
    }
  }

  private Player menuViewer() {
    Player player = viewer();
    view =
        proxy(
            InventoryView.class,
            (name, args) ->
                switch (name) {
                  case "getTopInventory" -> top;
                  case "getPlayer" -> player;
                  case "convertSlot" -> args[0];
                  case "getCursor" -> cursor;
                  case "setCursor" -> cursor = (ItemStack) args[0];
                  default -> null;
                });
    return player;
  }

  @Test
  void filterResetsLazyPageAndDiscardsOldResultsWithoutReopening() {
    try (InteractionService service = start()) {
      Player player = menuViewer();
      List<Integer> pages = new ArrayList<>();
      List<CompletableFuture<Region.Page>> loads = new ArrayList<>();
      Region source =
          Region.lazy(
                  true,
                  100,
                  request -> {
                    pages.add(request.page());
                    loads.add(new CompletableFuture<>());
                    return loads.getLast();
                  })
              .loadingItem(frame -> new Stack(7));
      MenuSession<String> menu =
          Menu.<String>builder(Component.empty(), "EN.......")
              .cell('E', new Menu.Cell(p -> null, null, Metadata.EMPTY, null, "warps:sounds", null))
              .button('N', new Stack(2), "ghe:next-page")
              .region("warps:sounds", source)
              .build()
              .session();
      service.open(player, (p, input) -> menu, "", ignored -> fail());
      Region.Page page =
          new Region.Page(
              List.of(new Region.Entry("sound", p -> new Stack(4), Metadata.EMPTY)), true);
      loads.getLast().complete(page);
      tasks.remove().run();
      click(service, 1);
      loads.getLast().complete(page);
      tasks.remove().run();
      assertEquals(1, menu.page("warps:sounds"));
      menu.refresh("warps:sounds");
      menu.refreshFromStart("warps:sounds");
      assertNull(menu.address(0));
      loads.getLast().complete(new Region.Page(page.entries(), false));
      tasks.remove().run();
      assertEquals(0, menu.page("warps:sounds"));
      assertNotNull(menu.address(0));
      menu.refreshFromStart("warps:sounds");
      loads.getLast().complete(new Region.Page(List.of(), false));
      tasks.remove().run();
      loads.get(2).complete(page);
      tasks.remove().run();
      assertNull(menu.address(0));
      assertEquals(List.of(0, 1, 1, 0, 0), pages);
      assertEquals(1, inventoryOpens);
      assertEquals(0, inventoryCloses);
    }
  }

  private MenuSession<String> screen() {
    return Menu.<String>builder(Component.empty(), ".........").build().session();
  }

  @Test
  void switchBackAndReplaceKeepInventoryModeUntilRootEnds() {
    try (InteractionService service = start()) {
      events = service;
      Player player = menuViewer();
      MenuSession<String> parent = screen(), child = screen(), replacement = screen();
      service.open(player, (p, input) -> parent, "", result -> assertEquals(1, inventoryCloses));
      parent.submit(Transition.push((p, input) -> child, "", true, result -> Transition.resume()));
      tasks.remove().run();
      assertSame(child.getInventory(), top);
      assertEquals(0, inventoryCloses);
      child.submit(Transition.cancel());
      tasks.remove().run();
      assertSame(parent.getInventory(), top);
      assertTrue(parent.active(2));
      parent.submit(Transition.replace(replacement));
      tasks.remove().run();
      assertSame(replacement.getInventory(), top);
      assertEquals(4, inventoryOpens);
      assertEquals(0, inventoryCloses);
      replacement.submit(Transition.complete("ok"));
      tasks.remove().run();
      assertEquals(1, inventoryCloses);
      assertNull(top);
    }
  }

  @Test
  void rejectedChildResumesOnceAndExternalSwitchEndsStack() {
    try (InteractionService service = start()) {
      events = service;
      Player player = menuViewer();
      MenuSession<String> parent = screen();
      List<InvocationResult<String>> results = new ArrayList<>();
      service.open(player, (p, input) -> parent, "", result -> fail());
      rejectOpen = true;
      parent.submit(
          Transition.push(
              (p, input) -> screen(),
              "",
              true,
              result -> {
                results.add(result);
                return Transition.resume();
              }));
      tasks.remove().run();
      tasks.remove().run();
      assertEquals(
          List.of(new InvocationResult.Interrupted<>(InterruptionReason.OPEN_REJECTED)), results);
      assertTrue(parent.active(2));
      service.onClose(new InventoryCloseEvent(view, InventoryCloseEvent.Reason.OPEN_NEW));
      assertNull(service.current(player));
      assertEquals(0, inventoryCloses);
    }
  }

  @Test
  void immediateRoutingKeepsOutgoingViewInertUntilNextMenu() {
    try (InteractionService service = start()) {
      events = service;
      Player player = menuViewer();
      MenuSession<String> parent = screen(), child = screen();
      service.open(player, (p, input) -> parent, "", result -> fail());
      parent.submit(Transition.replace(Session.of(step -> step.submit(Transition.replace(child)))));
      tasks.remove().run();
      assertSame(parent.getInventory(), top);
      click(service, 0);
      assertEquals(0, inventoryCloses);
      tasks.remove().run();
      assertSame(child.getInventory(), top);
      assertEquals(0, inventoryCloses);
      child.submit(Transition.replace(Session.of(step -> {})));
      tasks.remove().run();
      assertEquals(1, inventoryCloses);
      assertNull(top);
    }
  }

  @Test
  void escapeCancelsOnlyChildAndDoesNotCloseAgain() {
    try (InteractionService service = start()) {
      events = service;
      Player player = menuViewer();
      MenuSession<String> parent = screen(), child = screen();
      service.open(player, (p, input) -> parent, "", result -> fail());
      parent.submit(
          Transition.push(
              (p, input) -> child,
              "",
              true,
              result -> {
                assertInstanceOf(InvocationResult.Cancelled.class, result);
                return Transition.resume();
              }));
      tasks.remove().run();
      service.onClose(new InventoryCloseEvent(view, InventoryCloseEvent.Reason.PLAYER));
      top = null;
      tasks.remove().run();
      assertTrue(parent.active(2));
      assertEquals(0, inventoryCloses);
    }
  }

  @Test
  void bulkRemovalAndCloseRecoverHiddenDepositsInNaturalOrder() {
    try (InteractionService service = start()) {
      Player player = menuViewer();
      List<Address> removed = new ArrayList<>();
      List<Address> overflow = new ArrayList<>();
      List<Integer> returned = new ArrayList<>();
      storage =
          proxy(
              PlayerInventory.class,
              (name, args) -> {
                assertEquals("addItem", name);
                ItemStack stack = ((ItemStack[]) args[0])[0];
                returned.add(stack.getAmount());
                HashMap<Integer, ItemStack> rest = new HashMap<>();
                if (returned.size() > 1) rest.put(0, stack);
                return rest;
              });
      Menu.Rules rules = new Menu.Rules(true, true, 64, item -> true);
      Region.Entry z = new Region.Entry("z", p -> null, Metadata.EMPTY);
      Region.Entry a = new Region.Entry("a", p -> null, Metadata.EMPTY);
      MenuSession<String> session =
          Menu.<String>builder(Component.empty(), "KKF.F....")
              .cell('K', new Menu.Cell(p -> null, null, Metadata.EMPTY, rules, "pets:list", null))
              .cell('F', new Menu.Cell(p -> null, null, Metadata.EMPTY, rules, null, null))
              .region("pets:list", Region.eager(true, p -> List.of(z, a)))
              .recovery(
                  (p, address, stack) -> removed.add(address),
                  (p, address, stack) -> overflow.add(address))
              .build()
              .session();
      service.open(player, (p, input) -> session, "", ignored -> fail());
      Address first = session.address(1);
      Address last = session.address(0);
      session.background(first, new Stack(1));
      session.deposit(0, new Stack(6));
      session.deposit(1, new Stack(5));
      session.filter("pets:list", entry -> false);
      assertTrue(removed.isEmpty());
      session.edit("pets:list", List::clear);
      assertEquals(List.of(first, last), removed);
      session.edit("pets:list", entries -> entries.addAll(List.of(z, a)));
      session.filter("pets:list", entry -> true);
      session.deposit(0, new Stack(6));
      session.deposit(1, new Stack(5));
      session.deposit(4, new Stack(4));
      session.deposit(2, new Stack(2));
      session.filter("pets:list", entry -> false);
      service.end(player);
      service.end(player);
      assertEquals(List.of(2, 4, 5, 6), returned);
      assertEquals(List.of(new Address.Fixed(4), first, last), overflow);
    }
  }

  @Test
  void identicalBackgroundNeverPaysOutAndRecoveryOnlyReceivesRemainder() {
    try (InteractionService service = start()) {
      Player player = viewer();
      view =
          proxy(
              InventoryView.class,
              (name, values) ->
                  switch (name) {
                    case "getTopInventory" -> top;
                    case "getPlayer" -> player;
                    case "convertSlot" -> values[0];
                    case "getCursor" -> cursor;
                    case "setCursor" -> cursor = (ItemStack) values[0];
                    default -> null;
                  });
      storage =
          proxy(
              PlayerInventory.class,
              (name, args) -> {
                assertEquals("addItem", name);
                assertEquals(4, ((ItemStack[]) args[0])[0].getAmount());
                return new java.util.HashMap<>(java.util.Map.of(0, new Stack(1)));
              });
      List<Integer> overflow = new ArrayList<>();
      List<String> order = new ArrayList<>();
      Menu<String> menu =
          Menu.<String>builder(Component.empty(), "SS.......")
              .cell(
                  'S',
                  new Menu.Cell(
                      p -> new Stack(4),
                      "pets:store",
                      Metadata.EMPTY,
                      new Menu.Rules(true, true, 4, item -> true),
                      null,
                      null))
              .slot(
                  1,
                  click -> {
                    order.add("slot");
                    return Menu.Decision.stay();
                  })
              .action(
                  "pets:store",
                  click -> {
                    order.add("action");
                    return Menu.Decision.pass();
                  })
              .onClick(click -> {
                order.add("menu");
                return Menu.Decision.pass();
              })
              .recovery(
                  (p, address, item) -> false, (p, address, item) -> overflow.add(item.getAmount()))
              .build();
      MenuSession<String> session = menu.session();
      service.open(player, (p, input) -> session, "", ignored -> fail());
      cursor = new Stack(6);
      click(service, 1);
      assertEquals(6, cursor.getAmount());
      click(service, 0);
      assertEquals(List.of("slot", "action", "menu"), order);
      assertEquals(2, cursor.getAmount());
      assertEquals(4, displayed[0].getAmount());
      assertEquals(4, displayed[1].getAmount());
      assertNull(session.foreground(session.address(1)));
      assertEquals(4, session.foreground(session.address(0)).getAmount());
      service.end(player);
      service.end(player);
      assertEquals(List.of(1), overflow);
    }
  }

  private Menu.Builder<String> editable() {
    return Menu.<String>builder(Component.empty(), "SS.......")
        .cell(
            'S',
            new Menu.Cell(
                p -> null,
                null,
                Metadata.EMPTY,
                new Menu.Rules(true, true, 64, item -> true),
                null,
                null));
  }

  @Test
  void deathTransfersActiveAndSuspendedDepositsOnce() {
    try (InteractionService service = start()) {
      Player player = menuViewer();
      MenuSession<String> parent = editable().build().session();
      MenuSession<String> child = editable().build().session();
      service.open(player, (p, input) -> parent, "", ignored -> fail());
      parent.deposit(0, new Stack(2));
      parent.submit(Transition.push((p, input) -> child, "", true, result -> Transition.resume()));
      tasks.remove().run();
      child.deposit(0, new Stack(3));
      List<ItemStack> drops = new ArrayList<>();
      PlayerDeathEvent death =
          new PlayerDeathEvent(
              player, proxy(DamageSource.class, (n, a) -> null), drops, 0, Component.empty());
      service.death(death);
      assertNull(service.current(player));
      assertEquals(List.of(new Stack(3), new Stack(2)), drops);
      assertNull(parent.foreground(parent.address(0)));
      assertNull(child.foreground(child.address(0)));
    }
  }

  @Test
  void keptInventoryUsesOrdinaryRecovery() {
    try (InteractionService service = start()) {
      Player player = menuViewer();
      List<ItemStack> returned = new ArrayList<>();
      storage =
          proxy(
              PlayerInventory.class,
              (name, args) -> {
                returned.add(((ItemStack[]) args[0])[0]);
                return new HashMap<>();
              });
      MenuSession<String> session = editable().build().session();
      service.open(player, (p, input) -> session, "", ignored -> fail());
      session.deposit(0, new Stack(3));
      PlayerDeathEvent death =
          new PlayerDeathEvent(
              player,
              proxy(DamageSource.class, (n, a) -> null),
              new ArrayList<>(),
              0,
              Component.empty());
      death.setCancelled(true);
      service.death(death);
      assertTrue(session.active());
      assertTrue(returned.isEmpty());
      assertTrue(death.getDrops().isEmpty());
      death.setCancelled(false);
      death.setKeepInventory(true);
      service.death(death);
      assertTrue(death.getDrops().isEmpty());
      assertEquals(List.of(new Stack(3)), returned);
    }
  }

  @Test
  void changedCursorAbortsPlacementWithdrawalAndSwap() {
    try (InteractionService service = start()) {
      Player player = menuViewer();
      MenuSession<String> session =
          editable()
              .transactions(
                  move -> {
                    cursor = new Stack(7);
                    return true;
                  },
                  move -> fail(),
                  move -> fail())
              .build()
              .session();
      service.open(player, (p, input) -> session, "", ignored -> fail());
      cursor = new Stack(2);
      click(service, 0);
      assertNull(session.foreground(session.address(0)));
      assertEquals(new Stack(7), cursor);
      session.deposit(0, new Stack(4));
      cursor = null;
      click(service, 0);
      assertEquals(new Stack(7), cursor);
      assertEquals(new Stack(4), session.foreground(session.address(0)));
      cursor = new Stack(2, true);
      click(service, 0);
      assertEquals(new Stack(7), cursor);
      assertEquals(new Stack(4), session.collect(session.address(0)));
    }
  }

  @Test
  void stalePassStopsDispatchButExplicitCompletionSurvivesRendering() {
    try (InteractionService service = start()) {
      Player player = menuViewer();
      List<InvocationResult<String>> results = new ArrayList<>();
      MenuSession<String> session =
          editable()
              .slot(
                  1,
                  click -> {
                    click.session().background(click.address(), new Stack(1));
                    return Menu.Decision.pass();
                  })
              .slot(
                  0,
                  click -> {
                    assertEquals(new Stack(4), click.session().collect(click.address()));
                    click.session().background(new Address.Fixed(1), new Stack(2));
                    return Menu.Decision.go(Transition.complete("claimed"));
                  })
              .onClick(click -> fail())
              .build()
              .session();
      service.open(player, (p, input) -> session, "", results::add);
      session.deposit(0, new Stack(4));
      click(service, 1);
      click(service, 0);
      tasks.remove().run();
      assertEquals(List.of(new InvocationResult.Success<>("claimed")), results);
    }
  }

  @Test
  void lazyKeysMoveAcrossPagesAndFailedRemovalPreservesSurvivorsAndNavigation() {
    try (InteractionService service = start()) {
      Player player = menuViewer();
      List<CompletableFuture<Region.Page>> requests = new ArrayList<>();
      List<Throwable> failures = new ArrayList<>();
      Region source =
          Region.lazy(
                  true,
                  100,
                  query -> {
                    CompletableFuture<Region.Page> result = new CompletableFuture<>();
                    requests.add(result);
                    return result;
                  })
              .loadingItem(frame -> new Stack(7));
      Region.Entry a = new Region.Entry("a", p -> new Stack(1), Metadata.EMPTY);
      Region.Entry b = new Region.Entry("b", p -> new Stack(2), Metadata.EMPTY);
      Region.Entry c = new Region.Entry("c", p -> new Stack(3), Metadata.EMPTY);
      MenuSession<String> session =
          Menu.<String>builder(Component.empty(), "CCNP.....")
              .cell(
                  'C',
                  new Menu.Cell(
                      p -> null,
                      null,
                      Metadata.EMPTY,
                      new Menu.Rules(true, true, 64, item -> true),
                      "pets:list",
                      null))
              .button('N', new Stack(1), "ghe:next-page")
              .button('P', new Stack(1), "ghe:previous-page")
              .region("pets:list", source)
              .onFailure(failures::add)
              .transactions(
                  move -> {
                    ((MenuSession<?>) service.current(player)).refresh("pets:list");
                    return true;
                  },
                  move -> fail(),
                  move -> fail())
              .build()
              .session();
      service.open(player, (p, input) -> session, "", ignored -> fail());
      requests.getLast().complete(new Region.Page(List.of(a, b), true));
      tasks.remove().run();
      session.deposit(1, new Stack(6));
      click(service, 2);
      requests.getLast().complete(new Region.Page(List.of(c), false));
      tasks.remove().run();
      session.refresh("pets:list");
      requests.getLast().complete(new Region.Page(List.of(b, c), false));
      tasks.remove().run();
      assertTrue(failures.isEmpty());
      assertEquals(new Stack(6), displayed[0]);
      click(service, 0);
      assertNull(cursor);
      requests.getLast().complete(new Region.Page(List.of(b, b), false));
      tasks.remove().run();
      assertInstanceOf(IllegalArgumentException.class, failures.getFirst());
      session.removeEntry("pets:list", "c");
      requests.getLast().completeExceptionally(new IllegalStateException());
      tasks.remove().run();
      assertEquals(2, failures.size());
      assertNull(session.address(1));
      assertNull(displayed[1]);
      assertEquals(new Stack(6), session.collect(session.address(0)));
      click(service, 3);
      requests.getLast().complete(new Region.Page(List.of(a), true));
      tasks.remove().run();
      assertEquals(0, session.page("pets:list"));
    }
  }

  @Test
  void openingBatchesRenderingAndRenderersCannotReenter() {
    try (InteractionService service = start()) {
      Player player = menuViewer();
      List<String> renders = new ArrayList<>();
      Region.Entry entry =
          new Region.Entry(
              "a",
              p -> {
                renders.add("entry");
                MenuSession<?> menu = (MenuSession<?>) service.current(player);
                assertThrows(
                    IllegalStateException.class,
                    () -> menu.background(new Address.Fixed(1), new Stack(9)));
                return new Stack(1);
              },
              Metadata.EMPTY);
      MenuSession<String> session =
          Menu.<String>builder(Component.empty(), "CS.......")
              .cell('C', new Menu.Cell(p -> null, null, Metadata.EMPTY, null, "pets:list", null))
              .cell(
                  'S',
                  new Menu.Cell(
                      p -> {
                        renders.add("fixed");
                        return new Stack(2);
                      },
                      null,
                      Metadata.EMPTY,
                      null,
                      null,
                      null))
              .region("pets:list", Region.eager(true, p -> List.of(entry)))
              .onOpen(menu -> menu.filter("pets:list", item -> true))
              .build()
              .session();
      service.open(player, (p, input) -> session, "", ignored -> fail());
      assertEquals(List.of("entry", "fixed"), renders);
      session.background(session.address(1), new Stack(3));
      assertEquals(new Stack(3), displayed[1]);
      assertEquals(2, renders.size());
      session.refresh("pets:list");
      assertEquals(List.of("entry", "fixed", "entry"), renders);
    }
  }

  private void click(InteractionService service, int slot) {
    InventoryClickEvent event =
        new InventoryClickEvent(
            view,
            InventoryType.SlotType.CONTAINER,
            slot,
            ClickType.LEFT,
            InventoryAction.PLACE_ALL);
    service.click(event);
    assertTrue(event.isCancelled());
  }

  private static final class Stack extends ItemStack {
    private final int count;

    private final boolean alternate;

    Stack(int count) {
      this(count, false);
    }

    Stack(int count, boolean alternate) {
      this.alternate = alternate;
      this.count = count;
    }

    @Override
    public boolean isEmpty() {
      return count == 0;
    }

    @Override
    public int getAmount() {
      return count;
    }

    @Override
    public int getMaxStackSize() {
      return 64;
    }

    @Override
    public Stack clone() {
      return new Stack(count, alternate);
    }

    @Override
    public Stack asQuantity(int amount) {
      return new Stack(amount, alternate);
    }

    @Override
    public boolean isSimilar(ItemStack other) {
      return other instanceof Stack stack && alternate == stack.alternate;
    }

    @Override
    public boolean equals(Object other) {
      return other instanceof Stack stack && count == stack.count && isSimilar(stack);
    }

    @Override
    public int hashCode() {
      return 31 * count + Boolean.hashCode(alternate);
    }
  }

  @Test
  void endInsideOpenDefersCleanupAndPreservesOnlyLaterRoots() {
    try (InteractionService service = start()) {
      List<String> calls = new ArrayList<>();
      Player player = viewer();
      Flow<String, String> next = (p, input) -> Session.of(session -> calls.add(input));
      Session<String> first =
          new Session<>() {
            protected void open() {
              service.open(player, next, "discard", ignored -> fail());
              service.end(player);
              service.open(player, next, "new", ignored -> fail());
              calls.add("return");
            }

            protected void close() {
              calls.add("close");
            }
          };
      service.open(player, (p, input) -> first, "", ignored -> fail());
      assertEquals(List.of("return", "close", "new"), calls);
    }
  }

  @Test
  void reentrantFactoryCannotStealRoot() {
    try (InteractionService service = start()) {
      List<InvocationResult<String>> results = new ArrayList<>();
      Player player = viewer();
      Session<String> root = Session.of(session -> {});
      service.open(
          player,
          (p, input) -> {
            service.<String, String>open(
                p, (viewer, value) -> fail("Second factory ran"), "", results::add);
            return root;
          },
          "",
          ignored -> fail());
      assertSame(root, service.current(player));
      assertEquals(
          List.of(new InvocationResult.Interrupted<>(InterruptionReason.STACK_OCCUPIED)), results);
    }
  }

  @Test
  void disconnectBeforeDeferredDecisionClosesWithoutCompletion() {
    try (InteractionService service = start()) {
      Player player = viewer();
      Session<String> root = Session.of(session -> session.submit(Transition.complete("late")));
      service.open(player, (p, input) -> root, "", ignored -> fail());
      online = false;
      tasks.remove().run();
      assertNull(service.current(player));
      List<InvocationResult<String>> results = new ArrayList<>();
      service.open(player, (p, input) -> root, "", results::add);
      assertEquals(
          List.of(new InvocationResult.Interrupted<>(InterruptionReason.VIEWER_OFFLINE)), results);
    }
  }

  @Test
  void parentDecisionWaitsWhenChildFinishesAtBudgetBoundary() {
    try (InteractionService service = start()) {
      Player player = viewer();
      Session<String> parent = Session.of(session -> {});
      Flow<String, Boolean> child =
          (p, input) -> Session.of(session -> session.submit(Transition.cancel()));
      service.open(player, (p, input) -> parent, "", ignored -> fail());
      parent.submit(
          Transition.push(
              child,
              "",
              true,
              result -> {
                for (int i = 0; i < 31; i++) {
                  service.open(
                      player,
                      child,
                      "",
                      rejected ->
                          assertEquals(
                              new InvocationResult.Interrupted<>(InterruptionReason.STACK_OCCUPIED),
                              rejected));
                }
                return Transition.resume();
              }));
      tasks.remove().run();
      tasks.remove().run();
      assertSame(parent, service.current(player));
      assertFalse(parent.active());
      assertEquals(1, parent.openCount());
      tasks.remove().run();
      assertTrue(parent.active(2));
    }
  }

  @Test
  void explicitEndAndOpenInsideClickWaitForTheNextTick() {
    try (InteractionService service = start()) {
      Player player = viewer();
      view =
          proxy(
              InventoryView.class,
              (name, args) ->
                  switch (name) {
                    case "getTopInventory" -> top;
                    case "getPlayer" -> player;
                    case "convertSlot" -> args[0];
                    default -> null;
                  });
      Session<String> next = Session.of(session -> {});
      Menu<String> menu =
          Menu.<String>builder(Component.empty(), ".........")
              .slot(
                  0,
                  click -> {
                    service.end(player);
                    service.open(player, (p, input) -> next, "", ignored -> fail());
                    return Menu.Decision.stay();
                  })
              .build();
      service.open(player, menu.flow(), player.getUniqueId(), ignored -> fail());
      click(service, 0);
      assertEquals(0, next.openCount());
      tasks.remove().run();
      assertTrue(next.active());
    }
  }

  @Test
  void menuInitializationCanEndWithoutShowingAnObsoleteView() {
    try (InteractionService service = start()) {
      Player player = viewer();
      Session<String> replacement = Session.of(session -> {});
      Menu<String> menu =
          Menu.<String>builder(Component.empty(), ".........")
              .onOpen(session -> {
                service.end(player);
                service.open(player, (p, input) -> replacement, "", ignored -> fail());
              })
              .build();
      service.open(player, menu.flow(), player.getUniqueId(), ignored -> fail());
      assertTrue(replacement.active());
      assertEquals(0, inventoryOpens);
    }
  }

  @Test
  void shutdownInsideCallbackClosesOnceAndDiscardsQueuedRoots() {
    InteractionService service = start();
    Player player = viewer();
    List<String> calls = new ArrayList<>();
    Session<String> root =
        new Session<>() {
          protected void open() {
            service.open(player, (p, input) -> fail(), "", ignored -> fail());
            service.close();
            calls.add("return");
          }

          protected void close() {
            calls.add("close");
          }
        };
    service.open(player, (p, input) -> root, "", ignored -> fail());
    service.close();
    assertEquals(List.of("return", "close"), calls);
    assertNull(service.current(player));
  }

  @Test
  void budgetSurvivesEndAndDefersOnlyTheBusyPlayerInOrder() {
    try (InteractionService service = start()) {
      Player busy = viewer();
      Player other = viewer();
      List<String> opened = new ArrayList<>();
      Flow<String, String> flow = (p, input) -> Session.of(session -> opened.add(input));
      for (int i = 0; i < 32; i++) {
        service.open(busy, flow, "first", ignored -> fail());
        service.end(busy);
      }
      assertEquals(32, opened.size());
      service.open(busy, flow, "next", ignored -> fail());
      List<InvocationResult<String>> results = new ArrayList<>();
      service.open(busy, flow, "duplicate", results::add);
      service.open(other, flow, "independent", ignored -> fail());
      assertEquals("independent", opened.getLast());
      assertEquals(33, opened.size());
      assertEquals(1, tasks.size());
      tasks.remove().run();
      assertEquals("next", opened.getLast());
      assertEquals(
          List.of(new InvocationResult.Interrupted<>(InterruptionReason.STACK_OCCUPIED)), results);
    }
  }

  @Test
  void retriesConsumeBudgetAndInvalidationDiscardsTheNextRetry() {
    try (InteractionService service = start()) {
      Player player = viewer();
      Flow<String, String> flow = (p, input) -> Session.of(session -> {});
      service.open(player, flow, "", ignored -> fail());
      List<InvocationResult<String>> rejected = new ArrayList<>();
      service.open(
          player,
          flow,
          "",
          new java.util.function.Consumer<>() {
            public void accept(InvocationResult<String> result) {
              rejected.add(result);
              if (rejected.size() < 70) service.open(player, flow, "", this);
            }
          });
      assertEquals(31, rejected.size());
      tasks.remove().run();
      assertEquals(63, rejected.size());
      service.invalidate();
      tasks.remove().run();
      assertEquals(63, rejected.size());
      assertTrue(tasks.isEmpty());
    }
  }

  @Test
  void continuationCannotResurrectEndedParentOrReplaceNewRoot() {
    try (InteractionService service = start()) {
      Player player = viewer();
      Session<String> parent = Session.of(session -> {});
      Session<String> replacement = Session.of(session -> {});
      Flow<String, String> child =
          (p, input) -> Session.of(session -> session.submit(Transition.cancel()));
      service.open(player, (p, input) -> parent, "", ignored -> fail());
      parent.submit(
          Transition.push(
              child,
              "",
              true,
              result -> {
                service.end(player);
                service.open(player, (p, input) -> replacement, "", ignored -> fail());
                return Transition.resume();
              }));
      parent.submit(Transition.resume());
      tasks.remove().run();
      parent.submit(Transition.cancel());
      tasks.remove().run();
      assertEquals(1, parent.openCount());
      assertTrue(replacement.active());
      assertTrue(tasks.isEmpty());
    }
  }

  @Test
  void schedulerRejectionClosesPendingSessionOnce() {
    try (InteractionService service = start()) {
      Player player = viewer();
      List<String> calls = new ArrayList<>();
      Session<String> session =
          new Session<>() {
            protected void open() {
              submit(Transition.resume());
            }

            protected void close() {
              calls.add("closed");
            }
          };
      rejectScheduling = true;
      service.open(player, (p, input) -> session, "", ignored -> fail());
      assertNull(service.current(player));
      assertEquals(List.of("closed"), calls);
    }
  }

  @Test
  void cancellationResumesOnlyItsCallerAndOldCallbacksCannotFinish() {
    try (InteractionService service = start()) {
      List<Session<String>> opened = new ArrayList<>();
      List<InvocationResult<String>> results = new ArrayList<>();
      Flow<String, String> root = (player, input) -> Session.of(opened::add);
      Player one = viewer();
      Player two = viewer();
      service.open(one, root, "one", results::add);
      service.open(two, root, "two", results::add);
      Flow<String, Boolean> child =
          (player, input) -> Session.of(session -> session.submit(Transition.cancel()));
      Session<String> parent = opened.getFirst();
      long first = parent.openCount();
      assertEquals(1, first);
      assertTrue(parent.dispatch(first, () -> fail("Stale worker task ran")));
      Runnable delayed = tasks.remove();
      parent.submit(
          Transition.push(
              child,
              "",
              true,
              result -> {
                assertInstanceOf(InvocationResult.Cancelled.class, result);
                return Transition.resume();
              }));
      tasks.remove().run();
      assertFalse(opened.getFirst().active());
      assertTrue(opened.get(1).active());
      tasks.remove().run();
      assertEquals(3, opened.size());
      assertSame(parent, opened.getLast());
      assertEquals(2, parent.openCount());
      assertEquals(1, opened.get(1).openCount());
      assertFalse(parent.active(first));
      delayed.run();
      parent.submit(first, Transition.complete("stale"));
      assertTrue(parent.dispatch(first, () -> fail("Late worker response ran")));
      tasks.remove().run();
      assertTrue(parent.active());
      opened.getLast().submit(Transition.complete("answer"));
      opened.getLast().submit(Transition.complete("duplicate"));
      tasks.remove().run();
      assertEquals(List.of(new InvocationResult.Success<>("answer")), results);
      assertTrue(tasks.isEmpty());
      opened.get(1).submit(Transition.complete("late"));
      service.invalidate();
      tasks.remove().run();
      assertEquals(1, results.size());
      assertEquals(1, registrations);
      service.close();
    }
  }

  @Test
  void replacingSessionStartsIndependentCounterAndRejectsOldWork() {
    try (InteractionService service = start()) {
      Player player = viewer();
      List<InvocationResult<String>> results = new ArrayList<>();
      Session<String> first = Session.of(session -> {});
      Session<String> second = Session.of(session -> {});
      assertEquals(0, first.openCount());
      service.open(player, (viewer, input) -> first, "", results::add);
      long count = first.openCount();
      first.submit(Transition.replace(second));
      tasks.remove().run();
      assertEquals(count, second.openCount());
      assertFalse(first.active(count));
      assertTrue(second.active(count));
      first.submit(count, Transition.complete("old"));
      second.submit(Transition.complete("new"));
      tasks.remove().run();
      assertEquals(List.of(new InvocationResult.Success<>("new")), results);
      service.open(player, (viewer, input) -> first, "", results::add);
      assertEquals(
          new InvocationResult.Interrupted<>(InterruptionReason.OPEN_FAILED), results.getLast());
      assertTrue(tasks.isEmpty());
    }
  }

  @Test
  void defaultStackLimitCountsRootAndSuspendedParentsPerPlayer() {
    try (InteractionService service = start()) {
      Player first = viewer();
      Player second = viewer();
      List<Session<String>> opened = new ArrayList<>();
      Flow<String, String> flow = (player, input) -> Session.of(opened::add);
      service.open(first, flow, "", ignored -> fail());
      for (int depth = 1; depth < 16; depth++) {
        opened.getLast().submit(Transition.push(flow, "", true, ignored -> fail()));
        tasks.remove().run();
        assertEquals(depth + 1, opened.size());
      }
      Session<String> parent = opened.getLast();
      Flow<String, String> forbidden = (player, input) -> fail("Child must not be created");
      parent.submit(
          Transition.push(
              forbidden,
              "",
              false,
              result -> {
                assertEquals(
                    new InvocationResult.Interrupted<>(InterruptionReason.STACK_LIMIT_REACHED),
                    result);
                return Transition.resume();
              }));
      tasks.remove().run();
      tasks.remove().run();
      assertTrue(parent.active(2));
      service.open(second, flow, "", ignored -> fail());
      opened.getLast().submit(Transition.push(flow, "", true, ignored -> fail()));
      tasks.remove().run();
      assertSame(opened.getLast(), service.current(second));
      assertSame(parent, service.current(first));
      assertTrue(tasks.isEmpty());
    }
  }

  @Test
  void rootOnlyServiceAllowsReplacementAndPropagatesRejectedPush() {
    assertThrows(IllegalArgumentException.class, () -> new InteractionService(plugin(), 0));
    assertThrows(IllegalArgumentException.class, () -> new InteractionService(plugin(), -1));
    assertEquals(0, registrations);
    try (InteractionService service = new InteractionService(plugin(), 1)) {
      Player player = viewer();
      List<InvocationResult<String>> results = new ArrayList<>();
      Session<String> replacement = Session.of(session -> {});
      Flow<String, String> flow =
          (viewer, input) -> Session.of(session -> session.submit(Transition.replace(replacement)));
      service.open(player, flow, "", results::add);
      tasks.remove().run();
      assertTrue(replacement.active());
      replacement.submit(
          Transition.push(
              flow,
              "",
              false,
              result -> {
                if (result
                    instanceof InvocationResult.Interrupted<String>(InterruptionReason reason)) {
                  return Transition.interrupt(reason);
                }
                return fail("Expected stack limit");
              }));
      tasks.remove().run();
      tasks.remove().run();
      assertEquals(
          List.of(new InvocationResult.Interrupted<>(InterruptionReason.STACK_LIMIT_REACHED)),
          results);
      assertNull(service.current(player));
    }
  }

  @Test
  void parentCanPropagateChildInterruptionToRoot() {
    try (InteractionService service = start()) {
      Flow<String, Boolean> child =
          (player, input) ->
              Session.of(
                  session -> session.submit(Transition.interrupt(InterruptionReason.TIMEOUT)));
      Flow<String, String> root =
          (player, input) ->
              Session.of(session ->
                  session.submit(
                      Transition.push(
                          child,
                          input,
                          true,
                          result -> {
                            if (result
                                instanceof
                                InvocationResult.Interrupted<Boolean>(InterruptionReason reason)) {
                              return Transition.interrupt(reason);
                            }
                            return fail("Expected child interruption");
                          })));
      List<InvocationResult<String>> results = new ArrayList<>();
      service.open(viewer(), root, "input", results::add);
      while (!tasks.isEmpty()) tasks.remove().run();
      assertEquals(
          List.of(new InvocationResult.Interrupted<>(InterruptionReason.TIMEOUT)), results);
    }
  }

  @Test
  void failedChildReportsInterruptionAndCleansUpOnce() {
    try (InteractionService service = start()) {
      List<String> closed = new ArrayList<>();
      Flow<String, Boolean> child =
          (player, input) ->
              new Session<>() {
                protected void open() {
                  throw new IllegalStateException("unavailable");
                }

                public void close() {
                  closed.add("child");
                }
              };
      List<InvocationResult<Boolean>> results = new ArrayList<>();
      Flow<String, Boolean> root =
          (player, input) ->
              Session.of(session ->
                  session.submit(
                      Transition.push(
                          child,
                          input,
                          false,
                          result -> {
                            assertEquals(
                                new InvocationResult.Interrupted<>(InterruptionReason.OPEN_FAILED),
                                result);
                            return Transition.complete(false);
                          })));
      service.open(viewer(), root, "input", results::add);
      while (!tasks.isEmpty()) tasks.remove().run();
      assertEquals(List.of("child"), closed);
      assertEquals(List.of(new InvocationResult.Success<>(false)), results);
    }
  }
}
