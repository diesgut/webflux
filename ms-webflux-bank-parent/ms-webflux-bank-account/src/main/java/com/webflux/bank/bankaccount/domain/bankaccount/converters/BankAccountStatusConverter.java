package com.webflux.bank.bankaccount.domain.bankaccount.converters;
import com.webflux.bank.bankaccount.domain.bankaccount.BankAccountConstants;
import org.springframework.data.convert.WritingConverter;

@WritingConverter
public class BankAccountStatusConverter implements org.springframework.core.convert.converter.Converter<BankAccountConstants.Status, Integer> {

    @Override
    public Integer convert(BankAccountConstants.Status source) {
        return source.getCode();
    }
}