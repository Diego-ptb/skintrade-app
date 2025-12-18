# Logs en JSON

Pasos:
1. Crear los ficheros JsonLog.kt y (opcional) JsonTimberTree.kt en el proyecto (ubicaciones previstas).
2. Reemplazar llamadas directas a android.util.Log por JsonLog.d|i|w|e(...) por ejemplo:
   - Antes: Log.d(TAG, "texto")
   - Después: JsonLog.d(TAG, "texto")
3. Si usan Timber, plantar la JsonTimberTree en Application.onCreate():
   - Timber.plant(JsonTimberTree())

Ejemplo con extras:
JsonLog.i("MainActivity", "usuario logueado", extras = mapOf("userId" to 123, "plan" to "pro"))

Notas:
- El mensaje en Logcat será una sola línea JSON; es más fácil de procesar con herramientas que consumen JSON.
- Si usan un backend de logs o Fluentd/Logstash, pueden filtrar por el campo "level" o "tag".
```
````

Integración final
- Si necesita que modifique Application.onCreate() o cualquier archivo existente para plantar la Tree, por favor agregue ese(los) archivo(s) al working set; de otro modo no haré cambios a archivos existentes.

GitHub Copilot
