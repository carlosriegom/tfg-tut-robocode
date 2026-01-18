package MyRobots;

import robocode.*;
import static java.lang.Math.*;
import static robocode.util.Utils.normalRelativeAngleDegrees;
import java.awt.Color;
import java.util.HashSet;
import java.util.Set;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;
import robocode.BattleEndedEvent;

public class MarianoJunior extends Robot {

    // Definición de variables 
	boolean movingForward = true; // Variable para controlar la dirección del movimiento
    int dist = 100; // Distancia a moverse cuando es golpeado
    int detectedCount = 0; // Número de veces que el robot ha detectado a un enemigo de seguido
    String trackName; // Nombre del robot que estamos rastreando actualmente
    Set<String> destroyedRobots = new HashSet<>(); // Set para mantener los robots destruidos
	Map<String, EnergyInfo> robotEnergies = new HashMap<>(); // HashMap para la energía y el tiempo de cada robot
    List<Long> timeDifferences = new ArrayList<>(); // Lista para almacenar las diferencias de tiempo en la obtención de distancias
	List<Long> timeDifferencesEnergies = new ArrayList<>(); // Lista para almacenar las diferencias de tiempo de las energías

	// Clase auxiliar para almacenar la energía y el tiempo de escaneo.
	class EnergyInfo {
	    double energy; // Energía del robot
	    long time; // Tiempo en el que se realizó el escaneo
	
	    EnergyInfo(double energy, long time) {
	        this.energy = energy;
	        this.time = time;
	    }
	
	    @Override
	    public String toString() {
	        return "EnergyInfo{" +
	                "energy=" + energy +
	                ", time=" + time +
	                '}';
	    }
	}

    /**
     * run: Comportamiento por defecto del Robot_1
     */
	public void run() {
	
	    // Set colors
	    setBodyColor(Color.blue);
	    setGunColor(Color.black);
	    setRadarColor(Color.white);
	    setBulletColor(Color.blue);
	    setScanColor(Color.blue);
	
	    // Bucle principal del robot	
		while (true) {
        trackName = null; // Reiniciar el objetivo rastreado
        turnRadarRight(360); // Girar el radar
        moveInCircle(100); // Mover en círculos
    	}
    }
	
	 /**
     * moveInCircle: Gira hacia la derecha o izquierda aleatoriamente.
     */
	public void moveInCircle(double radius) {
		double angle = 30;
	    for (int i = 0; i < 100000000; i++) {
	        turnRight(angle);
	        ahead(radius * Math.toRadians(angle));
			// Como no se permiten acciones simultáneas, hacemos que gire el radar
			// cada 5 turnos.
			if ((i % 3  == 0) && (i != 0)) {
				turnRadarRight(360); // Girar el radar
			}
	    }
	}
	
	/**
	 * isPositionSafe: Verifica si la posición futura está dentro de los límites del campo de batalla.
	 * @param futureX La posición futura en X.
	 * @param futureY La posición futura en Y.
	 * @return true si la posición es segura, false de lo contrario.
	 */
	public boolean isPositionSafe(double futureX, double futureY) {
	    return futureX >= 0 && futureX <= getBattleFieldWidth() && futureY >= 0 && futureY <= getBattleFieldHeight();
	}
	
	/**
	 * calculateFuturePosition: Calcula la posición futura del robot.
	 * @param distance La distancia a moverse.
	 * @return Un array con las coordenadas [futureX, futureY].
	 */
	public double[] calculateFuturePosition(double distance) {
	    double angle = Math.toRadians(getHeading());
	    double futureX = getX() + distance * Math.sin(angle);
	    double futureY = getY() + distance * Math.cos(angle);
	    return new double[]{futureX, futureY};
	}

	/**
	 * moveIfSafe: Calcula las posiciones futuras y decide el movimiento si son seguras.
	 */
	private void moveIfSafe() {
	    double[] futurePositionForward = calculateFuturePosition(100);
	    double[] futurePositionBackward = calculateFuturePosition(-100);
	
	    boolean canMoveForward = isPositionSafe(futurePositionForward[0], futurePositionForward[1]);
	    boolean canMoveBackward = isPositionSafe(futurePositionBackward[0], futurePositionBackward[1]);
	
	    if (canMoveForward && canMoveBackward) {
	        ahead(dist);
	        dist *= -1;
	    } else if (canMoveForward && (!canMoveBackward || movingForward)) {
	        ahead(100);
	        movingForward = true;
	    } else if (canMoveBackward) {
	        back(100);
	        movingForward = false;
	    } else {
	        double centerX = getBattleFieldWidth() / 2;
	        double centerY = getBattleFieldHeight() / 2;
	        double angleToCenter = Math.toDegrees(Math.atan2(centerX - getX(), centerY - getY()));
	        double turnAngle = normalRelativeAngleDegrees(angleToCenter - getHeading());
	
	        turnRight(turnAngle);
	        ahead(150);
	    }
	}
    
	/**
	 * calculateBulletPower: Calcula la potencia de disparo en función de la distancia al enemigo.
	 * y(distancia al enemigo) = (-2/1000) * distancia + 3
	 * @param distance La distancia al enemigo.
	 * @return La potencia de disparo calculada.
	 */
	public double calculateBulletPower(double distance) {
		double y = 0;
		double a = 100;
		double minLife = 0;
		
		if (distance <= 350){
			y = 3;
			//y = (-2.0 / 1000.0) * distance + 3;
			//y = 1 + 2 * (1 - 1 / (1 + Math.exp(-(distance - 500) / a)));
		}
		else {	
			y = (-1/325)*(distance - 350) + 3;
			//y = (-2.0 / 1000.0) * distance + 3;
			//y = 1 + 2 * (1 - 1 / (1 + Math.exp(-(distance - 500) / a)));
			
			
		}
		
		return Math.min(y, getEnergy() - 0);
	}

    /**
     * onScannedRobot: Maneja el evento cuando se escanea un robot enemigo.
     */
	
    public void onScannedRobot(ScannedRobotEvent e) {
        out.println("Ha saltado onScannedRobot");
	
        if (e.getName().equals(trackName)) {
            detectedCount += 1; // Incrementa el contador si es el mismo robot rastreado
        }

        // Si no tenemos un objetivo, ahora lo tenemos
        if (trackName == null || !trackName.equals(e.getName())) {
            trackName = e.getName();
            detectedCount += 1; // Incrementa el contador de detección
            out.println("Tracking " + trackName);
        }

    	// Guardar la energía del robot escaneado con el tiempo de escaneo
	    robotEnergies.put(e.getName(), new EnergyInfo(e.getEnergy(), getTime()));

        // Hacer un log de la energía del robot escaneado usando setDebugProperty
        setDebugProperty("Energia_" + e.getName(), "Energia del robot " + e.getName() + ": " + e.getEnergy());

        double absoluteBearing = getHeading() + e.getBearing(); // Ángulo absoluto hacia el enemigo
        double staticFireAngle = normalRelativeAngleDegrees(absoluteBearing - getGunHeading()); // Ángulo a mover el cañón hacia el enemigo
        double distanceToEnemy = e.getDistance();
        double relativeHeadingsAngle = normalRelativeAngleDegrees(getHeading() - e.getHeading());
        double runAwayAngle = normalRelativeAngleDegrees(90 - relativeHeadingsAngle);
		double battlefieldWidth = getBattleFieldWidth();
        double battlefieldHeight = getBattleFieldHeight();
        double bulletPower = 0;
		double minLife = 0;
		
		bulletPower = calculateBulletPower(distanceToEnemy); // Potencia de la bala en fución de la distancia al enemigo
		
        // Hallar el daño potencial infligido
		double damage = 0;
        if (bulletPower <= 1) {
            damage = 4 * bulletPower;
        } else {
            double deltaDamage = 2 * (bulletPower - 1);
            damage = 4 * bulletPower + deltaDamage;
        }
		//double futureEnemyEnergy = e.getEnergy() - damage;
		
        // Lógica de disparo según la distancia al robot enemigo
		// Caso: distancia <= 50 píxeles. Momento en el que ambos robots están muy cerca
        if (distanceToEnemy <= 50) {
            out.println("Distancia a " + trackName + " <= 50 píxeles ");
		
            // Si está bajo de energía respecto del enemigo, se aleja para evitar el choque
            if (e.getEnergy() > getEnergy()) {
                turnRight(runAwayAngle); // Escapa perpendicular a la dirección de apuntamiento del enemigo
                out.println("Robot bajo de energía, alejándose de " + trackName);
                ahead(50);
            } 
			else {
                // Si no, le trackea y, si puede, dispara
                turnGunRight(staticFireAngle);
                if (getGunHeat() == 0) {
                    bulletPower = Math.min(3, getEnergy() - 1);
                    fire(bulletPower);
                    out.println("Disparo realizado con potencia " + bulletPower + " en el tiempo " + getTime());
                    scan(); // Realizar un escaneo después de disparar para actualizar la información del enemigo
                }
            }
            
        } 
		// Caso: distancia > 50 píxeles
		else {
			out.println("Distancia a " + trackName + " = " + distanceToEnemy);

        	double bulletSpeed = 20 - 3 * bulletPower; // Velocidad de la bala
			double turnGunAmt = 0;

            // Calcular la posición futura del enemigo basado en su velocidad y dirección
            double enemyHeadingRadians = Math.toRadians(e.getHeading());
            double futureX = getX() + distanceToEnemy * Math.sin(Math.toRadians(absoluteBearing));
            double futureY = getY() + distanceToEnemy * Math.cos(Math.toRadians(absoluteBearing));
            double time = 0;

            while (time * bulletSpeed < Math.hypot(futureX - getX(), futureY - getY())) {
                futureX += Math.sin(enemyHeadingRadians) * e.getVelocity();
                futureY += Math.cos(enemyHeadingRadians) * e.getVelocity();
                time++;
            }

            // Calcular el ángulo de disparo necesario
            double fireBearing = Math.toDegrees(Math.atan2(futureX - getX(), futureY - getY())); // Ángulo absoluto hacia el enemigo
			turnGunAmt = normalRelativeAngleDegrees(fireBearing - getGunHeading()); // Ángulo que debe girar el cañón
			
			// Energía actual del robot
			double myEnergy = getEnergy();
			// Si la posición futura está fuera del ring, trackea al enemigo sin anticipar la trayectoria
			if (futureX >= battlefieldWidth || futureX < 0 || futureY >= battlefieldHeight || futureY < 0) {
				out.println("Posición futura fuera del ring.");
            	turnGunRight(staticFireAngle);
			}
			// Si la posición futura está dentro del ring, dispara o no en función del calor del cañón
			else {
				out.println("Posición futura dentro del ring.");
				
				// Dispara si el cañón está frío
            	if (getGunHeat() == 0) {
                	out.println("El cañón está listo para disparar");
	                out.println("Orientando cañón hacia " + trackName);
					
					if ((myEnergy < 1 && distanceToEnemy < 200) || (myEnergy >= 1 && distanceToEnemy < 400) || (myEnergy > 10)) {
						turnGunRight(turnGunAmt); // Gira hacia la posición futura del robot enemigo
						out.println("Gira hacia la pos. futura del robot enemigo");
                		fire(bulletPower);
                		out.println("Disparo realizado con potencia " + bulletPower + " en el tiempo " + getTime());
                		scan(); // Realizar un escaneo después de disparar para actualizar la información del enemigo
					}	
					else {
						out.println("Energía baja y enemigo lejos. Moviéndose");
                		// Lógica de movimiento en función de la posición futura
						moveIfSafe();
					}
            	} 
				
				// Solo trackea si el cañón está caliente
				else {
				out.println("Cañón caliente, trackeando al enemigo.");
                turnGunRight(staticFireAngle);
            	}
			}
        }
        scan();
    }

    /**
     * Evento para manejar la destrucción de un robot enemigo.
     */
    public void onRobotDeath(RobotDeathEvent e) {
        destroyedRobots.add(e.getName()); // Agregar el robot destruido al conjunto
        if (e.getName().equals(trackName)) {
            trackName = null; // Restablecer el objetivo si es el robot destruido
            out.println("El robot " + e.getName() + " ha sido destruido. Restableciendo el objetivo.");
        }
    }

    /**
     * onBulletHit: Maneja el impacto de una bala en un enemigo.
     */
    public void onBulletHit(BulletHitEvent e) {
        out.println("Ha entrado en onBulletHit");
        double bulletPower = e.getBullet().getPower();
        double damage;

        // Hallar el daño infligido
        if (bulletPower <= 1) {
            damage = 4 * bulletPower;
        } else {
            double deltaDamage = 2 * (bulletPower - 1);
            damage = 4 * bulletPower + deltaDamage;
        }
        out.println("Daño a " + e.getName() + " = " + damage);

        // Actualizar la energía del robot dañado
		EnergyInfo energyInfo = robotEnergies.getOrDefault(e.getName(), new EnergyInfo(0.0, getTime()));
		double currentEnergy = energyInfo.energy;
		double updatedEnergy = currentEnergy - damage;
		robotEnergies.put(e.getName(), new EnergyInfo(updatedEnergy, getTime()));
    }

    /**
     * onHitByBullet: Maneja el impacto por una bala.
     * Si la vida es mayor que 30 y el cañón está frío, se orienta hacia el enemigo y dispara.
     * Si la vida es menor que 30 o la energía del enemigo es mayor que la del robot, se aleja de manera aleatoria.
     */
    public void onHitByBullet(HitByBulletEvent e) {
		out.println("---ONHITBYBULLET---");
        out.println("Impacto de bala por " + e.getName() + " en el tiempo " + getTime());
        String enemyName = e.getName();
        double myEnergy = getEnergy();
        double enemyBulletPower = e.getBullet().getPower();
		double enemyRecoveredEnergy = 3*enemyBulletPower; // Energía que ha ganado el enemigo al darme


        out.println("Calor actual del cañón del robot: " + getGunHeat());
		
		// Obtener la energía del Hashmap
    	long energyTime = -1;
	    double enemyEnergy = 0;
	    EnergyInfo energyInfo = robotEnergies.get(enemyName);
	
	    if (energyInfo != null) {
	        energyTime = energyInfo.time;
	        enemyEnergy = energyInfo.energy;
	
	        // Guardar la diferencia de tiempo en la lista
	        long timeDifferenceEnergy = getTime() - energyTime;
	        timeDifferencesEnergies.add(timeDifferenceEnergy);
	    }
		enemyEnergy += enemyRecoveredEnergy; // Se añade la energía que ha recuperado el enemigo tras dispararnos

        // Energías
        out.println("Energía del robot:" + myEnergy);
        out.println("Energía del robot " + e.getName() + ": " + enemyEnergy);
		out.println("Disparo por: " + e.getName());
		out.println("Último robot trackeado: " + trackName);
		
        // Condición para alejarse
		
		// Calcular la energía futura del enemigo tras potencial impacto
		double futureEnemyEnergy = enemyEnergy; 
		
		if (myEnergy <= 1 || enemyEnergy > myEnergy) {
		    out.println("Alejándose: Energía baja y/o enemigo con mayor energía.");
		
		    // Gira un ángulo = 90 - (Ángulo en que apunta el robot - ángulo de la bala)
		    turnRight(normalRelativeAngleDegrees(90 - (getHeading() - e.getHeading())));
		
            // Lógica de movimiento en función de la posición futura
			moveIfSafe();
		}
		
		// Se orienta hacia el robot que le ha disparado y dispara
 		else {
            // Guardar el nombre del robot que ha disparado
            trackName = e.getName();

            // Energía > 60 y cañón frío => le disparamos
            out.println("Energía > 60 y > que la del enemigo. Orientándose y disparando a " + e.getName());

            // Orientar el cañón hacia la posición actual del enemigo y disparar
            double absoluteBearing = getHeading() + e.getBearing();
            double gunTurnAmt = normalRelativeAngleDegrees(absoluteBearing - getGunHeading());
            turnGunRight(gunTurnAmt);

            double bulletPower = Math.min(3, myEnergy - 10); // Asegura tener suficiente energía para el disparo
            fire(bulletPower);
            out.println("Disparo realizado con potencia " + bulletPower + " en el tiempo " + getTime());
				
            // Llamar a scan() para actualizar la posición del enemigo
            scan();
        }
    }

    /**
     * onHitRobot: Maneja el evento cuando colisiona con otro robot.
     */
    public void onHitRobot(HitRobotEvent e) {
		out.println("Ha entrado en onHitRobot");
        out.println("Impacto con el robot " + e.getName() + " en el tiempo " + getTime());
        double runAwayAngle = 0;

        // Obtener la energía de los robots
        double myEnergy = getEnergy();
        EnergyInfo energyInfo = robotEnergies.getOrDefault(e.getName(), new EnergyInfo(0.0, getTime()));
		double enemyEnergy = energyInfo.energy;
		long energyTime = energyInfo.time;
		
		// Guardar la diferencia de tiempo en la lista
		long timeDifferenceEnergy = getTime() - energyTime;
		timeDifferencesEnergies.add(timeDifferenceEnergy);

        // Calcular el ángulo absoluto hacia el robot enemigo
        double absoluteBearingToEnemy = getHeading() + e.getBearing();

        // Calcular la cantidad de giro del cañón
        double turnGunAmt = normalRelativeAngleDegrees(absoluteBearingToEnemy - getGunHeading());

        // Si el robot tiene más energía que el enemigo, se orienta hacia él y dispara
        if (myEnergy > enemyEnergy) {
            turnGunRight(turnGunAmt); // Se orienta hacia el enemigo
            fire(Math.min(3, getEnergy() - 1)); // Dispara
			out.println("Disparo realizado con potencia " + Math.min(3, getEnergy() - 1) + " en el tiempo " + getTime());
        } else {
            // Si tiene menos energía, huye
            if (e.getBearing() >= 0) { // Si el enemigo está a la derecha (Bearing > 0), gira hacia la izquierda
                runAwayAngle = normalRelativeAngleDegrees(90 - e.getBearing());
                turnLeft(runAwayAngle);
            } else if (e.getBearing() < 0) { // Si el enemigo está a la izquierda
                runAwayAngle = normalRelativeAngleDegrees(90 + e.getBearing());
                turnRight(runAwayAngle);
            }
            ahead(100);
		}
    }

 	/**
     * onHitWall: Maneja la colisión con un muro para que el robot se aleje dejando el muro a su espalda.
     */
    public void onHitWall(HitWallEvent e) {
		out.println("---ONHITWALL---");
		double bearing = e.getBearing();
		double turnAngle = 0;
		
		// Si el robot ha chocado de frente contra el muro, gira y va hacia atrás
		if (bearing > -90 && bearing < 90) {
			out.println("Impacto de frente con el muro en el tiempo " + getTime());
			out.println("bearing = " + bearing);
			if (bearing <= 0) {
				turnAngle = bearing;
			}
			else {
				turnAngle = bearing;
			}
			turnRight(turnAngle);
			back(180);
		}
		
		// Si el robot ha chocado de espaldas contra el muro, gira y va hacia atrás
		else {
			out.println("Impacto de espaldas con el muro en el tiempo " + getTime());
			out.println("bearing = " + bearing);
			if (bearing >= -180 && bearing <= -90) {
				turnAngle = bearing + 180;
			}
			else if (bearing >= 90 && bearing <= 180) {
				turnAngle = bearing - 180;
			}
			turnRight(turnAngle);
			ahead(100);
		}
	
    }

	public void onBattleEnded(BattleEndedEvent e) {
	
	    // Calcular la media de la resta de los tiempos para las energías
	    long sumEnergies = 0;
	    for (long diff : timeDifferencesEnergies) {
	        sumEnergies += diff;
	    }
	    double averageEnergyTime = sumEnergies / (double) timeDifferencesEnergies.size();
	    out.println("Valor medio de la resta (getTime() - energyTime): " + averageEnergyTime);
	
	    // Imprimir resultados adicionales de la batalla
	    out.println("Total score: " + e.getResults().getScore());
	    out.println("Rank: " + e.getResults().getRank());
	
	    // Comprobar si somos los ganadores
	    if (e.getResults().getRank() == 1) {
	        out.println("¡Ganamos! Realizando un baile de celebración.");
	        celebrate();
	    }
	
	    // Registrar estadísticas adicionales de la batalla
	    out.println("Energía final: " + getEnergy());
	    out.println("Número total de enemigos destruidos: " + destroyedRobots.size());
		out.println("La ronda ha durado " + getTime() + " turnos.");
	}

    /**
     * celebrate: Realiza un baile de celebración al ganar.
     */
    private void celebrate() {
        for (int i = 0; i < 5; i++) {
            // Gira alrededor
            turnRight(360);
            turnLeft(360);
            // Cambia colores
            setBodyColor(new Color((int)(Math.random() * 0x1000000)));
            setGunColor(new Color((int)(Math.random() * 0x1000000)));
            setRadarColor(new Color((int)(Math.random() * 0x1000000)));
        }
    }
}
