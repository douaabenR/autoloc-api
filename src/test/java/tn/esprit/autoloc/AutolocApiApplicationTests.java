package tn.esprit.autoloc;

import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.service.IReservationService;
import tn.esprit.autoloc.service.IVehiculeService;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class AutolocApiApplicationTests {

    @Autowired
    private IAgenceService agenceService;

    @Autowired
    private IContratService contratService;

    @Autowired
    private IReservationService reservationService;

    @Autowired
    private IVehiculeService vehiculeService;

    @Test
    void contextLoads() {
    }

    @Test
    void serviceImplementationsAreInterceptedByAop() {
        assertTrue(AopUtils.isAopProxy(agenceService));
        assertTrue(AopUtils.isAopProxy(contratService));
        assertTrue(AopUtils.isAopProxy(reservationService));
        assertTrue(AopUtils.isAopProxy(vehiculeService));

        agenceService.findAll();
        contratService.findAll();
        reservationService.findAll();
        vehiculeService.findAll();
        assertThrows(
                IllegalArgumentException.class,
                () -> agenceService.create(null));
    }
}
