import java.util.Random;

public class UniversityCampusEngine {
    static final int SIZE = 100;
    static final int STUDENT = 0, CLEANER = 1, SECURITY = 2, PROFESSOR = 3;
    static final int TOTAL = 120;

    // Agent information
    static int[] type = new int[TOTAL], x = new int[TOTAL], y = new int[TOTAL];
    static int[] hunger = new int[TOTAL], stress = new int[TOTAL];
    static int[] order = new int[TOTAL], delivery = new int[TOTAL];

    // Campus litter map
    static boolean[][] litter = new boolean[SIZE][SIZE];

    // Food Plaza items and stock
    static String[] food = {"Pizza", "Burger", "Sandwich", "Fries",
            "Coffee", "Pasta", "Noodles", "Juice", "Taco", "Donut"};
    static int[] stock = new int[10];

    // Simulation settings
    static Random rand = new Random(2026);
    static int tick = 0, generator = 100, revenue = 0;
    static boolean power = true;

    public static void main(String[] args) throws InterruptedException {

        // Create and position all agents
        for (int i = 0; i < TOTAL; i++) {
            type[i] = i < 100 ? STUDENT : i < 110 ? CLEANER :
                    i < 115 ? SECURITY : PROFESSOR;
            x[i] = rand.nextInt(SIZE);
            y[i] = rand.nextInt(SIZE);
            order[i] = -1;
        }

        // Set initial food stock
        for (int i = 0; i < 10; i++) stock[i] = 15;

        // Run the campus simulation
        while (tick < 1000) {
            updateCampus();
            updateStudents();
            updateCleaners();
            updateSecurity();
            updateProfessors();
            updateFoodPlaza();
            updateGenerator();
            tick++;
            Thread.sleep(10);
        }

        System.out.println("Simulation finished. Food revenue: $" + revenue);
    }

    // Manage campus peak hours
    static void updateCampus() {
        if (tick == 300) System.out.println("PEAK HOURS: Students are gathering!");
        if (tick == 360) System.out.println("PEAK HOURS: Crowd is clearing.");

        if (tick >= 300 && tick < 360) {
            for (int i = 0; i < 100; i++) {
                x[i] += Integer.compare(50, x[i]);
                y[i] += Integer.compare(50, y[i]);
            }
        }
    }

    // Update student activities
    static void updateStudents() {
        for (int i = 0; i < 100; i++) {
            if (tick < 300 || tick >= 360) move(i);

            hunger[i] += rand.nextInt(3);
            stress[i] += rand.nextInt(2);

            if (tick % 20 == 0)
                System.out.println("Student_" + i + " is walking around campus.");

            // Students can drop litter
            if (rand.nextInt(100) == 0) {
                litter[x[i]][y[i]] = true;
                System.out.println("Student_" + i + " dropped litter.");
            }

            // Hungry students order food
            if (hunger[i] > 50 && order[i] == -1) {
                int f = rand.nextInt(10);
                if (stock[f] > 0) {
                    order[i] = f;
                    delivery[i] = tick + 10;
                    stock[f]--;
                    System.out.println("Student_" + i + " ordered " + food[f] + ".");
                }
            }

            // Complete food orders
            if (order[i] != -1 && tick >= delivery[i]) {
                revenue += 10;
                hunger[i] = 0;
                order[i] = -1;
            }
        }
    }

    // Cleaners find and collect litter
    static void updateCleaners() {
        for (int i = 100; i < 110; i++) {
            int bestX = -1, bestY = -1, distance = Integer.MAX_VALUE;

            // Find the nearest litter
            for (int a = 0; a < SIZE; a++) {
                for (int b = 0; b < SIZE; b++) {
                    if (litter[a][b]) {
                        int d = Math.abs(x[i] - a) + Math.abs(y[i] - b);
                        if (d < distance) {
                            distance = d;
                            bestX = a;
                            bestY = b;
                        }
                    }
                }
            }

            // Move toward and collect litter
            if (bestX != -1) {
                x[i] += Integer.compare(bestX, x[i]);
                y[i] += Integer.compare(bestY, y[i]);

                if (x[i] == bestX && y[i] == bestY) {
                    litter[bestX][bestY] = false;
                    System.out.println("Cleaner_" + (i - 100) + " collected litter.");
                } else if (tick % 10 == 0) {
                    System.out.println("Cleaner_" + (i - 100) + " is moving to clean litter.");
                }
            }

            // Repair the generator when needed
            if (generator < 50) {
                generator = Math.min(100, generator + 2);
                System.out.println("Cleaner_" + (i - 100) + " is repairing the generator.");
            }
        }
    }

    // Security responds to stressed students
    static void updateSecurity() {
        for (int i = 110; i < 115; i++) {
            for (int s = 0; s < 100; s++) {
                if (stress[s] > 100) {
                    x[i] += Integer.compare(x[s], x[i]);
                    y[i] += Integer.compare(y[s], y[i]);
                    stress[s] = 50;
                    System.out.println("Security_" + (i - 110) +
                            " responded to Student_" + s + ".");
                    break;
                }
            }
        }
    }

    // Update professor movement
    static void updateProfessors() {
        for (int i = 115; i < 120; i++) {
            move(i);
            if (tick % 30 == 0)
                System.out.println("Professor_" + (i - 115) + " is walking around campus.");
        }
    }

    // Restock Food Plaza
    static void updateFoodPlaza() {
        if (!power || tick == 0 || tick % 100 != 0) return;

        for (int i = 0; i < 10; i++) stock[i] += 5;
        System.out.println("FOOD PLAZA: All food items restocked.");
    }

    // Manage generator and power outages
    static void updateGenerator() {
        if (tick % 20 == 0 && generator > 0) generator--;

        if (generator == 0 && power) {
            power = false;
            System.out.println("POWER OUTAGE: Campus has lost electricity!");
        }

        if (!power && generator >= 50) {
            power = true;
            System.out.println("POWER RESTORED: Campus electricity is back.");
        }
    }

    // Move an agent randomly around campus
    static void move(int i) {
        x[i] = Math.max(0, Math.min(SIZE - 1, x[i] + rand.nextInt(3) - 1));
        y[i] = Math.max(0, Math.min(SIZE - 1, y[i] + rand.nextInt(3) - 1));
    }
}