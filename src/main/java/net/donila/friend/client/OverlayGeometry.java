package net.donila.friend.client;
import java.util.*;
import net.minecraft.gizmos.*;
import net.minecraft.world.phys.*;
final class OverlayGeometry {
    static int color(float r,float g,float b,float a) { return Math.round(a*255)<<24 | Math.round(r*255)<<16 | Math.round(g*255)<<8 | Math.round(b*255); }
    static void box(AABB box,float r,float g,float b,float a) { Gizmos.cuboid(box,GizmoStyle.fill(color(r,g,b,a))); }
    static void outline(AABB box,float[] c) { Gizmos.cuboid(box,GizmoStyle.stroke(color(c[0],c[1],c[2],1),3)).setAlwaysOnTop(); }
    static void line(Vec3 a,Vec3 b,float[] c,float alpha,boolean top) {
        var line=Gizmos.line(a,b,color(c[0],c[1],c[2],alpha),2.5f); if(top)line.setAlwaysOnTop();
    }
    static void path(List<Vec3> p,float r,float g,float b,float a) {
        int col=color(r,g,b,a); for(int i=1;i<p.size();i++) Gizmos.line(p.get(i-1),p.get(i),col,2.5f);
    }
    static void label(String text,double x,double y,double z,int color) { label(text,x,y,z,color,0.02f); }
    static void label(String text,double x,double y,double z,int color,float scale) {
        Gizmos.billboardText(text,new Vec3(x,y,z),new TextGizmo.Style(color,scale*40,OptionalDouble.empty()));
    }
}
