#### listar
```http
GET /api/inventarios/ HTTP/1.1
Content-Type: application/json
```


#### buscarPorId
```http
GET /api/inventarios/0 HTTP/1.1
Content-Type: application/json
```


#### buscarPorVinilo
```http
GET /api/inventarios/vinilo/0 HTTP/1.1
Content-Type: application/json
```


#### crear
```http
POST /api/inventarios/ HTTP/1.1
Content-Type: application/json
```
##### RequestBody
```json5
{
    "viniloId": 0,
    "sucursal": "",
    "cantidadDisponible": 0,
    "stockMinimo": 0
}
```


#### actualizar
```http
PUT /api/inventarios/0 HTTP/1.1
Content-Type: application/json
```
##### RequestBody
```json5
{
    "viniloId": 0,
    "sucursal": "",
    "cantidadDisponible": 0,
    "stockMinimo": 0
}
```


#### eliminar
```http
DELETE /api/inventarios/0 HTTP/1.1
Content-Type: application/json
```


