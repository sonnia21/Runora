# Runora

## Kompatibilita testov schémy Room

Debug zostavenie používa Kotlinx Serialization BOM 1.8.1, aby sa verzia
`core` v APK zhodovala s verziou `json` používanou pri čítaní schémy Room
2.8.2. Na API 26 test otvorenia exportovanej schémy s `core` 1.7.3 zlyhal
s `AbstractMethodError` v `GeneratedSerializer.typeParametersSerializers`.
Zladenie verzií je obmedzené na debug zostavenie používané inštrumentáciou.
