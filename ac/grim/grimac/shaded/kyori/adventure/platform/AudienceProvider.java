package ac.grim.grimac.shaded.kyori.adventure.platform;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.kyori.adventure.audience.Audience;
import ac.grim.grimac.shaded.kyori.adventure.key.Key;
import ac.grim.grimac.shaded.kyori.adventure.pointer.Pointered;
import ac.grim.grimac.shaded.kyori.adventure.text.flattener.ComponentFlattener;
import ac.grim.grimac.shaded.kyori.adventure.text.renderer.ComponentRenderer;
import java.util.UUID;
import java.util.function.Function;

public interface AudienceProvider extends AutoCloseable {
   @NotNull Audience all();

   @NotNull Audience console();

   @NotNull Audience players();

   @NotNull Audience player(final @NotNull UUID playerId);

   default @NotNull Audience permission(final @NotNull Key permission) {
      return this.permission(permission.namespace() + '.' + permission.value());
   }

   @NotNull Audience permission(final @NotNull String permission);

   @NotNull Audience world(final @NotNull Key world);

   @NotNull Audience server(final @NotNull String serverName);

   @NotNull ComponentFlattener flattener();

   void close();

   public interface Builder<P extends AudienceProvider, B extends Builder<P, B>> {
      @NotNull B componentRenderer(final @NotNull ComponentRenderer<Pointered> componentRenderer);

      @NotNull B partition(final @NotNull Function<Pointered, ?> partitionFunction);

      default <T> @NotNull B componentRenderer(final @NotNull Function<Pointered, T> partition, final @NotNull ComponentRenderer<T> componentRenderer) {
         return (B)this.partition(partition).componentRenderer(componentRenderer.mapContext(partition));
      }

      @NotNull P build();
   }
}
