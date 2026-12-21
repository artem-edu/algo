package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.*;

public class SimulateBattleImpl implements SimulateBattle {
    private PrintBattleLog printBattleLog; // Позволяет логировать. Использовать после каждой атаки юнита

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        List<Unit> playerUnits = getSortedLivingUnits(playerArmy);
        List<Unit> computerUnits = getSortedLivingUnits(computerArmy);

        int playerAlive = playerUnits.size();
        int computerAlive = computerUnits.size();

        while (playerAlive > 0 && computerAlive > 0) {
            Queue<Unit> playerTurns = makeTurnQueue(playerUnits);
            Queue<Unit> computerTurns = makeTurnQueue(computerUnits);
            boolean playerTurn = true;
            boolean attackMade = false;

            while (playerAlive > 0 && computerAlive > 0) {
                discardDead(playerTurns);
                discardDead(computerTurns);
                if (playerTurns.isEmpty() && computerTurns.isEmpty()) {
                    break;
                }

                if (playerTurns.isEmpty()) {
                    playerTurn = false;
                } else if (computerTurns.isEmpty()) {
                    playerTurn = true;
                }

                Unit unit = (playerTurn ? playerTurns : computerTurns).remove();
                Unit target = unit.getProgram().attack();
                if (printBattleLog != null) {
                    printBattleLog.printBattleLog(unit, target);
                }

                if (!unit.isAlive()) {
                    if (playerTurn) {
                        playerAlive--;
                    } else {
                        computerAlive--;
                    }
                }
                if (target != null && target != unit) {
                    attackMade = true;
                    if (!target.isAlive()) {
                        if (playerTurn) {
                            computerAlive--;
                        } else {
                            playerAlive--;
                        }
                    }
                }
                playerTurn = !playerTurn;
            }

            if (!attackMade || playerAlive == 0 || computerAlive == 0) {
                return;
            }

            playerUnits.removeIf(unit -> !unit.isAlive());
            computerUnits.removeIf(unit -> !unit.isAlive());
            playerUnits.sort(Comparator.comparingInt(Unit::getBaseAttack).reversed());
            computerUnits.sort(Comparator.comparingInt(Unit::getBaseAttack).reversed());
        }
    }

    private List<Unit> getSortedLivingUnits(Army army) {
        List<Unit> living = new ArrayList<>();
        for (Unit unit : army.getUnits()) {
            if (unit.isAlive()) {
                living.add(unit);
            }
        }
        living.sort(Comparator.comparingInt(Unit::getBaseAttack).reversed());
        return living;
    }

    private Queue<Unit> makeTurnQueue(List<Unit> sortedUnits) {
        Queue<Unit> queue = new ArrayDeque<>(sortedUnits.size());
        for (Unit unit : sortedUnits) {
            if (unit.isAlive()) {
                queue.add(unit);
            }
        }
        return queue;
    }

    private void discardDead(Queue<Unit> turns) {
        while (!turns.isEmpty() && !turns.peek().isAlive()) {
            turns.remove();
        }
    }

}
