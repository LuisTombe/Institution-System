package com.sena.InstitutionSystem.controller;

import com.sena.InstitutionSystem.model.Aprendiz;
import com.sena.InstitutionSystem.service.AprendizService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/aprendices")
public class AprendizController {

    private final AprendizService aprendizService;

    public AprendizController(AprendizService aprendizService) {
        this.aprendizService = aprendizService;
    }

    @GetMapping
    public ResponseEntity<List<Aprendiz>> listar() {
        return ResponseEntity.ok(aprendizService.listarTodos());
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<Aprendiz>> buscar(@RequestParam(defaultValue = "") String texto) {
        return ResponseEntity.ok(aprendizService.buscar(texto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Aprendiz> obtenerPorId(@PathVariable Long id) {
        return aprendizService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Aprendiz> crear(@Valid @RequestBody Aprendiz aprendiz) {
        Aprendiz nuevo = aprendizService.guardar(aprendiz);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Aprendiz> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Aprendiz aprendiz) {
        return aprendizService.actualizar(id, aprendiz)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (aprendizService.eliminar(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
