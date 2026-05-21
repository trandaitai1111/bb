package ac.grim.grimac.shaded.kyori.adventure.chat;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.internal.Internals;
import ac.grim.grimac.shaded.kyori.adventure.key.Key;
import ac.grim.grimac.shaded.kyori.adventure.text.Component;

final class ChatTypeImpl implements ChatType {
   private final Key key;

   ChatTypeImpl(final @NotNull Key key) {
      this.key = key;
   }

   public @NotNull Key key() {
      return this.key;
   }

   public String toString() {
      return Internals.toString(this);
   }

   static final class BoundImpl implements ChatType.Bound {
      private final ChatType chatType;
      private final Component name;
      private final @Nullable Component target;

      BoundImpl(final ChatType chatType, final Component name, final @Nullable Component target) {
         this.chatType = chatType;
         this.name = name;
         this.target = target;
      }

      public @NotNull ChatType type() {
         return this.chatType;
      }

      public @NotNull Component name() {
         return this.name;
      }

      public @Nullable Component target() {
         return this.target;
      }

      public String toString() {
         return Internals.toString(this);
      }
   }
}
