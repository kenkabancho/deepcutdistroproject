#### listar
```http
GET /api/descuentos/ HTTP/1.1
Content-Type: application/json
```


#### buscarPorId
```http
GET /api/descuentos/0 HTTP/1.1
Content-Type: application/json
```


#### validarPorCodigo
```http
GET /api/descuentos/validar/ HTTP/1.1
Content-Type: application/json
```


#### crear
```http
POST /api/descuentos/ HTTP/1.1
Content-Type: application/json
```
##### RequestBody
```json5
{
    "codigo": "",
    "descripcion": "",
    "porcentaje": 0,
    "fechaInicio": "2022-02-22 22:22:22",
    "fechaTermino": "2022-02-22 22:22:22"
}
```


#### actualizar
```http
PUT /api/descuentos/0 HTTP/1.1
Content-Type: application/json
```
##### RequestBody
```json5
{
    "codigo": "",
    "descripcion": "",
    "porcentaje": 0,
    "fechaInicio": "2022-02-22 22:22:22",
    "fechaTermino": "2022-02-22 22:22:22"
}
```


#### eliminar
```http
DELETE /api/descuentos/0 HTTP/1.1
Content-Type: application/json
```


