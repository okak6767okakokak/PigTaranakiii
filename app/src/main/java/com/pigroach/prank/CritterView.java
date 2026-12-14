package com.pigroach.prank;
import android.app.KeyguardManager;
import android.content.Context;
import android.graphics.*;
import android.os.PowerManager;
import android.os.SystemClock;
import android.view.View;
import java.util.*;

public class CritterView extends View {
    private static class Animal {float x,y,a,s,speed,phase,turn;boolean pig;}
    private final Random rng=new Random();private final ArrayList<Animal> animals=new ArrayList<>();
    private final Paint p=new Paint(3);private final RectF rect=new RectF();private final Path path=new Path();private final float density;private final int nr,np;private long last;private boolean active=true;private final PowerManager power;private final KeyguardManager lock;
    public CritterView(Context ctx,int r,int n){super(ctx);nr=Math.max(0,Math.min(12,r));np=Math.max(0,Math.min(5,n));density=getResources().getDisplayMetrics().density;power=ctx.getSystemService(PowerManager.class);lock=ctx.getSystemService(KeyguardManager.class);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
    public void halt(){active=false;}
    @Override protected void onSizeChanged(int w,int h,int ow,int oh){animals.clear();for(int i=0;i<nr+np;i++){Animal a=new Animal();a.pig=i>=nr;a.x=rng.nextFloat()*w;a.y=rng.nextFloat()*h;a.a=rng.nextFloat()*360;a.s=density*(a.pig?1.1f+rng.nextFloat()*.40f:.72f+rng.nextFloat()*.50f);a.speed=density*(a.pig?30+rng.nextFloat()*35:60+rng.nextFloat()*95);a.phase=rng.nextFloat()*6.28f;animals.add(a);}}
    @Override protected void onDraw(Canvas c){super.onDraw(c);if(!active)return;long now=SystemClock.uptimeMillis();float dt=last==0?0:Math.min(.06f,(now-last)/1000f);last=now;if(!power.isInteractive()||lock.isKeyguardLocked()){postInvalidateDelayed(500);return;}
        for(Animal a:animals){a.turn-=dt;if(a.turn<=0){a.a+=rng.nextFloat()*120-60;a.turn=.4f+rng.nextFloat()*1.7f;}double rad=Math.toRadians(a.a);a.x+=(float)Math.cos(rad)*a.speed*dt;a.y+=(float)Math.sin(rad)*a.speed*dt;float pad=48*a.s;if(a.x>getWidth()+pad)a.x=-pad;if(a.x<-pad)a.x=getWidth()+pad;if(a.y>getHeight()+pad)a.y=-pad;if(a.y<-pad)a.y=getHeight()+pad;a.phase+=dt*(a.pig?9:20);c.save();c.translate(a.x,a.y);c.scale(a.s,a.s);c.rotate(a.a+90);if(a.pig)drawPig(c,a.phase);else drawRoach(c,a.phase);c.restore();}postInvalidateOnAnimation();}
    private void fill(int color){p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(color);}
    private void oval(Canvas c,float l,float t,float r,float b,int col){fill(col);rect.set(l,t,r,b);c.drawOval(rect,p);}
    private void line(Canvas c,float x,float y,float x2,float y2,float stroke,int color){fill(color);p.setStrokeWidth(stroke);p.setStrokeCap(Paint.Cap.ROUND);c.drawLine(x,y,x2,y2,p);}
    private void triangle(Canvas c,float x,float y,float x2,float y2,float x3,float y3,int color){fill(color);path.reset();path.moveTo(x,y);path.lineTo(x2,y2);path.lineTo(x3,y3);path.close();c.drawPath(path,p);}
    private void drawRoach(Canvas c,float phase){
        oval(c,-10,-14,12,22,0x60000000);
        for(int side=-1;side<=1;side+=2){for(int k=0;k<3;k++){float y=-10+k*10;float swing=(float)Math.sin(phase+k*2.1+side)*5;float x=side*(15+(k==1?3:0));line(c,side*5,y,x,y-4+swing,1.9f,0xff3c1d12);line(c,x,y-4+swing,side*(22-k),y+5+swing,1.3f,0xff2b160f);line(c,side*(22-k),y+5+swing,side*(25-k),y+6+swing,0.8f,0xff513325);}}
        oval(c,-8,-18,8,-4,0xff492413);oval(c,-9,-11,9,23,0xff32190f);rect.set(-8,-10,8,21);fill(0xff8c4c28);p.setShader(new LinearGradient(-8,0,8,0,new int[]{0xff32190f,0xffa05a30,0xff69351c,0xff32190f},null,Shader.TileMode.CLAMP));c.drawOval(rect,p);p.setShader(null);line(c,0,-8,0,20,.8f,0xff372013);for(int i=0;i<4;i++){float y=1+i*4;line(c,-6,y,-1,y+1,.65f,0xff63351e);line(c,1,y+1,6,y,.65f,0xff63351e);}
        oval(c,-7,-15,7,-5,0xffa66a3c);oval(c,-5,-16,5,-8,0xff724025);oval(c,-5,-20,5,-13,0xff3a2116);oval(c,-5,-19,-2,-16,0xff130c08);oval(c,2,-19,5,-16,0xff130c08);
        for(int side=-1;side<=1;side+=2){float d=(float)Math.sin(phase*.8+side)*3;line(c,side*3,-18,side*10,-27,1.0f,0xff3d2418);line(c,side*10,-27,side*(16+d),-37,.75f,0xff40261a);}
    }
    private void drawPig(Canvas c,float phase){
        oval(c,-22,-26,24,33,0x55000000);
        for(int side=-1;side<=1;side+=2){float v=(float)Math.sin(phase+side*2)*4;oval(c,side*15-6,-10+v,side*15+6,3+v,0xffdd7796);oval(c,side*15-6,13-v,side*15+6,26-v,0xffdd7796);oval(c,side*15-5,21-v,side*15+5,27-v,0xffa65673);}
        fill(0xffe68ba8);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2.5f);rect.set(-5,23,8,37);c.drawArc(rect,-60,300,false,p);p.setStyle(Paint.Style.FILL);
        oval(c,-19,-12,19,29,0xfff2a0b7);oval(c,-13,-10,13,16,0xffffb9cb);
        triangle(c,-17,-11,-20,-34,-3,-23,0xfff3a5bb);triangle(c,17,-11,20,-34,3,-23,0xfff3a5bb);triangle(c,-15,-15,-16,-28,-7,-23,0xffd77e9c);triangle(c,15,-15,16,-28,7,-23,0xffd77e9c);
        oval(c,-19,-27,19,8,0xffffafc4);oval(c,-11,-29,11,-14,0xffed86a8);oval(c,-8,-27,-3,-20,0xffa24d6c);oval(c,3,-27,8,-20,0xffa24d6c);oval(c,-12,-15,-8,-11,0xff3c2731);oval(c,8,-15,12,-11,0xff3c2731);oval(c,-16,-9,-9,-4,0xfff48fac);oval(c,9,-9,16,-4,0xfff48fac);
    }
}