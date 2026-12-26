package jp.dualcraft;
public final class Feedback {
 private Feedback(){}
 public static int resistance(float hardness){return hardness<0?100:Math.min(95,Math.round(15+hardness*16));}
 public static int light(long now,long lastMobHit){long elapsed=now-lastMobHit;return elapsed>=0&&elapsed<3000?(elapsed/500%2==0?0xff0000:0x0000ff):0x0000ff;}
}