package ac.grim.grimac.shaded.incendo.cloud.bukkit.parser.location;

import ac.grim.grimac.shaded.incendo.cloud.bukkit.BukkitCaptionKeys;
import ac.grim.grimac.shaded.incendo.cloud.bukkit.BukkitCommandContextKeys;
import ac.grim.grimac.shaded.incendo.cloud.caption.Caption;
import ac.grim.grimac.shaded.incendo.cloud.caption.CaptionVariable;
import ac.grim.grimac.shaded.incendo.cloud.component.CommandComponent;
import ac.grim.grimac.shaded.incendo.cloud.context.CommandContext;
import ac.grim.grimac.shaded.incendo.cloud.context.CommandInput;
import ac.grim.grimac.shaded.incendo.cloud.exception.parsing.ParserException;
import ac.grim.grimac.shaded.incendo.cloud.parser.ArgumentParseResult;
import ac.grim.grimac.shaded.incendo.cloud.parser.ArgumentParser;
import ac.grim.grimac.shaded.incendo.cloud.parser.ParserDescriptor;
import ac.grim.grimac.shaded.incendo.cloud.parser.standard.IntegerParser;
import ac.grim.grimac.shaded.incendo.cloud.suggestion.BlockingSuggestionProvider;
import ac.grim.grimac.shaded.incendo.cloud.type.range.Range;
import java.util.List;
import java.util.stream.Collectors;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.BlockCommandSender;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.util.Vector;
import org.checkerframework.checker.nullness.qual.NonNull;

public final class LocationParser<C> implements ArgumentParser<C, Location>, BlockingSuggestionProvider.Strings<C> {
   private static final Range<Integer> SUGGESTION_RANGE = Range.intRange(Integer.MIN_VALUE, Integer.MAX_VALUE);
   private final LocationCoordinateParser<C> locationCoordinateParser = new LocationCoordinateParser<C>();

   @API(
      status = Status.STABLE,
      since = "2.0.0"
   )
   public static <C> @NonNull ParserDescriptor<C, Location> locationParser() {
      return ParserDescriptor.of(new LocationParser(), Location.class);
   }

   @API(
      status = Status.STABLE,
      since = "2.0.0"
   )
   public static <C> CommandComponent.@NonNull Builder<C, Location> locationComponent() {
      return CommandComponent.builder().parser(locationParser());
   }

   public ArgumentParseResult<Location> parse(final CommandContext<C> commandContext, final CommandInput commandInput) {
      if (commandInput.remainingTokens() < 3) {
         return ArgumentParseResult.<Location>failure(new LocationParseException(commandContext, LocationParser.LocationParseException.FailureReason.WRONG_FORMAT, commandInput.remainingInput()));
      } else {
         LocationCoordinate[] coordinates = new LocationCoordinate[3];

         for(int i = 0; i < 3; ++i) {
            if (commandInput.peekString().isEmpty()) {
               return ArgumentParseResult.<Location>failure(new LocationParseException(commandContext, LocationParser.LocationParseException.FailureReason.WRONG_FORMAT, commandInput.remainingInput()));
            }

            ArgumentParseResult<LocationCoordinate> coordinate = this.locationCoordinateParser.parse(commandContext, commandInput);
            if (coordinate.failure().isPresent()) {
               return ArgumentParseResult.<Location>failure((Throwable)coordinate.failure().get());
            }

            coordinates[i] = (LocationCoordinate)coordinate.parsedValue().orElseThrow(NullPointerException::new);
         }

         CommandSender bukkitSender = (CommandSender)commandContext.get(BukkitCommandContextKeys.BUKKIT_COMMAND_SENDER);
         Location originalLocation;
         if (bukkitSender instanceof BlockCommandSender) {
            originalLocation = ((BlockCommandSender)bukkitSender).getBlock().getLocation();
         } else if (bukkitSender instanceof Entity) {
            originalLocation = ((Entity)bukkitSender).getLocation();
         } else if (Bukkit.getWorlds().isEmpty()) {
            originalLocation = new Location((World)null, (double)0.0F, (double)0.0F, (double)0.0F);
         } else {
            originalLocation = new Location((World)Bukkit.getWorlds().get(0), (double)0.0F, (double)0.0F, (double)0.0F);
         }

         if (coordinates[0].type() == LocationCoordinateType.LOCAL == (coordinates[1].type() == LocationCoordinateType.LOCAL) && coordinates[0].type() == LocationCoordinateType.LOCAL == (coordinates[2].type() == LocationCoordinateType.LOCAL)) {
            if (coordinates[0].type() == LocationCoordinateType.ABSOLUTE) {
               originalLocation.setX(coordinates[0].coordinate());
            } else if (coordinates[0].type() == LocationCoordinateType.RELATIVE) {
               originalLocation.add(coordinates[0].coordinate(), (double)0.0F, (double)0.0F);
            }

            if (coordinates[1].type() == LocationCoordinateType.ABSOLUTE) {
               originalLocation.setY(coordinates[1].coordinate());
            } else if (coordinates[1].type() == LocationCoordinateType.RELATIVE) {
               originalLocation.add((double)0.0F, coordinates[1].coordinate(), (double)0.0F);
            }

            if (coordinates[2].type() == LocationCoordinateType.ABSOLUTE) {
               originalLocation.setZ(coordinates[2].coordinate());
            } else {
               if (coordinates[2].type() != LocationCoordinateType.RELATIVE) {
                  Vector declaredPos = new Vector(coordinates[0].coordinate(), coordinates[1].coordinate(), coordinates[2].coordinate());
                  return ArgumentParseResult.<Location>success(toLocalSpace(originalLocation, declaredPos));
               }

               originalLocation.add((double)0.0F, (double)0.0F, coordinates[2].coordinate());
            }

            return ArgumentParseResult.<Location>success(originalLocation);
         } else {
            return ArgumentParseResult.<Location>failure(new LocationParseException(commandContext, LocationParser.LocationParseException.FailureReason.MIXED_LOCAL_ABSOLUTE, ""));
         }
      }
   }

   static @NonNull Location toLocalSpace(final @NonNull Location originalLocation, final @NonNull Vector declaredPos) {
      double cosYaw = Math.cos((double)toRadians(originalLocation.getYaw() + 90.0F));
      double sinYaw = Math.sin((double)toRadians(originalLocation.getYaw() + 90.0F));
      double cosPitch = Math.cos((double)toRadians(-originalLocation.getPitch()));
      double sinPitch = Math.sin((double)toRadians(-originalLocation.getPitch()));
      double cosNegYaw = Math.cos((double)toRadians(-originalLocation.getPitch() + 90.0F));
      double sinNegYaw = Math.sin((double)toRadians(-originalLocation.getPitch() + 90.0F));
      Vector zModifier = new Vector(cosYaw * cosPitch, sinPitch, sinYaw * cosPitch);
      Vector yModifier = new Vector(cosYaw * cosNegYaw, sinNegYaw, sinYaw * cosNegYaw);
      Vector xModifier = zModifier.crossProduct(yModifier).multiply(-1);
      double xOffset = dotProduct(declaredPos, xModifier.getX(), yModifier.getX(), zModifier.getX());
      double yOffset = dotProduct(declaredPos, xModifier.getY(), yModifier.getY(), zModifier.getY());
      double zOffset = dotProduct(declaredPos, xModifier.getZ(), yModifier.getZ(), zModifier.getZ());
      return originalLocation.add(xOffset, yOffset, zOffset);
   }

   private static double dotProduct(final Vector location, final double x, final double y, final double z) {
      return location.getX() * x + location.getY() * y + location.getZ() * z;
   }

   private static float toRadians(final float degrees) {
      return degrees * (float)Math.PI / 180.0F;
   }

   public @NonNull Iterable<@NonNull String> stringSuggestions(final @NonNull CommandContext<C> commandContext, final @NonNull CommandInput input) {
      return getSuggestions(3, commandContext, input);
   }

   static <C> @NonNull List<@NonNull String> getSuggestions(final int components, final @NonNull CommandContext<C> commandContext, final @NonNull CommandInput input) {
      CommandInput inputCopy = input.copy();
      int idx = input.cursor();

      for(int i = 0; i < components; ++i) {
         idx = input.cursor();
         if (!input.hasRemainingInput(true)) {
            break;
         }

         ArgumentParseResult<LocationCoordinate> coordinateResult = (new LocationCoordinateParser<LocationCoordinate>()).parse(commandContext, input);
         if (coordinateResult.failure().isPresent()) {
            break;
         }
      }

      input.cursor(idx);
      if (input.hasRemainingInput() && (input.peek() == '~' || input.peek() == '^')) {
         input.read();
      }

      String prefix = inputCopy.difference(input, true);
      return (List)IntegerParser.getSuggestions(SUGGESTION_RANGE, input).stream().map((string) -> prefix + string).collect(Collectors.toList());
   }

   static class LocationParseException extends ParserException {
      protected LocationParseException(final @NonNull CommandContext<?> context, final @NonNull FailureReason reason, final @NonNull String input) {
         super(LocationParser.class, context, reason.caption(), CaptionVariable.of("input", input));
      }

      public static enum FailureReason {
         WRONG_FORMAT(BukkitCaptionKeys.ARGUMENT_PARSE_FAILURE_LOCATION_INVALID_FORMAT),
         MIXED_LOCAL_ABSOLUTE(BukkitCaptionKeys.ARGUMENT_PARSE_FAILURE_LOCATION_MIXED_LOCAL_ABSOLUTE);

         private final Caption caption;

         private FailureReason(final Caption caption) {
            this.caption = caption;
         }

         public @NonNull Caption caption() {
            return this.caption;
         }

         // $FF: synthetic method
         private static FailureReason[] $values() {
            return new FailureReason[]{WRONG_FORMAT, MIXED_LOCAL_ABSOLUTE};
         }
      }
   }
}
