package ac.grim.grimac.internal.storage.core;

import ac.grim.grimac.api.storage.backend.Backend;
import ac.grim.grimac.api.storage.category.Capability;
import ac.grim.grimac.api.storage.category.Category;
import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;

@ApiStatus.Internal
public final class CapabilityValidator {
   private CapabilityValidator() {
   }

   public static void validate(Map<Category<?>, Backend> routing) {
      List<String> errors = new ArrayList();

      for(Map.Entry<Category<?>, Backend> e : routing.entrySet()) {
         Category<?> cat = (Category)e.getKey();
         Backend b = (Backend)e.getValue();
         if (!b.supportedCategories().contains(cat)) {
            String var10001 = cat.id();
            errors.add("Category '" + var10001 + "' routed to backend '" + b.id() + "' which does not declare support for it.");
         } else {
            EnumSet<Capability> missing = EnumSet.copyOf(cat.requiredCapabilities());
            missing.removeAll(b.capabilities());
            if (!missing.isEmpty()) {
               String var10 = cat.id();
               errors.add("Category '" + var10 + "' requires capabilities " + String.valueOf(missing) + " not provided by backend '" + b.id() + "'.");
            }
         }
      }

      if (!errors.isEmpty()) {
         StringBuilder sb = new StringBuilder("[grim-datastore] routing validation failed:\n");

         for(String err : errors) {
            sb.append("  - ").append(err).append('\n');
         }

         sb.append("Edit database.yml routing or the backend config and restart.");
         throw new ValidationException(sb.toString());
      }
   }

   public static final class ValidationException extends RuntimeException {
      public ValidationException(String message) {
         super(message);
      }
   }
}
