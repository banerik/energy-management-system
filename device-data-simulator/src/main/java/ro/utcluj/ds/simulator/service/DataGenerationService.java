package ro.utcluj.ds.simulator.service;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;

@Service
public class DataGenerationService {

    private final Random random = new Random();

    public double generateMeasurement(LocalDateTime time) {
        int hour = time.getHour();
        double base = 0.12;
        double factor;

        if (hour >= 0 && hour < 6) {
            factor = 0.04;
        } else if (hour >= 6 && hour < 9) {
            factor = 0.32;
        } else if (hour >= 9 && hour < 17) {
            factor = 0.18;
        } else if (hour >= 17 && hour < 22) {
            factor = 0.54;
        } else {
            factor = 0.15;
        }

        double noise = (random.nextDouble() - 0.5) * 0.08;
        double value = base + factor + noise;

        if (value < 0.05) {
            value = 0.05;
        }
        if (value > 0.95) {
            value = 0.95;
        }

        return Math.round(value * 1000.0) / 1000.0;
    }
}
