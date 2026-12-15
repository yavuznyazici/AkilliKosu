package com.akillikosu;
import org.junit.Test;import static org.junit.Assert.*;import java.time.*;import java.time.temporal.ChronoUnit;
public class PlanTest {@Test public void dates(){assertEquals(90,ChronoUnit.DAYS.between(Plan.START,LocalDate.of(2027,3,14))+1);assertEquals("Koşu",Plan.kind(Plan.START));}@Test public void intervals(){assertEquals(16,Plan.intervals(0).length);assertEquals(1800,Plan.intervals(12)[0]);}@Test public void safety(){assertEquals(3,Plan.safeLevel(4,7,false,false));assertEquals(4,Plan.safeLevel(4,5,false,false));assertEquals(3,Plan.safeLevel(4,0,true,false));}}
