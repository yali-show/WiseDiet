# Catálogo de Recetas · MDAI · Entrega 1

**Repositorio:** https://github.com/yali-show/WiseDiet

## Estudiante

| Nombre | Usuario Git | Partes principales en las que ha trabajado |
|--------|-------------|--------------------------------------------|
| Ilya Bilyi | yali-show | Modelo, servicio, API, vistas, configuración |

## Temática

Catálogo de recetas de cocina. Se pueden listar, filtrar, buscar y dar de alta recetas nuevas.

Entidad principal: **Receta** (id, nombre, descripcion, ingredientes, minutosPreparacion, kcalPorRacion, vegetariana, destacada, fechaAlta).

Valor calculado: **isRapida()** — true si los minutos son menores o iguales que `recetas.umbral-rapida`.

## Vídeo de presentación

El vídeo narrado está en la carpeta `video/` del zip de entrega (`presentacion-entrega-1.mov`).

Si se sube a Drive/YouTube, sustituir este párrafo por el enlace público.

## Cómo arrancar

Hace falta JDK 21.

```bash
./mvnw spring-boot:run
```

Inicio: http://localhost:8080/

```bash
./mvnw package
java -jar target/recetas-0.0.1-SNAPSHOT.jar --recetas.umbral-rapida=15
```

## API REST

| Método | Ruta | Parámetros | Respuesta |
|--------|------|------------|-----------|
| GET | `/api/recetas` | `vegetariana` (opcional) | lista JSON |
| GET | `/api/recetas/{id}` | id | 200 / 404 / 400 |
| GET | `/api/recetas/rapidas` | — | recetas rápidas |
| GET | `/api/recetas/buscar` | `q` (default vacío) | búsqueda por texto |

### Ejemplos

```bash
$ curl -s localhost:8080/api/recetas/1
{"id":1,"nombre":"Tortilla de patatas","descripcion":"Clásica tortilla española jugosa.","ingredientes":"huevos, patatas, cebolla, aceite, sal","minutosPreparacion":40,"kcalPorRacion":320,"vegetariana":true,"destacada":true,"fechaAlta":"2026-01-10","rapida":false}
```

```bash
$ curl -i localhost:8080/api/recetas/9999
HTTP/1.1 404
...
```

```bash
$ curl -i localhost:8080/api/recetas/abc
HTTP/1.1 400
...
```

```bash
$ curl -s localhost:8080/api/recetas/rapidas
```

```bash
$ curl -s "localhost:8080/api/recetas/buscar?q=pollo"
```

```bash
$ curl -i -X POST localhost:8080/recetas/nueva \
  -H "Content-Type: application/x-www-form-urlencoded" \
  --data-urlencode "nombre=Prueba" \
  --data-urlencode "descripcion=Alta de prueba" \
  --data-urlencode "ingredientes=huevo, sal" \
  --data-urlencode "minutosPreparacion=12" \
  --data-urlencode "kcalPorRacion=150" \
  --data-urlencode "vegetariana=true"
HTTP/1.1 303
Location: /recetas/9
```

## Vistas

| Ruta | Qué muestra |
|------|-------------|
| `/` | Página de inicio |
| `/recetas` | Listado con filtros |
| `/recetas/{id}` | Detalle (404 si no existe) |
| `/recetas/nueva` | Formulario de alta |

## Configuración

| Propiedad | Por defecto | Efecto |
|-----------|-------------|--------|
| `recetas.umbral-rapida` | 30 | Decide si una receta es rápida |
| `recetas.titulo-app` | Catálogo de Recetas | Título en las páginas |
| `recetas.max-resultados-buscar` | 50 | Límite de resultados en buscar |

Los acentos del título van con escape Unicode en `application.properties`.

Prueba del umbral:

```bash
java -jar target/recetas-0.0.1-SNAPSHOT.jar --recetas.umbral-rapida=15
```

Con 15 solo salen las muy rápidas (por ejemplo el bocadillo). Con 30 salen más.

## Decisiones de diseño

- Elegí recetas porque tienen varios tipos de datos y un valor calculado claro (`isRapida`).
- Las consultas propias son `rapidas` (usa el umbral) y `buscar` (texto con `defaultValue`).
- Los datos están en memoria en el servicio. En la entrega 2 se puede cambiar solo el servicio por JPA y dejar los controladores igual.
