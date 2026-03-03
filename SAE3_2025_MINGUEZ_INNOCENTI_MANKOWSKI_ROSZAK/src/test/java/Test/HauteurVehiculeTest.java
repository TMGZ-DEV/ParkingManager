package Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.sql.SQLException;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import controllers.StationnementParkingController;
import models.Location;
import models.dao.DaoLocation;
import models.dao.DaoVehicle;

/**
 * Tests de validation hauteur véhicule vs hauteur max parking.
 */
public class HauteurVehiculeTest {

    private DaoLocation daoLocation;
    private DaoVehicle daoVehicle;

    @Before
    public void setUp() throws Exception {
        this.daoLocation = new DaoLocation();
        this.setDaoVehicle(new DaoVehicle());
    }

    @After
    public void tearDown() throws Exception {
    }

    // ==================== Tests isVehicleTooTall ====================

    // Véhicule 2.0m dans parking 1.8m → bloqué
    @Test
    public void testVehicleTooTall() {
        boolean result = StationnementParkingController.isVehicleTooTall(2.0, 1.8);
        assertTrue("Véhicule 2.0m bloqué pour parking 1.8m", result);
    }

    // Véhicule 1.75m dans parking 2.0m → autorisé
    @Test
    public void testVehicleFitsInParking() {
        boolean result = StationnementParkingController.isVehicleTooTall(1.75, 2.0);
        assertFalse("Véhicule 1.75m autorisé pour parking 2.0m", result);
    }

    // Hauteur exacte → autorisé
    @Test
    public void testVehicleExactHeight() {
        boolean result = StationnementParkingController.isVehicleTooTall(2.0, 2.0);
        assertFalse("Hauteur égale autorisée", result);
    }

    // Parking hauteur 0 → autorisé
    @Test
    public void testParkingHeightZero() {
        boolean result = StationnementParkingController.isVehicleTooTall(3.0, 0.0);
        assertFalse("Hauteur parking 0 = autorisé", result);
    }

    // Valeurs très proches: 1.801m vs 1.80m → bloqué
    @Test
    public void testVeryCloseHeights() {
        boolean result = StationnementParkingController.isVehicleTooTall(1.801, 1.80);
        assertTrue("1.801m bloqué pour 1.80m", result);
    }

    // ==================== Tests avec données DB ====================

    // Parking Arnaud Bernard (2.0m)
    @Test
    public void testWithRealParkingData() {
        try {
            Location parking = daoLocation.findByName("Parking Arnaud Bernard");
            assertNotNull("Parking Arnaud Bernard existe", parking);
            assertEquals(2.0, parking.getHeight(), 0.01);

            assertFalse(StationnementParkingController.isVehicleTooTall(1.80, parking.getHeight()));
            assertTrue(StationnementParkingController.isVehicleTooTall(2.50, parking.getHeight()));
        } catch (SQLException e) {
            fail("Erreur SQL: " + e.getMessage());
        }
    }

    // Parking Capitole (1.8m) - restrictif
    @Test
    public void testWithRestrictiveParkingHeight() {
        try {
            Location parking = daoLocation.findByName("Parking Capitole");
            assertNotNull("Parking Capitole existe", parking);
            assertEquals(1.8, parking.getHeight(), 0.01);

            assertFalse(StationnementParkingController.isVehicleTooTall(1.75, parking.getHeight()));
            assertTrue(StationnementParkingController.isVehicleTooTall(2.0, parking.getHeight()));
        } catch (SQLException e) {
            fail("Erreur SQL: " + e.getMessage());
        }
    }

    // Vérifie que tous les parkings ont une hauteur >= 0
    @Test
    public void testVehicleAndParkingHeightFromDatabase() {
        try {
            java.util.List<Location> parkings = daoLocation.findAllParking();
            assertNotNull(parkings);
            assertFalse(parkings.isEmpty());

            for (Location parking : parkings) {
                assertTrue(parking.getHeight() >= 0);
            }
        } catch (SQLException e) {
            fail("Erreur SQL: " + e.getMessage());
        }
    }

    // ==================== Tests calcul distance GPS ====================

    // Distance entre 2 points identiques = 0
    @Test
    public void testDistanceSamePoint() {
        double distance = StationnementParkingController.calculateDistance(43.6047, 1.4442, 43.6047, 1.4442);
        assertEquals(0.0, distance, 0.001);
    }

    // Distance connue: Toulouse → Paris ≈ 590 km 
    @Test
    public void testDistanceToulouseParis() {
        double distance = StationnementParkingController.calculateDistance(43.6047, 1.4442, 48.8566, 2.3522);
        assertTrue("Distance Toulouse-Paris ≈ 590km", distance > 580 && distance < 600);
    }

    // Coordonnées 0,0 = distance MAX 
    @Test
    public void testDistanceWithZeroCoordinates() {
        double distance = StationnementParkingController.calculateDistance(0, 0, 43.6047, 1.4442);
        assertEquals(Double.MAX_VALUE, distance, 0.001);
    }

    public DaoVehicle getDaoVehicle() {
        return daoVehicle;
    }

    public void setDaoVehicle(DaoVehicle daoVehicle) {
        this.daoVehicle = daoVehicle;
    }
}
