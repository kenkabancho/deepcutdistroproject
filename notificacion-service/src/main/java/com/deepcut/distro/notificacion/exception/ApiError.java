package com.deepcut.distro.notificacion.exception;

import java.time.LocalDateTime;
import java.util.List;

public record ApiError(LocalDateTime timestamp, int status, String error, List<String> mensajes, String path) {}