package com.sena.InstitutionSystem.repository;

import com.sena.InstitutionSystem.model.Aprendiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AprendizRepository extends JpaRepository<Aprendiz, Long> {

    @Query("SELECT a FROM Aprendiz a WHERE " +
           "LOWER(a.nombres) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
           "LOWER(a.apellidos) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
           "LOWER(a.documento) LIKE LOWER(CONCAT('%', :texto, '%'))")
    List<Aprendiz> buscarPorTexto(@Param("texto") String texto);
}
