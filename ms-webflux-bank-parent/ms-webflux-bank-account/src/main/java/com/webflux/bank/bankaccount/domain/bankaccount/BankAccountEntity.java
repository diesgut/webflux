package com.webflux.bank.bankaccount.domain.bankaccount;

import com.webflux.bank.bankaccount.common.db.BaseEntity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@Table(name = "bank_accounts")
public class BankAccountEntity extends BaseEntity {
  @Id
  private Long id;
  private String customer_uuid;
  private BankAccountConstants.Banks bank;
  private String account_number;
  private BigDecimal total_balance;
  private BankAccountConstants.Status status;
}