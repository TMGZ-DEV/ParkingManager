package services;

public class TarifService {

	private static final double MAJORATION = 30.00;
	
	public static double calculerTarifVoirie(String zone, double dureeHeures) {
		double montant = 0F;
		
		switch(zone) {
        	case "Zone 1 - Centre-ville":
			case "Jaune": {
				montant = calculerTarifZoneJaune(dureeHeures);
				break;
			}
			
            case "Zone 2 - Faubourgs":
			case "Orange": {
                montant = calculerTarifZoneOrange(dureeHeures);
                break;
			}
		
            case "Zone 3 - Faubourg Commerçant":
            case "Rouge": {
                montant = calculerTarifZoneRouge(dureeHeures);
                break;
            }
            
            case "Zone 4 - Moyenne Durée":
            case "Verte": {
                montant = calculerTarifZoneVerte(dureeHeures);
                break;
            }    
            
            case "Bleue":
            case "Zone 5 - Gratuite": {
                montant = calculerTarifZoneBleue(dureeHeures);
                break;
            }
            
            default:
                throw new IllegalArgumentException("Zone inconnue : " + zone);
		}
		return montant;
	}
	
	/**
     * Zone Jaune - Centre-ville
     * Durée max : 2h30
     * 1h = 1.50€, 2h = 3€, 2h-2h30 = majoration 30€
     */
    private static double calculerTarifZoneJaune(double dureeHeures) {
        if (dureeHeures <= 1.0) {
            return 1.5;
        } else if (dureeHeures <= 2.0) {
            return 3.0;
        } else if (dureeHeures <= 2.5) {
            return 3.0 + MAJORATION;
        } else {
            return 3.0 + MAJORATION;
        }
    }
    
    /**
     * Zone Orange - Faubourgs
     * Durée max : 5h
     * 1h = 1€, 2h = 2€, 3h = 4€, 4h = 6€, 4h-5h = majoration 30€
     */
    private static double calculerTarifZoneOrange(double dureeHeures) {
        if (dureeHeures <= 1.0) {
            return 1.0;
        } else if (dureeHeures <= 2.0) {
            return 2.0;
        } else if (dureeHeures <= 3.0) {
            return 4.0;
        } else if (dureeHeures <= 4.0) {
            return 6.0;
        } else if (dureeHeures <= 5.0) {
            return 6.0 + MAJORATION;
        } else {
            return 6.0 + MAJORATION;
        }
    }
    
    /**
     * Zone Rouge - Faubourg Commerçant
     * Durée max : 3h
     * 30min = 0€ (gratuit par demi-journée), 1h = 1€, 2h = 2€, 2h-3h = majoration 30€
     */
    private static double calculerTarifZoneRouge(double dureeHeures) {
        if (dureeHeures <= 0.5) {
            return 0.0;
        } else if (dureeHeures <= 1.0) {
            return 1.0;
        } else if (dureeHeures <= 2.0) {
            return 2.0;
        } else if (dureeHeures <= 3.0) {
            return 2 + MAJORATION;
        } else {
            return 2 + MAJORATION;
        }
    }
    
    /**
     * Zone Verte - Moyenne Durée
     * Durée max : 5h
     * 1h = 0.50€, 2h = 1€, 3h = 1.50€, 4h = 2€, 4h-5h = majoration 30€
     */
    private static double calculerTarifZoneVerte(double dureeHeures) {
        if (dureeHeures <= 1.0) {
            return 0.5;
        } else if (dureeHeures <= 2.0) {
            return 1.0;
        } else if (dureeHeures <= 3.0) {
            return 1.5;
        } else if (dureeHeures <= 4.0) {
            return 2.0;
        } else if (dureeHeures <= 5.0) {
            return 2 + MAJORATION;
        } else {
            return 2 + MAJORATION;
        }
    }
    
    /**
     * Zone Bleue - Gratuite
     * Durée max : 1h30
     * Gratuit avec disque bleu
     */
    private static double calculerTarifZoneBleue(double dureeHeures) {
        return 0.0;
    }
    
    /**
     * Retourne la durée maximale autorisée pour une zone
     */
    public static double getDureeMaximale(String zone) {
        switch(zone) {
        	case "Zone 1 - Centre-ville":
            case "Jaune":
                return 2.5;
            
            case "Zone 2 - Faubourgs":
            case "Orange":
                return 5.0;
            
            case "Zone 3 - Faubourg Commerçant":
            case "Rouge":
                return 3.0;
            
            case "Zone 4 - Moyenne Durée":
            case "Verte":
                return 5.0;
            
            case "Zone 5 - Gratuite":
            case "Bleue":
                return 1.5;
                
            default:
                return 0.0;
        }
    }
    
    /**
     * Vérifie si la durée est valide pour la zone
     */
    public static boolean isDureeValide(String zone, double dureeHeures) {
        return dureeHeures > 0 && dureeHeures <= getDureeMaximale(zone);
    }
}
