package ac.grim.grimac.shaded.incendo.cloud.processors.requirements;

import ac.grim.grimac.shaded.incendo.cloud.Command;
import ac.grim.grimac.shaded.incendo.cloud.key.CloudKey;
import java.util.List;
import java.util.Objects;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;

@API(
   status = Status.STABLE,
   since = "1.0.0"
)
public final class RequirementApplicable<C, R extends Requirement<C, R>> implements Command.Builder.Applicable<C> {
   private final CloudKey<Requirements<C, R>> requirementKey;
   private final Requirements<C, R> requirements;

   public static <C, R extends Requirement<C, R>> @NonNull RequirementApplicableFactory<C, R> factory(final @NonNull CloudKey<Requirements<C, R>> requirementKey) {
      return new RequirementApplicableFactory<C, R>(requirementKey);
   }

   private RequirementApplicable(final @NonNull CloudKey<Requirements<C, R>> requirementKey, final @NonNull Requirements<C, R> requirements) {
      this.requirementKey = (CloudKey)Objects.requireNonNull(requirementKey, "requirementKey");
      this.requirements = (Requirements)Objects.requireNonNull(requirements, "requirements");
   }

   public Command.@NonNull Builder<C> applyToCommandBuilder(final Command.@NonNull Builder<C> builder) {
      return builder.meta(this.requirementKey, this.requirements);
   }

   @API(
      status = Status.STABLE,
      since = "1.0.0"
   )
   public static final class RequirementApplicableFactory<C, R extends Requirement<C, R>> {
      private final CloudKey<Requirements<C, R>> requirementKey;

      private RequirementApplicableFactory(final @NonNull CloudKey<Requirements<C, R>> requirementKey) {
         this.requirementKey = (CloudKey)Objects.requireNonNull(requirementKey, "requirementKey");
      }

      public @NonNull RequirementApplicable<C, R> create(final @NonNull Requirements<C, R> requirements) {
         Objects.requireNonNull(requirements, "requirements");
         return new RequirementApplicable<C, R>(this.requirementKey, requirements);
      }

      public @NonNull RequirementApplicable<C, R> create(final @NonNull List<@NonNull R> requirements) {
         Objects.requireNonNull(requirements, "requirements");
         return new RequirementApplicable<C, R>(this.requirementKey, Requirements.of(requirements));
      }

      @SafeVarargs
      public final @NonNull RequirementApplicable<C, R> create(final @NonNull R... requirements) {
         Objects.requireNonNull(requirements, "requirements");
         return new RequirementApplicable<C, R>(this.requirementKey, Requirements.of(requirements));
      }
   }
}
