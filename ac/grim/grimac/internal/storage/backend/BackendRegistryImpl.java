package ac.grim.grimac.internal.storage.backend;

import ac.grim.grimac.api.storage.backend.BackendProvider;
import ac.grim.grimac.api.storage.backend.BackendRegistry;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@ApiStatus.Internal
public final class BackendRegistryImpl implements BackendRegistry {
   private final ConcurrentHashMap<String, BackendProvider> providers = new ConcurrentHashMap();

   public void register(@NotNull BackendProvider provider) {
      Objects.requireNonNull(provider, "provider");
      String id = (String)Objects.requireNonNull(provider.id(), "provider.id()");
      if (id.isBlank()) {
         throw new IllegalArgumentException("provider id must not be blank");
      } else {
         this.providers.put(id, provider);
      }
   }

   public @Nullable BackendProvider lookup(@NotNull String id) {
      Objects.requireNonNull(id, "id");
      return (BackendProvider)this.providers.get(id);
   }

   public @NotNull Set<@NotNull String> registeredIds() {
      return Set.copyOf(this.providers.keySet());
   }
}
