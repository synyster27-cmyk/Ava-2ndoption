# Ava Stage 8: keep this file deliberately narrow.
# Android Gradle Plugin's optimized default rules handle standard Android/Kotlin code.
# Add targeted keep rules only when release testing demonstrates a reflection/JNI need.

# v4_5: keep file names and line numbers in release stack traces (Logcat / crash reports). The mapping file in
# app/build/outputs/mapping/release/mapping.txt turns obfuscated names back into real ones (retrace).
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
