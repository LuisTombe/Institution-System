package com.sena.InstitutionSystem;

import com.sena.InstitutionSystem.controller.AprendizController;
import com.sena.InstitutionSystem.controller.GlobalExceptionHandler;
import com.sena.InstitutionSystem.controller.HealthController;
import com.sena.InstitutionSystem.controller.ProgramaController;
import com.sena.InstitutionSystem.model.Aprendiz;
import com.sena.InstitutionSystem.model.Programa;
import com.sena.InstitutionSystem.service.AprendizService;
import com.sena.InstitutionSystem.service.ProgramaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class InstitutionSystemApplicationTests {

    private MockMvc mockMvc;

    @Mock
    private AprendizService aprendizService;

    @Mock
    private ProgramaService programaService;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(
                        new HealthController(),
                        new AprendizController(aprendizService),
                        new ProgramaController(programaService)
                )
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void healthEndpointReturnsUp() throws Exception {
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("institution_api"));
    }

    @Test
    void listarAprendicesReturnsOk() throws Exception {
        Aprendiz a = new Aprendiz("1001234567", "Juan David", "Pérez López", "juan.perez@example.com",
                "3001234567", LocalDate.of(2003, 5, 15), "Neiva", "Activo");
        a.setId(1L);
        when(aprendizService.listarTodos()).thenReturn(List.of(a));

        mockMvc.perform(get("/api/aprendices"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].documento").value("1001234567"))
                .andExpect(jsonPath("$[0].nombres").value("Juan David"));
    }

    @Test
    void buscarAprendicesReturnsMatches() throws Exception {
        Aprendiz a = new Aprendiz("1001234567", "Juan David", "Pérez López", "juan.perez@example.com",
                "3001234567", LocalDate.of(2003, 5, 15), "Neiva", "Activo");
        a.setId(1L);
        when(aprendizService.buscar("Juan")).thenReturn(List.of(a));

        mockMvc.perform(get("/api/aprendices/buscar").param("texto", "Juan"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombres").value("Juan David"));
    }

    @Test
    void crearAprendizReturnsCreated() throws Exception {
        Aprendiz guardado = new Aprendiz("1009998887", "Ana", "Torres", "ana@example.com",
                "3000000000", LocalDate.of(2001, 2, 10), "Neiva", "Activo");
        guardado.setId(4L);
        when(aprendizService.guardar(any(Aprendiz.class))).thenReturn(guardado);

        String json = """
                {
                  "documento": "1009998887",
                  "nombres": "Ana",
                  "apellidos": "Torres",
                  "correo": "ana@example.com",
                  "telefono": "3000000000",
                  "fechaNacimiento": "2001-02-10",
                  "ciudad": "Neiva",
                  "estado": "Activo"
                }
                """;

        mockMvc.perform(post("/api/aprendices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(4));
    }

    @Test
    void listarProgramasYNoEncontrado() throws Exception {
        Programa p = new Programa("Análisis y Desarrollo de Software", "ADSO", "Tecnólogo", 24, true);
        p.setId(1L);
        when(programaService.listarTodos()).thenReturn(List.of(p));
        when(programaService.obtenerPorId(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/programas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigo").value("ADSO"));

        mockMvc.perform(get("/api/programas/99"))
                .andExpect(status().isNotFound());
    }
}
