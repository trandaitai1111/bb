package ac.grim.grimac.shaded.kyori.adventure.text.format;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.util.Index;
import ac.grim.grimac.shaded.kyori.adventure.util.TriState;
import java.util.Objects;
import java.util.function.Function;

public enum TextDecoration implements StyleBuilderApplicable, TextFormat {
   OBFUSCATED("obfuscated"),
   BOLD("bold"),
   STRIKETHROUGH("strikethrough"),
   UNDERLINED("underlined"),
   ITALIC("italic");

   public static final Index<String, TextDecoration> NAMES = Index.create(TextDecoration.class, (Function)((constant) -> constant.name));
   private final String name;

   private TextDecoration(final String name) {
      this.name = name;
   }

   /** @deprecated */
   @Deprecated
   public final @NotNull TextDecorationAndState as(final boolean state) {
      return this.withState(state);
   }

   /** @deprecated */
   @Deprecated
   public final @NotNull TextDecorationAndState as(final @NotNull State state) {
      return this.withState(state);
   }

   public final @NotNull TextDecorationAndState withState(final boolean state) {
      return new TextDecorationAndStateImpl(this, TextDecoration.State.byBoolean(state));
   }

   public final @NotNull TextDecorationAndState withState(final @NotNull State state) {
      return new TextDecorationAndStateImpl(this, state);
   }

   public final @NotNull TextDecorationAndState withState(final @NotNull TriState state) {
      return new TextDecorationAndStateImpl(this, TextDecoration.State.byTriState(state));
   }

   public void styleApply(final Style.@NotNull Builder style) {
      style.decorate(this);
   }

   public @NotNull String toString() {
      return this.name;
   }

   // $FF: synthetic method
   private static TextDecoration[] $values() {
      return new TextDecoration[]{OBFUSCATED, BOLD, STRIKETHROUGH, UNDERLINED, ITALIC};
   }

   public static enum State {
      NOT_SET("not_set"),
      FALSE("false"),
      TRUE("true");

      private final String name;

      private State(final String name) {
         this.name = name;
      }

      public String toString() {
         return this.name;
      }

      public static @NotNull State byBoolean(final boolean flag) {
         return flag ? TRUE : FALSE;
      }

      public static @NotNull State byBoolean(final @Nullable Boolean flag) {
         return flag == null ? NOT_SET : byBoolean(flag);
      }

      public static @NotNull State byTriState(final @NotNull TriState flag) {
         Objects.requireNonNull(flag);
         switch (flag) {
            case TRUE:
               return TRUE;
            case FALSE:
               return FALSE;
            case NOT_SET:
               return NOT_SET;
            default:
               throw new IllegalArgumentException("Unable to turn TriState: " + flag + " into a TextDecoration.State");
         }
      }

      // $FF: synthetic method
      private static State[] $values() {
         return new State[]{NOT_SET, FALSE, TRUE};
      }
   }
}
