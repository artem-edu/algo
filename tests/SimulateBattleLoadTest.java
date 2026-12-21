import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Program;
import programs.SimulateBattleImpl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SimulateBattleLoadTest {
    private static final int ROUNDS = 8;
    private static final int SAMPLES = 5;

    public static void main(String[] args) throws InterruptedException {
        for (int i = 0; i < 3; i++) {
            runBattle(5_000);
        }
        System.out.println("Units | Completed rounds | Turns | Median simulation time");
        for (int pairs : new int[]{500, 5_000, 20_000}) {
            long[] times = new long[SAMPLES];
            Measurement first = runBattle(pairs);
            times[0] = first.nanoseconds();
            for (int sample = 1; sample < SAMPLES; sample++) {
                times[sample] = runBattle(pairs).nanoseconds();
            }
            Arrays.sort(times);
            System.out.printf(Locale.ROOT, "%d | %d | %d | %.2f ms%n",
                    2 * pairs, ROUNDS, first.turns(), times[SAMPLES / 2] / 1_000_000.0);
        }
    }

    private static Measurement runBattle(int pairs) throws InterruptedException {
        List<Unit> players = new ArrayList<>(pairs);
        List<Unit> computers = new ArrayList<>(pairs);
        int[] turns = {0};
        int[] rounds = {0};
        for (int i = 0; i < pairs; i++) {
            Unit player = makeUnit("player-" + i, i, 0);
            Unit computer = makeUnit("computer-" + i, i, 24);
            // Half the opposing army dies in round 1. The rest survives until round 8.
            int hitsToKill = i % 2 == 0 ? 1 : ROUNDS;
            boolean firstPlayer = i == pairs - 1;
            player.setProgram(new Program(player, null, null, null) {
                private int hits;

                @Override
                public Unit attack() {
                    turns[0]++;
                    if (firstPlayer) {
                        rounds[0]++;
                    }
                    if (!computer.isAlive()) {
                        return null;
                    }
                    if (++hits == hitsToKill) {
                        computer.setAlive(false);
                    }
                    return computer;
                }
            });
            computer.setProgram(new Program(computer, null, null, null) {
                @Override
                public Unit attack() {
                    if (!computer.isAlive()) {
                        throw new AssertionError("A dead unit took a turn");
                    }
                    turns[0]++;
                    return player;
                }
            });
            players.add(player);
            computers.add(computer);
        }

        Army playerArmy = new Army(players);
        Army computerArmy = new Army(computers);
        SimulateBattleImpl battle = new SimulateBattleImpl();
        long started = System.nanoTime();
        battle.simulate(playerArmy, computerArmy);
        long elapsed = System.nanoTime() - started;

        if (rounds[0] != ROUNDS || computers.stream().anyMatch(Unit::isAlive)
                || players.stream().anyMatch(player -> !player.isAlive())) {
            throw new AssertionError("Unexpected battle result for " + pairs + " units per army: " + turns[0]);
        }
        return new Measurement(elapsed, turns[0]);
    }

    private record Measurement(long nanoseconds, int turns) {}


    private static Unit makeUnit(String name, int attack, int x) {
        return new Unit(name, "test", 10, attack, 1, "test", Map.of(), Map.of(), x, 0);
    }
}
