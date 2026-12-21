package com.example.demo.imovel;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegraPagamentoRepository extends JpaRepository<RegraPagamento, Long> {

    List<RegraPagamento> findByImovelId(Long imovelId);
}