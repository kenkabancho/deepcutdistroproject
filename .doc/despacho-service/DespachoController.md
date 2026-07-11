#### listar
```http
GET /api/despachos/ HTTP/1.1
Content-Type: application/json
```


#### buscar
```http
GET /api/despachos/0 HTTP/1.1
Content-Type: application/json
```


#### crear
```http
POST /api/despachos/ HTTP/1.1
Content-Type: application/json
```
##### RequestBody
```json5
{
    "pedidoId": 0,
    "direccion": "",
    "comuna": ""
}
```


#### eliminar
```http
DELETE /api/despachos/0 HTTP/1.1
Content-Type: application/json
```


