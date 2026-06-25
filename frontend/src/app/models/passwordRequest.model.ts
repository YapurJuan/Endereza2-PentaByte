export interface PasswordRequest{
    passwordActual: String,
    passwordNueva: String
}

export interface RecuperarPasswordRequest {
    token: String,
    passwordNueva: String
}