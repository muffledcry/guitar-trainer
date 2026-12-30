# Room & Kotlinx Serialization keep rules for R8 release builds
-keepattributes *Annotation*
-keep class com.muffledcry.guitartrainer.data.** { *; }
-keepclassmembers class * extends androidx.room.RoomDatabase {
    <init>(...);
}
-keep,includedescriptorclasses class com.muffledcry.guitartrainer.data.**$$serializer { *; }
