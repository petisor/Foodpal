package commons;

import java.util.List;
import java.util.Objects;

public class PreparationSteps {
    private List<String> steps;

    public PreparationSteps(List<String> steps) {
        if (steps == null) {
            throw new IllegalArgumentException("You can not make a list with 0 steps");
        }
        this.steps = steps;
    }

    public List<String> getSteps() {
        return steps;
    }

    public void setSteps(List<String> steps) {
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
