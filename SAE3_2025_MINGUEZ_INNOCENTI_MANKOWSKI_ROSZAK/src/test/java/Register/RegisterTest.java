package Register;

import static org.junit.Assert.*;

import org.junit.Test;

import models.Register;

public class RegisterTest {
	
	

	@Test
	public void testAnyFieldIsEmpty() {
		assertEquals(true, Register.anyFieldIsEmpty("", "", "", "", "", ""));
	}

}
