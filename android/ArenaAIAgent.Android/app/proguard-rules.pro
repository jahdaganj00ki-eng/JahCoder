# Keep data models used with kotlinx.serialization / Retrofit.
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keepclassmembers class com.arenaai.agent.data.model.** { *; }
-keep,includedescriptorclasses class com.arenaai.agent.data.model.** { *; }