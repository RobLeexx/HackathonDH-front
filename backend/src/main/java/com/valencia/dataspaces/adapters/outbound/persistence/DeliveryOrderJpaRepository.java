package com.valencia.dataspaces.adapters.outbound.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DeliveryOrderJpaRepository extends JpaRepository<DeliveryOrderEntity, String> {
}
