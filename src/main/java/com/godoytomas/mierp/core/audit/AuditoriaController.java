package com.godoytomas.mierp.core.audit;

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
    public ResponseEntity<List<RegistroAuditoria>> listarRegistros(@RequestHeader("X-Empresa-Id") Long empresaId) {
        return ResponseEntity.ok(auditoriaRepository.findByEmpresaIdOrderByIdDesc(empresaId));
    }

    @GetMapping("/verificar-integridad")
    public ResponseEntity<Map<String, Object>> verificarCadena(@RequestHeader("X-Empresa-Id") Long empresaId) {
        return ResponseEntity.ok(auditoriaService.verificarIntegridadCadena(empresaId));
    }
}
