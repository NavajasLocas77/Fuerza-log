# Reglas de R8 para FuerzaLog (optimizacion maxima)

# Mantener modelos serializables de respaldo JSON
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.personal.fuerzalog.data.backup.**$$serializer { *; }
-keepclassmembers class com.personal.fuerzalog.data.backup.** {
    *** Companion;
}
-keepclasseswithmembers class com.personal.fuerzalog.data.backup.** {
    kotlinx.serialization.KSerializer serializer(...);
}
