package ac.grim.grimac.shaded.incendo.cloud.brigadier.parser;

import ac.grim.grimac.shaded.incendo.cloud.brigadier.suggestion.TooltipSuggestion;
import ac.grim.grimac.shaded.incendo.cloud.context.CommandContext;
import ac.grim.grimac.shaded.incendo.cloud.context.CommandInput;
import ac.grim.grimac.shaded.incendo.cloud.parser.ArgumentParseResult;
import ac.grim.grimac.shaded.incendo.cloud.parser.ArgumentParser;
import ac.grim.grimac.shaded.incendo.cloud.suggestion.Suggestion;
import ac.grim.grimac.shaded.incendo.cloud.suggestion.SuggestionProvider;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.RedirectModifier;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.StringRange;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.tree.CommandNode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

public class WrappedBrigadierParser<C, T> implements ArgumentParser<C, T>, SuggestionProvider<C> {
   public static final String COMMAND_CONTEXT_BRIGADIER_NATIVE_SENDER = "_cloud_brigadier_native_sender";
   private final Supplier<ArgumentType<T>> nativeType;
   private final @Nullable ParseFunction<T> parse;

   public WrappedBrigadierParser(final ArgumentType<T> argumentType) {
      this((Supplier)(() -> argumentType));
   }

   public WrappedBrigadierParser(final Supplier<ArgumentType<T>> argumentTypeSupplier) {
      this(argumentTypeSupplier, (ParseFunction)null);
   }

   @API(
      status = Status.STABLE,
      since = "2.0.0"
   )
   public WrappedBrigadierParser(final Supplier<ArgumentType<T>> argumentTypeSupplier, final @Nullable ParseFunction<T> parse) {
      Objects.requireNonNull(argumentTypeSupplier, "brigadierType");
      this.nativeType = argumentTypeSupplier;
      this.parse = parse;
   }

   public final ArgumentType<T> nativeArgumentType() {
      return (ArgumentType)this.nativeType.get();
   }

   public final @NonNull ArgumentParseResult<@NonNull T> parse(final @NonNull CommandContext<@NonNull C> commandContext, final @NonNull CommandInput commandInput) {
      StringReader reader = CloudStringReader.of(commandInput);

      try {
         T result = (T)(this.parse != null ? this.parse.apply((ArgumentType)this.nativeType.get(), reader) : ((ArgumentType)this.nativeType.get()).parse(reader));
         return ArgumentParseResult.<T>success(result);
      } catch (CommandSyntaxException ex) {
         return ArgumentParseResult.<T>failure(ex);
      }
   }

   public final @NonNull CompletableFuture<@NonNull Iterable<@NonNull Suggestion>> suggestionsFuture(final @NonNull CommandContext<C> commandContext, final @NonNull CommandInput input) {
      com.mojang.brigadier.context.CommandContext<Object> reverseMappedContext = new com.mojang.brigadier.context.CommandContext(commandContext.getOrDefault("_cloud_brigadier_native_sender", commandContext.sender()), input.input(), Collections.emptyMap(), (Command)null, (CommandNode)null, Collections.emptyList(), StringRange.at(input.cursor()), (com.mojang.brigadier.context.CommandContext)null, (RedirectModifier)null, false);
      return ((ArgumentType)this.nativeType.get()).listSuggestions(reverseMappedContext, new SuggestionsBuilder(input.input(), input.cursor())).thenApply((suggestions) -> {
         List<Suggestion> cloud = new ArrayList();

         for(com.mojang.brigadier.suggestion.Suggestion suggestion : suggestions.getList()) {
            String beforeSuggestion = input.input().substring(input.cursor(), suggestion.getRange().getStart());
            String afterSuggestion = input.input().substring(suggestion.getRange().getEnd());
            if (beforeSuggestion.isEmpty() && afterSuggestion.isEmpty()) {
               cloud.add(TooltipSuggestion.suggestion(suggestion.getText(), suggestion.getTooltip()));
            } else {
               cloud.add(TooltipSuggestion.suggestion(beforeSuggestion + suggestion.getText() + afterSuggestion, suggestion.getTooltip()));
            }
         }

         return cloud;
      });
   }

   @API(
      status = Status.STABLE,
      since = "1.8.0"
   )
   @FunctionalInterface
   public interface ParseFunction<T> {
      T apply(ArgumentType<T> type, StringReader reader) throws CommandSyntaxException;
   }
}
