package ac.grim.grimac.utils.common.arguments;

import ac.grim.grimac.platform.api.Platform;

public class CommonGrimArguments {
   private static final SystemArgumentFactory FACTORY = SystemArgumentFactory.Builder.of("Grim").optionModifier((builder) -> builder.key("Grim" + builder.options().getKey())).supportEnv().build();
   public static final SystemArgument<Boolean> KICK_ON_TRANSACTION_ERRORS;
   public static final SystemArgument<String> API_URL;
   public static final SystemArgument<String> PASTE_URL;
   public static final SystemArgument<Platform> PLATFORM_OVERRIDE;
   public static final SystemArgument<Integer> URL_TIMEOUT;
   public static final SystemArgument<Boolean> USE_CHAT_FAST_BYPASS;
   public static final SystemArgument<Boolean> KICK_ON_VIA_PROXY;

   static {
      KICK_ON_TRANSACTION_ERRORS = FACTORY.<Boolean>create(ArgumentUtils.string("KickOnTransactionTaskErrors", false));
      API_URL = FACTORY.<String>create(ArgumentUtils.string("APIUrl", "https://api.grim.ac/v1/server/"));
      PASTE_URL = FACTORY.<String>create(ArgumentUtils.string("PasteUrl", "https://paste.grim.ac/"));
      PLATFORM_OVERRIDE = FACTORY.<Platform>create(ArgumentUtils.platform("PlatformOverride"));
      URL_TIMEOUT = FACTORY.<Integer>create(ArgumentUtils.range("UrlTimeout", 10000, 1000, 60000));
      USE_CHAT_FAST_BYPASS = FACTORY.<Boolean>create(ArgumentUtils.string("ChatFastBypass", true));
      KICK_ON_VIA_PROXY = FACTORY.<Boolean>create(ArgumentUtils.string("KickOnViaProxy", true));
   }
}
