package jp.dualcraft;
import java.nio.ByteBuffer;
import java.util.zip.CRC32;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.hidapi.HIDAPI;
public final class DualSenseOutput implements AutoCloseable {
 private long handle,retry;
 private boolean bluetooth;
 private int sequence,previousResistance=-1,previousRgb=-1,previousVibration=-1;
 private boolean connect(){
  long now=System.currentTimeMillis();if(now<retry)return false;retry=now+2000;
  try{
   long list=HIDAPI.hid_enumerate((short)0x054c,(short)0x0ce6);
   if(list==0)return false;
   try{
    for(var d=org.lwjgl.hidapi.HIDDeviceInfo.createSafe(list);d!=null;d=d.next()){
     int bus=d.bus_type();if(bus!=1&&bus!=2)continue;
     handle=HIDAPI.hid_open_path(d.pathString());if(handle!=0){bluetooth=bus==2;sequence=0;previousResistance=-1;return true;}
    }
   }finally{HIDAPI.hid_free_enumeration(org.lwjgl.hidapi.HIDDeviceInfo.create(list));}
  }catch(LinkageError|RuntimeException e){return false;}
  return false;
 }
 public void update(int resistance,int rgb,int vibration){
  if(handle==0&&!connect())return;
  if(resistance==previousResistance&&rgb==previousRgb&&vibration==previousVibration)return;
  ByteBuffer b=MemoryUtil.memCalloc(bluetooth?78:48);
  try{
   int o=bluetooth?3:1;
   b.put(0,(byte)(bluetooth?0x31:2));
   if(bluetooth){b.put(1,(byte)((sequence++&15)<<4));b.put(2,(byte)0x10);}
   b.put(o,(byte)0x0f);b.put(o+1,(byte)0x04);
   b.put(o+2,(byte)vibration);b.put(o+3,(byte)vibration);
   if(resistance>0){b.put(o+10,(byte)1);b.put(o+11,(byte)32);b.put(o+12,(byte)Math.min(255,resistance*2));}else b.put(o+10,(byte)5);
   b.put(o+44,(byte)(rgb>>16));b.put(o+45,(byte)(rgb>>8));b.put(o+46,(byte)rgb);
   if(bluetooth){CRC32 crc=new CRC32();crc.update(0xa2);for(int i=0;i<74;i++)crc.update(b.get(i)&255);long v=crc.getValue();for(int i=0;i<4;i++)b.put(74+i,(byte)(v>>(8*i)));}
   if(HIDAPI.hid_write(handle,b)<0){HIDAPI.hid_close(handle);handle=0;previousResistance=-1;}else{previousResistance=resistance;previousRgb=rgb;previousVibration=vibration;}
  }finally{MemoryUtil.memFree(b);}
 }
 public void close(){if(handle!=0){update(0,0,0);if(handle!=0)HIDAPI.hid_close(handle);handle=0;previousResistance=-1;}}
}