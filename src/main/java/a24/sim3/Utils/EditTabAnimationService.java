package a24.sim3.Utils;

import javafx.concurrent.ScheduledService;
import javafx.concurrent.Task;

public class EditTabAnimationService extends ScheduledService<Double> {
    int stepCount;
    int currentStep;

    double startValue;
    double endValue;

    public void setValues(double minValue, double maxValue, int stepCount) {
        this.endValue = maxValue;
        this.startValue = minValue;

        this.stepCount = stepCount;
        currentStep = 0;
    }

    @Override
    protected Task<Double> createTask() {
        return new AnimationTask();
    }

    private class AnimationTask extends Task<Double> {

        @Override
        protected Double call() throws Exception {
            currentStep++;
            double currentValue = ((endValue - startValue) * (currentStep / (double) stepCount) + startValue);

            updateProgress(currentValue, endValue);
            updateValue(currentValue);

            if(currentValue > endValue)
                cancel();

            return currentValue;
        }
    }
}
