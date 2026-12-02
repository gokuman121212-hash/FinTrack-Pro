package com.cafq.fintrack.infrastructure.agent;
import com.cafq.fintrack.domain.model.Departamento;
import com.cafq.fintrack.domain.port.in.ConsultarPresupuestoUseCase;
import com.cafq.fintrack.domain.port.out.AuditoriaAgentePort;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
@Service
public class AgenteFinanciero {
  private static final int MAX_PASOS = 5;
  private final ClienteLlm clienteLlm;
  private final Map<String, Herramienta> herramientasPorNombre = new LinkedHashMap<>();
  private final List<Map<String, Object>> definicionesTools = new ArrayList<>();
  private final ConsultarPresupuestoUseCase presupuestoUseCase;
  private final AuditoriaAgentePort auditoriaPort;
  private final ObjectMapper mapper = new ObjectMapper();
  public AgenteFinanciero(ClienteLlm clienteLlm, List<Herramienta> herramientas, ConsultarPresupuestoUseCase presupuestoUseCase, AuditoriaAgentePort auditoriaPort) {
    this.clienteLlm = clienteLlm;
    this.presupuestoUseCase = presupuestoUseCase;
    this.auditoriaPort = auditoriaPort;
    for (Herramienta h : herramientas) {
      herramientasPorNombre.put(h.nombre(), h);
      try {
        Map<String, Object> fn = Map.of("name", h.nombre(), "description", h.descripcion(), "parameters", mapper.readTree(h.esquema()));
        definicionesTools.add(Map.of("type", "function", "function", fn));
      } catch (Exception ignored) {}
    }
  }
  public String consultar(String pregunta) {
    long inicio = System.currentTimeMillis();
    int pasosUsados = 0;
    String respuestaFinal;
    List<Map<String, Object>> historial = new ArrayList<>();
    historial.add(Map.of("role", "system", "content", "Eres el Agente Financiero de FinTrack Pro. Usa tus herramientas para consultar presupuestos antes de responder."));
    historial.add(Map.of("role", "user", "content", pregunta));
    try {
      for (int paso = 0; paso < MAX_PASOS; paso++) {
        pasosUsados = paso + 1;
        JsonNode root = clienteLlm.completarConHerramientas(historial, definicionesTools);
        JsonNode msg = root.path("choices").get(0).path("message");
        JsonNode toolCalls = msg.path("tool_calls");
        if (toolCalls.isMissingNode() || !toolCalls.isArray() || toolCalls.isEmpty()) {
          respuestaFinal = msg.path("content").asText();
          auditoriaPort.registrarConsulta(pregunta, respuestaFinal, pasosUsados, System.currentTimeMillis() - inicio);
          return respuestaFinal;
        }
        historial.add(Map.of("role", "assistant", "content", msg.path("content").asText(""), "tool_calls", mapper.convertValue(toolCalls, Object.class)));
        for (JsonNode call : toolCalls) {
          String toolName = call.path("function").path("name").asText();
          String callId = call.path("id").asText("call_" + paso);
          Herramienta tool = herramientasPorNombre.get(toolName);
          if (tool == null) { throw new IllegalArgumentException("Herramienta no registrada: " + toolName); }
          JsonNode args = mapper.readTree(call.path("function").path("arguments").asText("{}"));
          historial.add(Map.of("role", "tool", "tool_call_id", callId, "name", toolName, "content", tool.ejecutar(args)));
        }
      }
      respuestaFinal = "Se alcanzo el limite maximo de pasos del agente.";
    } catch (Exception ex) {
      Herramienta toolPresupuesto = herramientasPorNombre.get("consultar_presupuesto_departamento");
      List<Departamento> deptos = presupuestoUseCase.listarDepartamentos();
      StringBuilder sb = new StringBuilder("Analisis directo via Tool Calling (LLM no disponible, fallback determinista):\n");
      for (Departamento d : deptos) {
        try {
          sb.append("- ").append(toolPresupuesto.ejecutar(mapper.createObjectNode().put("departamentoId", d.getId()))).append("\n");
          pasosUsados++;
        } catch (Exception inner) {
          sb.append("- Error depto ").append(d.getId()).append(": ").append(inner.getMessage()).append("\n");
        }
      }
      respuestaFinal = sb.toString();
    }
    auditoriaPort.registrarConsulta(pregunta, respuestaFinal, pasosUsados, System.currentTimeMillis() - inicio);
    return respuestaFinal;
  }
}