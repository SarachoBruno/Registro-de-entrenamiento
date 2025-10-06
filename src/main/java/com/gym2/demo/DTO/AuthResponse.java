package com.gym2.demo.DTO;

public class AuthResponse {
    private String token;
    private long expiresInMillis;
    //"Bearer" es el estándar en OAuth2/JWT
    private String tokenType = "Bearer";

    public AuthResponse(String token, long expiresInMillis) {
        this.token = token;
        this.expiresInMillis = expiresInMillis;
    }

    public String getToken() { return token; }
    public long getExpiresInMillis() { return expiresInMillis; }
    public String getTokenType() { return tokenType; }
}

// OAuth 2.0 es un estándar abierto de autorización que permite a una aplicación acceder a recursos protegidos de un usuario en otro servicio sin que el usuario tenga que compartir su nombre de usuario y contraseña. Funciona mediante la concesión de tokens de acceso, que son credenciales temporales y limitadas, y define roles como el propietario del recurso, el cliente, el servidor de autorización y el servidor de recursos para gestionar este proceso. 
// Cómo funciona OAuth 2.0
// El proceso general de OAuth 2.0 involucra los siguientes pasos: 
// 1. Solicitud de autorización:
// La aplicación (cliente) solicita permiso para acceder a los recursos de un usuario a través del servidor de autorización. 
// 2. Concesión de autorización:
// El usuario autoriza la solicitud en la página del servicio, lo que genera una "authorization grant" o código de autorización. 
// 3. Solicitud de token de acceso:
// El cliente intercambia este código de autorización por un token de acceso con el servidor de autorización. 
// 4. Emisión del token de acceso:
// El servidor de autorización valida el token y emite un token de acceso a la aplicación. 
// 5. Solicitud de recursos:
// La aplicación presenta este token de acceso al servidor de recursos para solicitar el recurso protegido. 
// 6. Entrega de recursos:
// Si el token es válido, el servidor de recursos entrega el recurso solicitado. 
// Roles clave 
// Propietario del recurso: El usuario final que es dueño de los datos o recursos.
// Cliente: La aplicación o sitio web que busca acceder a los recursos del usuario.
// Servidor de autorización: El servidor que verifica la identidad del usuario y emite los tokens.
// Servidor de recursos: El servidor que almacena y gestiona los recursos protegidos.