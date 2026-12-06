package net.donila.friend.client;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.donila.friend.client.mixin.GraphicsStateAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class GuiCanvas {
    private GuiCanvas() {}
    private static GuiGraphics current;
    private static final java.util.Deque<ScreenRectangle> clips = new java.util.ArrayDeque<>();
    public static int tint = -1;
    public static void begin(GuiGraphics graphics) { current = graphics; tint = -1; }
    public static void clip(GuiGraphics g,int x0,int y0,int x1,int y1) {
        g.enableScissor(x0,y0,x1,y1);
        ScreenRectangle r = new ScreenRectangle(x0,y0,Math.max(0,x1-x0),Math.max(0,y1-y0)).transformMaxBounds(g.pose());
        if(!clips.isEmpty()) r = r.intersection(clips.peek());
        clips.push(r==null?new ScreenRectangle(0,0,0,0):r);
    }
    public static void unclip(GuiGraphics g) { if(!clips.isEmpty()) clips.pop(); g.disableScissor(); }
    public static int argb(double r, double g, double b, double a) {
        return (channel(a)<<24) | (channel(r)<<16) | (channel(g)<<8) | channel(b);
    }
    private static int channel(double n) { return (int)Math.round(Math.clamp(n,0,1)*255); }
    public static int textColor(int color) { return (color & 0xfc000000) == 0 ? color | 0xff000000 : color; }
    public static void color(double r, double g, double b, double a) { tint = argb(r,g,b,a); }
    public static Matrix4f matrix(GuiGraphics g) {
        var p = g.pose();
        return new Matrix4f(p.m00(), p.m01(), 0, 0, p.m10(), p.m11(), 0, 0, 0, 0, 1, 0, p.m20(), p.m21(), 0, 1);
    }

    public static void texture(Matrix4f m, Identifier id, float x0,float y0,float x1,float y1,
                               float u0,float v0,float u1,float v1,int color) {
        var tex = Minecraft.getInstance().getTextureManager().getTexture(id);
        add(m, new float[]{x0,y0,x0,y1,x1,y1,x1,y0},
            new float[]{u0,v0,u0,v1,u1,v1,u1,v0}, new int[]{color,color,color,color},
            TextureSetup.singleTexture(tex.getTextureView(),tex.getSampler()));
    }
    public static void solid(Matrix4f m, float[] xy, int[] colors) {
        add(m,xy,null,colors,TextureSetup.noTexture());
    }
    private static void add(Matrix4f m, float[] xy, float[] uv, int[] colors, TextureSetup texture) {
        if (current == null) return;
        float minX=Float.POSITIVE_INFINITY,minY=Float.POSITIVE_INFINITY,maxX=Float.NEGATIVE_INFINITY,maxY=Float.NEGATIVE_INFINITY;
        for (int i=0;i<xy.length;i+=2) {
            Vector3f p = m.transformPosition(xy[i], xy[i+1], 0, new Vector3f());
            xy[i]=p.x; xy[i+1]=p.y;
            minX=Math.min(minX,p.x); minY=Math.min(minY,p.y); maxX=Math.max(maxX,p.x); maxY=Math.max(maxY,p.y);
        }
        ScreenRectangle bounds = new ScreenRectangle((int)Math.floor(minX),(int)Math.floor(minY),
            (int)Math.ceil(maxX)-(int)Math.floor(minX),(int)Math.ceil(maxY)-(int)Math.floor(minY));
        var clip = clips.peek();
        if (clip != null && (bounds=bounds.intersection(clip))==null) return;
        ((GraphicsStateAccess)(Object)current).mcfriend$graphicsState().addGuiElement(new Quad(xy,uv,colors,texture,clip,bounds));
    }
    private record Quad(float[] xy, float[] uv, int[] colors, TextureSetup textureSetup,
                        ScreenRectangle scissorArea, ScreenRectangle bounds) implements GuiElementRenderState {
        @Override public RenderPipeline pipeline() { return uv==null ? RenderPipelines.GUI : RenderPipelines.GUI_TEXTURED; }
        @Override public void buildVertices(VertexConsumer out) {
            for(int i=0;i<4;i++){
                out.addVertex(xy[2*i],xy[2*i+1],0).setColor(colors[i]);
                if(uv!=null) out.setUv(uv[2*i],uv[2*i+1]);
            }
        }
    }
}
