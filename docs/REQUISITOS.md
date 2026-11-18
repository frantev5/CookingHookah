# Requisitos y evidencias de CookingHookah

Seguimiento del enunciado Practica Final.pdf, apartados 2, 3 y 4. La correspondencia describe el alcance propuesto. Marcar un requisito como completado únicamente cuando esté implementado y comprobado.

## Pantallas obligatorias

| ID | Requisito | Solución prevista | Estado |
| --- | --- | --- | --- |
| V01 | Login | Acceso con email y contraseña. | Pendiente |
| V02 | Registro | Creación de cuenta para usuarios sin sesión. | Pendiente |
| V03 | Inicio temático | Catálogo, búsqueda, filtros y recomendaciones. | Pendiente |
| V04 | Detalle | Ingredientes, porcentajes y favoritos. | Pendiente |
| V05 | Perfil y ajustes | Datos de cuenta, tema y cierre de sesión. | Pendiente |
| V06 | Funcionalidades avanzadas | Laboratorio con fotografía y gráfico de proporciones. | Pendiente |

Mi recetario y Crear/editar mezcla completarán los ocho destinos previstos.

## Requisitos técnicos obligatorios

| ID | Requisito | Evidencia prevista | Estado |
| --- | --- | --- | --- |
| T01 | Jetpack Compose | Pantallas desarrolladas con composables. | Presente en la plantilla; pantallas pendientes |
| T02 | Material 3 | Tema y componentes coherentes. | Presente en la plantilla; diseño pendiente |
| T03 | Navigation Compose y al menos cinco destinos | Ocho destinos navegables. | Pendiente |
| T04 | Paso de parámetros | recipeId entre inicio, detalle, editor y laboratorio. | Pendiente |
| T05 | Estado de interfaz | Formularios y filtros conservados; carga, error y vacío. | Pendiente |
| T06 | LazyColumn, LazyRow o Grid | Listas del catálogo y recetario. | Pendiente |
| T07 | MVVM | Separación entre UI, ViewModel y datos. | Pendiente |
| T08 | ViewModel | Estado y acciones de las pantallas. | Pendiente |
| T09 | Repository | Acceso centralizado a recetas y cuentas. | Pendiente |
| T10 | Room y/o Firebase | Room para recetas, ingredientes y favoritos. | Pendiente |
| T11 | Inyección de dependencias | Dependencias de repositorios, base de datos y ViewModels. | Pendiente |
| T12 | Permisos cuando sean necesarios | Captura y acceso a la foto; cancelación y ausencia de cámara. | Pendiente |
| T13 | Diseño adaptativo | Comprobación en móvil, horizontal y anchura mayor. | Pendiente |

## Funcionalidades avanzadas

La evaluación exige al menos dos funcionalidades avanzadas. Se han elegido dos categorías expresas del enunciado:

| ID | Función | Evidencia de funcionamiento | Estado |
| --- | --- | --- | --- |
| A01 | Cámara | Tomar una foto, guardarla en una receta y volver a verla tras reabrir la app. | Pendiente |
| A02 | Gráficos | Gráfico circular con porcentajes y leyenda, calculado con los ingredientes y actualizado al editar. | Pendiente |

El recomendador por etiquetas será parte de la temática. Las dos evidencias avanzadas previstas son la cámara y el gráfico.

## Reglas de la aplicación

- Cada receta propia tendrá entre 2 y 4 sabores.
- Los porcentajes serán positivos y sumarán exactamente 100 %.
- Las recetas iniciales se distinguirán de las creadas por el usuario.
- Las recetas propias y favoritos se separarán por usuario.
- El recomendador devolverá hasta tres recetas existentes compatibles con las etiquetas elegidas.
- Habrá mensajes claros para listas vacías, ausencia de coincidencias y errores.

## Documentación obligatoria

- [ ] Introducción.
- [ ] Diseño de la aplicación.
- [ ] Base de datos empleada.
- [ ] División del trabajo entre personas.
- [ ] Desarrollo.
- [ ] Problemas y soluciones.
- [ ] Puntos fuertes y débiles.
- [ ] Conclusiones de la práctica y de la asignatura, y vías futuras.
- [ ] Uso de IA.

La memoria inicial tiene estos apartados; deben completarse con el desarrollo real.

## Repositorio y entrega

- [x] Repositorio de GitHub creado con código y documentación separados en app y docs.
- [ ] Diferentes commits que reflejen la evolución real.
- [ ] Memoria final en PDF con enlace al repositorio.
- [ ] Vídeo de hasta 15 minutos.
- [ ] Participación de los dos integrantes en el vídeo.
- [ ] Demostración de la app en emulador o smartphone.
- [ ] Explicación de estructura y código relevante.
- [ ] Vídeo de YouTube en modo oculto.
- [ ] Enlace al vídeo incluido en el PDF.
- [ ] Acceso del profesor al repositorio verificado antes de entregar.

## Puntuación

| Apartado | Puntos |
| --- | --- |
| Funcionamiento y requisitos funcionales | 2 |
| Compose, navegación y estado | 1 |
| Arquitectura y organización | 1 |
| Base de datos | 1 |
| Al menos dos funcionalidades avanzadas | 1 |
| Diseño adaptativo | 1 |
| Documentación | 1 |
| GitHub | 1 |
| Vídeo | 1 |
| Total | 10 |
