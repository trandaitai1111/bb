package ac.grim.grimac.shaded.kyori.adventure.resource;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.Contract;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.kyori.adventure.builder.AbstractBuilder;
import ac.grim.grimac.shaded.kyori.examination.Examinable;
import java.net.URI;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.ForkJoinPool;

@ApiStatus.NonExtendable
public interface ResourcePackInfo extends Examinable, ResourcePackInfoLike {
   static @NotNull ResourcePackInfo resourcePackInfo(final @NotNull UUID id, final @NotNull URI uri, final @NotNull String hash) {
      return new ResourcePackInfoImpl(id, uri, hash);
   }

   static @NotNull Builder resourcePackInfo() {
      return new ResourcePackInfoImpl.BuilderImpl();
   }

   @NotNull UUID id();

   @NotNull URI uri();

   @NotNull String hash();

   default @NotNull ResourcePackInfo asResourcePackInfo() {
      return this;
   }

   @ApiStatus.NonExtendable
   public interface Builder extends AbstractBuilder<ResourcePackInfo>, ResourcePackInfoLike {
      @Contract("_ -> this")
      @NotNull Builder id(final @NotNull UUID id);

      @Contract("_ -> this")
      @NotNull Builder uri(final @NotNull URI uri);

      @Contract("_ -> this")
      @NotNull Builder hash(final @NotNull String hash);

      @NotNull ResourcePackInfo build();

      default @NotNull CompletableFuture<ResourcePackInfo> computeHashAndBuild() {
         return this.computeHashAndBuild(ForkJoinPool.commonPool());
      }

      @NotNull CompletableFuture<ResourcePackInfo> computeHashAndBuild(final @NotNull Executor executor);

      default @NotNull ResourcePackInfo asResourcePackInfo() {
         return this.build();
      }
   }
}
