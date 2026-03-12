package com.dlkj.dlkongjian.service.impl;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.dlkj.dlkongjian.service.IVenueService;

@SpringBootTest
class VenueServiceImplTest {

    @Autowired
    private IVenueService venueService;

    @Test
    void testSaveVenue2Redis() {
        venueService.saveVenue2Redis(1001L, 1800L);
    }
}