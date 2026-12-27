package com.godoytomas.mierp.core.security;

import java.util.Collections;
import java.util.Set;

public final class TenantContext {

    private static final ThreadLocal<Long> EMPRESA_ID = new ThreadLocal<>();
    private static final ThreadLocal<String> USUARIO_ACTUAL = new ThreadLocal<>();
    private static final ThreadLocal<Set<String>> ROLES = new ThreadLocal<>();
    private static final ThreadLocal<Set<String>> MODULOS_PERMITIDOS = new ThreadLocal<>();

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

    public static void setRoles(Set<String> roles) {
        ROLES.set(roles != null ? Set.copyOf(roles) : Collections.emptySet());
    }

    public static Set<String> getRoles() {
        Set<String> r = ROLES.get();
        return r != null ? r : Collections.emptySet();
    }

    public static boolean esAdmin() {
        Set<String> r = getRoles();
        return r.contains("ADMIN") || r.contains("SUPERADMIN");
    }

    public static void setModulosPermitidos(Set<String> modulos) {
        MODULOS_PERMITIDOS.set(modulos != null ? Set.copyOf(modulos) : Collections.emptySet());
    }

    public static Set<String> getModulosPermitidos() {
        Set<String> m = MODULOS_PERMITIDOS.get();
        return m != null ? m : Collections.emptySet();
    }

    public static void clear() {
        EMPRESA_ID.remove();
        USUARIO_ACTUAL.remove();
        ROLES.remove();
        MODULOS_PERMITIDOS.remove();
    }
}
