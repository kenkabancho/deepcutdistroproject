#### listar
```http
GET /api/notificaciones/ HTTP/1.1
Content-Type: application/json
```


#### buscarPorId
```http
GET /api/notificaciones/0 HTTP/1.1
Content-Type: application/json
```


#### buscarPorDestinatario
```http
GET /api/notificaciones/destinatario/0 HTTP/1.1
Content-Type: application/json
```


#### crear
```http
POST /api/notificaciones/ HTTP/1.1
Content-Type: application/json
```
##### RequestBody
```json5
{
    "destinatarioId": 0,
    "tipo": "",
    "referenciaId": 0,
    "mensaje": ""
}
```


#### eliminar
```http
DELETE /api/notificaciones/0 HTTP/1.1
Content-Type: application/json
```


