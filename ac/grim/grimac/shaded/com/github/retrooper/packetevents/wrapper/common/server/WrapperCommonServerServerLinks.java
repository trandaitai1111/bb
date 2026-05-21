package ac.grim.grimac.shaded.com.github.retrooper.packetevents.wrapper.common.server;

import ac.grim.grimac.shaded.com.github.retrooper.packetevents.event.PacketSendEvent;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.packettype.PacketTypeCommon;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.wrapper.PacketWrapper;
import ac.grim.grimac.shaded.jetbrains.annotations.Nullable;
import ac.grim.grimac.shaded.kyori.adventure.text.Component;
import java.util.List;
import java.util.Objects;

public abstract class WrapperCommonServerServerLinks<T extends WrapperCommonServerServerLinks<T>> extends PacketWrapper<T> {
   private List<ServerLink> links;

   public WrapperCommonServerServerLinks(PacketSendEvent event) {
      super(event);
   }

   public WrapperCommonServerServerLinks(PacketTypeCommon packetType, List<ServerLink> links) {
      super(packetType);
      this.links = links;
   }

   public void read() {
      this.links = this.readList(ServerLink::read);
   }

   public void write() {
      this.writeList(this.links, ServerLink::write);
   }

   public void copy(T wrapper) {
      this.links = ((WrapperCommonServerServerLinks)wrapper).getLinks();
   }

   public List<ServerLink> getLinks() {
      return this.links;
   }

   public void setLinks(List<ServerLink> links) {
      this.links = links;
   }

   public static enum KnownType {
      BUG_REPORT,
      COMMUNITY_GUIDELINES,
      SUPPORT,
      STATUS,
      FEEDBACK,
      COMMUNITY,
      WEBSITE,
      FORUMS,
      NEWS,
      ANNOUNCEMENTS;

      // $FF: synthetic method
      private static KnownType[] $values() {
         return new KnownType[]{BUG_REPORT, COMMUNITY_GUIDELINES, SUPPORT, STATUS, FEEDBACK, COMMUNITY, WEBSITE, FORUMS, NEWS, ANNOUNCEMENTS};
      }
   }

   public static final class ServerLink {
      private final @Nullable KnownType knownType;
      private final @Nullable Component customType;
      private final String url;

      public ServerLink(@Nullable KnownType knownType, @Nullable Component customType, String url) {
         if (knownType == null == (customType == null)) {
            throw new IllegalStateException("Illegal state of both known type and custom type combined: " + knownType + " / " + customType);
         } else {
            this.knownType = knownType;
            this.customType = customType;
            this.url = url;
         }
      }

      public static ServerLink read(PacketWrapper<?> wrapper) {
         KnownType knownType;
         Component customType;
         if (wrapper.readBoolean()) {
            knownType = (KnownType)wrapper.readEnum(WrapperCommonServerServerLinks.KnownType.values());
            customType = null;
         } else {
            knownType = null;
            customType = wrapper.readComponent();
         }

         String url = wrapper.readString();
         return new ServerLink(knownType, customType, url);
      }

      public static void write(PacketWrapper<?> wrapper, ServerLink link) {
         if (link.getKnownType() != null) {
            wrapper.writeBoolean(true);
            wrapper.writeEnum(link.getKnownType());
         } else {
            assert link.getCustomType() != null;

            wrapper.writeBoolean(false);
            wrapper.writeComponent(link.getCustomType());
         }

         wrapper.writeString(link.getUrl());
      }

      public ServerLink(KnownType knownType, String url) {
         this(knownType, (Component)null, url);
      }

      public ServerLink(Component customType, String url) {
         this((KnownType)null, customType, url);
      }

      public @Nullable KnownType getKnownType() {
         return this.knownType;
      }

      public @Nullable Component getCustomType() {
         return this.customType;
      }

      public String getUrl() {
         return this.url;
      }

      public boolean equals(Object obj) {
         if (this == obj) {
            return true;
         } else if (!(obj instanceof ServerLink)) {
            return false;
         } else {
            ServerLink that = (ServerLink)obj;
            if (this.knownType != that.knownType) {
               return false;
            } else {
               return !Objects.equals(this.customType, that.customType) ? false : this.url.equals(that.url);
            }
         }
      }

      public int hashCode() {
         return Objects.hash(new Object[]{this.knownType, this.customType, this.url});
      }

      public String toString() {
         return "ServerLink{knownType=" + this.knownType + ", customType=" + this.customType + ", url='" + this.url + '\'' + '}';
      }
   }
}
