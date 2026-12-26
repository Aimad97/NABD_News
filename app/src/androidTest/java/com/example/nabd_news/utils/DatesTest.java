package com.example.nabd_news.utils;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;

/** On the device, because month names come from its own data. */
@RunWith(AndroidJUnit4.class)
public class DatesTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 24, 15, 0);
    private final Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();

    @Test
    public void recentDatesAreRelative() {
        assertEquals("À l'instant", relative("2026-12-24 14:59:30"));
        assertEquals("À l'instant", relative("2026-12-24 16:00:00")); // clocks that disagree
        assertEquals("Il y a 1 min", relative("2026-12-24 14:59:00"));
        assertEquals("Il y a 59 min", relative("2026-12-24 14:01:00"));
        assertEquals("Il y a 1 h", relative("2026-12-24T14:00:00"));
        assertEquals("Il y a 23 h", relative("2026-12-23 16:00:00"));
        assertEquals("Il y a 1 j", relative("2026-12-23 15:00:00"));
        assertEquals("Il y a 6 j", relative("2026-12-17 15:00:01"));
    }

    @Test
    public void olderDatesAreWrittenOut() {
        assertEquals("17 déc. 2026", relative("2026-12-17 15:00:00"));
        assertEquals("14 mai 2026", Dates.day("2026-05-14"));
        assertEquals("14 mai 2026", Dates.day("2026-05-14 08:30:00"));
    }

    @Test
    public void otherTextIsLeftAlone() {
        assertEquals("", relative(null));
        assertEquals("", Dates.day(""));
        assertEquals("il y a deux jours", Dates.day("il y a deux jours"));
    }

    private String relative(String raw) {
        return Dates.relative(context, raw, NOW);
    }
}
