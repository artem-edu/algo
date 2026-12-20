package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.*;
import java.util.stream.Collectors;

public class GeneratePresetImpl implements GeneratePreset {
    private static final int MAX_UNITS_BY_TYPE = 11;
    private static final int COLS = 3;
    private static final int ROWS = 21;
    private static final Random random = new Random();
    private final int[] cells = new int[COLS * ROWS];

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        fillCells();
        Army army = new Army();
        Comparator<Unit> comparator =  Comparator.comparingDouble((Unit unit) -> (double) unit.getBaseAttack() / unit.getCost())
                .thenComparingDouble((Unit unit) -> (double) unit.getHealth() / unit.getCost())
                .reversed();
        Queue<Unit> sortedUnits = unitList.stream()
                .sorted(comparator)
                .collect(Collectors.toCollection(ArrayDeque::new));

        List<Unit> selectedUnits = new ArrayList<>();

        int remainingPoints = maxPoints;
        int unitsOfCurrentType = 0;
        while (remainingPoints > 0 && !sortedUnits.isEmpty()) {
            Unit templateUnit = sortedUnits.peek();
            int cost = templateUnit.getCost();
            if (unitsOfCurrentType == MAX_UNITS_BY_TYPE || remainingPoints < cost) {
                unitsOfCurrentType = 0;
                sortedUnits.poll();
                continue;
            }
            selectedUnits.add(createUnit(templateUnit, selectedUnits.size()));
            unitsOfCurrentType++;
            remainingPoints -= cost;
        }

        army.setUnits(selectedUnits);
        army.setPoints(maxPoints - remainingPoints);

        return army;
    }

    private Unit createUnit(Unit unit, int index) {
        int cell = cells[index];
        int x = cell % COLS;
        int y = cell / COLS;
        return new Unit(
                unit.getUnitType() + " " + index,
                unit.getUnitType(),
                unit.getHealth(),
                unit.getBaseAttack(),
                unit.getCost(),
                unit.getAttackType(),
                unit.getAttackBonuses(),
                unit.getDefenceBonuses(),
                x,
                y
        );
    }

    private void fillCells() {
        for (int i = 0; i < cells.length; i++) {
            cells[i] = i;
        }

        for (int i = cells.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);

            int temp = cells[i];
            cells[i] = cells[j];
            cells[j] = temp;
        }
    }
}