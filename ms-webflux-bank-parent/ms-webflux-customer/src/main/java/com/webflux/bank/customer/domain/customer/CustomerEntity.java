package com.webflux.bank.customer.domain.customer;

import com.webflux.bank.customer.common.db.BaseEntity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Getter
@Setter
@NoArgsConstructor
@Table(name = "customers")
public class CustomerEntity extends BaseEntity {
  @Id
  private Long id;
  private Long person_id;
  private String company;
  private String email;
  private String phone_number;
  private CustomerConstants.Status status;
}