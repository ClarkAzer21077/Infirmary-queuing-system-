package com.infirmary.scheduling;

import java.time.LocalDate;
import java.time.LocalTime;

public interface Schedulable {
    void schedule(LocalDate date, LocalTime time);

    void cancel();
}
