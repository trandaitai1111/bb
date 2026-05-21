package ac.grim.grimac.shaded.incendo.cloud.processors.requirements;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;

@API(
   status = Status.STABLE,
   since = "1.0.0"
)
public interface Requirements<C, R extends Requirement<C, R>> extends Iterable<@NonNull R> {
   private static <C, R extends Requirement<C, R>> @NonNull List<@NonNull R> extractRequirements(final @NonNull List<@NonNull R> requirements) {
      Objects.requireNonNull(requirements, "requirements");
      List<R> extractedRequirements = new ArrayList();

      for(R requirement : requirements) {
         Objects.requireNonNull(requirement, "requirement");

         for(R parentRequirement : extractRequirements(requirement.parents())) {
            if (!extractedRequirements.contains(parentRequirement)) {
               extractedRequirements.add(parentRequirement);
            }
         }

         if (!extractedRequirements.contains(requirement)) {
            extractedRequirements.add(requirement);
         }
      }

      return List.copyOf(extractedRequirements);
   }

   static <C, R extends Requirement<C, R>> @NonNull Requirements<C, R> empty() {
      return new RequirementsImpl<C, R>(List.of());
   }

   static <C, R extends Requirement<C, R>> @NonNull Requirements<C, R> of(final @NonNull List<@NonNull R> requirements) {
      return new RequirementsImpl<C, R>(extractRequirements(requirements));
   }

   @SafeVarargs
   static <C, R extends Requirement<C, R>> @NonNull Requirements<C, R> of(final @NonNull R... requirements) {
      return of(Arrays.asList(requirements));
   }

   default Requirements<C, R> with(final R requirement) {
      List<R> requirements = new ArrayList(this.requirements());
      requirements.add(requirement);
      return of(requirements);
   }

   @NonNull List<@NonNull R> requirements();

   default @NonNull Iterator<@NonNull R> iterator() {
      return this.requirements().iterator();
   }
}
