package ac.grim.grimac.shaded.kyori.adventure.resource;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.Contract;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.builder.AbstractBuilder;
import ac.grim.grimac.shaded.kyori.adventure.text.Component;
import ac.grim.grimac.shaded.kyori.examination.Examinable;
import java.util.List;
import java.util.Objects;

@ApiStatus.NonExtendable
public interface ResourcePackRequest extends Examinable, ResourcePackRequestLike {
   static @NotNull ResourcePackRequest addingRequest(final @NotNull ResourcePackInfoLike first, final @NotNull ResourcePackInfoLike... others) {
      return (ResourcePackRequest)resourcePackRequest().packs(first, others).replace(false).build();
   }

   static @NotNull Builder resourcePackRequest() {
      return new ResourcePackRequestImpl.BuilderImpl();
   }

   static @NotNull Builder resourcePackRequest(final @NotNull ResourcePackRequest existing) {
      return new ResourcePackRequestImpl.BuilderImpl((ResourcePackRequest)Objects.requireNonNull(existing, "existing"));
   }

   @NotNull List<ResourcePackInfo> packs();

   @NotNull ResourcePackRequest packs(final @NotNull Iterable<? extends ResourcePackInfoLike> packs);

   @NotNull ResourcePackCallback callback();

   @NotNull ResourcePackRequest callback(final @NotNull ResourcePackCallback cb);

   boolean replace();

   @NotNull ResourcePackRequest replace(final boolean replace);

   boolean required();

   @Nullable Component prompt();

   default @NotNull ResourcePackRequest asResourcePackRequest() {
      return this;
   }

   @ApiStatus.NonExtendable
   public interface Builder extends AbstractBuilder<ResourcePackRequest>, ResourcePackRequestLike {
      @Contract("_, _ -> this")
      @NotNull Builder packs(final @NotNull ResourcePackInfoLike first, final @NotNull ResourcePackInfoLike... others);

      @Contract("_ -> this")
      @NotNull Builder packs(final @NotNull Iterable<? extends ResourcePackInfoLike> packs);

      @Contract("_ -> this")
      @NotNull Builder callback(final @NotNull ResourcePackCallback cb);

      @Contract("_ -> this")
      @NotNull Builder replace(final boolean replace);

      @Contract("_ -> this")
      @NotNull Builder required(final boolean required);

      @Contract("_ -> this")
      @NotNull Builder prompt(final @Nullable Component prompt);

      default @NotNull ResourcePackRequest asResourcePackRequest() {
         return (ResourcePackRequest)this.build();
      }
   }
}
