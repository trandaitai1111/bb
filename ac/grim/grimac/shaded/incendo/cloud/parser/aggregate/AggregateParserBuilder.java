package ac.grim.grimac.shaded.incendo.cloud.parser.aggregate;

import ac.grim.grimac.shaded.geantyref.TypeToken;
import ac.grim.grimac.shaded.incendo.cloud.component.CommandComponent;
import ac.grim.grimac.shaded.incendo.cloud.key.CloudKey;
import ac.grim.grimac.shaded.incendo.cloud.parser.ParserDescriptor;
import ac.grim.grimac.shaded.incendo.cloud.suggestion.SuggestionProvider;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;

@API(
   status = Status.STABLE
)
public class AggregateParserBuilder<C> {
   private final List<CommandComponent<C>> components;

   AggregateParserBuilder(final @NonNull List<? extends CommandComponent<C>> components) {
      this.components = Collections.unmodifiableList(components);
   }

   AggregateParserBuilder() {
      this.components = Collections.emptyList();
   }

   public final <O> @NonNull MappedAggregateParserBuilder<C, O> withMapper(final @NonNull TypeToken<O> valueType, final @NonNull AggregateResultMapper<C, O> mapper) {
      return new MappedAggregateParserBuilder<C, O>(this.components(), valueType, mapper);
   }

   public final <O> @NonNull MappedAggregateParserBuilder<C, O> withMapper(final @NonNull Class<O> valueType, final @NonNull AggregateResultMapper<C, O> mapper) {
      return new MappedAggregateParserBuilder<C, O>(this.components(), TypeToken.get(valueType), mapper);
   }

   public final <O> @NonNull MappedAggregateParserBuilder<C, O> withDirectMapper(final @NonNull Class<O> valueType, final AggregateResultMapper.@NonNull DirectSuccessMapper<C, O> mapper) {
      return new MappedAggregateParserBuilder<C, O>(this.components(), TypeToken.get(valueType), mapper);
   }

   public final <O> @NonNull MappedAggregateParserBuilder<C, O> withDirectMapper(final @NonNull TypeToken<O> valueType, final AggregateResultMapper.@NonNull DirectSuccessMapper<C, O> mapper) {
      return new MappedAggregateParserBuilder<C, O>(this.components(), valueType, mapper);
   }

   public @NonNull AggregateParserBuilder<C> withComponent(final @NonNull CommandComponent<C> component) {
      List<CommandComponent<C>> components = new ArrayList(this.components());
      components.add(component);
      return new AggregateParserBuilder<C>(components);
   }

   public <T> @NonNull AggregateParserBuilder<C> withComponent(final @NonNull String name, final @NonNull ParserDescriptor<C, T> parserDescriptor) {
      return this.withComponent(CommandComponent.builder().name(name).parser(parserDescriptor).build());
   }

   public <T> @NonNull AggregateParserBuilder<C> withComponent(final @NonNull String name, final @NonNull ParserDescriptor<C, T> parserDescriptor, final @NonNull SuggestionProvider<C> suggestionProvider) {
      return this.withComponent(CommandComponent.builder().name(name).parser(parserDescriptor).suggestionProvider(suggestionProvider).build());
   }

   public <T> @NonNull AggregateParserBuilder<C> withComponent(final @NonNull CloudKey<T> name, final @NonNull ParserDescriptor<C, T> parserDescriptor) {
      return this.withComponent(CommandComponent.builder().key(name).parser(parserDescriptor).build());
   }

   public <T> @NonNull AggregateParserBuilder<C> withComponent(final @NonNull CloudKey<T> name, final @NonNull ParserDescriptor<C, T> parserDescriptor, final @NonNull SuggestionProvider<C> suggestionProvider) {
      return this.withComponent(CommandComponent.builder().key(name).parser(parserDescriptor).suggestionProvider(suggestionProvider).build());
   }

   final @NonNull List<@NonNull CommandComponent<C>> components() {
      return this.components;
   }

   public static final class MappedAggregateParserBuilder<C, O> extends AggregateParserBuilder<C> {
      private final AggregateResultMapper<C, O> mapper;
      private final TypeToken<O> valueType;

      MappedAggregateParserBuilder(final @NonNull List<CommandComponent<C>> components, final @NonNull TypeToken<O> valueType, final @NonNull AggregateResultMapper<C, O> mapper) {
         super(components);
         this.valueType = valueType;
         this.mapper = mapper;
      }

      public @NonNull MappedAggregateParserBuilder<C, O> withComponent(final @NonNull CommandComponent<C> component) {
         List<CommandComponent<C>> components = new ArrayList(this.components());
         components.add(component);
         return new MappedAggregateParserBuilder<C, O>(components, this.valueType, this.mapper);
      }

      public <T> @NonNull MappedAggregateParserBuilder<C, O> withComponent(final @NonNull String name, final @NonNull ParserDescriptor<C, T> parserDescriptor) {
         return this.withComponent(CommandComponent.builder().name(name).parser(parserDescriptor).build());
      }

      public <T> @NonNull MappedAggregateParserBuilder<C, O> withComponent(final @NonNull String name, final @NonNull ParserDescriptor<C, T> parserDescriptor, final @NonNull SuggestionProvider<C> suggestionProvider) {
         return this.withComponent(CommandComponent.builder().name(name).parser(parserDescriptor).suggestionProvider(suggestionProvider).build());
      }

      public <T> @NonNull MappedAggregateParserBuilder<C, O> withComponent(final @NonNull CloudKey<T> name, final @NonNull ParserDescriptor<C, T> parserDescriptor) {
         return this.withComponent(CommandComponent.builder().key(name).parser(parserDescriptor).build());
      }

      public <T> @NonNull MappedAggregateParserBuilder<C, O> withComponent(final @NonNull CloudKey<T> name, final @NonNull ParserDescriptor<C, T> parserDescriptor, final @NonNull SuggestionProvider<C> suggestionProvider) {
         return this.withComponent(CommandComponent.builder().key(name).parser(parserDescriptor).suggestionProvider(suggestionProvider).build());
      }

      public @NonNull AggregateParser<C, O> build() {
         return new AggregateParserImpl<C, O>(this.components(), this.valueType, this.mapper);
      }
   }
}
