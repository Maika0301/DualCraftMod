package jp.dualcraft;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.phys.BlockHitResult;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWGamepadState;
public class DualCraft implements ClientModInitializer {
 private boolean active,heldAttack,heldUse;
 private final DualSenseOutput output=new DualSenseOutput();
 private float health=-1;
 private long lastHit=-10000;
 private int vibration;
 private void key(KeyMapping k,boolean down){k.setDown(down);}
 public void onInitializeClient(){ClientTickEvents.END_CLIENT_TICK.register(this::tick);ClientLifecycleEvents.CLIENT_STOPPING.register(mc->output.close());}
 private void tick(Minecraft mc){
 int id=-1;
 for(int i=0;i<=GLFW.GLFW_JOYSTICK_LAST;i++)if(GLFW.glfwJoystickIsGamepad(i)){String n=GLFW.glfwGetJoystickName(i);if(n!=null&&(n.toLowerCase().contains("dualsense")||n.toLowerCase().contains("wireless controller")||n.toLowerCase().contains("ps5"))){id=i;break;}}
 if(id<0||mc.player==null||mc.screen!=null){if(active){key(mc.options.keyUp,false);key(mc.options.keyDown,false);key(mc.options.keyLeft,false);key(mc.options.keyRight,false);key(mc.options.keyJump,false);key(mc.options.keyShift,false);key(mc.options.keySprint,false);key(mc.options.keyAttack,false);key(mc.options.keyUse,false);}active=false;heldAttack=false;heldUse=false;health=-1;output.close();return;}
 try(GLFWGamepadState s=GLFWGamepadState.calloc()){
 if(!GLFW.glfwGetGamepadState(id,s))return;
 active=true;
 float x=s.axes(GLFW.GLFW_GAMEPAD_AXIS_LEFT_X),y=s.axes(GLFW.GLFW_GAMEPAD_AXIS_LEFT_Y);
 key(mc.options.keyUp,y<-.25);key(mc.options.keyDown,y>.25);key(mc.options.keyLeft,x<-.25);key(mc.options.keyRight,x>.25);
 key(mc.options.keyJump,s.buttons(GLFW.GLFW_GAMEPAD_BUTTON_A)==1);key(mc.options.keyShift,s.buttons(GLFW.GLFW_GAMEPAD_BUTTON_B)==1);key(mc.options.keySprint,s.buttons(GLFW.GLFW_GAMEPAD_BUTTON_LEFT_THUMB)==1);
 boolean attack=s.axes(GLFW.GLFW_GAMEPAD_AXIS_RIGHT_TRIGGER)>.1,use=s.axes(GLFW.GLFW_GAMEPAD_AXIS_LEFT_TRIGGER)>.1;
 key(mc.options.keyAttack,attack);key(mc.options.keyUse,use);
 if(attack&&!heldAttack)KeyMapping.click(mc.options.keyAttack.getDefaultKey());
 if(use&&!heldUse)KeyMapping.click(mc.options.keyUse.getDefaultKey());
 heldAttack=attack;heldUse=use;
 float rx=s.axes(GLFW.GLFW_GAMEPAD_AXIS_RIGHT_X),ry=s.axes(GLFW.GLFW_GAMEPAD_AXIS_RIGHT_Y);
 mc.player.turn(Math.abs(rx)>.15?rx*18:0,Math.abs(ry)>.15?ry*18:0);
 long now=System.currentTimeMillis();
 float current=mc.player.getHealth();
 if(health>=0&&current<health){lastHit=now;vibration=Math.min(180,Math.round((health-current)*24));}
 health=current;
 int resistance=0;
 if(mc.hitResult instanceof BlockHitResult hit&&mc.level!=null&&hit.getType()==net.minecraft.world.phys.HitResult.Type.BLOCK){var pos=hit.getBlockPos();resistance=Feedback.resistance(mc.level.getBlockState(pos).getDestroySpeed(mc.level,pos));}
 output.update(resistance,current<=0?0xff0000:Feedback.light(now,lastHit),now-lastHit<250?vibration:0);
 }
 }
}