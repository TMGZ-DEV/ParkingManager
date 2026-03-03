package Test;

import static org.junit.Assert.*;

import java.sql.SQLException;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import models.Location;
import models.dao.DaoLocation;

public class StationnementParkingTest {

	private DaoLocation daoLocation;
	
	@Before
	public void setUp() throws Exception {
		this.daoLocation = new DaoLocation();
	}

	@After
	public void tearDown() throws Exception {
	}

	@Test
	public void testWithdrawAPlace() {
		try {
			Location parkingBefore = this.daoLocation.findByName("Parking Arnaud Bernard");
			this.daoLocation.withdrawAPlace(parkingBefore);
			Location parkingAfter = this.daoLocation.findByName("Parking Arnaud Bernard");
			assertNotEquals(parkingBefore.getNbPlace(), parkingAfter.getNbPlace());
			assertEquals(parkingBefore.getNbPlace(), parkingAfter.getNbPlace() + 1);
			this.daoLocation.addAPlace(parkingBefore);
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
	
	@Test
	public void testAddAPlace() {
		try {
			Location parkingBefore = this.daoLocation.findByName("Parking Arnaud Bernard");
			this.daoLocation.addAPlace(parkingBefore);
			Location parkingAfter = this.daoLocation.findByName("Parking Arnaud Bernard");
			assertNotEquals(parkingBefore.getNbPlace(), parkingAfter.getNbPlace());
			assertEquals(parkingBefore.getNbPlace(), parkingAfter.getNbPlace() - 1);
			this.daoLocation.withdrawAPlace(parkingBefore);
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

}
