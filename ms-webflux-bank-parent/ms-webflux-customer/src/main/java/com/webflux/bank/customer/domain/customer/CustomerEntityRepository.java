package com.webflux.bank.customer.domain.customer;

import com.webflux.bank.customer.common.db.BaseRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerEntityRepository extends BaseRepository<CustomerEntity, Long> {
}