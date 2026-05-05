package com.portfolio.manager.repository;

import com.portfolio.manager.entity.Projeto;
import com.portfolio.manager.entity.StatusProjeto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProjetoRepository extends JpaRepository<Projeto,Long>, JpaSpecificationExecutor<Projeto> {

    @Query("SELECT COUNT(p) FROM Projeto p JOIN p.membros m WHERE m = :membroId AND p.status NOT IN :statusExcluidos")
    long countProjetosAtivosPorMembro(@Param("membroId") Long membroId, @Param("statusExcluidos") List<StatusProjeto> statusExcluidos);

}
