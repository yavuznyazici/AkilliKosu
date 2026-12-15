package com.akillikosu;
import java.time.*; import java.util.*;
public final class Plan {
 public static final LocalDate START=LocalDate.of(2026,12,15);
 public static String kind(LocalDate d){switch(d.getDayOfWeek()){case TUESDAY:case THURSDAY:case SATURDAY:return "Koşu";case MONDAY:case FRIDAY:return "Yürüyüş";default:return "Dinlenme";}}
 public static int[] intervals(int level){int[][] a={{60,120,8},{90,120,8},{120,120,7},{180,120,6},{240,120,5},{300,120,4},{480,120,3},{600,120,3},{720,120,2},{900,120,2}}; level=Math.max(0,Math.min(12,level)); if(level==10)return new int[]{1200,180,600}; if(level>=11)return new int[]{level==11?1500:1800}; int[] x=a[level];int[] r=new int[x[2]*2+(level==8?1:0)];for(int i=0;i<x[2]*2;i++)r[i]=x[i%2];if(level==8)r[r.length-1]=360;return r;}
 public static int safeLevel(int level,long gap,boolean pain,boolean hard){return Math.max(0,level-((gap>=7||pain||hard)?1:0));}
 public static String describe(int[] a){StringBuilder s=new StringBuilder();for(int i=0;i<a.length;i++){if(i>0)s.append(" + ");s.append(a[i]/60.0).append(i%2==0?" dk koşu":" dk yürüyüş");}return s.toString();}
}
