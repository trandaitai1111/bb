package ac.grim.grimac.shaded.kyori.adventure.platform.facet;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.audience.Audience;
import ac.grim.grimac.shaded.kyori.adventure.audience.MessageType;
import ac.grim.grimac.shaded.kyori.adventure.bossbar.BossBar;
import ac.grim.grimac.shaded.kyori.adventure.chat.ChatType;
import ac.grim.grimac.shaded.kyori.adventure.chat.SignedMessage;
import ac.grim.grimac.shaded.kyori.adventure.identity.Identity;
import ac.grim.grimac.shaded.kyori.adventure.inventory.Book;
import ac.grim.grimac.shaded.kyori.adventure.pointer.Pointers;
import ac.grim.grimac.shaded.kyori.adventure.sound.Sound;
import ac.grim.grimac.shaded.kyori.adventure.sound.SoundStop;
import ac.grim.grimac.shaded.kyori.adventure.text.Component;
import ac.grim.grimac.shaded.kyori.adventure.text.flattener.ComponentFlattener;
import ac.grim.grimac.shaded.kyori.adventure.title.Title;
import ac.grim.grimac.shaded.kyori.adventure.title.TitlePart;
import java.io.Closeable;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

@ApiStatus.Internal
public class FacetAudience<V> implements Audience, Closeable {
   protected final @NotNull FacetAudienceProvider<V, FacetAudience<V>> provider;
   private final @NotNull Set<V> viewers;
   private @Nullable V viewer;
   private volatile Pointers pointers;
   private final Facet.@Nullable Chat<V, Object> chat;
   private final Facet.@Nullable ActionBar<V, Object> actionBar;
   private final Facet.@Nullable Title<V, Object, Object, Object> title;
   private final Facet.@Nullable Sound<V, Object> sound;
   private final Facet.@Nullable EntitySound<V, Object> entitySound;
   private final Facet.@Nullable Book<V, Object, Object> book;
   private final Facet.BossBar.@Nullable Builder<V, Facet.BossBar<V>> bossBar;
   private final @Nullable Map<BossBar, Facet.BossBar<V>> bossBars;
   private final Facet.@Nullable TabList<V, Object> tabList;
   private final @NotNull Collection<? extends Facet.Pointers<V>> pointerProviders;

   public FacetAudience(final @NotNull FacetAudienceProvider provider, final @NotNull Collection<? extends V> viewers, final @Nullable Collection<? extends Facet.Chat> chat, final @Nullable Collection<? extends Facet.ActionBar> actionBar, final @Nullable Collection<? extends Facet.Title> title, final @Nullable Collection<? extends Facet.Sound> sound, final @Nullable Collection<? extends Facet.EntitySound> entitySound, final @Nullable Collection<? extends Facet.Book> book, final @Nullable Collection<? extends Facet.BossBar.Builder> bossBar, final @Nullable Collection<? extends Facet.TabList> tabList, final @Nullable Collection<? extends Facet.Pointers> pointerProviders) {
      this.provider = (FacetAudienceProvider)Objects.requireNonNull(provider, "audience provider");
      this.viewers = new CopyOnWriteArraySet();

      for(V viewer : (Collection)Objects.requireNonNull(viewers, "viewers")) {
         this.addViewer(viewer);
      }

      this.refresh();
      this.chat = (Facet.Chat)Facet.of(chat, this.viewer);
      this.actionBar = (Facet.ActionBar)Facet.of(actionBar, this.viewer);
      this.title = (Facet.Title)Facet.of(title, this.viewer);
      this.sound = (Facet.Sound)Facet.of(sound, this.viewer);
      this.entitySound = (Facet.EntitySound)Facet.of(entitySound, this.viewer);
      this.book = (Facet.Book)Facet.of(book, this.viewer);
      this.bossBar = (Facet.BossBar.Builder)Facet.of(bossBar, this.viewer);
      this.bossBars = this.bossBar == null ? null : Collections.synchronizedMap(new IdentityHashMap(4));
      this.tabList = (Facet.TabList)Facet.of(tabList, this.viewer);
      this.pointerProviders = (Collection<? extends Facet.Pointers<V>>)(pointerProviders == null ? Collections.emptyList() : pointerProviders);
   }

   public void addViewer(final @NotNull V viewer) {
      if (this.viewers.add(viewer) && this.viewer == null) {
         this.viewer = viewer;
         this.refresh();
      }

   }

   public void removeViewer(final @NotNull V viewer) {
      if (this.viewers.remove(viewer) && this.viewer == viewer) {
         this.viewer = (V)(this.viewers.isEmpty() ? null : this.viewers.iterator().next());
         this.refresh();
      }

      if (this.bossBars != null) {
         for(Facet.BossBar<V> listener : this.bossBars.values()) {
            listener.removeViewer(viewer);
         }

      }
   }

   public void refresh() {
      synchronized(this) {
         this.pointers = null;
      }

      if (this.bossBars != null) {
         for(Map.Entry<BossBar, Facet.BossBar<V>> entry : this.bossBars.entrySet()) {
            BossBar bar = (BossBar)entry.getKey();
            Facet.BossBar<V> listener = (Facet.BossBar)entry.getValue();
            listener.bossBarNameChanged(bar, bar.name(), bar.name());
         }

      }
   }

   public void sendMessage(final @NotNull Identity source, final @NotNull Component original, final @NotNull MessageType type) {
      if (this.chat != null) {
         Object message = this.createMessage(original, this.chat);
         if (message != null) {
            for(V viewer : this.viewers) {
               this.chat.sendMessage(viewer, source, message, type);
            }

         }
      }
   }

   public void sendMessage(final @NotNull Component original, final ChatType.@NotNull Bound boundChatType) {
      if (this.chat != null) {
         Object message = this.createMessage(original, this.chat);
         if (message != null) {
            Component name = this.provider.componentRenderer.render(boundChatType.name(), this);
            Component target = null;
            if (boundChatType.target() != null) {
               target = this.provider.componentRenderer.render(boundChatType.target(), this);
            }

            Object renderedType = boundChatType.type().bind(name, target);

            for(V viewer : this.viewers) {
               this.chat.sendMessage(viewer, Identity.nil(), message, renderedType);
            }

         }
      }
   }

   public void sendMessage(final @NotNull SignedMessage signedMessage, final ChatType.@NotNull Bound boundChatType) {
      if (signedMessage.isSystem()) {
         Component content = (Component)(signedMessage.unsignedContent() != null ? signedMessage.unsignedContent() : Component.text(signedMessage.message()));
         this.sendMessage(content, boundChatType);
      } else {
         Audience.super.sendMessage(signedMessage, boundChatType);
      }

   }

   public void sendActionBar(final @NotNull Component original) {
      if (this.actionBar != null) {
         Object message = this.createMessage(original, this.actionBar);
         if (message != null) {
            for(V viewer : this.viewers) {
               this.actionBar.sendMessage(viewer, message);
            }

         }
      }
   }

   public void playSound(final @NotNull Sound original) {
      if (this.sound != null) {
         for(V viewer : this.viewers) {
            Object position = this.sound.createPosition(viewer);
            if (position != null) {
               this.sound.playSound(viewer, original, position);
            }
         }

      }
   }

   public void playSound(final @NotNull Sound sound, final Sound.@NotNull Emitter emitter) {
      if (this.entitySound != null) {
         if (emitter == Sound.Emitter.self()) {
            for(V viewer : this.viewers) {
               Object message = this.entitySound.createForSelf(viewer, sound);
               if (message != null) {
                  this.entitySound.playSound(viewer, message);
               }
            }
         } else {
            Object message = this.entitySound.createForEmitter(sound, emitter);
            if (message == null) {
               return;
            }

            for(V viewer : this.viewers) {
               this.entitySound.playSound(viewer, message);
            }
         }

      }
   }

   public void playSound(final @NotNull Sound original, final double x, final double y, final double z) {
      if (this.sound != null) {
         Object position = this.sound.createPosition(x, y, z);

         for(V viewer : this.viewers) {
            this.sound.playSound(viewer, original, position);
         }

      }
   }

   public void stopSound(final @NotNull SoundStop original) {
      if (this.sound != null) {
         for(V viewer : this.viewers) {
            this.sound.stopSound(viewer, original);
         }

      }
   }

   public void openBook(final @NotNull Book original) {
      if (this.book != null) {
         String title = this.toPlain(original.title());
         String author = this.toPlain(original.author());
         List<Object> pages = new LinkedList();

         for(Component originalPage : original.pages()) {
            Object page = this.createMessage(originalPage, this.book);
            if (page != null) {
               pages.add(page);
            }
         }

         if (title != null && author != null && !pages.isEmpty()) {
            Object book = this.book.createBook(title, author, pages);
            if (book != null) {
               for(V viewer : this.viewers) {
                  this.book.openBook(viewer, book);
               }

            }
         }
      }
   }

   private String toPlain(final Component comp) {
      if (comp == null) {
         return null;
      } else {
         StringBuilder builder = new StringBuilder();
         ComponentFlattener var10000 = ComponentFlattener.basic();
         Component var10001 = this.provider.componentRenderer.render(comp, this);
         Objects.requireNonNull(builder);
         var10000.flatten(var10001, builder::append);
         return builder.toString();
      }
   }

   public void showTitle(final Title original) {
      if (this.title != null) {
         Object mainTitle = this.createMessage(original.title(), this.title);
         Object subTitle = this.createMessage(original.subtitle(), this.title);
         Title.Times times = original.times();
         int inTicks = times == null ? -1 : this.title.toTicks(times.fadeIn());
         int stayTicks = times == null ? -1 : this.title.toTicks(times.stay());
         int outTicks = times == null ? -1 : this.title.toTicks(times.fadeOut());
         Object collection = this.title.createTitleCollection();
         if (inTicks != -1 || stayTicks != -1 || outTicks != -1) {
            this.title.contributeTimes(collection, inTicks, stayTicks, outTicks);
         }

         this.title.contributeSubtitle(collection, subTitle);
         this.title.contributeTitle(collection, mainTitle);
         Object title = this.title.completeTitle(collection);
         if (title != null) {
            for(V viewer : this.viewers) {
               this.title.showTitle(viewer, title);
            }

         }
      }
   }

   public <T> void sendTitlePart(@NotNull final TitlePart<T> part, @NotNull final T value) {
      if (this.title != null) {
         Objects.requireNonNull(value, "value");
         Object collection = this.title.createTitleCollection();
         if (part == TitlePart.TITLE) {
            Object message = this.createMessage((Component)value, this.title);
            if (message != null) {
               this.title.contributeTitle(collection, message);
            }
         } else if (part == TitlePart.SUBTITLE) {
            Object message = this.createMessage((Component)value, this.title);
            if (message != null) {
               this.title.contributeSubtitle(collection, message);
            }
         } else {
            if (part != TitlePart.TIMES) {
               throw new IllegalArgumentException("Unknown TitlePart '" + part + "'");
            }

            Title.Times times = (Title.Times)value;
            int inTicks = this.title.toTicks(times.fadeIn());
            int stayTicks = this.title.toTicks(times.stay());
            int outTicks = this.title.toTicks(times.fadeOut());
            if (inTicks != -1 || stayTicks != -1 || outTicks != -1) {
               this.title.contributeTimes(collection, inTicks, stayTicks, outTicks);
            }
         }

         Object title = this.title.completeTitle(collection);
         if (title != null) {
            for(V viewer : this.viewers) {
               this.title.showTitle(viewer, title);
            }

         }
      }
   }

   public void clearTitle() {
      if (this.title != null) {
         for(V viewer : this.viewers) {
            this.title.clearTitle(viewer);
         }

      }
   }

   public void resetTitle() {
      if (this.title != null) {
         for(V viewer : this.viewers) {
            this.title.resetTitle(viewer);
         }

      }
   }

   public void showBossBar(final @NotNull BossBar bar) {
      if (this.bossBar != null && this.bossBars != null) {
         Facet.BossBar<V> listener;
         synchronized(this.bossBars) {
            listener = (Facet.BossBar)this.bossBars.get(bar);
            if (listener == null) {
               listener = new FacetBossBarListener<V>(this.bossBar.createBossBar(this.viewers), (message) -> this.provider.componentRenderer.render(message, this));
               this.bossBars.put(bar, listener);
            }
         }

         if (listener.isEmpty()) {
            listener.bossBarInitialized(bar);
            bar.addListener(listener);
         }

         for(V viewer : this.viewers) {
            listener.addViewer(viewer);
         }

      }
   }

   public void hideBossBar(final @NotNull BossBar bar) {
      if (this.bossBars != null) {
         Facet.BossBar<V> listener = (Facet.BossBar)this.bossBars.get(bar);
         if (listener != null) {
            for(V viewer : this.viewers) {
               listener.removeViewer(viewer);
            }

            if (listener.isEmpty() && this.bossBars.remove(bar) != null) {
               bar.removeListener(listener);
               listener.close();
            }

         }
      }
   }

   public void sendPlayerListHeader(final @NotNull Component header) {
      if (this.tabList != null) {
         Object headerFormatted = this.createMessage(header, this.tabList);
         if (headerFormatted == null) {
            return;
         }

         for(V viewer : this.viewers) {
            this.tabList.send(viewer, headerFormatted, (Object)null);
         }
      }

   }

   public void sendPlayerListFooter(final @NotNull Component footer) {
      if (this.tabList != null) {
         Object footerFormatted = this.createMessage(footer, this.tabList);
         if (footerFormatted == null) {
            return;
         }

         for(V viewer : this.viewers) {
            this.tabList.send(viewer, (Object)null, footerFormatted);
         }
      }

   }

   public void sendPlayerListHeaderAndFooter(final @NotNull Component header, final @NotNull Component footer) {
      if (this.tabList != null) {
         Object headerFormatted = this.createMessage(header, this.tabList);
         Object footerFormatted = this.createMessage(footer, this.tabList);
         if (headerFormatted == null || footerFormatted == null) {
            return;
         }

         for(V viewer : this.viewers) {
            this.tabList.send(viewer, headerFormatted, footerFormatted);
         }
      }

   }

   public @NotNull Pointers pointers() {
      if (this.pointers == null) {
         synchronized(this) {
            if (this.pointers == null) {
               V viewer = this.viewer;
               if (viewer == null) {
                  return Pointers.empty();
               }

               Pointers.Builder builder = Pointers.builder();
               this.contributePointers(builder);

               for(Facet.Pointers<V> provider : this.pointerProviders) {
                  if (provider.isApplicable(viewer)) {
                     provider.contributePointers(viewer, builder);
                  }
               }

               return this.pointers = (Pointers)builder.build();
            }
         }
      }

      return this.pointers;
   }

   @ApiStatus.OverrideOnly
   protected void contributePointers(final Pointers.Builder builder) {
   }

   public void close() {
      if (this.bossBars != null) {
         for(BossBar bar : new LinkedList(this.bossBars.keySet())) {
            this.hideBossBar(bar);
         }

         this.bossBars.clear();
      }

      for(V viewer : this.viewers) {
         this.removeViewer(viewer);
      }

      this.viewers.clear();
   }

   private @Nullable Object createMessage(final @NotNull Component original, final Facet.@NotNull Message<V, Object> facet) {
      Component message = this.provider.componentRenderer.render(original, this);
      V viewer = this.viewer;
      return viewer == null ? null : facet.createMessage(viewer, message);
   }
}
