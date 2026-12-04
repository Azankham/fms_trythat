package com.fms.app.spaceManagement.services;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import com.fms.app.spaceManagement.models.Ctry;
import com.fms.app.spaceManagement.repository.CtryRepository;

class ICtryServiceTest {
    @Test
    void exposesCountryLookupThroughServiceContract() {
        CtryRepository repository = mock(CtryRepository.class);
        CtryService service = new CtryService();
        service.ctryRepository = repository;
        when(repository.findById(2)).thenReturn(java.util.Optional.empty());

        ICtryService contract = service;
        assertNull(contract.getCtry(2));
    }
}
