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

@Aspect
@Component
public class ValidadorModuloAspect {

    private final EmpresaRepository empresaRepository;

    public ValidadorModuloAspect(EmpresaRepository empresaRepository) {
        this.empresaRepository = empresaRepository;
    }

    @Before("@within(com.godoytomas.mierp.core.tenant.RequiereModulo) || @annotation(com.godoytomas.mierp.core.tenant.RequiereModulo)")
    public void validarAccesoModulo(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();

        // 1. Recolectar TANTO el módulo requerido a nivel clase COMO a nivel método (si ambos existen, ambos son obligatorios)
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

        // 2. Resolver Tenant desde JWT (TenantContext) y validar consistencia con X-Empresa-Id si ambos vienen presentes
        Long jwtEmpresaId = TenantContext.getEmpresaId();
        Long headerEmpresaId = null;

        ServletRequestAttributes attr = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attr != null) {
            HttpServletRequest request = attr.getRequest();
            String empresaIdHeader = request.getHeader("X-Empresa-Id");
            if (empresaIdHeader != null && !empresaIdHeader.isBlank()) {
                try {
                    headerEmpresaId = Long.parseLong(empresaIdHeader.trim());
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException("La cabecera X-Empresa-Id debe ser un identificador numérico válido.");
                }
            }
        } else if (jwtEmpresaId == null) {
            return;
        }

        if (jwtEmpresaId != null && headerEmpresaId != null && !jwtEmpresaId.equals(headerEmpresaId)) {
            throw new ModuloNoHabilitadoException(
                    "Acceso denegado: El token JWT pertenece a la empresa #" + jwtEmpresaId
                            + " y no puede operar sobre la empresa #" + headerEmpresaId + "."
            );
        }

        final Long empresaIdFinal = (jwtEmpresaId != null) ? jwtEmpresaId : headerEmpresaId;
        if (empresaIdFinal == null) {
            throw new IllegalArgumentException("La cabecera obligatoria X-Empresa-Id (o token JWT) no fue enviada.");
        }

        Empresa empresa = empresaRepository.findById(empresaIdFinal)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa no encontrada con ID: " + empresaIdFinal));

        // 3. Validar que la empresa tenga TODOS los módulos requeridos habilitados
        Set<CodigoModulo> modulosActivos = empresa.getModulosActivos();
        for (CodigoModulo moduloRequerido : modulosRequeridos) {
            if (modulosActivos == null || !modulosActivos.contains(moduloRequerido)) {
                throw new ModuloNoHabilitadoException(
                        "Acceso denegado: El módulo [" + moduloRequerido.name() + "] no está habilitado para la empresa "
                                + empresa.getRazonSocial()
                );
            }
        }
    }
}
