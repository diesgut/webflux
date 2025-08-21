package com.webflux.bank.customer.domain.person.converters;

import com.webflux.bank.customer.domain.person.PersonConstants;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.WritingConverter;

@WritingConverter
public class DocumentTypeConverter implements Converter<PersonConstants.DocumentType, Integer> {

    @Override
    public Integer convert(PersonConstants.DocumentType source) {
        // La lógica es la misma que tu método convertToDatabaseColumn
        return source.getCode();
    }
}