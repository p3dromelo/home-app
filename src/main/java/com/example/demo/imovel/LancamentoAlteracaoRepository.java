package com.example.demo.imovel;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LancamentoAlteracaoRepository extends JpaRepository<LancamentoAlteracao, Long> {

    List<LancamentoAlteracao> findByLancamentoIdOrderByCriadoEmDescIdDesc(Long lancamentoId);
}