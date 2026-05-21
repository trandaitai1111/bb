package ac.grim.grimac.shaded.incendo.cloud.brigadier.permission;

import ac.grim.grimac.shaded.geantyref.GenericTypeReflector;
import ac.grim.grimac.shaded.incendo.cloud.SenderMapper;
import ac.grim.grimac.shaded.incendo.cloud.internal.CommandNode;
import ac.grim.grimac.shaded.incendo.cloud.permission.Permission;
import java.lang.reflect.Type;
import java.util.Collections;
import java.util.Map;
import java.util.function.Predicate;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;

@API(
   status = Status.INTERNAL,
   since = "2.0.0"
)
public final class BrigadierPermissionPredicate<C, S> implements Predicate<S> {
   private final SenderMapper<S, C> senderMapper;
   private final BrigadierPermissionChecker<C> permissionChecker;
   private final CommandNode<?> node;

   public BrigadierPermissionPredicate(final @NonNull SenderMapper<S, C> senderMapper, final @NonNull BrigadierPermissionChecker<C> permissionChecker, final @NonNull CommandNode<?> node) {
      this.senderMapper = senderMapper;
      this.permissionChecker = permissionChecker;
      this.node = node;
   }

   public boolean test(final @NonNull S source) {
      C cloudSender = this.senderMapper.map(source);
      Map<Type, Permission> accessMap = (Map)this.node.nodeMeta().getOrDefault(CommandNode.META_KEY_ACCESS, Collections.emptyMap());

      for(Map.Entry<Type, Permission> entry : accessMap.entrySet()) {
         if (GenericTypeReflector.isSuperType((Type)entry.getKey(), cloudSender.getClass()) && this.permissionChecker.hasPermission(cloudSender, (Permission)entry.getValue())) {
            return true;
         }
      }

      return false;
   }
}
