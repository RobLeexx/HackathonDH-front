package com.valencia.dataspaces.adapters.outbound.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DataSpaceRecordJpaRepository extends JpaRepository<DataSpaceRecordEntity, String> {
}
