# Guía de estabilidad permanente de AdAway

## Visión general

Se han realizado mejoras integrales en AdAway para garantizar estabilidad, bloqueo permanente de anuncios y continuidad sin interrupciones.

## Mejoras implementadas

### 1. Mejora del servicio permanente (PermanentAdBlockingService)

#### Nuevas funciones:
- Monitoreo continuo: comprobación del estado del bloqueo de anuncios cada 30 segundos
- Reinicio automático: reinicio inmediato del servicio cuando se cierra
- Supervisión del estado de la app: asegurar que el servicio siga activo incluso si la aplicación se elimina de tareas recientes
- Notificación mejorada: notificación en segundo plano con prioridad baja y configuración optimizada

#### Código añadido:
```java
// Monitorización continua del estado del bloqueo de anuncios
private void checkAndRestoreAdBlocking() {
    // Comprueba el estado del bloqueo de anuncios y lo reactiva si se detiene
}

// Reinicio automático del servicio
private void restartService() {
    // Reinicia el servicio inmediatamente tras cerrarse
}
```

### 2. Mejora del inicio de la aplicación (BootReceiver)

#### Nuevas funciones:
- Retardo inteligente: espera 10 segundos tras el arranque del dispositivo para asegurarse de que el sistema esté listo
- Inicio en varios niveles: lanzamiento del servicio mediante varios métodos para garantizar el éxito
- Supervisión de actualizaciones: reactivación del servicio tras una actualización de la app
- Activación automática: activación del bloqueo de anuncios sin depender del método usado

#### Código añadido:
```java
// Retardo inteligente tras el arranque del sistema
new Handler(Looper.getMainLooper()).postDelayed(() -> {
    // Inicia el servicio y los servicios relacionados
}, BOOT_DELAY);

// Activa automáticamente el bloqueo de anuncios
AppExecutors.getInstance().diskIO().execute(() -> {
    adBlockModel.apply();
});
```

### 3. Mejora de la actividad principal (HomeActivity)

#### Nuevas funciones:
- Supervisión del ciclo de vida: asegurar que el servicio se mantenga activo en todas las etapas de la app
- Comprobación al volver: verificar que el bloqueo de anuncios siga activo al regresar a la aplicación
- Manejo de errores: tratamiento completo con reintentos
- Activación de Device Admin: solicitud automática de permisos de administrador del dispositivo

#### Código añadido:
```java
@Override
protected void onResume() {
    super.onResume();
    ensureAdBlockingIsActive(); // Comprueba si el bloqueo de anuncios está activo
}

@Override
protected void onPause() {
    super.onPause();
    ensureServiceContinues(); // Asegura que el servicio siga activo
}
```

### 4. Mejora del worker en segundo plano (PermanentServiceWorker)

#### Nuevas funciones:
- Múltiples intentos: reintentos hasta 3 veces si falla
- Comprobación adicional: verificación del estado del bloqueo en segundo plano
- Gestión de errores: tratamiento completo con registro detallado

#### Código añadido:
```java
// Múltiples intentos
if (getRunAttemptCount() < MAX_RETRY_ATTEMPTS) {
    return Result.retry();
}

// Comprobación adicional del bloqueo de anuncios
ensureAdBlockingEnabled();
```

### 5. Permisos adicionales (AndroidManifest.xml)

#### Permisos añadidos:
- WAKE_LOCK: evita que el dispositivo entre en suspensión mientras se ejecuta la tarea
- REQUEST_IGNORE_BATTERY_OPTIMIZATIONS: ignora optimizaciones de batería
- SYSTEM_ALERT_WINDOW: permite mostrar ventanas del sistema
- stopWithTask="false": evita que el servicio se cierre junto con la app

#### Cambios:
```xml
<uses-permission android:name="android.permission.WAKE_LOCK" />
<uses-permission android:name="android.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS" />
<uses-permission android:name="android.permission.SYSTEM_ALERT_WINDOW" />

<service
    android:name=".service.PermanentAdBlockingService"
    android:stopWithTask="false" />
```

## Cómo funciona el sistema mejorado

### 1. Al iniciar la aplicación:
1. Se activa el bloqueo de anuncios automáticamente
2. Se inicia el servicio permanente
3. Se solicita el permiso de Device Admin
4. Se oculta el botón flotante

### 2. Mientras la aplicación está en uso:
1. Se supervisa el estado del bloqueo de anuncios cada 30 segundos
2. Se reactiva automáticamente si se detiene
3. Se reinicia el servicio si se cierra

### 3. Al arrancar el dispositivo:
1. Se espera 10 segundos para asegurar la preparación del sistema
2. Se inicia el servicio permanente
3. Se activa el bloqueo de anuncios automáticamente
4. Se arrancan servicios adicionales según el método utilizado

### 4. Tras actualizar la aplicación:
1. Se reinicia el servicio permanente
2. Se reactiva el bloqueo de anuncios

## Funciones de seguridad

### 1. Device Administrator:
- Impide la desinstalación de la aplicación
- Protege frente a reinicios no autorizados
- Supervisa cambios de contraseña

### 2. Servicio permanente:
- Notificación de fondo persistente
- Reinicio automático
- Supervisión continua

### 3. Manejo de errores:
- Varios reintentos
- Registro detallado de fallos
- Recuperación automática

## Resultados esperados

### ✅ Estabilidad:
- La aplicación no se cierra sola
- El bloqueo de anuncios permanece activo sin interrupciones
- Se reinicia automáticamente si se interrumpe

### ✅ Rendimiento:
- Supervisión ligera (cada 30 segundos)
- Bajo consumo de batería
- Respuesta rápida

### ✅ Seguridad:
- Protección frente a la desinstalación
- Supervisión constante del estado
- Recuperación automática ante fallos

## Observaciones importantes

1. Permisos de batería: puede ser necesario ignorar las optimizaciones de batería para la app
2. Device Admin: la aplicación pedirá permisos de administrador del dispositivo automáticamente
3. Notificaciones: aparecerá una notificación de fondo persistente indicando que la app está funcionando
4. Supervisión: la app se vigila a sí misma y corrige problemas automáticamente

## Solución de problemas

### Si el bloqueo de anuncios se detiene:
1. Comprueba los registros de la aplicación (Logcat)
2. Reinicia la app
3. Verifica los permisos de Device Admin

### Si el servicio se detiene:
1. Revisa la configuración de batería
2. Reinicia el dispositivo
3. Comprueba los permisos del sistema

## Conclusión

Se ha implementado un sistema completo para garantizar la estabilidad de la app y el bloqueo permanente de anuncios. El sistema opera a varios niveles:

1. Nivel de aplicación: supervisión del ciclo de vida
2. Nivel del servicio: servicio permanente con monitorización
3. Nivel del sistema: arranque automático tras el reinicio
4. Nivel de seguridad: Device Admin y protección avanzada

Resultado final: una aplicación estable con bloqueo permanente de anuncios que no se detiene.
