# Живые предметы (Fabric, Minecraft 1.21.11)

Нужны: Java 21, Fabric Loader 0.18+, Fabric API для 1.21.11.

Сборка локально:
    gradle wrapper --gradle-version 9.2.1
    ./gradlew build

Сборка без установки Java: загрузите проект в репозиторий GitHub, вкладка
Actions -> build -> Artifacts -> living-items-jar. Нужен файл
living-items-1.0.0.jar (не -sources).

Настройки — константы в LivingData.java: IDLE_TICKS, SPEED_PER_LEVEL, THRESHOLDS.
