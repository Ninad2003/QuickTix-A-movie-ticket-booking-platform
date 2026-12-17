package com.quicktix.theatreops.theatre.repository;

import com.quicktix.theatreops.theatre.entity.Theatre;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TheatreRepository extends JpaRepository<Theatre, Long> {

    List<Theatre> findByOwner_OwnerId(Long ownerId);

    List<Theatre> findByCityId(Integer cityId);

    List<Theatre> findByCityIdAndStatus(Integer cityId, Theatre.Status status);

    List<Theatre> findByOwner_OwnerIdAndStatus(Long ownerId, Theatre.Status status);
}
