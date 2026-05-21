package ac.grim.grimac.shaded.kyori.adventure.text.minimessage.tag.resolver;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;
import ac.grim.grimac.shaded.jetbrains.annotations.NotNull;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.text.minimessage.tag.Tag;
import java.util.function.Supplier;

@ApiStatus.NonExtendable
public interface ArgumentQueue {
   Tag.@NotNull Argument pop();

   Tag.@NotNull Argument popOr(final @NotNull String errorMessage);

   Tag.@NotNull Argument popOr(final @NotNull Supplier<String> errorMessage);

   Tag.@Nullable Argument peek();

   boolean hasNext();

   void reset();
}
