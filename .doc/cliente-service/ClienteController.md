#### listar
```http
GET /api/clientes/ HTTP/1.1
Content-Type: application/json
```


#### buscar
```http
GET /api/clientes/0 HTTP/1.1
Content-Type: application/json
```


#### crear
```http
POST /api/clientes/ HTTP/1.1
Content-Type: application/json
```
##### RequestBody
```json5
{
    "rut": "",
    "nombre": "",
    "email": "",
    "telefono": ""
}
```


#### actualizar
```http
PUT /api/clientes/0 HTTP/1.1
Content-Type: application/json
```
##### RequestBody
```json5
{
    "rut": "",
    "nombre": "",
    "email": "",
    "telefono": ""
}
```


#### eliminar
```http
DELETE /api/clientes/0 HTTP/1.1
Content-Type: application/json
```


