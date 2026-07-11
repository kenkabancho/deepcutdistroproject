#### listar
```http
GET /api/vinilos/ HTTP/1.1
Content-Type: application/json
```


#### buscar
```http
GET /api/vinilos/0 HTTP/1.1
Content-Type: application/json
```


#### crear
```http
POST /api/vinilos/ HTTP/1.1
Content-Type: application/json
```
##### RequestBody
```json5
{
    "nombre": "",
    "genero": "",
    "stock": 0,
    "precio": 0
}
```


#### actualizar
```http
PUT /api/vinilos/0 HTTP/1.1
Content-Type: application/json
```
##### RequestBody
```json5
{
    "nombre": "",
    "genero": "",
    "stock": 0,
    "precio": 0
}
```


#### eliminar
```http
DELETE /api/vinilos/0 HTTP/1.1
Content-Type: application/json
```


