package com.sena.InstitutionSystem.service;

import com.sena.InstitutionSystem.model.Programa;
import com.sena.InstitutionSystem.repository.ProgramaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProgramaService {

    private final ProgramaRepository programaRepository;

    public ProgramaService(ProgramaRepository programaRepository) {
        this.programaRepository = programaRepository;
    }

    public List<Programa> listarTodos() {
        return programaRepository.findAll();
    }

    public Optional<Programa> obtenerPorId(Long id) {
        return programaRepository.findById(id);
    }

    public Programa guardar(Programa programa) {
        programa.setId(null);
        return programaRepository.save(programa);
    }

    public Optional<Programa> actualizar(Long id, Programa datosNuevos) {
        return programaRepository.findById(id).map(existente -> {
            existente.setNombre(datosNuevos.getNombre());
            existente.setCodigo(datosNuevos.getCodigo());
            existente.setNivel(datosNuevos.getNivel());
            existente.setDuracion(datosNuevos.getDuracion());
            existente.setEstado(datosNuevos.getEstado());
            return programaRepository.save(existente);
        });
    }

    public boolean eliminar(Long id) {
        if (programaRepository.existsById(id)) {
            programaRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
