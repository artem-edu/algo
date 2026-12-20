package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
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

        int startCol = isLeftArmyTarget ? 0 : columnsCount - 1;
        int endCol = isLeftArmyTarget ? columnsCount : -1;
        int step = isLeftArmyTarget ? 1 : -1;

        boolean[] occupiedRow = new boolean[HEIGHT];

        for (int col = startCol; col != endCol; col += step) {
            List<Unit> columnUnits = unitsByRow.get(col);
            if (columnUnits == null) {
                continue;
            }

            for (Unit unit : columnUnits) {
                if (unit == null || !unit.isAlive()) {
                    continue;
                }
                int y = unit.getyCoordinate();
                if (y >= 0 && y < HEIGHT && !occupiedRow[y]) {
                    occupiedRow[y] = true;
                    result.add(unit);
                }
            }
        }

        return result;
    }
}
