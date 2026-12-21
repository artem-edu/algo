package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {
    private static final int HEIGHT = 21;

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        List<Unit> result = new ArrayList<>();
        int columnsCount = unitsByRow.size();
        if (columnsCount == 0) {
            return result;
        }

        int startCol = isLeftArmyTarget ? columnsCount - 1 : 0;
        int endCol = isLeftArmyTarget ? -1 : columnsCount;
        int step = isLeftArmyTarget ? -1 : 1;

        List<List<Unit>> columns = new ArrayList<>(unitsByRow);
        boolean[] occupiedAhead = new boolean[HEIGHT];
        boolean[] occupiedHere = new boolean[HEIGHT];

        for (int col = startCol; col != endCol; col += step) {
            List<Unit> columnUnits = columns.get(col);
            if (columnUnits == null) {
                Arrays.fill(occupiedAhead, false);
                continue;
            }

            for (Unit unit : columnUnits) {
                if (unit == null || !unit.isAlive()) {
                    continue;
                }
                int y = unit.getyCoordinate();
                if (y >= 0 && y < HEIGHT) {
                    occupiedHere[y] = true;
                    if (!occupiedAhead[y]) {
                        result.add(unit);
                    }
                }
            }
            boolean[] previous = occupiedAhead;
            occupiedAhead = occupiedHere;
            occupiedHere = previous;
            Arrays.fill(occupiedHere, false);
        }

        return result;
    }
}
