package com.godoytomas.mierp.core.security;

public final class TenantContext {

    private static final ThreadLocal<Long> EMPRESA_ID = new ThreadLocal<>();
    private static final ThreadLocal<String> USUARIO_ACTUAL = new ThreadLocal<>();

    private TenantContext() {}

    public static void setEmpresaId(Long empresaId) {
        EMPRESA_ID.set(empresaId);
    }

    public static Long getEmpresaId() {
        return EMPRESA_ID.get();
    }

    public static void setUsuarioActual(String usuario) {
        USUARIO_ACTUAL.set(usuario);
    }

    public static String getUsuarioActual() {
        String u = USUARIO_ACTUAL.get();
        return (u != null && !u.isBlank()) ? u : "SISTEMA";
    }

    public static void clear() {
        EMPRESA_ID.remove();
        USUARIO_ACTUAL.remove();
    }
}
