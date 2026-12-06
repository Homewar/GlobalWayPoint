# GlobalWayPoint для Paper 26.2

Соберите плагин командой `gradlew.bat build` с Java 25. Установите
`build/libs/GlobalWayPoint-1.0.0.jar` в папку `plugins` сервера Paper 26.2.
Мод Waypoint Mod нужен клиентам, которые хотят пользоваться вкладкой Global и HUD.

Общее ядро берётся из `../../mods/WayPointMod/global-core`. При другом расположении
проектов передайте `-PwaypointCoreDir=<путь-к-global-core>`. Оба проекта собирают
одни исходники и запускают один набор протокольных тестов. Команда
`gradlew.bat testGlobalWaypoints` запускает только этот набор.

Описание команд, прав, хранения и ServicesManager находится в
[GLOBAL_WAYPOINTS.md](../../mods/WayPointMod/GLOBAL_WAYPOINTS.md).
Формат плагинных сообщений описан в [PROTOCOL.md](../../mods/WayPointMod/PROTOCOL.md).

