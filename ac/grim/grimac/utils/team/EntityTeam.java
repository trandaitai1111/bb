package ac.grim.grimac.utils.team;

import ac.grim.grimac.player.GrimPlayer;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.protocol.player.UserProfile;
import ac.grim.grimac.shaded.com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerTeams;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import lombok.Generated;

public final class EntityTeam {
   public final String name;
   public final Set<String> entries = new HashSet();
   private final GrimPlayer player;
   private WrapperPlayServerTeams.CollisionRule collisionRule;

   public EntityTeam(GrimPlayer player, String name) {
      this.player = player;
      this.name = name;
   }

   public void update(WrapperPlayServerTeams teams) {
      teams.getTeamInfo().ifPresent((info) -> this.collisionRule = info.getCollisionRule());
      TeamHandler teamHandler = (TeamHandler)this.player.checkManager.getPacketCheck(TeamHandler.class);
      WrapperPlayServerTeams.TeamMode mode = teams.getTeamMode();
      if (mode != WrapperPlayServerTeams.TeamMode.ADD_ENTITIES && mode != WrapperPlayServerTeams.TeamMode.CREATE) {
         if (mode == WrapperPlayServerTeams.TeamMode.REMOVE_ENTITIES) {
            label64:
            for(String teamPlayer : teams.getPlayers()) {
               if (teamPlayer.equals(this.player.user.getName())) {
                  teamHandler.setPlayerTeam((EntityTeam)null);
               } else {
                  for(UserProfile profile : this.player.compensatedEntities.profiles.values()) {
                     if (profile.getName() != null && profile.getName().equals(teamPlayer)) {
                        String uuid = profile.getUUID().toString();
                        this.entries.remove(uuid);
                        teamHandler.removeEntityFromTeam(uuid);
                        continue label64;
                     }
                  }

                  teamHandler.removeEntityFromTeam(teamPlayer);
                  this.entries.remove(teamPlayer);
               }
            }
         } else if (mode == WrapperPlayServerTeams.TeamMode.REMOVE) {
            EntityTeam playersTeam = teamHandler.getPlayerTeam();
            if (playersTeam != null && playersTeam.name.equals(this.name)) {
               teamHandler.setPlayerTeam((EntityTeam)null);
            }

            for(String entry : this.entries) {
               teamHandler.removeEntityFromTeam(entry);
            }

            this.entries.clear();
         }
      } else {
         label81:
         for(String teamPlayer : teams.getPlayers()) {
            if (teamPlayer.equals(this.player.user.getName())) {
               teamHandler.setPlayerTeam(this);
            } else {
               for(UserProfile profile : this.player.compensatedEntities.profiles.values()) {
                  if (profile.getName() != null && profile.getName().equals(teamPlayer)) {
                     teamHandler.addEntityToTeam(profile.getUUID().toString(), this);
                     continue label81;
                  }
               }

               teamHandler.addEntityToTeam(teamPlayer, this);
            }
         }
      }

   }

   public boolean equals(Object o) {
      boolean var10000;
      if (this != o) {
         label26: {
            if (o instanceof EntityTeam) {
               EntityTeam t = (EntityTeam)o;
               if (Objects.equals(this.name, t.name)) {
                  break label26;
               }
            }

            var10000 = false;
            return var10000;
         }
      }

      var10000 = true;
      return var10000;
   }

   public int hashCode() {
      return Objects.hash(new Object[]{this.name});
   }

   @Generated
   public WrapperPlayServerTeams.CollisionRule getCollisionRule() {
      return this.collisionRule;
   }
}
