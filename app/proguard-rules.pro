# Reglas de R8 / ProGuard para compilación de release (Google Play Store)

# Conservar metadatos de genéricos y anotaciones usados por Retrofit, Gson y Room
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes *Annotation*
-keepattributes SourceFile, LineNumberTable

# Modelos y DTOs serializados con Gson (Free Dictionary API y caché local en SharedPreferences)
-keep class com.upchiapas.mathenglishquest.data.remote.dictionary.model.** { *; }
-keep class com.upchiapas.mathenglishquest.domain.dictionary.model.** { *; }
-keep class com.upchiapas.mathenglishquest.data.model.** { *; }

# Modelos de documentos de Firebase Firestore y entidades/proyecciones de Room
-keep class com.upchiapas.mathenglishquest.data.remote.firebase.model.** { *; }
-keep class com.upchiapas.mathenglishquest.data.local.room.entity.** { *; }
-keep class com.upchiapas.mathenglishquest.data.local.room.model.** { *; }

# Interfaz de Retrofit para el diccionario
-keep interface com.upchiapas.mathenglishquest.data.remote.dictionary.DictionaryApi { *; }

# Reglas recomendadas de Gson para evitar ofuscación de campos reflejados
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken
