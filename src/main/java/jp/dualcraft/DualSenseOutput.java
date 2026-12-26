package jp.dualcraft;
import java.nio.ByteBuffer;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.hidapi.HIDAPI;
public final class DualSenseOutput implements AutoCloseable {
 private long handle;
 private long retry;
 private int previous=-1;
 public void update(int resistance,int rgb,int vibration){
  long now=System.currentTimeMillis();
  if(handle==0){if(now<retry)return;retry=now+2000;try{handle=HIDAPI.hid_open((short)0x054c,(short)0x0ce6,null);}catch(LinkageError|RuntimeException e){return;}if(handle==0)return;}
  int signature=(resistance<<24)^rgb^(vibration<<16);
  if(signature==previous)return;
  ByteBuffer b=MemoryUtil.memCalloc(48);
  try{
   b.put(0,(byte)2);b.put(1,(byte)0x0f);b.put(2,(byte)0x04);
   b.put(3,(byte)vibration);b.put(4,(byte)vibration);
   if(resistance>0){b.put(11,(byte)1);b.put(12,(byte)32);b.put(13,(byte)Math.min(255,resistance*2));}
   else b.put(11,(byte)5);
   b.put(45,(byte)(rgb>>16));b.put(46,(byte)(rgb>>8));b.put(47,(byte)rgb);
   if(HIDAPI.hid_write(handle,b)<0){HIDAPI.hid_close(handle);handle=0;previous=-1;}else previous=signature;
  }finally{MemoryUtil.memFree(b);}
 }
 public void close(){if(handle!=0){update(0,0,0);if(handle!=0)HIDAPI.hid_close(handle);handle=0;previous=-1;}}
}