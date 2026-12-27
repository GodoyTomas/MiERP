package com.godoytomas.mierp.core.audit;

import com.godoytomas.mierp.core.security.TenantContext;
import com.godoytomas.mierp.core.tenant.CodigoModulo;
import com.godoytomas.mierp.core.tenant.RequiereModulo;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auditoria")
@RequiereModulo(CodigoModulo.M58_AUDITORIA_SISTEMA)
public class AuditoriaController {

    private final RegistroAuditoriaRepository auditoriaRepository;
    private final AuditoriaService auditoriaService;

    public AuditoriaController(RegistroAuditoriaRepository auditoriaRepository,
                               AuditoriaService auditoriaService) {
        this.auditoriaRepository = auditoriaRepository;
        this.auditoriaService = auditoriaService;
    }

    @GetMapping("/registros")
    public ResponseEntity<List<RegistroAuditoria>> listarRegistros() {
        return ResponseEntity.ok(auditoriaRepository.findByEmpresaIdOrderByIdDesc(TenantContext.getEmpresaId()));
    }

    @GetMapping("/verificar-integridad")
    public ResponseEntity<Map<String, Object>> verificarCadena() {
        return ResponseEntity.ok(auditoriaService.verificarIntegridadCadena(TenantContext.getEmpresaId()));
    }
}
