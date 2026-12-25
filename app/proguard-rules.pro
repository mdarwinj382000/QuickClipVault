# QuickClip Vault — R8 / ProGuard rules

# Preserve RoomDatabase subclasses and generated *_Impl classes
-keep class * extends androidx.room.RoomDatabase {
    <init>();
}
-keep class **_Impl {
    <init>();
    *;
}
-dontwarn androidx.room.paging.**

# Preserve Room entity fields and constructors
-keep @androidx.room.Entity class * {
    <init>(...);
    <fields>;
}

# Preserve Room DAO interfaces
-keep @androidx.room.Dao interface * {
    *;
}

# Keep Kotlin metadata needed by reflection/coroutines if inspected
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod
-keepattributes SourceFile, LineNumberTable
-renamesourcefileattribute SourceFile
