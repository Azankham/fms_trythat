package com.fms.app.helpdesk.models.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fms.app.helpdesk.models.ModelContractTestSupport;

import org.junit.jupiter.api.Test;

class ProbTypeDTOTest extends ModelContractTestSupport {
    @Override
    protected Class<?> modelType() {
        return ProbTypeDTO.class;
    }

    @Test
    void exposesSerialVersionIdentifier() {
        assertEquals(1L, ProbTypeDTO.getSerialversionuid());
    }
}
