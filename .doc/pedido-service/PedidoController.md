#### listar
```http
GET /api/pedidos/ HTTP/1.1
Content-Type: application/json
```


#### buscar
```http
GET /api/pedidos/0 HTTP/1.1
Content-Type: application/json
```


#### crear
```http
POST /api/pedidos/ HTTP/1.1
Content-Type: application/json
```
##### RequestBody
```json5
{
    "clienteId": 0,
    "viniloId": 0,
    "cantidad": 0
}
```


#### eliminar
```http
DELETE /api/pedidos/0 HTTP/1.1
Content-Type: application/json
```


