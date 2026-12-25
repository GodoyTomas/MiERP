package com.godoytomas.mierp.core.audit;

import com.godoytomas.mierp.core.security.TenantContext;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
public class AuditoriaAspect {

    private final AuditoriaService auditoriaService;

    public AuditoriaAspect(AuditoriaService auditoriaService) {
        this.auditoriaService = auditoriaService;
    }

    @AfterReturning(pointcut = "@annotation(auditable)", returning = "resultado")
    public void auditarOperacion(JoinPoint joinPoint, Auditable auditable, Object resultado) {
        Long empresaId = TenantContext.getEmpresaId();
        String ipOrigen = "LOCAL";

        ServletRequestAttributes attr = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attr != null) {
            HttpServletRequest req = attr.getRequest();
            ipOrigen = req.getRemoteAddr();
            if (empresaId == null) {
                String hdr = req.getHeader("X-Empresa-Id");
                if (hdr != null && !hdr.isBlank()) {
                    try {
                        empresaId = Long.parseLong(hdr.trim());
                    } catch (NumberFormatException ignored) {}
                }
            }
        }

        if (empresaId == null) {
            return;
        }

        String entidad = joinPoint.getTarget().getClass().getSimpleName();
        String metodo = joinPoint.getSignature().getName();
        auditoriaService.registrarEvento(
                empresaId,
                TenantContext.getUsuarioActual(),
                auditable.modulo(),
                auditable.accion(),
                entidad,
                metodo,
                "Operación ejecutada con éxito en " + entidad + "." + metodo,
                ipOrigen
        );
    }
}
