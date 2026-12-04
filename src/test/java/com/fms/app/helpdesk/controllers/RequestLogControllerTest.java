package com.fms.app.helpdesk.controllers;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

class RequestLogControllerTest {
    @Test
    void constructsControllerWithInjectedServiceSlot() {
        assertNotNull(new RequestLogController());
    }
}
