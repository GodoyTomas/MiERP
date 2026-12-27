package com.godoytomas.mierp.core.tenant;

import com.godoytomas.mierp.core.security.TenantContext;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Aspect
@Component
public class ValidadorModuloAspect {

    private static final long CACHE_TTL_MS = 60_000L;

    private final EmpresaRepository empresaRepository;
    private final ConcurrentHashMap<Long, CachedTenantModules> cache = new ConcurrentHashMap<>();

    public ValidadorModuloAspect(EmpresaRepository empresaRepository) {
        this.empresaRepository = empresaRepository;
    }

    public void invalidarCache(Long empresaId) {
        if (empresaId != null) {
            cache.remove(empresaId);
        }
    }

    @Before("@within(com.godoytomas.mierp.core.tenant.RequiereModulo) || @annotation(com.godoytomas.mierp.core.tenant.RequiereModulo)")
    public void validarAccesoModulo(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();

        // 1. Recolectar TANTO el módulo requerido a nivel clase COMO a nivel método
        Set<CodigoModulo> modulosRequeridos = new LinkedHashSet<>();
        RequiereModulo reqClase = joinPoint.getTarget().getClass().getAnnotation(RequiereModulo.class);
        if (reqClase != null) {
            modulosRequeridos.add(reqClase.value());
        }
        RequiereModulo reqMetodo = method.getAnnotation(RequiereModulo.class);
        if (reqMetodo != null) {
            modulosRequeridos.add(reqMetodo.value());
        }

        if (modulosRequeridos.isEmpty()) {
            return;
        }

        // 2. Resolver Tenant EXCLUSIVAMENTE desde JWT autenticado (TenantContext)
        Long jwtEmpresaId = TenantContext.getEmpresaId();
        ServletRequestAttributes attr = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attr == null && jwtEmpresaId == null) {
            return; // Invocación interna de sistema fuera de HTTP
        }

        if (jwtEmpresaId == null) {
            throw new ModuloNoHabilitadoException("Acceso denegado: Se requiere una sesión JWT autenticada.");
        }

        if (attr != null) {
            HttpServletRequest request = attr.getRequest();
            String empresaIdHeader = request.getHeader("X-Empresa-Id");
            if (empresaIdHeader != null && !empresaIdHeader.isBlank()) {
                try {
                    Long headerEmpresaId = Long.parseLong(empresaIdHeader.trim());
                    if (!jwtEmpresaId.equals(headerEmpresaId)) {
                        throw new ModuloNoHabilitadoException(
                                "Acceso denegado: El token JWT pertenece a la empresa #" + jwtEmpresaId
                                        + " y no puede operar sobre la empresa #" + headerEmpresaId + "."
                        );
                    }
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException("La cabecera X-Empresa-Id debe ser un identificador numérico válido.");
                }
            }
        }

        CachedTenantModules tenant = obtenerModulosConCache(jwtEmpresaId);
        boolean esAdmin = TenantContext.esAdmin();
        Set<String> permisosUsuario = TenantContext.getModulosPermitidos();

        // 3. Validar que la empresa tenga TODOS los módulos requeridos habilitados y el rol del usuario los permita
        for (CodigoModulo moduloRequerido : modulosRequeridos) {
            if (tenant.modulos == null || !tenant.modulos.contains(moduloRequerido)) {
                throw new ModuloNoHabilitadoException(
                        "Acceso denegado: El módulo [" + moduloRequerido.name() + "] no está habilitado para la empresa "
                                + tenant.razonSocial
                );
            }
            if (!esAdmin && !permisosUsuario.contains("*") && !permisosUsuario.contains(moduloRequerido.name())) {
                throw new ModuloNoHabilitadoException(
                        "Permiso RBAC denegado: Tu rol no está autorizado para operar el módulo [" + moduloRequerido.name() + "]."
                );
            }
        }
    }

    private CachedTenantModules obtenerModulosConCache(Long empresaId) {
        long now = System.currentTimeMillis();
        CachedTenantModules cached = cache.get(empresaId);
        if (cached != null && cached.expiresAt > now) {
            return cached;
        }
        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa no encontrada con ID: " + empresaId));
        Set<CodigoModulo> copia = empresa.getModulosActivos() != null
                ? Set.copyOf(empresa.getModulosActivos())
                : Set.of();
        CachedTenantModules nuevo = new CachedTenantModules(empresa.getRazonSocial(), copia, now + CACHE_TTL_MS);
        cache.put(empresaId, nuevo);
        return nuevo;
    }

    private record CachedTenantModules(String razonSocial, Set<CodigoModulo> modulos, long expiresAt) {}
}
