#### listar
```http
GET /api/pagos/ HTTP/1.1
Content-Type: application/json
```


#### buscar
```http
GET /api/pagos/0 HTTP/1.1
Content-Type: application/json
```


#### crear
```http
POST /api/pagos/ HTTP/1.1
Content-Type: application/json
```
##### RequestBody
```json5
{
    "pedidoId": 0,
    "metodo": "",
    "monto": 0
}
```


#### eliminar
```http
DELETE /api/pagos/0 HTTP/1.1
Content-Type: application/json
```


