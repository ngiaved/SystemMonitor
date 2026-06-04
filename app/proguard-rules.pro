# MPAndroidChart
-keep class com.github.mikephil.charting.** { *; }

# Keep data models
-keep class com.systemmonitor.data.model.** { *; }

# Keep service classes
-keep class com.systemmonitor.service.** { *; }

# Kotlin coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# Kotlin serialization (if used)
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
