package ac.grim.grimac.shaded.incendo.cloud.component;

import ac.grim.grimac.shaded.geantyref.TypeToken;
import ac.grim.grimac.shaded.incendo.cloud.component.preprocessor.ComponentPreprocessor;
import ac.grim.grimac.shaded.incendo.cloud.description.Description;
import ac.grim.grimac.shaded.incendo.cloud.key.CloudKey;
import ac.grim.grimac.shaded.incendo.cloud.key.CloudKeyHolder;
import ac.grim.grimac.shaded.incendo.cloud.parser.ArgumentParser;
import ac.grim.grimac.shaded.incendo.cloud.suggestion.SuggestionProvider;
import java.util.Collection;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

@API(
   status = Status.STABLE
)
public final class TypedCommandComponent<C, T> extends CommandComponent<C> implements CloudKeyHolder<T> {
   TypedCommandComponent(final @NonNull String name, final @NonNull ArgumentParser<C, ?> parser, final @NonNull TypeToken<?> valueType, final @NonNull Description description, final CommandComponent.@NonNull ComponentType componentType, final @Nullable DefaultValue<C, ?> defaultValue, final @NonNull SuggestionProvider<C> suggestionProvider, final @NonNull Collection<@NonNull ComponentPreprocessor<C>> componentPreprocessors) {
      super(name, parser, valueType, description, componentType, defaultValue, suggestionProvider, componentPreprocessors);
   }

   public @NonNull TypeToken<T> valueType() {
      return super.valueType();
   }

   public @NonNull ArgumentParser<C, T> parser() {
      return super.parser();
   }

   public @Nullable DefaultValue<C, T> defaultValue() {
      return super.defaultValue();
   }

   public @NonNull CloudKey<T> key() {
      return CloudKey.of(this.name(), this.valueType());
   }
}
