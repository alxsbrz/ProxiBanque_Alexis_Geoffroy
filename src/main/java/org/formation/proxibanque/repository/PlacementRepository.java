package org.formation.proxibanque.repository;

import org.formation.proxibanque.entity.Placement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlacementRepository extends JpaRepository<Placement, Long> {
}
