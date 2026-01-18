package MyRobots;

import robocode.*;
import robocode.AdvancedRobot;
import static java.lang.Math.*;
import static robocode.util.Utils.normalRelativeAngleDegrees;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Line2D;
import java.util.HashSet;
import java.util.Set;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;
import robocode.BattleEndedEvent;

public class Mariano extends AdvancedRobot {

    // Definición de variables 
	private boolean movingForward = true; // Variable para controlar la dirección del movimiento
	private boolean enemyIsMoving = false; // Variable para controlar si el enemigo está en movimiento
	private boolean bulletFired = false; // Variable para controlar si el robot ha disparado
    int dist = 100; // Distancia a moverse cuando es golpeado
    int detectedCount = 0; // Número de veces que el robot ha detectado a un enemigo de seguido
    String trackName; // Nombre del robot que estamos rastreando actualmente
    Set<String> destroyedRobots = new HashSet<>(); // Set para mantener los robots destruidos
	Map<String, EnergyInfo> robotEnergies = new HashMap<>(); // HashMap para la energía y el tiempo de cada robot
    List<Long> timeDifferences = new ArrayList<>(); // Lista para almacenar las diferencias de tiempo en la obtención de distancias
	List<Long> timeDifferencesEnergies = new ArrayList<>(); // Lista para almacenar las diferencias de tiempo de las energías
	List<Double> radarAngles = new ArrayList<>();
	List<Double> gunAngles = new ArrayList<>();
	List<Double> turnRadarAngles = new ArrayList<>();
	List<Double> turnGunAngles = new ArrayList<>();
	List<Long> times = new ArrayList<>();
	private double timeXD = 0;
	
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
     * run: Comportamiento por defecto del robot
     */
	@Override
	public void run() {
	
	    // Set colors
	    setBodyColor(Color.blue);
	    setGunColor(Color.black);
	    setRadarColor(Color.white);
	    setBulletColor(Color.blue);
	    setScanColor(Color.blue);
		
        // Desacoplar el cañón y el radar del cuerpo del robot
        setAdjustGunForRobotTurn(true);
        setAdjustRadarForGunTurn(true);
	
	    // Bucle principal del robot	
		while (true) {
		out.println("---BUCLE WHILE---");
        trackName = null; // Reiniciar el objetivo rastreado
		setMaxVelocity(5); // Fijar la velocidad del robot 
		setAhead(10000); // Configurar el avance
		setTurnRight(10000); // Configurar el giro	
		setTurnRadarRight(10000); // Girar el radar 
        execute(); // Ejecutar ambas acciones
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
	 * calculateBulletPower: Calcula la potencia de disparo en función de la distancia al enemigo.
	 * y(distancia al enemigo) = (-2/1000) * distancia + 3
	 * @param distance La distancia al enemigo.
	 * @return La potencia de disparo calculada.
	 */
	public double calculateBulletPower(double distance) {
		double y = 0;
		double minLife = 0;
		
		if (distance <= 350){
			y = 3;
		}
		else {	
			y = (-1/325)*(distance - 350) + 3;
			
		}
		
		return Math.min(y, getEnergy() - 0);
	}

	 /**
     * onScannedRobot: Maneja el evento cuando se escanea un robot enemigo.
     */
	 public void onScannedRobot(ScannedRobotEvent e) {
        out.println("---ONSCANNEDROBOT---");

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

        // Hacer un log de la energía y velocidad del robot escaneado usando setDebugProperty
        //setDebugProperty("Energia_" + e.getName(), "Energia del robot " + e.getName() + ": " + e.getEnergy());
		//setDebugProperty("Velocidad_" + e.getName(), "Velocidad del robot " + e.getName() + ": " + e.getVelocity());
		//setDebugProperty("Cañon_Calor", "Calor del cañón: " + getGunHeat());



        double absoluteBearing = getHeading() + e.getBearing(); // Ángulo absoluto hacia el enemigo
        double staticFireAngle = normalRelativeAngleDegrees(absoluteBearing - getGunHeading()); // Ángulo a mover el cañón hacia el enemigo
        double staticRadarAngle = normalRelativeAngleDegrees(absoluteBearing - getRadarHeading());
        double distanceToEnemy = e.getDistance();
        double relativeHeadingsAngle = normalRelativeAngleDegrees(getHeading() - e.getHeading());
        double runAwayAngle = normalRelativeAngleDegrees(90 - relativeHeadingsAngle);
        double battlefieldWidth = getBattleFieldWidth();
        double battlefieldHeight = getBattleFieldHeight();
        double bulletPower = calculateBulletPower(distanceToEnemy); // Potencia de la bala en fución de la distancia al enemigo
		
	    // Guardar los ángulos en las listas
	    radarAngles.add(staticRadarAngle);
	    gunAngles.add(staticFireAngle);


        // Hallar el daño potencial infligido
        double damage = 0;
        if (bulletPower <= 1) {
            damage = 4 * bulletPower;
        } else {
            double deltaDamage = 2 * (bulletPower - 1);
            damage = 4 * bulletPower + deltaDamage;
        }
        double futureEnemyEnergy = e.getEnergy() - damage;
	
        // Lógica de disparo según la distancia al robot enemigo
		// Caso: distancia <= 50 píxeles. Momento en el que ambos robots están muy cerca
        if (distanceToEnemy <= 50) {
            out.println("Distancia a " + trackName + " <= 50 píxeles ");
			
            // Si está bajo de energía respecto del enemigo, se aleja para evitar el choque
            if (futureEnemyEnergy > getEnergy()) {
                out.println("Robot bajo de energía, alejándose de " + trackName);
                setAhead(0);
                setTurnRight(runAwayAngle); // Escapa perpendicular a la dirección de apuntamiento del enemigo
                execute();
                setAhead(100);
                setTurnRight(360);
                execute();
            } else {
                // Si no, le trackea y, si puede, dispara
                setTurnRadarRight(staticRadarAngle);
                setTurnGunRight(staticFireAngle);
                if (getGunHeat() == 0) {
                    bulletPower = Math.min(3, getEnergy() - 1);
                    setFire(bulletPower);
                    out.println("Disparo realizado con potencia " + bulletPower + " en el tiempo " + getTime());
                    scan(); // Realizar un escaneo después de disparar para actualizar la información del enemigo
                }
				execute();
            }
        } 
		// Caso: distancia > 50 píxeles
		else {
            out.println("Distancia a " + trackName + " = " + distanceToEnemy);

            double bulletSpeed = 20 - 3 * bulletPower; // Velocidad de la bala

            // Calcular la posición futura del enemigo basado en su velocidad y dirección
            double enemyHeadingRadians = Math.toRadians(e.getHeading());
            double currentX = getX() + distanceToEnemy * Math.sin(Math.toRadians(absoluteBearing));
			double futureX = currentX;
            double currentY = getY() + distanceToEnemy * Math.cos(Math.toRadians(absoluteBearing));
			double futureY = currentY;
            double time = 0;

            while (time * bulletSpeed < Math.hypot(futureX - getX(), futureY - getY())) {
                futureX += Math.sin(enemyHeadingRadians) * e.getVelocity();
                futureY += Math.cos(enemyHeadingRadians) * e.getVelocity();
                time++;
            }

            // Calcular el ángulo de disparo necesario
            double fireBearing = Math.toDegrees(Math.atan2(futureX - getX(), futureY - getY())); // Ángulo absoluto hacia el enemigo
            
			// Hallar el ángulo de giro del radar y del cañón
			double turnGunAmt = 0;
			double turnRadarAmt = 0;
			if (e.getVelocity() == 0) {
				turnGunAmt = staticFireAngle;
				turnRadarAmt = staticRadarAngle;
			}
			else {
				turnGunAmt = normalRelativeAngleDegrees(fireBearing - getGunHeading()); // Ángulo que debe girar el cañón
	            turnRadarAmt = normalRelativeAngleDegrees(fireBearing - getRadarHeading());
			}
			
			// Guardar los ángulos en las listas
			turnRadarAngles.add(turnRadarAmt);
	    	turnGunAngles.add(turnGunAmt);
			
            // Energía actual del robot
            double myEnergy = getEnergy();

			
			// Si la posición futura del enemigo stá fuera del ring 
			if (futureX > battlefieldWidth || futureX < 0 || futureY > battlefieldHeight || futureY < 0) {
			    out.println("Posición futura fuera del ring.");
			    setTurnRadarRight(staticRadarAngle);
			    setTurnGunRight(staticFireAngle);
			}

			// Si la posición futura está dentro del ring, dispara si el cañón está frío 
			else {
                out.println("Posición futura dentro del ring.");	
                if (getGunHeat() == 0) {
                    out.println("El cañón está listo para disparar");
                    out.println("Orientando cañón hacia posición futura de " + trackName);
					if ((myEnergy < 1 && distanceToEnemy < 100) || (myEnergy >= 1 && distanceToEnemy < 400) || (myEnergy > 10)) {
                    	setTurnRadarRight(turnRadarAmt);
	                    setTurnGunRight(turnGunAmt);
						execute();
						
						// Esperar hasta que el giro del cañón se complete (max. 20º por turno!!)
    					while (getGunTurnRemaining() != 0) {
        					execute(); // Ejecutar el turno del robot y actualizar el estado
							out.println("Orientando cañón hacia posición futura de " + trackName);
    					}
						out.println("Cañón orientado hacia posición futura de " + trackName);
						
	                    setFire(bulletPower);	// si ponemos fire(), pierde 1 turno y por eso se le pira el radar
						execute();
						bulletFired = true;
						times.add(getTime());
	                    out.println("Disparo realizado con potencia " + bulletPower + " en el tiempo " + getTime());
	                    scan(); // Realizar un escaneo después de disparar para actualizar la información del enemigo
					}
					else {
						out.println("Energía baja y enemigo lejos. Moviéndose");
                		// Se mueve circularmente, girando el radar para buscar a otro enemigo más cercano
						return;
					}
                }
				else {
                    setTurnRadarRight(staticRadarAngle);
                    setTurnGunRight(staticFireAngle); // Gira hacia la pos. futura del robot enemigo
					out.println("Ha girado cañón y radar.");
                }
            }
        }
		
		
		
		// Después de girar para apuntar hacia la posición futura, gira de vuelta para apuntar al robot
		if ((bulletFired) && (e.getVelocity() != 0) ) {
			
			//double timeXD = times.get(getTime());
		
			
			// Acceder al último valor de la lista radarAngles
			double lastStaticRadarAngle = radarAngles.get(radarAngles.size() - 1);
			double lastTurnRadarAngle = turnRadarAngles.get(turnRadarAngles.size() - 1);
			double totalRadarAngle = -0.85*(lastTurnRadarAngle - lastStaticRadarAngle);	
			out.println("lastTurnRadarAngle = " + lastTurnRadarAngle);
			out.println("lastStaticRadarAngle = " + lastStaticRadarAngle);

			// Acceder al último valor de la lista gunAngles
			double lastStaticFireAngle = gunAngles.get(gunAngles.size() - 1);
			double lastTurnGunAngle = turnGunAngles.get(turnRadarAngles.size() - 1);
			double totalFireAngle = -0.85*(lastTurnGunAngle - lastStaticFireAngle);
			
			// Vuelve a orientarse a la pos. anterior del enemigo para no perderlo
			setTurnRadarRight(totalRadarAngle);
        	setTurnGunRight(totalFireAngle); 
			//execute();
			out.println("totalRadarAngle = " + totalRadarAngle);
			out.println("totalFireAngle = " + totalFireAngle);
			
		}
		// Ejecutar todas las acciones en un solo turno
		execute();
		out.println("Gira de vuelta.");
		bulletFired = false;
    }

    /**
     * onHitRobot: Maneja el evento cuando colisiona con otro robot.
     */
    public void onHitRobot(HitRobotEvent e) {
		out.println("---ONHITROBOT---");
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
		double turnRadarAmt = normalRelativeAngleDegrees(absoluteBearingToEnemy - getRadarHeading());
		
        // Si el robot tiene más energía que el enemigo, se orienta hacia él y dispara
        if (myEnergy > enemyEnergy) {
			//setAhead(0);
			setTurnRadarRight(turnRadarAmt);
            setTurnGunRight(turnGunAmt); // Se orienta hacia el enemigo
            setFire(Math.min(3, getEnergy() - 1)); // Dispara
			execute();
			out.println("Disparo realizado con potencia " + Math.min(3, getEnergy() - 1) + " en el tiempo " + getTime());
        } else {
            // Si tiene menos energía, huye
            if (e.getBearing() >= 0) { // Si el enemigo está a la derecha (Bearing > 0), gira hacia la izquierda
                runAwayAngle = normalRelativeAngleDegrees(90 - e.getBearing());
                setTurnLeft(runAwayAngle);
				setAhead(100);
				execute();
				//setTurnRight(0);
            	//setAhead(100);
            } else if (e.getBearing() < 0) { // Si el enemigo está a la izquierda
                runAwayAngle = normalRelativeAngleDegrees(90 + e.getBearing());
                setTurnRight(runAwayAngle);
				setAhead(100);
				execute();
				//setTurnRight(0);
            	//setAhead(100);
            }
			execute();
			return;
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
			setTurnRight(turnAngle);
			//execute();
			setBack(180);
			execute();
		}
		
		// Si el robot ha chocado de espaldas contra el muro, gira y va hacia atrás
		else {
			out.println("Impacto de espaldas con el muro en el tiempo " + getTime());
			out.println("bearing = " + bearing);
			if (bearing >= -180 && bearing <= -90) {
				turnAngle = bearing + 180;
			}
			else if (bearing >= 90 && bearing <= 180) {
				turnAngle = -(bearing - 180);
			}
			setTurnRight(turnAngle);
			//execute();
			setAhead(100);
			execute();
		}
		//execute();
		return;
    }

	public void onBattleEnded(BattleEndedEvent e) {
	    // Calcular la media de la resta de los tiempos para las distancias
	    long sumDistances = 0;
	    for (long diff : timeDifferences) {
	        sumDistances += diff;
	    }
	    double averageDistanceTime = sumDistances / (double) timeDifferences.size();
	    out.println("Valor medio de la resta (getTime() - distanceTime): " + averageDistanceTime);
	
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