package Test;

import static org.junit.Assert.*;

import java.util.Calendar;
import java.util.Date;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import services.TarifService;

public class CalculateurTarifParkingTest {

    private static final double DELTA = 1e-6;

    @Before
    public void setUp() throws Exception {}

    @After
    public void tearDown() throws Exception {}

    // ---------------------------------------------------
    // Utilitaire pour créer une date facilement
    // ---------------------------------------------------
    private Date buildDate(int year, int month, int day, int hour, int minute) {
        Calendar cal = Calendar.getInstance();
        cal.set(year, month, day, hour, minute, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    // ---------------------------------------------------
    // TEST 1 : Cas simple — 1h30 → 6 quarts → 5.40 €
    // ---------------------------------------------------
    @Test
    public void testDuree1h30() {

        Date dateDepart = buildDate(2025, Calendar.JANUARY, 1, 0, 0);
        Date heureDepart = buildDate(2025, Calendar.JANUARY, 1, 10, 30);
        Date dateArrivee = buildDate(2025, Calendar.JANUARY, 1, 12, 0);

        double expected = 5.40; // 6 * 0.90

        assertEquals(expected,
                TarifService.calculerPrixParking(dateDepart, heureDepart, dateArrivee),
                DELTA);
    }

    // ---------------------------------------------------
    // TEST 2 : Arrondir au quart d’heure supérieur
    // 10 minutes → 1 quart → 0.90 €
    // ---------------------------------------------------
    @Test
    public void testDuree10min() {

        Date dateDepart = buildDate(2025, Calendar.JANUARY, 1, 10, 0);
        Date heureDepart = buildDate(2025, Calendar.JANUARY, 1, 10, 0);
        Date dateArrivee = buildDate(2025, Calendar.JANUARY, 1, 10, 10);

        double expected = 0.90;

        assertEquals(expected,
                TarifService.calculerPrixParking(dateDepart, heureDepart, dateArrivee),
                DELTA);
    }

    // ---------------------------------------------------
    // TEST 3 : Durée exacte d’un quart d'heure
    // 15 minutes → 1 quart → 0.90 €
    // ---------------------------------------------------
    @Test
    public void testDuree15min() {

        Date dateDepart = buildDate(2025, Calendar.JANUARY, 1, 14, 0);
        Date heureDepart = buildDate(2025, Calendar.JANUARY, 1, 14, 0);
        Date dateArrivee = buildDate(2025, Calendar.JANUARY, 1, 14, 15);

        double expected = 0.90;

        assertEquals(expected,
                TarifService.calculerPrixParking(dateDepart, heureDepart, dateArrivee),
                DELTA);
    }

    // ---------------------------------------------------
    // TEST 4 : Durée longue — 3h20
    // 3h20 = 200 min → (200 + 14) / 15 = 14 quarts → 12.60 €
    // ---------------------------------------------------
    @Test
    public void testDuree3h20() {

        Date dateDepart = buildDate(2025, Calendar.JANUARY, 1, 8, 0);
        Date heureDepart = buildDate(2025, Calendar.JANUARY, 1, 8, 0);
        Date dateArrivee = buildDate(2025, Calendar.JANUARY, 1, 11, 20);

        double expected = 14 * 0.90; // = 12.60 €

        assertEquals(expected,
                TarifService.calculerPrixParking(dateDepart, heureDepart, dateArrivee),
                DELTA);
    }

    // ---------------------------------------------------
    // TEST 5 : Durée nulle → 0 min → arrondi = 0 quart → 0 €
    // ---------------------------------------------------
    @Test
    public void testDureeZero() {

        Date dateDepart = buildDate(2025, Calendar.JANUARY, 1, 9, 0);
        Date heureDepart = buildDate(2025, Calendar.JANUARY, 1, 9, 0);
        Date dateArrivee = buildDate(2025, Calendar.JANUARY, 1, 9, 0);

        double expected = 0;

        assertEquals(expected,
                TarifService.calculerPrixParking(dateDepart, heureDepart, dateArrivee),
                DELTA);
    }

    // ---------------------------------------------------
    // TEST 6 : Cas d’erreur — arrivée avant départ
    // → prix attendu = 0 ou exception, selon ta logique métier
    // ---------------------------------------------------
    @Test
    public void testArriveeAvantDepart() {

        Date dateDepart = buildDate(2025, Calendar.JANUARY, 1, 10, 0);
        Date heureDepart = buildDate(2025, Calendar.JANUARY, 1, 10, 0);
        Date dateArrivee = buildDate(2025, Calendar.JANUARY, 1, 9, 0);

        // ici je m'attends à un prix = 0, à adapter si tu veux lancer une exception
        double expected = 0;

        assertEquals(expected,
                TarifService.calculerPrixParking(dateDepart, heureDepart, dateArrivee),
                DELTA);
    }
}
