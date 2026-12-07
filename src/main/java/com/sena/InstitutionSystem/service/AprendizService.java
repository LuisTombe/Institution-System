package com.sena.InstitutionSystem.service;

import com.sena.InstitutionSystem.model.Aprendiz;
import com.sena.InstitutionSystem.repository.AprendizRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AprendizService {

    private final AprendizRepository aprendizRepository;

    public AprendizService(AprendizRepository aprendizRepository) {
        this.aprendizRepository = aprendizRepository;
    }

    public List<Aprendiz> listarTodos() {
        return aprendizRepository.findAll();
    }

    public Optional<Aprendiz> obtenerPorId(Long id) {
        return aprendizRepository.findById(id);
    }

    public List<Aprendiz> buscar(String texto) {
        if (texto == null || texto.isBlank()) {
            return listarTodos();
        }
        return aprendizRepository.buscarPorTexto(texto.trim());
    }

    public Aprendiz guardar(Aprendiz aprendiz) {
        aprendiz.setId(null);
        return aprendizRepository.save(aprendiz);
    }

    public Optional<Aprendiz> actualizar(Long id, Aprendiz datosNuevos) {
        return aprendizRepository.findById(id).map(existente -> {
            existente.setDocumento(datosNuevos.getDocumento());
            existente.setNombres(datosNuevos.getNombres());
            existente.setApellidos(datosNuevos.getApellidos());
            existente.setCorreo(datosNuevos.getCorreo());
            existente.setTelefono(datosNuevos.getTelefono());
            existente.setFechaNacimiento(datosNuevos.getFechaNacimiento());
            existente.setCiudad(datosNuevos.getCiudad());
            existente.setEstado(datosNuevos.getEstado());
            return aprendizRepository.save(existente);
        });
    }

    public boolean eliminar(Long id) {
        if (aprendizRepository.existsById(id)) {
            aprendizRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
