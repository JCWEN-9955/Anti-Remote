# Preserve line numbers and file names for crash reporting
-keepattributes SourceFile,LineNumberTable

# The database stores these classes as JSON by field name. Renaming a field would make the remotes
# of existing users unreadable after an update.
-keep class com.monuk7735.nope.remote.models.** { *; }
-keep class com.monuk7735.nope.remote.infrared.patterns.IRPattern { *; }
-keep class com.monuk7735.nope.remote.infrared.patterns.IRPatternType { *; }

# Keep Parcelable implementations (for @Parcelize)
-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}
