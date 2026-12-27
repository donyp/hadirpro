-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keep class com.hadirpro.app.core.network.** { *; }
-keepclassmembers class * {
    @kotlinx.serialization.Serializable <init>(...);
}
-dontwarn okhttp3.**
-dontwarn retrofit2.**
