package Test;

import org.junit.runner.RunWith;
import org.junit.runners.Suite;
import org.junit.runners.Suite.SuiteClasses;

@RunWith(Suite.class)
@SuiteClasses({ 
	CalculateurTarifParkingTest.class, 
	CalculateurTarifVoirieTest.class, 
	HauteurVehiculeTest.class,
	RegisterTest.class, 
	StationnementParkingTest.class })
public class AllTests {

}
