package com.example.demo.imovel;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LancamentoRepository extends JpaRepository<Lancamento, Long>{

    List<Lancamento> findByImovelIdOrderByDataVencimentoAscIdAsc(Long imoveId);

    Optional<Lancamento> findByIdAndImovelId(Long id, Long imovelId);
   
}