import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.Program;
import programs.SimulateBattleImpl;
import programs.SuitableForAttackUnitsFinderImpl;
import programs.UnitTargetPathFinderImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public class HeroesAlgorithmsTest {
    public static void main(String[] args) throws Exception {
        testBattle();
        testTargets();
        testPath();
        testLargeBattle();
        System.out.println("All Heroes algorithm tests passed.");
    }

    private static void testBattle() throws Exception {
        Unit slow = unit("slow", 1, 0, 0);
        Unit fast = unit("fast", 5, 0, 1);
        Unit enemy = unit("enemy", 3, 24, 0);
        Unit dead = unit("dead", 10, 24, 1);
        dead.setAlive(false);
        List<String> turns = new ArrayList<>();
        int[] rounds = {0};
        program(fast, () -> ++rounds[0] == 3 ? kill(enemy) : enemy);
        program(slow, () -> null);
        program(enemy, () -> fast);
        SimulateBattleImpl battle = new SimulateBattleImpl();
        var logger = SimulateBattleImpl.class.getDeclaredField("printBattleLog");
        logger.setAccessible(true);
        logger.set(battle, (PrintBattleLog) (actor, target) ->
                turns.add(actor.getName() + ">" + (target == null ? "-" : target.getName())));
        Army players = new Army(List.of(slow, fast));
        Army enemies = new Army(List.of(dead, enemy));
        battle.simulate(new Army(List.of()), enemies);
        check(turns.isEmpty(), "empty army");
        battle.simulate(players, enemies);
        check(turns.equals(List.of("fast>enemy", "enemy>fast", "slow>-",
                "fast>enemy", "enemy>fast", "slow>-", "fast>enemy")), "three rounds and battle log");

        enemy.setAlive(true);
        program(fast, () -> null);
        program(enemy, () -> null);
        turns.clear();
        battle.simulate(players, enemies);
        check(turns.equals(List.of("fast>-", "enemy>-", "slow>-")), "no targets");

        Unit reserve = unit("reserve", 2, 24, 2);
        program(fast, () -> kill(enemy.isAlive() ? enemy : reserve));
        program(reserve, () -> kill(slow));
        program(enemy, () -> { throw new AssertionError("dead unit took a turn"); });
        program(slow, () -> { throw new AssertionError("dead unit took a turn"); });
        turns.clear();
        battle.simulate(players, new Army(List.of(reserve, enemy)));
        check(turns.equals(List.of("fast>enemy", "reserve>slow", "fast>reserve")),
                "dead unit skip and battle completion");
    }

    private static void testTargets() {
        var finder = new SuitableForAttackUnitsFinderImpl();
        Unit rear = unit("rear", 1, 0, 0);
        Unit middle = unit("middle", 1, 1, 0);
        Unit front = unit("front", 1, 2, 0);
        Unit gapRear = unit("gapRear", 1, 0, 20);
        Unit gapFront = unit("gapFront", 1, 2, 20);
        Unit corpse = unit("corpse", 1, 1, 20);
        corpse.setAlive(false);
        check(finder.getSuitableUnits(List.of(List.of(rear, gapRear), List.of(middle, corpse),
                List.of(front, gapFront)), true).equals(List.of(front, gapFront, gapRear)), "left targets");

        Unit rightFront = unit("rightFront", 1, 24, 1);
        Unit rightMiddle = unit("rightMiddle", 1, 25, 1);
        Unit rightRear = unit("rightRear", 1, 26, 1);
        Unit otherRow = unit("otherRow", 1, 26, 2);
        check(finder.getSuitableUnits(List.of(List.of(rightFront), List.of(rightMiddle),
                List.of(rightRear, otherRow)), false).equals(List.of(rightFront, otherRow)), "right targets");
        check(finder.getSuitableUnits(List.of(), true).isEmpty(), "empty target list");
    }

    private static void testPath() {
        var finder = new UnitTargetPathFinderImpl();
        Unit start = unit("start", 1, 0, 0);
        Unit target = unit("target", 1, 2, 2);
        Unit obstacle = unit("obstacle", 1, 1, 1);
        check(finder.getTargetPath(start, target, List.of(start, target)).size() == 3, "diagonal path");
        List<Edge> detour = finder.getTargetPath(start, target, List.of(start, obstacle, target));
        check(detour.size() == 4 && detour.get(0).getX() == 0 && detour.get(0).getY() == 0
                && detour.get(3).getX() == 2 && detour.get(3).getY() == 2, "shortest detour");
        check(finder.getTargetPath(start, target, List.of(obstacle, unit("east", 1, 1, 0),
                unit("south", 1, 0, 1))).isEmpty(), "unreachable target");
    }

    private static void testLargeBattle() throws Exception {
        int count = 20_000;
        List<Unit> player = new ArrayList<>();
        List<Unit> computer = new ArrayList<>();
        int[] attacks = {0};
        int[] computerTurns = {0};
        for (int i = 0; i < count; i++) {
            Unit left = unit("left", i, 0, 0);
            Unit right = unit("right", i, 24, 0);
            program(left, () -> {
                attacks[0]++;
                left.setAlive(false);
                return kill(right);
            });
            program(right, () -> {
                check(right.isAlive(), "dead unit took a turn");
                computerTurns[0]++;
                return null;
            });
            player.add(left);
            computer.add(right);
        }
        long start = System.nanoTime();
        new SimulateBattleImpl().simulate(new Army(player), new Army(computer));
        check(attacks[0] == count && computerTurns[0] == count - 1,
                "one attack per pair and no turn after the last death");
        check(player.stream().noneMatch(Unit::isAlive) && computer.stream().noneMatch(Unit::isAlive),
                "both armies died");
        System.out.printf("%,d units, %,d attacks, %.1f ms%n", count * 2, attacks[0],
                (System.nanoTime() - start) / 1_000_000.0);
    }

    private static Unit unit(String name, int attack, int x, int y) {
        return new Unit(name, "test", 10, attack, 1, "test", Map.of(), Map.of(), x, y);
    }

    private static Unit kill(Unit unit) {
        unit.setAlive(false);
        return unit;
    }

    private static void program(Unit unit, Supplier<Unit> action) {
        unit.setProgram(new Program(unit, null, null, null) {
            @Override
            public Unit attack() {
                return action.get();
            }
        });
    }

    private static void check(boolean passed, String scenario) {
        if (!passed) {
            throw new AssertionError(scenario);
        }
    }
}
