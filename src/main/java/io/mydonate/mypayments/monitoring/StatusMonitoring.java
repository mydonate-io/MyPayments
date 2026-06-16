package io.mydonate.mypayments.monitoring;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;

public class StatusMonitoring {

    private static final List<Status> ALL_STATUSES = new ArrayList<>();

    public static void pushError() {
        ALL_STATUSES.add(new Error(System.currentTimeMillis()));
    }

    public static int getErrorsCount(int lastSeconds) {
        long minTime = System.currentTimeMillis() - lastSeconds * 1000L;
        int count = 0;
        for(int i = ALL_STATUSES.size() - 1; i >= 0; i--) {
            if(ALL_STATUSES.get(i).getTime() >= minTime) {
                count++;
            } else {
                break;
            }
        }
        return count;
    }

    @RequiredArgsConstructor
    @Getter
    private static abstract class Status {
        protected final long time;
    }

    private static class Error extends Status{
        public Error(long time) {
            super(time);
        }
    }

}
