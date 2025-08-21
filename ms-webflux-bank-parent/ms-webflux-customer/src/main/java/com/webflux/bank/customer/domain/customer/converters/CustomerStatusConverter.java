package com.webflux.bank.customer.domain.customer.converters;

import com.webflux.bank.customer.domain.customer.CustomerConstants;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.WritingConverter;

@WritingConverter
public class CustomerStatusConverter implements Converter<CustomerConstants.Status, Integer> {

    @Override
    public Integer convert(CustomerConstants.Status source) {
        // La lógica es la misma que tu método convertToDatabaseColumn
        return source.getCode();
    }
}