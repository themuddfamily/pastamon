# ============================================================
# Pastamon ProGuard/R8 rules
#
# Room, Hilt, and Compose ship consumer rules inside their AARs,
# so no rules are needed for them here. Only Gson (pure reflection)
# and name-round-tripped enums need explicit keeps.
# ============================================================

# ---- Readable crash stack traces (safe production default) ----
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# ============================================================
# Gson
# ============================================================
# Gson relies on generic signatures and annotations at runtime.
-keepattributes Signature
-keepattributes *Annotation*
-keepattributes InnerClasses,EnclosingMethod

# Anonymous TypeToken subclasses (object : TypeToken<List<...>>() {})
# need their generic supertype signatures preserved.
-keep,allowobfuscation,allowshrinking class com.google.gson.reflect.TypeToken
-keep,allowobfuscation,allowshrinking class * extends com.google.gson.reflect.TypeToken

# Classes (de)serialized by Gson via field reflection. These are private
# nested data classes inside the repository implementations, so the field
# names become JSON keys that are persisted in the Room database and must
# not be renamed or stripped:
#   com.pastamon.data.repository.RestaurantRepositoryImpl$SerializableStaff
#   com.pastamon.data.repository.RestaurantRepositoryImpl$SerializableFacility
#   com.pastamon.data.repository.RestaurantRepositoryImpl$SerializableMenuItem
#   com.pastamon.data.repository.RestaurantRepositoryImpl$SerializableMenu
#   com.pastamon.data.repository.CookingRepositoryImpl$SerializableDishEffect
# (SaveSerializer only serializes JDK collection types - List<String>,
# Set<Int>, Set<String> - which need no app-side keeps.)
-keep class com.pastamon.data.repository.*$Serializable* {
    <fields>;
    <init>(...);
}

# ============================================================
# Enums round-tripped by name (Enum.name persisted in the Room DB /
# JSON, restored with Enum.valueOf):
#   Gender, PastamonNature, StatusCondition, StaffRole, FacilityType,
#   DishQuality, Stat, SpecialDishEffect - all under com.pastamon.domain.model
# ============================================================
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keep enum com.pastamon.domain.model.** { *; }

# ============================================================
# kotlinx.coroutines (debugging-safe defaults; the artifacts ship
# their own consumer rules for everything else)
# ============================================================
-dontwarn kotlinx.coroutines.debug.**
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
