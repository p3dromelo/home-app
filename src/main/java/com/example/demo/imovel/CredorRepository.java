package com.example.demo.imovel;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CredorRepository extends JpaRepository<Credor, Long> {

    List<Credor> findAllByOrderByNomeAsc();
}