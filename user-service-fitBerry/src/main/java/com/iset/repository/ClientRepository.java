package com.iset.repository;

import com.iset.entity.Client;
import com.iset.projection.ClientProjection;
import feign.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {

        Optional<ClientProjection> findClientProjectionById(@Param("id") Long id);
    }


