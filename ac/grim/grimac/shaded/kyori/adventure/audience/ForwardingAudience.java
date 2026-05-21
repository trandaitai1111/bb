package ac.grim.grimac.shaded.kyori.adventure.audience;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.Contract;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.jetbrains.annotations.UnknownNullability;
import ac.grim.grimac.shaded.kyori.adventure.bossbar.BossBar;
import ac.grim.grimac.shaded.kyori.adventure.chat.ChatType;
import ac.grim.grimac.shaded.kyori.adventure.chat.SignedMessage;
import ac.grim.grimac.shaded.kyori.adventure.dialog.DialogLike;
import ac.grim.grimac.shaded.kyori.adventure.identity.Identified;
import ac.grim.grimac.shaded.kyori.adventure.identity.Identity;
import ac.grim.grimac.shaded.kyori.adventure.inventory.Book;
import ac.grim.grimac.shaded.kyori.adventure.pointer.Pointer;
import ac.grim.grimac.shaded.kyori.adventure.pointer.Pointers;
import ac.grim.grimac.shaded.kyori.adventure.resource.ResourcePackRequest;
import ac.grim.grimac.shaded.kyori.adventure.sound.Sound;
import ac.grim.grimac.shaded.kyori.adventure.sound.SoundStop;
import ac.grim.grimac.shaded.kyori.adventure.text.Component;
import ac.grim.grimac.shaded.kyori.adventure.title.TitlePart;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

@FunctionalInterface
public interface ForwardingAudience extends Audience {
   @ApiStatus.OverrideOnly
   @NotNull Iterable<? extends Audience> audiences();

   default @NotNull Pointers pointers() {
      return Pointers.empty();
   }

   @NotNull
   default Audience filterAudience(@NotNull final Predicate<? super Audience> filter) {
      List<Audience> audiences = null;

      for(Audience audience : this.audiences()) {
         if (filter.test(audience)) {
            Audience filtered = audience.filterAudience(filter);
            if (filtered != Audience.empty()) {
               if (audiences == null) {
                  audiences = new ArrayList();
               }

               audiences.add(filtered);
            }
         }
      }

      return (Audience)(audiences != null ? Audience.audience((Iterable)audiences) : Audience.empty());
   }

   default void forEachAudience(final @NotNull Consumer<? super Audience> action) {
      for(Audience audience : this.audiences()) {
         audience.forEachAudience(action);
      }

   }

   default void sendMessage(final @NotNull Component message) {
      for(Audience audience : this.audiences()) {
         audience.sendMessage(message);
      }

   }

   default void sendMessage(final @NotNull Component message, final ChatType.@NotNull Bound boundChatType) {
      for(Audience audience : this.audiences()) {
         audience.sendMessage(message, boundChatType);
      }

   }

   default void sendMessage(final @NotNull SignedMessage signedMessage, final ChatType.@NotNull Bound boundChatType) {
      for(Audience audience : this.audiences()) {
         audience.sendMessage(signedMessage, boundChatType);
      }

   }

   default void deleteMessage(final SignedMessage.@NotNull Signature signature) {
      for(Audience audience : this.audiences()) {
         audience.deleteMessage(signature);
      }

   }

   /** @deprecated */
   @Deprecated
   default void sendMessage(final @NotNull Identified source, final @NotNull Component message, final @NotNull MessageType type) {
      for(Audience audience : this.audiences()) {
         audience.sendMessage(source, message, type);
      }

   }

   /** @deprecated */
   @Deprecated
   default void sendMessage(final @NotNull Identity source, final @NotNull Component message, final @NotNull MessageType type) {
      for(Audience audience : this.audiences()) {
         audience.sendMessage(source, message, type);
      }

   }

   default void sendActionBar(final @NotNull Component message) {
      for(Audience audience : this.audiences()) {
         audience.sendActionBar(message);
      }

   }

   default void sendPlayerListHeader(final @NotNull Component header) {
      for(Audience audience : this.audiences()) {
         audience.sendPlayerListHeader(header);
      }

   }

   default void sendPlayerListFooter(final @NotNull Component footer) {
      for(Audience audience : this.audiences()) {
         audience.sendPlayerListFooter(footer);
      }

   }

   default void sendPlayerListHeaderAndFooter(final @NotNull Component header, final @NotNull Component footer) {
      for(Audience audience : this.audiences()) {
         audience.sendPlayerListHeaderAndFooter(header, footer);
      }

   }

   default <T> void sendTitlePart(final @NotNull TitlePart<T> part, final @NotNull T value) {
      for(Audience audience : this.audiences()) {
         audience.sendTitlePart(part, value);
      }

   }

   default void clearTitle() {
      for(Audience audience : this.audiences()) {
         audience.clearTitle();
      }

   }

   default void resetTitle() {
      for(Audience audience : this.audiences()) {
         audience.resetTitle();
      }

   }

   default void showBossBar(final @NotNull BossBar bar) {
      for(Audience audience : this.audiences()) {
         audience.showBossBar(bar);
      }

   }

   default void hideBossBar(final @NotNull BossBar bar) {
      for(Audience audience : this.audiences()) {
         audience.hideBossBar(bar);
      }

   }

   default void playSound(final @NotNull Sound sound) {
      for(Audience audience : this.audiences()) {
         audience.playSound(sound);
      }

   }

   default void playSound(final @NotNull Sound sound, final double x, final double y, final double z) {
      for(Audience audience : this.audiences()) {
         audience.playSound(sound, x, y, z);
      }

   }

   default void playSound(final @NotNull Sound sound, final Sound.@NotNull Emitter emitter) {
      for(Audience audience : this.audiences()) {
         audience.playSound(sound, emitter);
      }

   }

   default void stopSound(final @NotNull SoundStop stop) {
      for(Audience audience : this.audiences()) {
         audience.stopSound(stop);
      }

   }

   default void openBook(final @NotNull Book book) {
      for(Audience audience : this.audiences()) {
         audience.openBook(book);
      }

   }

   default void sendResourcePacks(final @NotNull ResourcePackRequest request) {
      for(Audience audience : this.audiences()) {
         audience.sendResourcePacks(request);
      }

   }

   default void removeResourcePacks(final @NotNull Iterable<UUID> ids) {
      for(Audience audience : this.audiences()) {
         audience.removeResourcePacks(ids);
      }

   }

   default void removeResourcePacks(final @NotNull UUID id, final @NotNull UUID... others) {
      for(Audience audience : this.audiences()) {
         audience.removeResourcePacks(id, others);
      }

   }

   default void clearResourcePacks() {
      for(Audience audience : this.audiences()) {
         audience.clearResourcePacks();
      }

   }

   default void showDialog(final @NotNull DialogLike dialog) {
      for(Audience audience : this.audiences()) {
         audience.showDialog(dialog);
      }

   }

   default void closeDialog() {
      for(Audience audience : this.audiences()) {
         audience.closeDialog();
      }

   }

   public interface Single extends ForwardingAudience {
      @ApiStatus.OverrideOnly
      @NotNull Audience audience();

      /** @deprecated */
      @Deprecated
      default @NotNull Iterable<? extends Audience> audiences() {
         return Collections.singleton(this.audience());
      }

      default <T> @NotNull Optional<T> get(final @NotNull Pointer<T> pointer) {
         return this.audience().get(pointer);
      }

      @Contract("_, null -> null; _, !null -> !null")
      default <T> @Nullable T getOrDefault(final @NotNull Pointer<T> pointer, final @Nullable T defaultValue) {
         return (T)this.audience().getOrDefault(pointer, defaultValue);
      }

      default <T> @UnknownNullability T getOrDefaultFrom(final @NotNull Pointer<T> pointer, final @NotNull Supplier<? extends T> defaultValue) {
         return (T)this.audience().getOrDefaultFrom(pointer, defaultValue);
      }

      default @NotNull Audience filterAudience(final @NotNull Predicate<? super Audience> filter) {
         Audience audience = this.audience();
         return (Audience)(filter.test(audience) ? this : Audience.empty());
      }

      default void forEachAudience(final @NotNull Consumer<? super Audience> action) {
         this.audience().forEachAudience(action);
      }

      default @NotNull Pointers pointers() {
         return this.audience().pointers();
      }

      default void sendMessage(final @NotNull Component message) {
         this.audience().sendMessage(message);
      }

      default void sendMessage(final @NotNull Component message, final ChatType.@NotNull Bound boundChatType) {
         this.audience().sendMessage(message, boundChatType);
      }

      default void sendMessage(final @NotNull SignedMessage signedMessage, final ChatType.@NotNull Bound boundChatType) {
         this.audience().sendMessage(signedMessage, boundChatType);
      }

      default void deleteMessage(final SignedMessage.@NotNull Signature signature) {
         this.audience().deleteMessage(signature);
      }

      /** @deprecated */
      @Deprecated
      default void sendMessage(final @NotNull Identified source, final @NotNull Component message, final @NotNull MessageType type) {
         this.audience().sendMessage(source, message, type);
      }

      /** @deprecated */
      @Deprecated
      default void sendMessage(final @NotNull Identity source, final @NotNull Component message, final @NotNull MessageType type) {
         this.audience().sendMessage(source, message, type);
      }

      default void sendActionBar(final @NotNull Component message) {
         this.audience().sendActionBar(message);
      }

      default void sendPlayerListHeader(final @NotNull Component header) {
         this.audience().sendPlayerListHeader(header);
      }

      default void sendPlayerListFooter(final @NotNull Component footer) {
         this.audience().sendPlayerListFooter(footer);
      }

      default void sendPlayerListHeaderAndFooter(final @NotNull Component header, final @NotNull Component footer) {
         this.audience().sendPlayerListHeaderAndFooter(header, footer);
      }

      default <T> void sendTitlePart(final @NotNull TitlePart<T> part, final @NotNull T value) {
         this.audience().sendTitlePart(part, value);
      }

      default void clearTitle() {
         this.audience().clearTitle();
      }

      default void resetTitle() {
         this.audience().resetTitle();
      }

      default void showBossBar(final @NotNull BossBar bar) {
         this.audience().showBossBar(bar);
      }

      default void hideBossBar(final @NotNull BossBar bar) {
         this.audience().hideBossBar(bar);
      }

      default void playSound(final @NotNull Sound sound) {
         this.audience().playSound(sound);
      }

      default void playSound(final @NotNull Sound sound, final double x, final double y, final double z) {
         this.audience().playSound(sound, x, y, z);
      }

      default void playSound(final @NotNull Sound sound, final Sound.@NotNull Emitter emitter) {
         this.audience().playSound(sound, emitter);
      }

      default void stopSound(final @NotNull SoundStop stop) {
         this.audience().stopSound(stop);
      }

      default void openBook(final @NotNull Book book) {
         this.audience().openBook(book);
      }

      default void sendResourcePacks(final @NotNull ResourcePackRequest request) {
         this.audience().sendResourcePacks(request.callback(Audiences.unwrapCallback(this, this.audience(), request.callback())));
      }

      default void removeResourcePacks(final @NotNull Iterable<UUID> ids) {
         this.audience().removeResourcePacks(ids);
      }

      default void removeResourcePacks(final @NotNull UUID id, final @NotNull UUID... others) {
         this.audience().removeResourcePacks(id, others);
      }

      default void clearResourcePacks() {
         this.audience().clearResourcePacks();
      }

      default void showDialog(final @NotNull DialogLike dialog) {
         this.audience().showDialog(dialog);
      }

      default void closeDialog() {
         this.audience().closeDialog();
      }
   }
}
