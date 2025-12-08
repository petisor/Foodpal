package commons;

import java.util.*;

public class PreparationSteps {
    private ArrayList<String> steps;

    public PreparationSteps(ArrayList<String> steps) {
        if (steps == null) {
            throw new IllegalArgumentException("You can not make a list with 0 steps");
        }
        this.steps = steps;
    }

    public ArrayList<String> getSteps() {
        return steps;
    }

    public void setSteps(ArrayList<String> steps) {
        this.steps = steps;
    }

    public void insertStep(int index, String step) {
        if (step == null || step.isEmpty()) {
            throw new IllegalArgumentException("Step cannot be null or empty");
        }
        if (index < 0 || index > steps.size()) {
            throw new IndexOutOfBoundsException("Index " + index + " is out of range");
        }
        steps.add(index, step);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PreparationSteps that = (PreparationSteps) o;
        return Objects.equals(steps, that.steps);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(steps);
    }

    @Override
    public String toString() {
        return "PreparationSteps{" +
                "steps=" + steps +
                '}';
    }
}
