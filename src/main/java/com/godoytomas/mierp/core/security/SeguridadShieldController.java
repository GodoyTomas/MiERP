package com.godoytomas.mierp.core.security;

import com.godoytomas.mierp.core.tenant.CodigoModulo;
import com.godoytomas.mierp.core.tenant.RequiereModulo;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/seguridad")
@RequiereModulo(CodigoModulo.M58_AUDITORIA_SISTEMA)
public class SeguridadShieldController {

    private final SecurityThreatMonitorService monitorService;
    private final AntiFraudeService antiFraudeService;

    public SeguridadShieldController(SecurityThreatMonitorService monitorService,
                                     AntiFraudeService antiFraudeService) {
        this.monitorService = monitorService;
        this.antiFraudeService = antiFraudeService;
    }

    @GetMapping("/estado-escudo")
    public ResponseEntity<Map<String, Object>> obtenerEstadoEscudo(@RequestHeader("X-Empresa-Id") Long empresaId) {
        return ResponseEntity.ok(monitorService.obtenerEstadoEscudo());
    }

    @GetMapping("/validar-cuit")
    public ResponseEntity<Map<String, Object>> validarCuit(
            @RequestHeader("X-Empresa-Id") Long empresaId,
            @RequestParam String cuit) {
        boolean valido = antiFraudeService.esCuitValidoModulo11(cuit);
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("cuit", cuit);
        resp.put("validoModulo11", valido);
        resp.put("mensaje", valido
                ? "CUIT/CUIL válido según dígito verificador ARCA (Módulo 11)."
                : "ALERTA ANTI-FRAUDE: El CUIT/CUIL no supera el dígito verificador Módulo 11 (posible CUIT apócrifo).");
        return ResponseEntity.ok(resp);
    }
}
