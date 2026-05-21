package ac.grim.grimac.shaded.incendo.cloud.parser;

import ac.grim.grimac.shaded.incendo.cloud.context.CommandContext;
import ac.grim.grimac.shaded.incendo.cloud.context.CommandInput;
import ac.grim.grimac.shaded.incendo.cloud.suggestion.SuggestionProvider;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

@API(
   status = Status.INTERNAL
)
public final class MappedArgumentParserImpl<C, I, O> implements MappedArgumentParser<C, I, O>, ArgumentParser.FutureArgumentParser<C, O> {
   private final ArgumentParser<C, I> base;
   private final MappedArgumentParser.Mapper<C, I, O> mapper;

   MappedArgumentParserImpl(final ArgumentParser<C, I> base, final MappedArgumentParser.Mapper<C, I, O> mapper) {
      this.base = base;
      this.mapper = mapper;
   }

   public @NonNull ArgumentParser<C, I> baseParser() {
      return this.base;
   }

   public @NonNull CompletableFuture<@NonNull ArgumentParseResult<O>> parseFuture(final @NonNull CommandContext<@NonNull C> commandContext, final @NonNull CommandInput commandInput) {
      return this.base.parseFuture(commandContext, commandInput).thenCompose((result) -> this.mapper.map(commandContext, result));
   }

   public @NonNull SuggestionProvider<C> suggestionProvider() {
      return this.base.suggestionProvider();
   }

   public <O1> ArgumentParser.@NonNull FutureArgumentParser<C, O1> flatMap(final MappedArgumentParser.Mapper<C, O, O1> mapper) {
      Objects.requireNonNull(mapper, "mapper");
      return new MappedArgumentParserImpl(this.base, (ctx, orig) -> this.mapper.map(ctx, orig).thenCompose((mapped) -> mapper.map(ctx, mapped)));
   }

   public int hashCode() {
      return 31 + this.base.hashCode() + 7 * this.mapper.hashCode();
   }

   public boolean equals(final @Nullable Object other) {
      if (!(other instanceof MappedArgumentParserImpl)) {
         return false;
      } else {
         MappedArgumentParserImpl<?, ?, ?> that = (MappedArgumentParserImpl)other;
         return this.base.equals(that.base) && this.mapper.equals(that.mapper);
      }
   }

   public String toString() {
      return "MappedArgumentParserImpl{base=" + this.base + ',' + "mapper=" + this.mapper + '}';
   }
}
