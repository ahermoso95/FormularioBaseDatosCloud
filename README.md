# Formulario con Base de Datos Cloud - Android Kotlin

Aplicación Android desarrollada en Kotlin que implementa un formulario completo con validaciones robustas y almacenamiento en la nube usando Supabase.

## 🎯 Características Principales

### ✅ Formulario Completo
- **Título**: Entre 5 y 60 caracteres con contador en tiempo real
- **Descripción**: Entre 20 y 500 caracteres con feedback visual
- **Categoría**: Selector con 6 opciones predefinidas
- **Prioridad**: Del 1 (Muy Alta) al 5 (Muy Baja)
- **Email**: Validación completa de formato

### ✅ Validaciones Robustas
- Validación en tiempo real mientras el usuario escribe
- Mensajes de error claros y específicos
- Botón de envío deshabilitado cuando el formulario es inválido
- Feedback visual inmediato (colores, iconos, mensajes)
- Contador de caracteres para campos de texto

### ✅ Estados de Envío
- **Idle**: Estado inicial, listo para enviar
- **Loading**: Enviando con indicador de progreso
- **Success**: Confirmación exitosa con mensaje
- **Error**: Mensajes de error específicos (red, permisos, servidor)

### ✅ Prevención de Doble Envío
- Botón deshabilitado durante el envío
- Flag de control para evitar múltiples requests
- Feedback visual durante el proceso

### ✅ Persistencia y Listado
- Inserción en Supabase con confirmación de éxito
- Listado de solicitudes ordenado por fecha descendente
- Vista detallada de cada solicitud con badge de prioridad
- Estados de carga y error con botón de reintento
- Empty state cuando no hay datos

### ✅ Manejo de Errores
- Errores de red claramente identificados
- Errores de permisos con mensaje específico
- Reintentos manuales ante fallos
- Timeout configurado para operaciones de red

### ✅ Arquitectura Limpia
- **MVVM**: Separación clara entre UI y lógica de negocio
- **Repository Pattern**: Abstracción de la fuente de datos
- **Sealed Classes**: Manejo tipado de estados
- **LiveData**: Comunicación reactiva entre capas
- **Coroutines**: Operaciones asíncronas eficientes

## 📁 Estructura del Proyecto

```
app/src/main/java/com/example/formulariobasedatoscloud/
├── data/
│   ├── model/
│   │   └── Solicitud.kt              # Modelo de datos con @Serializable
│   ├── remote/
│   │   └── SupabaseClient.kt         # Cliente HTTP con Ktor
│   └── repository/
│       └── SolicitudRepository.kt    # Capa de acceso a datos
├── ui/
│   ├── form/
│   │   ├── FormActivity.kt           # Pantalla del formulario
│   │   └── FormViewModel.kt          # Lógica del formulario
│   └── list/
│       ├── ListActivity.kt           # Pantalla de listado
│       ├── ListViewModel.kt          # Lógica del listado
│       └── SolicitudAdapter.kt       # Adaptador de RecyclerView
└── utils/
    └── Validators.kt                 # Validaciones centralizadas
```

## 🛠️ Tecnologías Utilizadas

- **Lenguaje**: Kotlin 1.9.0
- **UI**: Material Design 3
- **Base de Datos**: Supabase (PostgreSQL)
- **HTTP Client**: Ktor 2.3.7
- **Serialización**: Kotlinx Serialization
- **Async**: Kotlin Coroutines
- **Arquitectura**: MVVM + Repository Pattern
- **Mínimo SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)

## 📋 Requisitos Previos

- Android Studio Hedgehog o superior
- JDK 17 o superior
- Dispositivo/Emulador con Android 7.0+ (API 24+)
- Cuenta de Supabase (gratuita)
- Conexión a Internet

## 🚀 Instalación y Configuración

### 1. Clonar el Proyecto

```bash
git clone <URL_DEL_REPOSITORIO>
cd FormularioBaseDatosCloud
```

### 2. Configurar Supabase

Sigue la guía detallada en [SUPABASE_SETUP.md](SUPABASE_SETUP.md) que incluye:

1. Crear cuenta en Supabase
2. Crear nuevo proyecto
3. Obtener credenciales (URL + API Key)
4. Crear tabla con constraints y políticas RLS
5. Configurar las credenciales en la app

### 3. Configurar Credenciales (⚠️ IMPORTANTE)

Las credenciales de Supabase se manejan de forma segura mediante `local.properties`:

1. **Copia el archivo de ejemplo**:
   ```bash
   cp local.properties.example local.properties
   ```

2. **Edita `local.properties`** y añade tus credenciales de Supabase:
   ```properties
   # Credenciales de Supabase
   supabase.url=https://tu-proyecto.supabase.co
   supabase.key=tu_anon_key_aquí
   ```

3. **Verifica que `local.properties` NO se suba a git** (ya está en `.gitignore`)

> ⚠️ **NUNCA** subas `local.properties` al repositorio. Este archivo contiene información sensible y está excluido del control de versiones.

### 4. Sincronizar y Compilar

1. Abre el proyecto en Android Studio
2. Espera a que se descarguen las dependencias
3. Sync Project with Gradle Files
4. Run 'app'

## 📱 Uso de la Aplicación

### Pantalla Principal - Formulario

1. **Completa todos los campos obligatorios** (marcados con *)
2. El botón "Enviar Solicitud" se habilitará cuando todo sea válido
3. Los contadores de caracteres te ayudan a mantener los límites
4. Verás mensajes de error específicos si algo es inválido
5. Presiona "Enviar Solicitud" y espera la confirmación
6. Una vez enviado, verás un mensaje de éxito

### Pantalla de Listado

1. Presiona "Ver Mis Solicitudes" desde el formulario
2. Verás todas las solicitudes ordenadas por fecha (más recientes primero)
3. Cada solicitud muestra:
   - Título
   - Categoría y badge de prioridad con color
   - Email del solicitante
   - Fecha y hora de envío
4. Si hay un error, presiona "Reintentar" para cargar nuevamente

## 🎨 Capturas de Pantalla

### Formulario
- Campos vacíos con hints informativos
- Validación en tiempo real
- Contador de caracteres
- Botón deshabilitado cuando es inválido

### Enviando
- Indicador de progreso
- Botón deshabilitado durante el envío
- Feedback visual claro

### Éxito
- Mensaje de confirmación
- Formulario reseteado
- Listo para nueva solicitud

### Listado
- Cards con información completa
- Badges de prioridad con colores
- Ordenamiento descendente por fecha
- Empty state cuando no hay datos

## 🧪 Validaciones Implementadas

| Campo | Validación | Mensaje de Error |
|-------|-----------|------------------|
| Título | 5-60 caracteres | "Mínimo 5 caracteres" / "Máximo 60 caracteres" |
| Descripción | 20-500 caracteres | "Mínimo 20 caracteres" / "Máximo 500 caracteres" |
| Categoría | Selección obligatoria | "Seleccione una categoría" |
| Prioridad | 1-5 obligatorio | "Seleccione una prioridad" |
| Email | Formato válido | "Email inválido" |

## 🔐 Seguridad

- **Credenciales protegidas**: Las claves de Supabase se almacenan en `local.properties` (no versionado)
- **BuildConfig**: Las credenciales se inyectan en tiempo de compilación mediante Gradle
- **Row Level Security (RLS)** habilitado en Supabase
- Políticas configuradas para INSERT y SELECT públicos
- API Key pública (anon) para operaciones cliente
- HTTPS para todas las comunicaciones
- Validaciones tanto en cliente como en servidor
- **`.gitignore`**: Configurado para excluir archivos sensibles

### Archivos Sensibles (NO subir al repositorio)
- ❌ `local.properties` - Contiene credenciales de Supabase y rutas locales
- ✅ `local.properties.example` - Plantilla sin datos sensibles

## 📊 Base de Datos

### Tabla: solicitudes

| Columna | Tipo | Restricciones |
|---------|------|---------------|
| id | UUID | PRIMARY KEY, auto-generado |
| titulo | VARCHAR(60) | NOT NULL, 5-60 chars |
| descripcion | TEXT | NOT NULL, 20-500 chars |
| categoria | VARCHAR(100) | NOT NULL |
| prioridad | INTEGER | NOT NULL, 1-5 |
| email | VARCHAR(255) | NOT NULL, formato válido |
| estado | VARCHAR(50) | DEFAULT 'Enviado' |
| created_at | TIMESTAMP | DEFAULT NOW() |

### Índices

- `idx_solicitudes_created_at`: Para ordenamiento eficiente
- `idx_solicitudes_email`: Para búsquedas por email
- `idx_solicitudes_estado`: Para filtros por estado

## 🐛 Solución de Problemas

### La app no compila

```bash
# Limpiar y reconstruir
./gradlew clean build
```

### Error de red

- Verifica tu conexión a Internet
- Comprueba que las credenciales de Supabase sean correctas
- Asegúrate de que el permiso INTERNET esté en AndroidManifest.xml

### Error de permisos en Supabase

- Verifica que las políticas RLS estén configuradas
- Ejecuta nuevamente el SQL del paso 4 de SUPABASE_SETUP.md

### No se muestran las solicitudes

- Verifica que haya datos en la tabla de Supabase
- Comprueba la conexión a Internet
- Presiona "Reintentar" si hay un error

## 📈 Mejoras Futuras

- [ ] Filtros por categoría y prioridad
- [ ] Búsqueda por título o email
- [ ] Paginación en el listado
- [ ] Caché local con Room
- [ ] Sincronización offline
- [ ] Autenticación de usuarios
- [ ] Edición de solicitudes
- [ ] Notificaciones push
- [ ] Modo oscuro
- [ ] Tests unitarios y de UI

## 📄 Licencia

Este proyecto es de código abierto y está disponible para uso educativo.

## 👤 Autor

Desarrollado como proyecto educativo de Android con Kotlin y Supabase.

## 🤝 Contribuciones

Las contribuciones son bienvenidas. Por favor:

1. Fork el proyecto
2. Crea una rama para tu feature (`git checkout -b feature/AmazingFeature`)
3. Commit tus cambios (`git commit -m 'Add some AmazingFeature'`)
4. Push a la rama (`git push origin feature/AmazingFeature`)
5. Abre un Pull Request

## 📞 Soporte

Si tienes preguntas o problemas:

1. Revisa [SUPABASE_SETUP.md](SUPABASE_SETUP.md)
2. Consulta la sección "Solución de Problemas" arriba
3. Abre un issue en GitHub

---

**¡Disfruta construyendo con Android + Kotlin + Supabase!** 🚀
