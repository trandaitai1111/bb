package ac.grim.grimac.shaded.kyori.adventure.text.event;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.audience.Audience;
import ac.grim.grimac.shaded.kyori.adventure.builder.AbstractBuilder;
import ac.grim.grimac.shaded.kyori.adventure.dialog.DialogLike;
import ac.grim.grimac.shaded.kyori.adventure.internal.Internals;
import ac.grim.grimac.shaded.kyori.adventure.key.Key;
import ac.grim.grimac.shaded.kyori.adventure.key.Keyed;
import ac.grim.grimac.shaded.kyori.adventure.nbt.api.BinaryTagHolder;
import ac.grim.grimac.shaded.kyori.adventure.text.format.Style;
import ac.grim.grimac.shaded.kyori.adventure.text.format.StyleBuilderApplicable;
import ac.grim.grimac.shaded.kyori.adventure.util.Index;
import ac.grim.grimac.shaded.kyori.examination.Examinable;
import ac.grim.grimac.shaded.kyori.examination.ExaminableProperty;
import java.net.URL;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;

public final class ClickEvent implements Examinable, StyleBuilderApplicable {
   private final Action action;
   private final Payload payload;

   public static @NotNull ClickEvent openUrl(final @NotNull String url) {
      return new ClickEvent(ClickEvent.Action.OPEN_URL, ClickEvent.Payload.string(url));
   }

   public static @NotNull ClickEvent openUrl(final @NotNull URL url) {
      return openUrl(url.toExternalForm());
   }

   public static @NotNull ClickEvent openFile(final @NotNull String file) {
      return new ClickEvent(ClickEvent.Action.OPEN_FILE, ClickEvent.Payload.string(file));
   }

   public static @NotNull ClickEvent runCommand(final @NotNull String command) {
      return new ClickEvent(ClickEvent.Action.RUN_COMMAND, ClickEvent.Payload.string(command));
   }

   public static @NotNull ClickEvent suggestCommand(final @NotNull String command) {
      return new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, ClickEvent.Payload.string(command));
   }

   /** @deprecated */
   @Deprecated
   public static @NotNull ClickEvent changePage(final @NotNull String page) {
      Objects.requireNonNull(page, "page");
      return new ClickEvent(ClickEvent.Action.CHANGE_PAGE, ClickEvent.Payload.integer(Integer.parseInt(page)));
   }

   public static @NotNull ClickEvent changePage(final int page) {
      return new ClickEvent(ClickEvent.Action.CHANGE_PAGE, ClickEvent.Payload.integer(page));
   }

   public static @NotNull ClickEvent copyToClipboard(final @NotNull String text) {
      return new ClickEvent(ClickEvent.Action.COPY_TO_CLIPBOARD, ClickEvent.Payload.string(text));
   }

   public static @NotNull ClickEvent callback(final @NotNull ClickCallback<Audience> function) {
      return ClickCallbackInternals.PROVIDER.create((ClickCallback)Objects.requireNonNull(function, "function"), ClickCallbackOptionsImpl.DEFAULT);
   }

   public static @NotNull ClickEvent callback(final @NotNull ClickCallback<Audience> function, final ClickCallback.@NotNull Options options) {
      return ClickCallbackInternals.PROVIDER.create((ClickCallback)Objects.requireNonNull(function, "function"), (ClickCallback.Options)Objects.requireNonNull(options, "options"));
   }

   public static @NotNull ClickEvent callback(final @NotNull ClickCallback<Audience> function, final @NotNull Consumer<@NotNull ClickCallback.Options.Builder> optionsBuilder) {
      return ClickCallbackInternals.PROVIDER.create((ClickCallback)Objects.requireNonNull(function, "function"), (ClickCallback.Options)AbstractBuilder.configureAndBuild(ClickCallback.Options.builder(), (Consumer)Objects.requireNonNull(optionsBuilder, "optionsBuilder")));
   }

   public static @NotNull ClickEvent showDialog(final @NotNull DialogLike dialog) {
      Objects.requireNonNull(dialog, "dialog");
      return new ClickEvent(ClickEvent.Action.SHOW_DIALOG, ClickEvent.Payload.dialog(dialog));
   }

   /** @deprecated */
   @Deprecated
   public static @NotNull ClickEvent custom(final @NotNull Key key, final @NotNull String data) {
      return custom(key, BinaryTagHolder.binaryTagHolder(data));
   }

   public static @NotNull ClickEvent custom(final @NotNull Key key, final @NotNull BinaryTagHolder nbt) {
      Objects.requireNonNull(key, "key");
      Objects.requireNonNull(nbt, "nbt");
      return new ClickEvent(ClickEvent.Action.CUSTOM, ClickEvent.Payload.custom(key, nbt));
   }

   /** @deprecated */
   @Deprecated
   public static @NotNull ClickEvent clickEvent(final @NotNull Action action, final @NotNull String value) {
      if (action == ClickEvent.Action.CHANGE_PAGE) {
         return changePage(value);
      } else if (!action.payloadType().equals(Payload.Text.class)) {
         throw new IllegalArgumentException("Action " + action + " does not support string payloads");
      } else {
         return new ClickEvent(action, ClickEvent.Payload.string(value));
      }
   }

   public static @NotNull ClickEvent clickEvent(final @NotNull Action action, final @NotNull Payload payload) {
      return new ClickEvent(action, payload);
   }

   private ClickEvent(final @NotNull Action action, final @NotNull Payload payload) {
      if (!action.supports(payload)) {
         throw new IllegalArgumentException("Action " + action + " does not support payload " + payload);
      } else {
         this.action = (Action)Objects.requireNonNull(action, "action");
         this.payload = (Payload)Objects.requireNonNull(payload, "payload");
      }
   }

   public @NotNull Action action() {
      return this.action;
   }

   /** @deprecated */
   @Deprecated
   public @NotNull String value() {
      if (this.payload instanceof Payload.Text) {
         return ((Payload.Text)this.payload).value();
      } else if (this.action == ClickEvent.Action.CHANGE_PAGE) {
         return String.valueOf(((Payload.Int)this.payload).integer());
      } else {
         throw new IllegalStateException("Payload is not a string payload, is " + this.payload);
      }
   }

   public @NotNull Payload payload() {
      return this.payload;
   }

   public void styleApply(final Style.@NotNull Builder style) {
      style.clickEvent(this);
   }

   public boolean equals(final @Nullable Object other) {
      if (this == other) {
         return true;
      } else if (other != null && this.getClass() == other.getClass()) {
         ClickEvent that = (ClickEvent)other;
         return this.action == that.action && Objects.equals(this.payload, that.payload);
      } else {
         return false;
      }
   }

   public int hashCode() {
      int result = this.action.hashCode();
      result = 31 * result + this.payload.hashCode();
      return result;
   }

   public @NotNull Stream<? extends ExaminableProperty> examinableProperties() {
      return Stream.of(ExaminableProperty.of("action", (Object)this.action), ExaminableProperty.of("payload", (Object)this.payload));
   }

   public String toString() {
      return Internals.toString(this);
   }

   public interface Payload extends Examinable {
      static @NotNull Text string(final @NotNull String value) {
         Objects.requireNonNull(value, "value");
         return new PayloadImpl.TextImpl(value);
      }

      static @NotNull Int integer(final int integer) {
         return new PayloadImpl.IntImpl(integer);
      }

      static @NotNull Dialog dialog(final @NotNull DialogLike dialog) {
         Objects.requireNonNull(dialog, "dialog");
         return new PayloadImpl.DialogImpl(dialog);
      }

      /** @deprecated */
      @Deprecated
      static @NotNull Custom custom(final @NotNull Key key, final @NotNull String data) {
         return custom(key, BinaryTagHolder.binaryTagHolder(data));
      }

      static @NotNull Custom custom(final @NotNull Key key, final @NotNull BinaryTagHolder nbt) {
         Objects.requireNonNull(key, "key");
         Objects.requireNonNull(nbt, "nbt");
         return new PayloadImpl.CustomImpl(key, nbt);
      }

      public interface Custom extends Payload, Keyed {
         /** @deprecated */
         @Deprecated
         @NotNull String data();

         @NotNull BinaryTagHolder nbt();
      }

      public interface Dialog extends Payload {
         @NotNull DialogLike dialog();
      }

      public interface Int extends Payload {
         int integer();
      }

      public interface Text extends Payload {
         @NotNull String value();
      }
   }

   public static enum Action {
      OPEN_URL("open_url", true, Payload.Text.class),
      OPEN_FILE("open_file", false, Payload.Text.class),
      RUN_COMMAND("run_command", true, Payload.Text.class),
      SUGGEST_COMMAND("suggest_command", true, Payload.Text.class),
      CHANGE_PAGE("change_page", true, Payload.Int.class),
      COPY_TO_CLIPBOARD("copy_to_clipboard", true, Payload.Text.class),
      SHOW_DIALOG("show_dialog", false, Payload.Dialog.class),
      CUSTOM("custom", true, Payload.Custom.class);

      public static final Index<String, Action> NAMES = Index.create(Action.class, (Function)((constant) -> constant.name));
      private final String name;
      private final boolean readable;
      private final Class<? extends Payload> payloadType;

      private Action(final @NotNull String name, final boolean readable, final Class<? extends Payload> payloadType) {
         this.name = name;
         this.readable = readable;
         this.payloadType = payloadType;
      }

      public boolean readable() {
         return this.readable;
      }

      public boolean supports(final @NotNull Payload payload) {
         Objects.requireNonNull(payload, "payload");
         return this.payloadType.isAssignableFrom(payload.getClass());
      }

      /** @deprecated */
      @Deprecated
      public @NotNull Class<? extends Payload> payloadType() {
         return this.payloadType;
      }

      public @NotNull String toString() {
         return this.name;
      }

      // $FF: synthetic method
      private static Action[] $values() {
         return new Action[]{OPEN_URL, OPEN_FILE, RUN_COMMAND, SUGGEST_COMMAND, CHANGE_PAGE, COPY_TO_CLIPBOARD, SHOW_DIALOG, CUSTOM};
      }
   }
}
