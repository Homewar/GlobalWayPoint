# GlobalWayPoint для Paper 26.3

Соберите плагин командой `gradlew.bat build` с Java 25. Установите
`build/libs/GlobalWayPoint-1.0.0.jar` в папку `plugins` сервера Paper 26.3.
Для вкладки Global и HUD нужна версия Waypoint Mod для Minecraft 26.3 с поддержкой протокола Global Waypoints. В текущей ветке Fabric-26.3 этой поддержки нет.

Встроенное ядро в `global-core` взято из WayPointMod, коммит `9dd5ff2`. Чтобы собрать плагин с другим
ядром, передайте `-PwaypointCoreDir=<путь-к-global-core>`. Команда `gradlew.bat testGlobalWaypoints` запускает тесты ядра.

Описание команд, прав, хранения и ServicesManager находится в документации Waypoint Mod для 26.2
[GLOBAL_WAYPOINTS.md](https://github.com/Homewar/WayPointMod/blob/9dd5ff2/GLOBAL_WAYPOINTS.md).
Формат плагинных сообщений описан в [PROTOCOL.md](PROTOCOL.md).

