package Test;

import static org.junit.Assert.*;

import org.junit.Test;

import services.TarifService;

public class CalculateurTarifVoirieTest {

    private static final double DELTA = 1e-6;

    // =====================================================
    //  calculerTarifVoirie - ZONE JAUNE / CENTRE VILLE
    // =====================================================

    @Test
    public void testZoneJaune_1h() {
        double montant = TarifService.calculerTarifVoirie("Jaune", 1.0);
        assertEquals(1.5, montant, DELTA);
    }

    @Test
    public void testZoneCentreVille_2h() {
        double montant = TarifService.calculerTarifVoirie("Zone Centre Ville", 2.0);
        assertEquals(3.0, montant, DELTA);
    }

    @Test
    public void testZoneJaune_2h30_Majoration() {
        double montant = TarifService.calculerTarifVoirie("Jaune", 2.5);
        assertEquals(3.0 + 30.0, montant, DELTA);
    }

    @Test
    public void testZoneJaune_DepasseMax() {
        double montant = TarifService.calculerTarifVoirie("Jaune", 3.0);
        assertEquals(3.0 + 30.0, montant, DELTA);
    }

    // =====================================================
    //  calculerTarifVoirie - ZONE ORANGE / FAUBOURGS
    // =====================================================

    @Test
    public void testZoneOrange_1h() {
        double montant = TarifService.calculerTarifVoirie("Orange", 1.0);
        assertEquals(1.0, montant, DELTA);
    }

    @Test
    public void testZoneFaubourgs_3h() {
        double montant = TarifService.calculerTarifVoirie("Zone Faubourgs", 3.0);
        assertEquals(4.0, montant, DELTA);
    }

    @Test
    public void testZoneOrange_4h() {
        double montant = TarifService.calculerTarifVoirie("Orange", 4.0);
        assertEquals(6.0, montant, DELTA);
    }

    @Test
    public void testZoneOrange_5h_Majoration() {
        double montant = TarifService.calculerTarifVoirie("Orange", 5.0);
        assertEquals(6.0 + 30.0, montant, DELTA);
    }

    @Test
    public void testZoneOrange_DepasseMax() {
        double montant = TarifService.calculerTarifVoirie("Orange", 6.0);
        assertEquals(6.0 + 30.0, montant, DELTA);
    }

    // =====================================================
    //  calculerTarifVoirie - ZONE ROUGE / FAUBOURG COMMERCANT
    // =====================================================

    @Test
    public void testZoneRouge_30min_Gratuit() {
        double montant = TarifService.calculerTarifVoirie("Rouge", 0.5);
        assertEquals(0.0, montant, DELTA);
    }

    @Test
    public void testZoneFaubourgCommercant_1h() {
        double montant = TarifService.calculerTarifVoirie("Zone Faubourg Commercant", 1.0);
        assertEquals(1.0, montant, DELTA);
    }

    @Test
    public void testZoneRouge_2h() {
        double montant = TarifService.calculerTarifVoirie("Rouge", 2.0);
        assertEquals(2.0, montant, DELTA);
    }

    @Test
    public void testZoneRouge_2h30_Majoration() {
        double montant = TarifService.calculerTarifVoirie("Rouge", 2.5);
        assertEquals(2.0 + 30.0, montant, DELTA);
    }

    @Test
    public void testZoneRouge_DepasseMax() {
        double montant = TarifService.calculerTarifVoirie("Rouge", 4.0);
        assertEquals(2.0 + 30.0, montant, DELTA);
    }

    // =====================================================
    //  calculerTarifVoirie - ZONE VERTE / MOYENNE DUREE
    // =====================================================

    @Test
    public void testZoneVerte_1h() {
        double montant = TarifService.calculerTarifVoirie("Verte", 1.0);
        assertEquals(0.5, montant, DELTA);
    }

    @Test
    public void testZoneMoyenneDuree_3h() {
        double montant = TarifService.calculerTarifVoirie("Zone Moyenne Durée", 3.0);
        assertEquals(1.5, montant, DELTA);
    }

    @Test
    public void testZoneVerte_4h() {
        double montant = TarifService.calculerTarifVoirie("Verte", 4.0);
        assertEquals(2.0, montant, DELTA);
    }

    @Test
    public void testZoneVerte_5h_Majoration() {
        double montant = TarifService.calculerTarifVoirie("Verte", 5.0);
        assertEquals(2.0 + 30.0, montant, DELTA);
    }

    @Test
    public void testZoneVerte_DepasseMax() {
        double montant = TarifService.calculerTarifVoirie("Verte", 6.0);
        assertEquals(2.0 + 30.0, montant, DELTA);
    }

    // =====================================================
    //  calculerTarifVoirie - ZONE BLEUE / GRATUITE
    // =====================================================

    @Test
    public void testZoneBleue_Gratuit() {
        double montant = TarifService.calculerTarifVoirie("Bleue", 1.0);
        assertEquals(0.0, montant, DELTA);
    }

    @Test
    public void testZoneGratuite_Gratuit() {
        double montant = TarifService.calculerTarifVoirie("Zone Gratuite", 1.5);
        assertEquals(0.0, montant, DELTA);
    }

    // =====================================================
    //  calculerTarifVoirie - ZONE INCONNUE
    // =====================================================

    @Test(expected = IllegalArgumentException.class)
    public void testZoneInconnue_Exception() {
        TarifService.calculerTarifVoirie("Zone Bidon", 1.0);
    }

    // =====================================================
    //  getDureeMaximale
    // =====================================================

    @Test
    public void testGetDureeMaximale_Jaune() {
        assertEquals(2.5, TarifService.getDureeMaximale("Jaune"), DELTA);
        assertEquals(2.5, TarifService.getDureeMaximale("Zone Centre Ville"), DELTA);
    }

    @Test
    public void testGetDureeMaximale_Orange() {
        assertEquals(5.0, TarifService.getDureeMaximale("Orange"), DELTA);
        assertEquals(5.0, TarifService.getDureeMaximale("Zone Faubourgs"), DELTA);
    }

    @Test
    public void testGetDureeMaximale_Rouge() {
        assertEquals(3.0, TarifService.getDureeMaximale("Rouge"), DELTA);
        assertEquals(3.0, TarifService.getDureeMaximale("Zone Faubourg Commercant"), DELTA);
    }

    @Test
    public void testGetDureeMaximale_Verte() {
        assertEquals(5.0, TarifService.getDureeMaximale("Verte"), DELTA);
        assertEquals(5.0, TarifService.getDureeMaximale("Zone Moyenne Durée"), DELTA);
    }

    @Test
    public void testGetDureeMaximale_Bleue() {
        assertEquals(1.5, TarifService.getDureeMaximale("Bleue"), DELTA);
        assertEquals(1.5, TarifService.getDureeMaximale("Zone Gratuite"), DELTA);
    }

    @Test
    public void testGetDureeMaximale_ZoneInconnue() {
        assertEquals(0.0, TarifService.getDureeMaximale("Toto"), DELTA);
    }

    // =====================================================
    //  isDureeValide
    // =====================================================

    @Test
    public void testIsDureeValide_Valide() {
        assertTrue(TarifService.isDureeValide("Jaune", 1.0));
        assertTrue(TarifService.isDureeValide("Orange", 4.5));
        assertTrue(TarifService.isDureeValide("Rouge", 2.0));
        assertTrue(TarifService.isDureeValide("Verte", 5.0));
        assertTrue(TarifService.isDureeValide("Bleue", 1.5));
    }

    @Test
    public void testIsDureeValide_DureeZero() {
        assertFalse(TarifService.isDureeValide("Jaune", 0.0));
    }

    @Test
    public void testIsDureeValide_DureeNegative() {
        assertFalse(TarifService.isDureeValide("Orange", -1.0));
    }

    @Test
    public void testIsDureeValide_DepasseMax() {
        assertFalse(TarifService.isDureeValide("Jaune", 3.0));
        assertFalse(TarifService.isDureeValide("Orange", 6.0));
        assertFalse(TarifService.isDureeValide("Rouge", 4.0));
        assertFalse(TarifService.isDureeValide("Verte", 6.0));
        assertFalse(TarifService.isDureeValide("Bleue", 2.0));
    }

    @Test
    public void testIsDureeValide_ZoneInconnue() {
        assertFalse(TarifService.isDureeValide("Bidon", 1.0));
    }
}
