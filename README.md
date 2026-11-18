# CookingHookah

CookingHookah es el proyecto de la práctica final de Aplicaciones para dispositivos móviles. La aplicación prevista permitirá consultar recetas de mezclas de sabores para shisha, recibir recomendaciones por preferencias y guardar mezclas propias.

## Estado del proyecto

El código actual es la plantilla inicial de Android Studio: una actividad Compose con el saludo de ejemplo. Las funcionalidades del recetario están planificadas y su avance se registrará en [Requisitos](docs/REQUISITOS.md).

## Equipo y entrega

- Francisco Tevar Cases.
- Gabriel Pardo Ramón.
- Fecha de entrega comunicada por el equipo: 17 de enero.
- Repositorio: [frantev5/CookingHookah](https://github.com/frantev5/CookingHookah), privado.

El reparto de tareas está pendiente de acordar. Las contribuciones se reflejarán en los commits y en la memoria.

## Alcance inicial

- Registro, inicio y cierre de sesión.
- Catálogo inicial de unas 15 recetas, búsqueda y filtros.
- Recomendaciones por etiquetas como frutal, dulce, cítrica o fresca.
- Detalle de recetas con ingredientes y porcentajes.
- Creación, edición y borrado de mezclas propias con entre 2 y 4 sabores; la suma debe ser 100 %.
- Recetario personal y favoritos.
- Laboratorio con captura de fotografías y gráfico circular de proporciones.
- Perfil, ajustes y adaptación a diferentes tamaños de pantalla.

La recomendación se basará en recetas existentes y reglas sencillas. La sincronización entre dispositivos y las funciones sociales quedan como posibles ampliaciones.

## Tecnologías

La plantilla utiliza Kotlin, Jetpack Compose y Material 3. El módulo app tiene compileSdk y targetSdk 35 y minSdk 27.

La propuesta de desarrollo incorpora Navigation Compose, MVVM, ViewModel, Repository, inyección de dependencias, Room para datos locales y Firebase Authentication para cuentas. Estas incorporaciones están pendientes de implementación.

## Abrir y ejecutar

1. Clonar el repositorio y abrir su carpeta raíz en Android Studio.
2. Instalar Android SDK 35 desde SDK Manager y sincronizar Gradle con un JDK compatible con el proyecto.
3. Seleccionar un emulador o dispositivo con API 27 o superior.
4. Ejecutar el módulo app.

Android Studio gestionará la ruta local del SDK mediante local.properties, excluido de Git. La configuración de Firebase se documentará al implementar la autenticación.

## Documentación

- [Memoria](docs/MEMORIA.md): contenido para la futura memoria final.
- [Requisitos](docs/REQUISITOS.md): correspondencia con el enunciado y evidencias pendientes.
- [Diario](docs/DIARIO.md): decisiones, problemas, soluciones y comprobaciones.
- [Uso de IA](docs/USO_IA.md): asistencia utilizada y validación del equipo.

## Forma de trabajo

Hacer commits con cambios reales y coherentes. Al terminar una tarea, actualizar los requisitos y registrar las decisiones o problemas relevantes. Cada integrante debe realizar sus propios commits con su identidad cuando contribuya.

La entrega final incluirá la memoria en PDF, el enlace a GitHub y un vídeo de YouTube oculto de hasta 15 minutos con participación de ambos integrantes.
