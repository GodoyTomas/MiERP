// =========================================================================
// MIERP GEOTRACK — APP MÓVIL DE CHOFER (TRANSMISIÓN GPS EN VIVO v4.8)
// 100% CSP Zero-Trust (sin scripts inline) · Autenticación HMAC por viaje
// =========================================================================
const params = new URLSearchParams(window.location.search);
const codigoViaje = (params.get("codigo") || "").trim();
const tokenChofer = (params.get("token") || "").trim();

let gpsActivo = false;
let watchId = null;
let intervalId = null;
let ultimaPos = null;
let ultimoEnvioMs = 0;

function esc(str) {
    return String(str ?? "")
        .replace(/&/g, "&amp;").replace(/</g, "&lt;")
        .replace(/>/g, "&gt;").replace(/"/g, "&quot;").replace(/'/g, "&#39;");
}

function agregarLog(texto, color = "#cbd5e1") {
    const box = document.getElementById("chLogBox");
    if (!box) return;
    const hora = new Date().toLocaleTimeString("es-AR", { hour12: false });
    const row = document.createElement("div");
    row.style.color = color;
    row.textContent = `[${hora}] ${texto}`;
    if (box.firstElementChild && box.firstElementChild.classList.contains("text-muted")) {
        box.innerHTML = "";
    }
    box.prepend(row);
    while (box.children.length > 25) box.removeChild(box.lastChild);
}

async function calcularSha256Hex(txt) {
    if (!window.crypto || !window.crypto.subtle) return null;
    try {
        const bytes = new TextEncoder().encode(txt);
        const hashBuf = await window.crypto.subtle.digest("SHA-256", bytes);
        return Array.from(new Uint8Array(hashBuf)).map(b => b.toString(16).padStart(2, "0")).join("");
    } catch (_) {
        return null;
    }
}

async function headersSegurosPost(bodyStr) {
    const h = {
        "Content-Type": "application/json",
        "X-MiERP-Timestamp": String(Date.now()),
        "X-MiERP-Nonce": (window.crypto && crypto.randomUUID) ? crypto.randomUUID() : ("ch-" + Date.now() + "-" + Math.random().toString(16).slice(2))
    };
    const hash = await calcularSha256Hex(bodyStr);
    if (hash) h["X-MiERP-Body-Hash"] = hash;
    return h;
}

async function obtenerBateriaPct() {
    try {
        if (navigator.getBattery) {
            const b = await navigator.getBattery();
            return Math.round((b.level || 0) * 100);
        }
    } catch (_) {}
    return null;
}

function pintarEstadoViaje(d) {
    const tit = document.getElementById("chTituloViaje");
    const info = document.getElementById("chInfoBox");
    const fill = document.getElementById("chProgresoFill");
    const pct = document.getElementById("chKpiPct");
    const km = document.getElementById("chKpiKm");
    const vel = document.getElementById("chKpiVel");

    if (tit) tit.textContent = `${d.codigoInterno} · ${d.estado}`;
    if (info) {
        info.innerHTML = `
            <div><strong>${esc(d.empresa || "MiERP")}</strong> · ${esc(d.tipoOperacion || "")} (${esc(d.modoTransporte || "")})</div>
            <div>Destinatario/Contraparte: <strong>${esc(d.contraparteNombre || "-")}</strong></div>
            ${d.identificadorVehiculo ? `<div>Unidad: <code>${esc(d.identificadorVehiculo)}</code></div>` : ""}
            ${d.descripcionCarga ? `<div>Carga: ${esc(d.descripcionCarga)}${d.pesoKg ? ` (${esc(d.pesoKg)} kg)` : ""}</div>` : ""}
            <div style="margin-top:0.35rem; color:#38bdf8;">${esc(d.origenCiudad || "")} → <strong>${esc(d.ubicacionActual || "")}</strong> → ${esc(d.destinoCiudad || "")}</div>
        `;
    }
    if (fill) fill.style.width = `${Number(d.progresoPct || 0)}%`;
    if (pct) pct.textContent = `${Number(d.progresoPct || 0)}%`;
    if (km) km.textContent = `${d.distanciaRestanteKm ?? "--"} km`;
    if (vel) vel.textContent = d.velocidadKmh != null ? `${d.velocidadKmh} km/h` : "-- km/h";

    if (d.estado === "ENTREGADO") {
        detenerGpsVivo();
        const box = document.getElementById("chEntregaConfirmBox");
        if (box) {
            box.innerHTML = `<div class="cons-plan-item"><span class="pill-success">ENTREGA CERTIFICADA Ed25519 ✓</span><br><code class="hash-code">${esc(String(d.firmaEntregaEd25519 || "").slice(0, 34))}…</code></div>`;
        }
    }
}

async function cargarViajeInicial() {
    if (!codigoViaje || !tokenChofer) {
        const tit = document.getElementById("chTituloViaje");
        if (tit) tit.textContent = "Enlace de chofer incompleto";
        agregarLog("Abrí este enlace desde el botón '📱 Abrir App Chofer' dentro de MiERP GeoTrack.", "#f87171");
        return;
    }
    try {
        const resp = await fetch(`/api/seguimiento/chofer/${encodeURIComponent(codigoViaje)}?token=${encodeURIComponent(tokenChofer)}`);
        const d = await resp.json().catch(() => ({}));
        if (!resp.ok) {
            const tit = document.getElementById("chTituloViaje");
            if (tit) tit.textContent = "Acceso denegado";
            agregarLog(d.message || "Token inválido o viaje inexistente.", "#f87171");
            return;
        }
        pintarEstadoViaje(d);
        agregarLog(`Viaje ${d.codigoInterno} listo. Podés iniciar GPS en vivo.`, "#34d399");
    } catch (err) {
        agregarLog("Error de conexión con servidor MiERP.", "#f87171");
    }
}

async function enviarPingAlServidor(pos, estadoOpcional, notaOpcional, receptorOpcional) {
    if (!codigoViaje || !tokenChofer) return;
    const batt = await obtenerBateriaPct();
    const velKmh = (pos && pos.coords && typeof pos.coords.speed === "number" && !Number.isNaN(pos.coords.speed) && pos.coords.speed >= 0)
        ? Math.round(pos.coords.speed * 3.6 * 10) / 10 : null;
    const payload = {
        lat: pos ? pos.coords.latitude : null,
        lng: pos ? pos.coords.longitude : null,
        velocidadKmh: velKmh,
        bateriaPct: batt,
        precisionGpsM: pos && pos.coords ? Math.round(pos.coords.accuracy || 0) : null,
        estado: estadoOpcional || null,
        descripcion: notaOpcional || (document.getElementById("chNotaRapida")?.value.trim() || null),
        receptorNombreDni: receptorOpcional || null
    };
    const bodyStr = JSON.stringify(payload);
    try {
        const resp = await fetch(`/api/seguimiento/chofer/${encodeURIComponent(codigoViaje)}/gps?token=${encodeURIComponent(tokenChofer)}`, {
            method: "POST",
            headers: await headersSegurosPost(bodyStr),
            body: bodyStr
        });
        const d = await resp.json().catch(() => ({}));
        if (!resp.ok) {
            agregarLog(`Error enviando GPS: ${d.message || resp.status}`, "#f87171");
            return;
        }
        ultimoEnvioMs = Date.now();
        const fill = document.getElementById("chProgresoFill");
        const pct = document.getElementById("chKpiPct");
        const km = document.getElementById("chKpiKm");
        const vel = document.getElementById("chKpiVel");
        const tit = document.getElementById("chTituloViaje");
        if (tit) tit.textContent = `${d.codigoInterno} · ${d.estado}`;
        if (fill) fill.style.width = `${Number(d.progresoPct || 0)}%`;
        if (pct) pct.textContent = `${Number(d.progresoPct || 0)}%`;
        if (km) km.textContent = `${d.distanciaRestanteKm} km`;
        if (vel) vel.textContent = d.velocidadKmh != null ? `${d.velocidadKmh} km/h` : "-- km/h";
        const notaInp = document.getElementById("chNotaRapida");
        if (notaInp && notaInp.value) notaInp.value = "";
        agregarLog(`OK · ${d.ubicacionActual} · Restan ${d.distanciaRestanteKm} km (${d.progresoPct}%)`, "#34d399");
        if (d.estado === "ENTREGADO") {
            detenerGpsVivo();
            const box = document.getElementById("chEntregaConfirmBox");
            if (box) {
                box.innerHTML = `<div class="cons-plan-item"><span class="pill-success">ENTREGA CERTIFICADA Ed25519 ✓</span><br><code class="hash-code">${esc(String(d.firmaEntregaEd25519 || "").slice(0, 34))}…</code></div>`;
            }
        }
    } catch (_) {
        agregarLog("Sin señal de red; se reintentará en el próximo ciclo GPS.", "#fbbf24");
    }
}

function capturarYEnviarUnaVez(estadoOpcional, notaOpcional, receptorOpcional) {
    if (!navigator.geolocation) {
        if (estadoOpcional === "ENTREGADO") {
            enviarPingAlServidor(null, estadoOpcional, notaOpcional, receptorOpcional);
            return;
        }
        agregarLog("Este navegador no soporta geolocalización GPS.", "#f87171");
        return;
    }
    navigator.geolocation.getCurrentPosition(
        pos => {
            ultimaPos = pos;
            enviarPingAlServidor(pos, estadoOpcional, notaOpcional, receptorOpcional);
        },
        err => {
            if (estadoOpcional === "ENTREGADO" || estadoOpcional) {
                enviarPingAlServidor(ultimaPos, estadoOpcional, notaOpcional, receptorOpcional);
            } else {
                agregarLog(`Permiso GPS denegado o sin señal (${err.message}).`, "#fbbf24");
            }
        },
        { enableHighAccuracy: true, timeout: 12000, maximumAge: 5000 }
    );
}

function iniciarGpsVivo() {
    if (!navigator.geolocation) {
        agregarLog("El dispositivo no soporta GPS en el navegador.", "#f87171");
        return;
    }
    gpsActivo = true;
    actualizarUiBotonGps();
    agregarLog("Transmisión GPS automática iniciada (cada 30s).", "#38bdf8");

    capturarYEnviarUnaVez(null, null, null);
    watchId = navigator.geolocation.watchPosition(
        pos => {
            ultimaPos = pos;
            if (Date.now() - ultimoEnvioMs >= 28000) {
                enviarPingAlServidor(pos, null, null, null);
            }
        },
        err => agregarLog(`Aviso GPS: ${err.message}`, "#fbbf24"),
        { enableHighAccuracy: true, maximumAge: 10000, timeout: 15000 }
    );
    intervalId = setInterval(() => {
        if (gpsActivo && ultimaPos && Date.now() - ultimoEnvioMs >= 28000) {
            enviarPingAlServidor(ultimaPos, null, null, null);
        }
    }, 30000);
}

function detenerGpsVivo() {
    gpsActivo = false;
    if (watchId !== null && navigator.geolocation) {
        navigator.geolocation.clearWatch(watchId);
        watchId = null;
    }
    if (intervalId !== null) {
        clearInterval(intervalId);
        intervalId = null;
    }
    actualizarUiBotonGps();
}

function actualizarUiBotonGps() {
    const btn = document.getElementById("btnToggleGps");
    const badge = document.getElementById("chLiveBadge");
    if (btn) {
        btn.textContent = gpsActivo ? "⏹️ Pausar Transmisión GPS en Vivo" : "▶️ Iniciar Transmisión GPS en Vivo (cada 30s)";
        btn.className = "chofer-btn-big " + (gpsActivo ? "chofer-btn-stop" : "chofer-btn-start");
    }
    if (badge) {
        badge.textContent = gpsActivo ? "● EN VIVO (GPS 30s)" : "● GPS en pausa";
        badge.className = gpsActivo ? "chofer-pill-live" : "chofer-pill-idle";
    }
}

document.addEventListener("DOMContentLoaded", () => {
    cargarViajeInicial();
    document.getElementById("btnToggleGps")?.addEventListener("click", () => {
        if (gpsActivo) {
            detenerGpsVivo();
            agregarLog("Transmisión GPS pausada por el chofer.", "#94a3b8");
        } else {
            iniciarGpsVivo();
        }
    });
    document.getElementById("btnPingAhora")?.addEventListener("click", () => {
        capturarYEnviarUnaVez(null, null, null);
    });
    document.querySelectorAll("[data-ch-estado]").forEach(btn => {
        btn.addEventListener("click", () => {
            const est = btn.getAttribute("data-ch-estado");
            capturarYEnviarUnaVez(est, `Estado actualizado por chofer: ${est}`, null);
        });
    });
    document.getElementById("formEntregaChofer")?.addEventListener("submit", ev => {
        ev.preventDefault();
        const rec = document.getElementById("chReceptorDni")?.value.trim();
        const nota = document.getElementById("chNotaEntrega")?.value.trim() || "Entregado conforme desde App Chofer MiERP.";
        if (!rec) return;
        capturarYEnviarUnaVez("ENTREGADO", nota, rec);
    });
});
