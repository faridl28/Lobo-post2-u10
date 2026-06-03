# Lobo-post2-u10 — Pruebas E2E con Selenium, Postman y Newman

**Estudiante:** Farid Lobo — Cód. 1152338  
**Curso:** Programación Web — Unidad 10  
**Universidad:** Francisco de Paula Santander

---

## Prerrequisitos

| Herramienta | Versión mínima |
|-------------|---------------|
| Java | 17 (temurin) |
| Maven | 3.8.x |
| Google Chrome | Versión estable |
| Node.js | 18+ |
| Newman | `npm install -g newman` |

---

## Estructura del repositorio

```
Lobo-post2-u10/
├── tareas/                        # Proyecto Spring Boot
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/ufps/tareas/
│       │   ├── TareasApplication.java
│       │   ├── controller/
│       │   │   ├── TareaController.java   (REST API)
│       │   │   └── TareaWebController.java (Thymeleaf)
│       │   ├── entity/Tarea.java
│       │   ├── exception/GlobalExceptionHandler.java
│       │   ├── repository/TareaRepository.java
│       │   └── service/TareaService.java
│       └── test/java/com/ufps/tareas/e2e/
│           ├── TareasPage.java
│           ├── NuevaTareaPage.java
│           └── TareasE2ETest.java
├── postman/
│   ├── ColeccionToDo.json         # Colección con 5 requests
│   ├── env-local.json             # Entorno local
│   └── env-ci.json                # Entorno CI
├── .github/workflows/
│   └── api-tests.yml              # Pipeline Newman
├── capturas/
│   ├── evidencia-selenium.png     # Checkpoint 1
│   ├── evidencia-selenium1.png    # Checkpoint 1
│   └── (evidencia-postman y github-actions se agregan tras ejecución)
└── README.md
```

---

## Checkpoint 1 — Pruebas E2E con Selenium

### Descripción

Las pruebas usan el patrón **Page Object Model**:

- `TareasPage` — encapsula selectores (`By.id`, `By.cssSelector`) y acciones de la lista de tareas.
- `NuevaTareaPage` — encapsula el formulario de creación.

### Tests implementados (4 en total)

| Test | Descripción |
|------|-------------|
| `paginaTareas_tituloContieneTareas` | Verifica que el `<title>` contiene "Tareas" |
| `paginaTareas_encabezadoVisible` | Verifica que el `<h1>` muestra "Gestión de Tareas" |
| `btnNueva_navegaAFormulario` | Verifica que el botón navega al formulario |
| `crearTarea_aparaceEnLista` | Crea una tarea y verifica que aparece en la lista |

### Ejecución local

```bash
cd tareas
mvn test -Dtest=TareasE2ETest
```

> La aplicación se levanta automáticamente con `@SpringBootTest(webEnvironment = DEFINED_PORT)`. No necesitas iniciarla manualmente.

### Evidencia

![Selenium tests en verde](capturas/evidencia-selenium.png)
![Selenium tests consola](capturas/evidencia-selenium1.png)

---

## Checkpoint 2 — Colección Postman con Test Scripts

### Descripción

Entorno **ToDoApp-Local** con `baseUrl = http://localhost:8080`.  
Colección **API ToDoApp** con 5 requests en orden:

| # | Request | Verifica |
|---|---------|----------|
| 1 | `POST /api/tareas` | Status 201, id numérico, guarda `tareaId` en variable |
| 2 | `GET /api/tareas/{{tareaId}}` | Status 200, id correcto, `completada = false` |
| 3 | `PATCH /api/tareas/{{tareaId}}/completar` | Status 200, `completada = true` |
| 4 | `GET /api/tareas/{{tareaId}}` | Status 200, `completada = true` persiste |
| 5 | `GET /api/tareas/999999` | Status 404, body contiene `error` |

Todos los requests verifican tiempo de respuesta < 500 ms.

### Ejecución local con Newman

```bash
# Con la app corriendo en :8080
newman run postman/ColeccionToDo.json --environment postman/env-local.json
```

### Ejecución en Postman Desktop

1. Importar `postman/ColeccionToDo.json`
2. Importar entorno `postman/env-local.json` y activarlo
3. Abrir **Runner** → seleccionar colección → **Run API ToDoApp**

---

## Checkpoint 3 — Newman en GitHub Actions

### Descripción

El workflow `.github/workflows/api-tests.yml` ejecuta en cada `push` y `pull_request`:

1. Checkout del repositorio
2. Configurar Java 17 (Temurin)
3. Compilar JAR con `mvn package -DskipTests`
4. Arrancar la app en segundo plano
5. Esperar health check en `/actuator/health`
6. Instalar Newman
7. Ejecutar la colección con `env-ci.json`

### Ver resultados

En GitHub: **pestaña Actions** → workflow **"API Tests con Newman"**

---

## Commits del repositorio

| # | Mensaje | Contenido |
|---|---------|-----------|
| 1 | `feat: Checkpoint 1 - Page Object Model con Selenium WebDriver` | Clases POM + tests E2E headless |
| 2 | `feat: Checkpoint 2 - Colección Postman con 5 requests y test scripts` | `postman/` con colección y entornos |
| 3 | `feat: Checkpoint 3 - Pipeline Newman en GitHub Actions` | `.github/workflows/api-tests.yml` + README completo |
