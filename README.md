# API Plaza Vea — Supermercado y Electrohogar

Réplica de una API de supermercado y electrohogar en **Spring Boot 4.2.0**, conectada a una base **PostgreSQL en Supabase** (79 tablas ya creadas, esquema y datos de prueba ficticios).

> La base real es la **única fuente de verdad** del esquema. Hibernate nunca crea ni altera tablas (`ddl-auto=none`).

---

## Requisitos

- JDK 21+ (el proyecto se compila con `java.version=21`; se ha verificado el build con JDK 25)
- Maven wrapper incluido (`./mvnw`) — no hace falta instalar Maven
- Acceso de red al pooler de Supabase

---

## Arranque

**Un solo comando**, leyendo `.env`:

```bash
./mvnw spring-boot:run
```

En Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

La aplicación arranca en `http://localhost:8080`.

### Configuración

Copia el ejemplo y completa tus valores (`.env` está en `.gitignore`):

```bash
cp .env.example .env
```

| Variable | Descripción |
|---|---|
| `DB_URL` | URL JDBC de Supabase |
| `DB_USER` | Usuario de la base |
| `DB_PASSWORD` | Contraseña (solo aquí, nunca en código ni en Git) |
| `SUPABASE_URL` | URL del proyecto Supabase, para validar el JWT |
| `DEFAULT_PROFILE` | Perfil por defecto (`dev`) |
| `SERVER_PORT` | Puerto (8080) |

**Ningún valor de `.env` aparece en el código, README, logs ni respuestas.** El entorno del sistema tiene prioridad sobre `.env`.

### Perfiles

| Perfil | Documentación | CORS `localhost:4200` | Cabecera `X-Cliente-Email` |
|---|---|---|---|
| `dev` (por defecto) | Swagger habilitado | Sí | Solo si `app.dev-client-header-enabled=true` |
| `prod` | Deshabilitada | No | **Imposible** (el flag se fuerza a `false`) |

Producción: `SPRING_PROFILES_ACTIVE=prod ./mvnw spring-boot:run`

---

## Base de datos

- **Host**: pooler de sesión de Supabase (`aws-1-us-west-2.pooler.supabase.com`), puerto **5432**.
- Se eligió el pooler de **sesión** (5432) sobre el de transacciones (6543) tras verificarlo por JDBC: el de sesión mantiene el estado que necesita Hibernate.
- Pool Hikari de **máximo 5 conexiones**.
- Las columnas `DATE`/`TIME` viajan literales (sin `hibernate.jdbc.time_zone`, que desplazaba las horas de los slots en −05:00) y las `TIMESTAMP WITH TIME ZONE` se mapean como `Instant`.

---

## Endpoints

### 1. Geografía y disponibilidad — `GeografiaController`

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/zonas?nivel=&padreId=` | Zonas por nivel (`departamento`\|`provincia`\|`distrito`) y padre |
| GET | `/api/cobertura?distritoId=&negocioId=` | Modalidades y tiendas que atienden un distrito |
| GET | `/api/slots?tiendaId=&modalidad=&desde=&hasta=` | Slots con cupo entre dos fechas (máx. 30 días) |

### 2. Catálogo — `CatalogoController`

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/categorias` | Árbol de categorías |
| GET | `/api/productos` | Listado filtrable: `negocioId` (obligatorio), `categoriaId` (incluye subcategorías), `marcaId`, `texto`, `coleccion`, `distritoId` |
| GET | `/api/productos/{slug}` | Ficha: atributos, SKUs con imágenes, precio vigente, promoción visible y disponibilidad |
| GET | `/api/skus/{skuId}/modalidades` | Modalidades permitidas de un SKU en un distrito |

### 3. Carrito — `CarritoController`

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/carritos` | Crea resolviendo la tienda por cobertura. El anónimo recibe `tokenAnonimo` |
| GET | `/api/carritos/{id}` | Ver carrito |
| POST | `/api/carritos/{id}/lineas` | Agregar línea o cambiar cantidad |
| PUT | `/api/carritos/{id}/lineas/{skuId}` | Cambiar cantidad |
| DELETE | `/api/carritos/{id}/lineas/{skuId}` | Quitar línea y liberar reserva |
| POST | `/api/carritos/{id}/cupones` | Aplicar cupón |
| DELETE | `/api/carritos/{id}/cupones/{codigo}` | Quitar cupón |
| GET | `/api/carritos/{id}/cotizacion?medioPagoId=` | Cotización (opcionalmente con medio de pago) |

El carrito anónimo se identifica con la cabecera **`X-Carrito-Token`**.

### Direcciones del cliente — `ClienteController` *(autenticación)*

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/cliente/direcciones` | Lista las direcciones activas del cliente |
| POST | `/api/cliente/direcciones` | Crea una dirección; devuelve 201 y la dirección con su ID |
| DELETE | `/api/cliente/direcciones/{id}` | Desactiva una dirección propia; devuelve 204 |

Ejemplo de creación: `{"alias":"Casa","direccion":"Av. Ejemplo 123","referencia":"Frente al parque","zonaId":6,"esPredeterminada":true}`. La zona debe ser un distrito existente. Al crear una dirección predeterminada, se desmarca la anterior. El ID devuelto se envía como `direccionId` al crear un pedido delivery.

### 4. Pedidos — `PedidoController` *(autenticación)*

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/pedidos` | Crea desde un carrito |
| GET | `/api/pedidos` | Mis pedidos (paginado) |
| GET | `/api/pedidos/{numero}` | Detalle: grupos, líneas, descuentos, pagos e historial |

### 5. Pago simulado — `PagoController` *(autenticación)*

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/pedidos/{numero}/pago` | `{"aprobado": true\|false}` |

### 6. Salud y documentación

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/salud` | Salud del servicio |
| GET | `/swagger-ui.html` | Swagger UI (solo `dev`) |
| GET | `/v3/api-docs` | Descripción OpenAPI 3.1 |

---

## Autenticación

- **Público**: catálogo, zonas, cobertura, slots, documentación, salud y operaciones de carrito.
- **Requiere JWT de Supabase**: crear pedido, ver pedidos y simular pago. El token se valida contra los JWKS de `SUPABASE_URL` y se vincula con `cliente.auth_user_id`; si no existe cliente para ese usuario, **se crea con el correo del token**.

### Cabecera de prueba (solo `dev`)

`X-Cliente-Email: cliente.demo@example.com` fija el cliente por correo para probar sin front-end.

- Está **desactivada por defecto** (`app.dev-client-header-enabled=false`).
- En `prod` el flag se fuerza a `false` en el código: **es imposible activarla**.
- Para usarla: `APP_DEV_CLIENT_HEADER_ENABLED=true ./mvnw spring-boot:run`

---

## Ejemplo de flujo completo

```bash
BASE=http://localhost:8080/api
DEV="X-Cliente-Email: cliente.demo@example.com"

# 1. Catálogo
curl "$BASE/zonas?nivel=distrito&padreId=3"
curl "$BASE/categorias"
curl "$BASE/productos?negocioId=1&distritoId=6"

# 2. Carrito (el token anónimo viene en la respuesta)
curl -X POST "$BASE/carritos" -H 'Content-Type: application/json' \
  -d '{"negocioId":1,"distritoId":6,"modalidad":"programado"}'
TOKEN=<tokenAnonimo de la respuesta>
CARRITO=<id de la respuesta>

# 3. Líneas y cupón
curl -X POST "$BASE/carritos/$CARRITO/lineas" -H "X-Carrito-Token: $TOKEN" \
  -H 'Content-Type: application/json' -d '{"skuId":1,"cantidad":6}'
curl -X POST "$BASE/carritos/$CARRITO/lineas" -H "X-Carrito-Token: $TOKEN" \
  -H 'Content-Type: application/json' -d '{"skuId":2,"cantidad":2}'
curl -X POST "$BASE/carritos/$CARRITO/cupones" -H "X-Carrito-Token: $TOKEN" \
  -H 'Content-Type: application/json' -d '{"codigo":"BIENVENIDA6"}'

# 4. Cotización (SIP_CREDITO = medio de pago 1)
curl "$BASE/carritos/$CARRITO/cotizacion?medioPagoId=1" -H "X-Carrito-Token: $TOKEN"
# -> subtotal 63.20, descuento 11.72, envio 7.90, total 59.38

# 5. Pedido (requiere autenticación)
curl -X POST "$BASE/pedidos" -H "$DEV" -H 'Content-Type: application/json' \
  -d "{\"carritoId\":$CARRITO,\"medioPagoId\":1,\"slotId\":2}"
NUMERO=<numero del pedido>

# 6. Pago simulado
curl -X POST "$BASE/pedidos/$NUMERO/pago" -H "$DEV" \
  -H 'Content-Type: application/json' -d '{"aprobado":true}'

# 7. Consultar
curl "$BASE/pedidos" -H "$DEV"
curl "$BASE/pedidos/$NUMERO" -H "$DEV"
```

---

## Reglas de negocio

### Precios (por unidad, cada paso a 2 decimales, HALF_UP)

1. **(a) Precio base vigente**: el precio específico de tienda gana sobre el general; entre varios vigentes, el de vigencia más reciente.
2. **(b) Promoción automática**: activa, vigente, del negocio o sin negocio, cuyo alcance llegue al SKU (SKU, categoría con descendientes, marca o colección). Si varias alcanzan al mismo SKU, gana la de **mayor prioridad** y, en empate, la de **mayor descuento**. **Una promoción ligada a un cupón no se aplica sola.** Tipos: `descuento_monto` (monto total repartido en partes iguales entre las unidades alcanzadas) y `descuento_porcentaje`. `pack` y `n_por_m` se ignoran.
3. **(c) Cupón**: valida activo, vigente, usos máximos, usos por cliente y monto mínimo. Su promoción se aplica sobre el precio de (b), solo a los SKU que alcance.
4. **(d) Medio de pago**: porcentaje sobre lo que quedó de (b) y (c), con tope si la regla lo define.
5. **(e)** Todos los totales se derivan de los valores unitarios ya redondeados.
6. **(f)** El detalle de descuentos por línea suma exactamente `descuento_unitario × cantidad`, separando promoción, cupón y medio de pago.
7. **(g) Envío**: solo en delivery. Por cada grupo de entrega se suma el volumen (`volumen_cm3 × cantidad`) y se busca la tarifa que coincida con modalidad, distrito (o sin distrito), tienda (o sin tienda) y rango; **gana la más específica**. Sin tarifa → `SIN_TARIFA_ENVIO`. En recojo el envío es cero.

### Stock y concurrencia

Todo cambio es un **UPDATE condicional en la base** (nunca leer-calcular-escribir):

- `reservar`: `WHERE cantidad_disponible >= :c` → 0 filas = `STOCK_INSUFICIENTE`
- `liberar` y `consumirReserva`: condicionados a `cantidad_reservada >= :c`
- Cada cambio deja una fila en `movimiento_stock`

**Convención de stock**: `cantidad_disponible` son las unidades **vendibles**; `cantidad_reservada` es lo comprometido, ya descontado del disponible. Por eso lo vendible es `disponible`, **no** `disponible − reservada` (eso descontaría dos veces). La venta solo baja `reservada` porque el disponible ya bajó al reservar.

### Errores

Todos con código propio y mensaje en español, vía el manejador global:

`SIN_COBERTURA_ZONA`, `MODALIDAD_NO_DISPONIBLE_SKU`, `STOCK_INSUFICIENTE`, `LIMITE_EXPRESS_EXCEDIDO`, `CARRITO_NO_ENCONTRADO`, `CARRITO_VACIO`, `CUPON_INVALIDO`, `SLOT_SIN_CUPO`, `SIN_TARIFA_ENVIO`, `PEDIDO_ESTADO_INVALIDO`, `NO_AUTENTICADO`, `ACCESO_DENEGADO`, `VALIDACION`, …

---

## Pruebas

```bash
./mvnw test
```

Cubren el mapeo de los enums de PostgreSQL y las operaciones atómicas de stock, contra la base real y **con rollback**: no dejan datos.

---

## Estructura

Módulos de dominio; dentro de cada uno: controlador, servicio, repositorio, entidad y DTO.

```
src/main/java/com/plaza_vea/plaza/vea/
├── organizacion/        Negocio, Empresa, Vendedor
├── geografia_tiendas/   Zonas, cobertura, tiendas, slots, puntos de recojo
├── catalogo/            Categorías, productos, SKUs, marcas, colecciones
├── cliente/             Clientes y direcciones
├── precios_promociones/ Precios, promociones, cupones, medios de pago
├── stock/               Stock, reservas, movimientos, scheduler
├── carrito/             Carrito y sus líneas
├── entrega/             Tarifas de envío
├── pedido/              Pedidos, grupos, líneas, historial
├── pagos_comprobantes/  Pagos e intentos de pago
└── transversal/         Errores, paginación, dinero, JSON, seguridad, config
```

**Capas**: el controlador solo recibe, valida y responde (nunca toca repositorios); el servicio contiene todas las reglas de negocio; el repositorio solo accede a datos. Las respuestas siempre son DTOs, nunca entidades. Los servicios que escriben son transaccionales; los de solo lectura, `@Transactional(readOnly = true)`.

---

## Fuera de alcance

Comprobantes, puntos de fidelidad, devoluciones y reembolsos, reclamos, marketing y retail media, notificaciones, auditoría, servicios adicionales y garantías, packs, cuotas, pago diferido por banca, despachos y repartidores, usuarios internos y roles.
