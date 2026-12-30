package com.example.demo.imovel;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ComprovanteRepository extends JpaRepository<Comprovante, Long> {

    List<Comprovante> findByLancamentoIdOrderByCriadoEmAscIdAsc(Long lancamentoId);

    Optional<Comprovante> findByIdAndLancamentoId(Long id, Long lancamentoId);

    @Query("select c.lancamento.id, count(c) from Comprovante c "
            + "where c.lancamento.id in :ids group by c.lancamento.id")
    List<Object[]> contarPorLancamento(@Param("ids") Collection<Long> ids);
}