# Memoria de CookingHookah

Borrador de trabajo de la práctica final de Aplicaciones para dispositivos móviles. Integrantes: Francisco Tevar Cases y Gabriel Pardo Ramón. Fecha de entrega comunicada: 17 de enero.

La memoria se completará durante el desarrollo con decisiones, capturas y resultados reales. El estado actual del código es la plantilla inicial de Android Studio.

## Introducción

CookingHookah se plantea como un recetario personal de mezclas de sabores para shisha. Su objetivo será permitir consultar recetas, encontrar mezclas según las preferencias del usuario y conservar sus propias creaciones.

La primera versión se limitará a un catálogo pequeño, recomendaciones por etiquetas, recetas propias y favoritos. La captura de fotografías y los gráficos de proporciones serán las dos funcionalidades avanzadas previstas.

## Diseño de la aplicación

### Pantallas previstas

1. Login.
2. Registro.
3. Inicio con catálogo, filtros y recomendador.
4. Detalle de mezcla.
5. Crear o editar mezcla.
6. Mi recetario con recetas propias y favoritos.
7. Laboratorio con fotografía y gráfico de proporciones.
8. Perfil y ajustes.

El detalle, el editor y el laboratorio recibirán el identificador de la receta como parámetro.

### Diseño visual previsto

Material 3 con una paleta carbón, verde menta y acentos naranjas. Tarjetas con imagen, nombre y etiquetas de sabor. Navegación principal mediante Inicio, Mi recetario y Perfil.

La disposición aprovechará el ancho disponible: una columna en pantallas estrechas, varias en las mayores y formularios con ancho limitado. Las capturas y las decisiones definitivas se añadirán cuando exista la interfaz.

### Arquitectura prevista

UI -> ViewModel -> Repository -> fuente de datos.

Se utilizarán ViewModels para el estado y las acciones, repositorios para el acceso a datos e inyección de dependencias. La propuesta es Room para datos locales y Firebase Authentication para las cuentas.

## Base de datos empleada

Diseño inicial propuesto, pendiente de implementar y revisar:

| Entidad | Contenido |
| --- | --- |
| Sabor | Identificador, nombre y marca. |
| Receta | Identificador, nombre, descripción, etiquetas, autor y referencia opcional a la foto. |
| Ingrediente de receta | Receta, sabor y porcentaje. |
| Favorito | Usuario y receta. |

Las recetas propias y los favoritos se asociarán al uid del usuario autenticado. Los datos del recetario se guardarán en el dispositivo. Firebase Authentication gestionará las cuentas y no sustituirá la base de datos de recetas.

Añadir el esquema definitivo, las relaciones, las validaciones y ejemplos de operaciones cuando estén implementados.

## División del trabajo

| Integrante | Responsabilidades acordadas | Contribuciones realizadas |
| --- | --- | --- |
| Francisco Tevar Cases | Pendiente de acordar. | Pendiente de registrar. |
| Gabriel Pardo Ramón | Pendiente de acordar. | Pendiente de registrar. |

Actualizar con el reparto real y referencias a commits o tareas. Ambos integrantes deberán intervenir en el vídeo.

## Desarrollo de la aplicación

### Estado inicial

El módulo app contiene MainActivity y un saludo de ejemplo con Jetpack Compose y Material 3. El proyecto conserva su identificador técnico inicial com.example.practicafinalandroid.

### Hitos previstos

1. Estructura de navegación, arquitectura e inyección.
2. Registro, login y perfil.
3. Room, catálogo y detalle.
4. Recetas propias y favoritos.
5. Búsqueda, filtros y recomendador.
6. Cámara y gráfico de proporciones.
7. Adaptación visual y verificación de flujos.
8. Memoria final, revisión del repositorio y vídeo.

Completar cada hito con explicación, capturas, archivos relevantes y comprobaciones. El detalle de seguimiento está en [Requisitos](REQUISITOS.md) y [Diario](DIARIO.md).

## Problemas encontrados y soluciones

Los problemas de configuración, implementación o ejecución se registrarán cuando ocurran. Para cada uno se indicarán el síntoma, la causa identificada, la solución y cómo se comprobó.

Las incidencias de preparación del repositorio se recogen en el diario; no son fallos de la aplicación.

## Puntos fuertes y puntos débiles

### Puntos fuertes previstos

- Temática concreta y recorrido principal fácil de demostrar.
- Recomendaciones mediante reglas comprensibles.
- Cámara y gráficos vinculados a las recetas.
- Separación prevista entre interfaz, lógica y datos.

### Limitaciones del alcance

- Catálogo inicial reducido.
- Recetario local sin sincronización entre dispositivos.
- Recomendaciones limitadas a recetas existentes y sus etiquetas.

Revisar este apartado según el comportamiento y las limitaciones de la versión final.

## Conclusiones y vías futuras

Las conclusiones sobre la práctica y la asignatura se redactarán después de implementar y evaluar el proyecto.

Como posibles ampliaciones se consideran la sincronización de recetas, la exportación de mezclas y un catálogo más amplio.

## Uso de IA

Se ha utilizado asistencia de IA para analizar el enunciado, proponer el alcance y preparar la documentación y el repositorio iniciales. El registro distingue las propuestas de los cambios implementados y de las comprobaciones realizadas.

Consultar [Uso de IA](USO_IA.md). El equipo deberá revisar y comprender el contenido incorporado.

## Entrega y evidencias

- Memoria final en PDF: pendiente.
- Repositorio privado creado: [frantev5/CookingHookah](https://github.com/frantev5/CookingHookah). Verificar el acceso del profesor antes de entregar.
- Vídeo de YouTube oculto: pendiente.
- Duración máxima: 15 minutos.
- Participación: Francisco Tevar Cases y Gabriel Pardo Ramón.
- Demostración de la app y explicación de estructura, clases y vistas: pendiente.
