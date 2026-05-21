package ac.grim.grimac.shaded.kyori.adventure.text.minimessage.tag.resolver;

import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.tag.Tag;
import java.util.Map;
import java.util.Objects;

final class MapTagResolver implements TagResolver.WithoutArguments, MappableResolver {
   private final Map<String, ? extends Tag> tagMap;

   MapTagResolver(final @NotNull Map<String, ? extends Tag> placeholderMap) {
      this.tagMap = placeholderMap;
   }

   public @Nullable Tag resolve(final @NotNull String name) {
      return (Tag)this.tagMap.get(name);
   }

   public boolean has(final @NotNull String name) {
      return this.tagMap.containsKey(name);
   }

   public boolean contributeToMap(final @NotNull Map<String, Tag> map) {
      map.putAll(this.tagMap);
      return true;
   }

   public boolean equals(final @Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof MapTagResolver)) {
         return false;
      } else {
         MapTagResolver that = (MapTagResolver)other;
         return Objects.equals(this.tagMap, that.tagMap);
      }
   }

   public int hashCode() {
      return Objects.hash(new Object[]{this.tagMap});
   }
}
