package com.webflux.bank.customer.domain.person;

import com.webflux.bank.customer.common.db.BaseEntity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Getter
@Setter
@NoArgsConstructor
@Table(name = "persons")
public class PersonEntity extends BaseEntity {
  @Id
  private Long id;
  private String first_name;
  private String last_name;
  private PersonConstants.DocumentType document_type;
  private String document_number;
}