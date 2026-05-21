package ac.grim.grimac.api.storage.backend;

import ac.grim.grimac.shaded.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
public record ApiVersion(int major, int minor) implements Comparable<ApiVersion> {
   public static final ApiVersion V1_0 = new ApiVersion(1, 0);
   public static final ApiVersion V2_0 = new ApiVersion(2, 0);
   public static final ApiVersion CURRENT;

   public boolean isCompatibleWith(ApiVersion required) {
      if (this.major != required.major) {
         return false;
      } else {
         return this.minor >= required.minor;
      }
   }

   public int compareTo(ApiVersion other) {
      int m = Integer.compare(this.major, other.major);
      return m != 0 ? m : Integer.compare(this.minor, other.minor);
   }

   public String toString() {
      return "v" + this.major + "." + this.minor;
   }

   static {
      CURRENT = V2_0;
   }
}
