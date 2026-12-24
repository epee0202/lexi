# Add project specific ProGuard rules here.
# Keep kotlinx.serialization serializers for asset JSON models.
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.epee0202.lexi.data.model.**$$serializer { *; }
-keepclassmembers class com.epee0202.lexi.data.model.** {
    *** Companion;
}
-keepclasseswithmembers class com.epee0202.lexi.data.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
