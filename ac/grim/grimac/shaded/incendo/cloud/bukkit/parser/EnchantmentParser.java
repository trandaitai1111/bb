package ac.grim.grimac.shaded.incendo.cloud.bukkit.parser;

import ac.grim.grimac.shaded.incendo.cloud.bukkit.BukkitCaptionKeys;
import ac.grim.grimac.shaded.incendo.cloud.caption.CaptionVariable;
import ac.grim.grimac.shaded.incendo.cloud.component.CommandComponent;
import ac.grim.grimac.shaded.incendo.cloud.context.CommandContext;
import ac.grim.grimac.shaded.incendo.cloud.context.CommandInput;
import ac.grim.grimac.shaded.incendo.cloud.exception.parsing.ParserException;
import ac.grim.grimac.shaded.incendo.cloud.parser.ArgumentParseResult;
import ac.grim.grimac.shaded.incendo.cloud.parser.ArgumentParser;
import ac.grim.grimac.shaded.incendo.cloud.parser.ParserDescriptor;
import ac.grim.grimac.shaded.incendo.cloud.suggestion.BlockingSuggestionProvider;
import java.util.ArrayList;
import java.util.List;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.checkerframework.checker.nullness.qual.NonNull;

public final class EnchantmentParser<C> implements ArgumentParser<C, Enchantment>, BlockingSuggestionProvider.Strings<C> {
   @API(
      status = Status.STABLE,
      since = "2.0.0"
   )
   public static <C> @NonNull ParserDescriptor<C, Enchantment> enchantmentParser() {
      return ParserDescriptor.of(new EnchantmentParser(), Enchantment.class);
   }

   @API(
      status = Status.STABLE,
      since = "2.0.0"
   )
   public static <C> CommandComponent.@NonNull Builder<C, Enchantment> enchantmentComponent() {
      return CommandComponent.builder().parser(enchantmentParser());
   }

   public @NonNull ArgumentParseResult<Enchantment> parse(final @NonNull CommandContext<C> commandContext, final @NonNull CommandInput commandInput) {
      String input = commandInput.peekString();

      NamespacedKey key;
      try {
         if (input.contains(":")) {
            key = new NamespacedKey(commandInput.readUntilAndSkip(':'), commandInput.readString());
         } else {
            key = NamespacedKey.minecraft(commandInput.readString());
         }
      } catch (Exception var6) {
         return ArgumentParseResult.<Enchantment>failure(new EnchantmentParseException(input, commandContext));
      }

      Enchantment enchantment = Enchantment.getByKey(key);
      return enchantment == null ? ArgumentParseResult.failure(new EnchantmentParseException(input, commandContext)) : ArgumentParseResult.success(enchantment);
   }

   public @NonNull Iterable<@NonNull String> stringSuggestions(final @NonNull CommandContext<C> commandContext, final @NonNull CommandInput input) {
      List<String> completions = new ArrayList();

      for(Enchantment value : Enchantment.values()) {
         if (value.getKey().getNamespace().equals("minecraft")) {
            completions.add(value.getKey().getKey());
         } else {
            completions.add(value.getKey().toString());
         }
      }

      return completions;
   }

   public static final class EnchantmentParseException extends ParserException {
      private final String input;

      public EnchantmentParseException(final @NonNull String input, final @NonNull CommandContext<?> context) {
         super(EnchantmentParser.class, context, BukkitCaptionKeys.ARGUMENT_PARSE_FAILURE_ENCHANTMENT, CaptionVariable.of("input", input));
         this.input = input;
      }

      public @NonNull String input() {
         return this.input;
      }
   }
}
