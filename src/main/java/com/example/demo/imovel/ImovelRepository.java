package com.example.demo.imovel;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ImovelRepository extends JpaRepository<Imovel, Long> {

    List<Imovel> findAllByOrderByNomeAsc();
}
