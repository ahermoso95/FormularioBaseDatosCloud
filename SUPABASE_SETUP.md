# Guía de Configuración de Supabase

Esta guía te ayudará a configurar Supabase para tu aplicación de formularios paso a paso.

## 1. Crear una Cuenta en Supabase

1. Ve a [https://supabase.com](https://supabase.com)
2. Haz clic en "Start your project"
3. Regístrate con tu email o GitHub

## 2. Crear un Nuevo Proyecto

1. Una vez dentro, haz clic en "New Project"
2. Completa los siguientes datos:
   - **Name**: FormularioApp (o el nombre que prefieras)
   - **Database Password**: Crea una contraseña segura (guárdala, la necesitarás)
   - **Region**: Elige la región más cercana a tus usuarios
   - **Pricing Plan**: Free (suficiente para desarrollo)
3. Haz clic en "Create new project"
4. Espera 1-2 minutos mientras Supabase configura tu proyecto

## 3. Obtener las Credenciales

1. En el panel lateral, ve a **Settings** (⚙️)
2. Haz clic en **API**
3. Aquí encontrarás:
   - **Project URL**: Copia esta URL (ej: `https://xyzcompany.supabase.co`)
   - **anon public**: Copia esta API Key (es la clave pública)

## 4. Crear la Tabla de Solicitudes

1. En el panel lateral, haz clic en **SQL Editor** (</> icon)
2. Haz clic en "+ New query"
3. Copia y pega el siguiente SQL:

```sql
-- Crear la tabla solicitudes
CREATE TABLE solicitudes (
  id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
  titulo VARCHAR(60) NOT NULL CHECK (char_length(titulo) >= 5 AND char_length(titulo) <= 60),
  descripcion TEXT NOT NULL CHECK (char_length(descripcion) >= 20 AND char_length(descripcion) <= 500),
  categoria VARCHAR(100) NOT NULL,
  prioridad INTEGER NOT NULL CHECK (prioridad >= 1 AND prioridad <= 5),
  email VARCHAR(255) NOT NULL CHECK (email ~ '^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$'),
  estado VARCHAR(50) DEFAULT 'Enviado' NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW() NOT NULL
);

-- Crear índices para mejorar el rendimiento
CREATE INDEX idx_solicitudes_created_at ON solicitudes(created_at DESC);
CREATE INDEX idx_solicitudes_email ON solicitudes(email);
CREATE INDEX idx_solicitudes_estado ON solicitudes(estado);

-- Habilitar Row Level Security (RLS)
ALTER TABLE solicitudes ENABLE ROW LEVEL SECURITY;

-- Política para permitir INSERT a todos (anon)
CREATE POLICY "Permitir INSERT público" ON solicitudes
  FOR INSERT
  TO anon
  WITH CHECK (true);

-- Política para permitir SELECT a todos (anon)
CREATE POLICY "Permitir SELECT público" ON solicitudes
  FOR SELECT
  TO anon
  USING (true);

-- Comentarios para documentación
COMMENT ON TABLE solicitudes IS 'Tabla que almacena las solicitudes enviadas desde la app';
COMMENT ON COLUMN solicitudes.titulo IS 'Título de la solicitud (5-60 caracteres)';
COMMENT ON COLUMN solicitudes.descripcion IS 'Descripción detallada (20-500 caracteres)';
COMMENT ON COLUMN solicitudes.categoria IS 'Categoría de la solicitud';
COMMENT ON COLUMN solicitudes.prioridad IS 'Prioridad de 1 (muy alta) a 5 (muy baja)';
COMMENT ON COLUMN solicitudes.email IS 'Email del solicitante';
COMMENT ON COLUMN solicitudes.estado IS 'Estado de la solicitud';
COMMENT ON COLUMN solicitudes.created_at IS 'Fecha y hora de creación';
```

4. Haz clic en **RUN** (o presiona Ctrl/Cmd + Enter)
5. Deberías ver "Success. No rows returned" si todo salió bien

## 5. Verificar la Tabla

1. En el panel lateral, haz clic en **Table Editor** (📊)
2. Deberías ver tu tabla "solicitudes" en la lista
3. Haz clic en ella para ver su estructura

## 6. Configurar la Aplicación Android

1. Abre el archivo `app/src/main/java/com/example/formulariobasedatoscloud/data/remote/SupabaseClient.kt`

2. Reemplaza las constantes con tus credenciales:

```kotlin
private const val SUPABASE_URL = "TU_PROJECT_URL_AQUÍ"
private const val SUPABASE_KEY = "TU_ANON_KEY_AQUÍ"
```

**Ejemplo:**
```kotlin
private const val SUPABASE_URL = "https://xyzcompany.supabase.co"
private const val SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

## 7. Probar la Conexión

### Opción 1: Insertar datos de prueba desde Supabase

1. En **Table Editor**, haz clic en "solicitudes"
2. Haz clic en "+ Insert row"
3. Completa los campos:
   - titulo: "Prueba de conexión"
   - descripcion: "Esta es una descripción de prueba con más de veinte caracteres"
   - categoria: "Consulta General"
   - prioridad: 3
   - email: "test@ejemplo.com"
4. Haz clic en "Save"
5. Ejecuta la app y ve a "Ver Mis Solicitudes"

### Opción 2: Enviar desde la app

1. Compila y ejecuta la aplicación en tu dispositivo/emulador
2. Completa el formulario con datos válidos
3. Presiona "Enviar Solicitud"
4. Si ves "Solicitud enviada correctamente", ¡funciona! ✅
5. Verifica en Supabase: **Table Editor** > solicitudes

## 8. Solución de Problemas

### Error de Red

**Síntoma**: "Error de red. Verifica tu conexión."

**Solución**:
- Verifica que tienes conexión a Internet
- Asegúrate de que `INTERNET` esté en AndroidManifest.xml
- Comprueba que las URLs no tengan espacios al final

### Error de Permisos

**Síntoma**: "No tienes permisos para realizar esta acción."

**Solución**:
- Verifica que las políticas RLS estén configuradas correctamente
- Ejecuta nuevamente el SQL de las políticas (paso 4)
- Asegúrate de estar usando la `anon key`, no la `service_role key`

### Error de Servidor

**Síntoma**: "Error del servidor. Intenta más tarde."

**Solución**:
- Verifica que la URL de Supabase sea correcta
- Comprueba que tu proyecto esté activo en Supabase
- Revisa que la tabla "solicitudes" exista

### Campos Inválidos

**Síntoma**: Error al insertar

**Solución**:
- Verifica que los constraints de la tabla coincidan con las validaciones
- Asegúrate de que los nombres de columnas sean exactos
- Revisa que el tipo de datos sea correcto (VARCHAR, INTEGER, etc.)

## 9. Monitoreo y Logs

Para ver los registros en tiempo real:

1. Ve a **Logs** en el panel lateral
2. Selecciona **Postgres Logs** para ver consultas SQL
3. Puedes ver las inserciones y selecciones en tiempo real

## 10. Límites del Plan Gratuito

El plan gratuito de Supabase incluye:
- ✅ 500 MB de base de datos
- ✅ 1 GB de almacenamiento de archivos
- ✅ 2 GB de ancho de banda
- ✅ 50,000 usuarios activos mensuales
- ✅ Row Level Security
- ✅ Actualizaciones automáticas

**Suficiente para desarrollo y pruebas**

## Resumen de Configuración

✅ Cuenta de Supabase creada  
✅ Proyecto nuevo creado  
✅ Credenciales obtenidas (URL + API Key)  
✅ Tabla "solicitudes" creada con constraints  
✅ Políticas RLS configuradas  
✅ Credenciales configuradas en SupabaseClient.kt  
✅ App probada y funcionando  

## Soporte

Si necesitas ayuda adicional:
- 📚 Documentación oficial: [https://supabase.com/docs](https://supabase.com/docs)
- 💬 Discord de Supabase: [https://discord.supabase.com](https://discord.supabase.com)
- 🐛 GitHub Issues: [https://github.com/supabase/supabase](https://github.com/supabase/supabase)

---

**¡Listo! Tu aplicación ahora está conectada a Supabase y lista para usar.**
