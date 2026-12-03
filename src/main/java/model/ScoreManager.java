package model;

/** Keeps the score. addPoints() is overloaded: with or without a bonus flag. */
public class ScoreManager {
    private int points;
    private int bonusPoints;

    /** Adds ordinary points. Negative amounts are ignored. */
    public void addPoints(int amount) {
        if (amount > 0) {
            points += amount;
        }
    }

    /** Adds points and remembers how many of them were bonus points. */
    public void addPoints(int amount, boolean bonus) {
        if (amount <= 0) {
            return;
        }
        addPoints(amount);
        if (bonus) {
            bonusPoints += amount;
        }
    }

    public int getPoints() {
        return points;
    }

    public int getBonusPoints() {
        return bonusPoints;
    }

    public String getResults() {
        return "Score: " + points + " (bonus " + bonusPoints + ")";
    }

    public void reset() {
        points = 0;
        bonusPoints = 0;
    }
}
